package com.ivan.lumio

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object Store {
    val chats = mutableStateListOf<Chat>()
    val contacts = mutableStateListOf<Contact>()
    val messages = mutableStateListOf<Msg>()
    var profile by mutableStateOf<Profile?>(null)
    var notifications by mutableStateOf(true)
    var accentIndex by mutableStateOf(0)
    var bigText by mutableStateOf(false)
    var openChatId: Long = -1L

    var appContext: Context? = null
    private var file: File? = null
    private var nextId = System.currentTimeMillis()
    private val handler = Handler(Looper.getMainLooper())

    fun init(ctx: Context) {
        appContext = ctx.applicationContext
        val f = File(ctx.filesDir, "lumio.json")
        file = f
        var ok = false
        if (f.exists()) {
            try {
                load(JSONObject(f.readText()))
                ok = true
            } catch (e: Exception) {
                ok = false
            }
        }
        if (!ok) seed()
    }

    private fun newId(): Long {
        nextId += 1
        return nextId
    }

    fun persist() {
        val root = JSONObject()
        profile?.let {
            root.put("profile", JSONObject().put("name", it.name).put("username", it.username).put("bio", it.bio))
        }
        root.put("notifications", notifications)
        root.put("accent", accentIndex)
        root.put("big", bigText)
        val cs = JSONArray()
        contacts.forEach {
            cs.put(JSONObject().put("id", it.id).put("name", it.name).put("username", it.username).put("color", it.colorIndex))
        }
        root.put("contacts", cs)
        val ch = JSONArray()
        chats.forEach {
            ch.put(
                JSONObject().put("id", it.id).put("title", it.title).put("group", it.isGroup)
                    .put("members", JSONArray(it.members)).put("pinned", it.pinned)
                    .put("muted", it.muted).put("unread", it.unread).put("color", it.colorIndex)
            )
        }
        root.put("chats", ch)
        val ms = JSONArray()
        messages.forEach {
            ms.put(
                JSONObject().put("id", it.id).put("chat", it.chatId).put("me", it.fromMe)
                    .put("sender", it.sender).put("text", it.text).put("time", it.time)
                    .put("read", it.read).put("edited", it.edited).put("reply", it.replyTo)
                    .put("image", it.image)
            )
        }
        root.put("messages", ms)
        try {
            file?.writeText(root.toString())
        } catch (e: Exception) {
        }
    }

    private fun load(root: JSONObject) {
        contacts.clear()
        chats.clear()
        messages.clear()
        val p = root.optJSONObject("profile")
        profile = if (p != null) Profile(p.getString("name"), p.getString("username"), p.optString("bio")) else null
        notifications = root.optBoolean("notifications", true)
        accentIndex = root.optInt("accent", 0)
        bigText = root.optBoolean("big", false)
        val cs = root.getJSONArray("contacts")
        for (i in 0 until cs.length()) {
            val o = cs.getJSONObject(i)
            contacts.add(Contact(o.getLong("id"), o.getString("name"), o.optString("username"), o.optInt("color")))
        }
        val ch = root.getJSONArray("chats")
        for (i in 0 until ch.length()) {
            val o = ch.getJSONObject(i)
            val arr = o.getJSONArray("members")
            val members = List(arr.length()) { arr.getLong(it) }
            chats.add(
                Chat(o.getLong("id"), o.getString("title"), o.getBoolean("group"), members,
                    o.optBoolean("pinned"), o.optBoolean("muted"), o.optInt("unread"), o.optInt("color"))
            )
        }
        val ms = root.getJSONArray("messages")
        for (i in 0 until ms.length()) {
            val o = ms.getJSONObject(i)
            messages.add(
                Msg(o.getLong("id"), o.getLong("chat"), o.getBoolean("me"), o.optString("sender"),
                    o.getString("text"), o.getLong("time"), o.optBoolean("read"), o.optBoolean("edited"),
                    o.optLong("reply", -1L), o.optString("image"))
            )
        }
    }

    private fun seed() {
        contacts.clear()
        chats.clear()
        messages.clear()
        contacts.add(Contact(1L, "Андрей", "andrey", 2))
        contacts.add(Contact(2L, "Мария", "maria", 4))
        contacts.add(Contact(3L, "Дмитрий", "dmitry", 5))
        chats.add(Chat(10L, "Избранное", false, listOf(ME), true, false, 0, 0))
        chats.add(Chat(11L, "Андрей", false, listOf(1L), false, false, 1, 2))
        chats.add(Chat(12L, "Мария", false, listOf(2L), false, false, 0, 4))
        chats.add(Chat(13L, "Команда Lumio", true, listOf(1L, 2L, 3L), false, true, 3, 6))
        val now = System.currentTimeMillis()
        fun seedMsg(chat: Long, me: Boolean, sender: String, text: String, minAgo: Long) {
            messages.add(Msg(newId(), chat, me, sender, text, now - minAgo * 60_000L, true, false, -1L, ""))
        }
        seedMsg(10L, true, "", "Заметки: купить кабель для зарядки", 300)
        seedMsg(11L, false, "Андрей", "Привет! Как дела?", 90)
        seedMsg(11L, true, "", "Всё отлично, пишу мессенджер", 85)
        seedMsg(11L, false, "Андрей", "Круто! Покажешь?", 80)
        seedMsg(12L, false, "Мария", "Релиз через неделю", 1440)
        seedMsg(13L, false, "Дмитрий", "Кто завтра на созвон?", 60)
        seedMsg(13L, true, "", "Я буду", 30)
        persist()
    }

    fun lastMsg(chatId: Long): Msg? = messages.lastOrNull { it.chatId == chatId }

    fun lastTime(chatId: Long): Long = lastMsg(chatId)?.time ?: 0L

    fun contact(id: Long): Contact? = contacts.firstOrNull { it.id == id }

    fun send(chatId: Long, text: String, replyTo: Long = -1L, image: String = "") {
        val t = text.trim()
        if (t.isEmpty() && image.isEmpty()) return
        messages.add(Msg(newId(), chatId, true, "", t, System.currentTimeMillis(), false, false, replyTo, image))
        persist()
        val chat = chats.firstOrNull { it.id == chatId } ?: return
        val from = chat.members.filter { it != ME }.randomOrNull() ?: return
        handler.postDelayed({ incoming(chatId, from) }, 1500L)
    }

    private fun incoming(chatId: Long, fromId: Long) {
        val chat = chats.firstOrNull { it.id == chatId } ?: return
        val who = contact(fromId)?.name ?: "Контакт"
        val text = REPLIES.random()
        messages.add(Msg(newId(), chatId, false, who, text, System.currentTimeMillis(), true, false, -1L, ""))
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

    fun editMsg(id: Long, text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        updateMsg(id) { it.copy(text = t, edited = true) }
    }

    fun deleteMsg(id: Long) {
        messages.removeAll { it.id == id }
        persist()
    }

    fun markRead(chatId: Long) {
        updateChat(chatId) { if (it.unread == 0) it else it.copy(unread = 0) }
        for (i in messages.indices) {
            val m = messages[i]
            if (m.chatId == chatId && !m.read) messages[i] = m.copy(read = true)
        }
        persist()
    }

    fun deleteChat(chatId: Long) {
        chats.removeAll { it.id == chatId }
        messages.removeAll { it.chatId == chatId }
        persist()
    }

    fun togglePin(chatId: Long) = updateChat(chatId) { it.copy(pinned = !it.pinned) }

    fun toggleMute(chatId: Long) = updateChat(chatId) { it.copy(muted = !it.muted) }

    fun openPrivate(c: Contact): Long {
        val existing = chats.firstOrNull { !it.isGroup && it.members == listOf(c.id) }
        if (existing != null) return existing.id
        val id = newId()
        chats.add(Chat(id, c.name, false, listOf(c.id), false, false, 0, c.colorIndex))
        persist()
        return id
    }

    fun addContact(name: String, username: String): Contact {
        val c = Contact(newId(), name.trim(), username.trim().removePrefix("@"), contacts.size % AVATAR_COLORS.size)
        contacts.add(c)
        persist()
        return c
    }

    fun deleteContact(id: Long) {
        contacts.removeAll { it.id == id }
        persist()
    }

    fun createGroup(title: String, members: List<Long>): Long {
        val id = newId()
        chats.add(Chat(id, title.trim(), true, members, false, false, 0, title.length % AVATAR_COLORS.size))
        persist()
        return id
    }

    fun setProfile(name: String, username: String, bio: String) {
        profile = Profile(name.trim(), username.trim().removePrefix("@"), bio.trim())
        persist()
    }

    fun resetAll() {
        profile = null
        seed()
    }

    private fun updateChat(id: Long, f: (Chat) -> Chat) {
        val i = chats.indexOfFirst { it.id == id }
        if (i >= 0) {
            chats[i] = f(chats[i])
            persist()
        }
    }

    private fun updateMsg(id: Long, f: (Msg) -> Msg) {
        val i = messages.indexOfFirst { it.id == id }
        if (i >= 0) {
            messages[i] = f(messages[i])
            persist()
        }
    }
}
