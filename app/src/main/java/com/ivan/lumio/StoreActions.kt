package com.ivan.lumio

fun Store.updateChat(id: Long, f: (Chat) -> Chat) {
    val i = chats.indexOfFirst { it.id == id }
    if (i >= 0) {
        chats[i] = f(chats[i])
        persist()
    }
}

fun Store.updateMsg(id: Long, f: (Msg) -> Msg) {
    val i = messages.indexOfFirst { it.id == id }
    if (i >= 0) {
        messages[i] = f(messages[i])
        persist()
    }
}

fun Store.scheduleReply(chatId: Long, fromId: Long) {
    if (contact(fromId)?.blocked == true) return
    if (!typingIds.contains(chatId)) typingIds.add(chatId)
    handler.postDelayed({ receive(chatId, fromId) }, 1400L)
}

fun Store.receive(chatId: Long, fromId: Long) {
    typingIds.remove(chatId)
    val chat = chats.firstOrNull { it.id == chatId } ?: return
    val who = contact(fromId)?.name ?: "Контакт"
    val text = REPLIES.random()
    messages.add(
        Msg(newId(), chatId, false, who, text, System.currentTimeMillis(), true, false,
            -1L, "text", "", "", false, false, false)
    )
    if (openChatId == chatId) {
        markRead(chatId)
    } else {
        updateChat(chatId) { it.copy(unread = it.unread + 1) }
        val ctx = appContext
        if (ctx != null && notifications && !chat.muted) {
            Notifier.show(ctx, chat.title, "$who: $text", chatId.toInt())
        }
    }
    persist()
}

fun Store.afterOutgoing(chatId: Long) {
    val chat = chats.firstOrNull { it.id == chatId } ?: return
    if (chat.isSaved()) return
    val from = chat.members.filter { it != ME }.randomOrNull() ?: return
    scheduleReply(chatId, from)
}

fun Store.send(
    chatId: Long,
    text: String,
    replyTo: Long = -1L,
    kind: String = "text",
    media: String = "",
    extra: String = ""
) {
    val t = text.trim()
    if (t.isEmpty() && media.isEmpty()) return
    messages.add(
        Msg(newId(), chatId, true, "", t, System.currentTimeMillis(), false, false,
            replyTo, kind, media, extra, false, false, false)
    )
    persist()
    afterOutgoing(chatId)
}

fun Store.forward(msgId: Long, toChatId: Long) {
    val m = messages.firstOrNull { it.id == msgId } ?: return
    messages.add(
        m.copy(
            id = newId(), chatId = toChatId, fromMe = true, sender = "",
            time = System.currentTimeMillis(), read = false, edited = false,
            replyTo = -1L, liked = false, pinnedMsg = false, forwarded = true
        )
    )
    persist()
    afterOutgoing(toChatId)
}

fun Store.editMsg(id: Long, text: String) {
    val t = text.trim()
    if (t.isEmpty()) return
    updateMsg(id) { it.copy(text = t, edited = true) }
}

fun Store.deleteMsg(id: Long) {
    messages.removeAll { it.id == id }
    persist()
}

fun Store.toggleLike(id: Long) = updateMsg(id) { it.copy(liked = !it.liked) }

fun Store.togglePinMsg(id: Long) {
    val m = messages.firstOrNull { it.id == id } ?: return
    val makePinned = !m.pinnedMsg
    for (i in messages.indices) {
        val x = messages[i]
        if (x.chatId == m.chatId && x.pinnedMsg) messages[i] = x.copy(pinnedMsg = false)
    }
    if (makePinned) updateMsg(id) { it.copy(pinnedMsg = true) }
    persist()
}

fun Store.markRead(chatId: Long) {
    updateChat(chatId) { if (it.unread == 0) it else it.copy(unread = 0) }
    for (i in messages.indices) {
        val m = messages[i]
        if (m.chatId == chatId && !m.read) messages[i] = m.copy(read = true)
    }
    persist()
}

fun Store.clearHistory(chatId: Long) {
    messages.removeAll { it.chatId == chatId }
    updateChat(chatId) { it.copy(unread = 0) }
    persist()
}

fun Store.deleteChat(chatId: Long) {
    chats.removeAll { it.id == chatId }
    messages.removeAll { it.chatId == chatId }
    persist()
}

fun Store.togglePin(chatId: Long) = updateChat(chatId) { it.copy(pinned = !it.pinned) }

fun Store.toggleMute(chatId: Long) = updateChat(chatId) { it.copy(muted = !it.muted) }

fun Store.toggleArchive(chatId: Long) = updateChat(chatId) { it.copy(archived = !it.archived) }

fun Store.setWallpaper(chatId: Long, index: Int) = updateChat(chatId) { it.copy(wallpaper = index) }

fun Store.openPrivate(c: Contact): Long {
    val existing = chats.firstOrNull { !it.isGroup && it.members == listOf(c.id) }
    if (existing != null) return existing.id
    val id = newId()
    chats.add(Chat(id, c.name, false, listOf(c.id), false, false, false, 0, c.colorIndex, 0))
    persist()
    return id
}

fun Store.createGroup(title: String, members: List<Long>): Long {
    val id = newId()
    val name = title.trim().ifEmpty { "Группа" }
    chats.add(Chat(id, name, true, members, false, false, false, 0, name.length % AVATAR_COLORS.size, 0))
    persist()
    return id
}

fun Store.addMembers(chatId: Long, ids: List<Long>) = updateChat(chatId) { c ->
    c.copy(members = c.members + ids.filter { id -> !c.members.contains(id) })
}

fun Store.removeMember(chatId: Long, memberId: Long) = updateChat(chatId) { c ->
    c.copy(members = c.members.filter { id -> id != memberId })
}

fun Store.addContact(name: String, username: String, phone: String): Contact {
    val c = Contact(
        newId(), name.trim(), username.trim().removePrefix("@"), phone.trim(),
        contacts.size % AVATAR_COLORS.size, false
    )
    contacts.add(c)
    persist()
    return c
}

fun Store.editContact(id: Long, name: String, username: String, phone: String) {
    val i = contacts.indexOfFirst { it.id == id }
    if (i < 0) return
    val newName = name.trim()
    contacts[i] = contacts[i].copy(name = newName, username = username.trim().removePrefix("@"), phone = phone.trim())
    for (j in chats.indices) {
        val c = chats[j]
        if (!c.isGroup && c.members == listOf(id)) chats[j] = c.copy(title = newName)
    }
    persist()
}

fun Store.deleteContact(id: Long) {
    contacts.removeAll { it.id == id }
    persist()
}

fun Store.toggleBlock(id: Long) {
    val i = contacts.indexOfFirst { it.id == id }
    if (i < 0) return
    contacts[i] = contacts[i].copy(blocked = !contacts[i].blocked)
    persist()
}

fun Store.setProfile(name: String, username: String, bio: String, phone: String) {
    profile = Profile(name.trim(), username.trim().removePrefix("@"), bio.trim(), phone.trim())
    persist()
}

fun Store.logout() {
    profile = null
    persist()
}

fun Store.resetAll() {
    profile = null
    seed()
}

fun Store.saveSettings() = persist()
