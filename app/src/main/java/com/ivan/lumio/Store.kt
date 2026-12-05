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
    val typingIds = mutableStateListOf<Long>()

    var profile by mutableStateOf<Profile?>(null)
    var notifications by mutableStateOf(true)
    var readReceipts by mutableStateOf(true)
    var lastSeenVisible by mutableStateOf(true)
    var accentIndex by mutableStateOf(0)
    var bigText by mutableStateOf(false)

    var openChatId: Long = -1L
    var appContext: Context? = null
    var file: File? = null
    var nextId: Long = System.currentTimeMillis()
    val handler = Handler(Looper.getMainLooper())

    fun init(ctx: Context) {
        appContext = ctx.applicationContext
        val f = File(ctx.filesDir, "lumio.json")
        file = f
        var ok = false
        if (f.exists()) {
            ok = try {
                load(JSONObject(f.readText()))
                true
            } catch (e: Exception) {
                false
            }
        }
        if (!ok) seed()
    }

    fun newId(): Long {
        nextId += 1
        return nextId
    }

    fun persist() {
        val root = JSONObject()
        profile?.let {
            root.put(
                "profile",
                JSONObject().put("name", it.name).put("username", it.username)
                    .put("bio", it.bio).put("phone", it.phone)
            )
        }
        root.put("notifications", notifications)
        root.put("readReceipts", readReceipts)
        root.put("lastSeen", lastSeenVisible)
        root.put("accent", accentIndex)
        root.put("big", bigText)

        val cs = JSONArray()
        contacts.forEach {
            cs.put(
                JSONObject().put("id", it.id).put("name", it.name).put("username", it.username)
                    .put("phone", it.phone).put("color", it.colorIndex).put("blocked", it.blocked)
            )
        }
        root.put("contacts", cs)

        val ch = JSONArray()
        chats.forEach {
            ch.put(
                JSONObject().put("id", it.id).put("title", it.title).put("group", it.isGroup)
                    .put("members", JSONArray(it.members)).put("pinned", it.pinned)
                    .put("muted", it.muted).put("archived", it.archived).put("unread", it.unread)
                    .put("color", it.colorIndex).put("wall", it.wallpaper)
            )
        }
        root.put("chats", ch)

        val ms = JSONArray()
        messages.forEach {
            ms.put(
                JSONObject().put("id", it.id).put("chat", it.chatId).put("me", it.fromMe)
                    .put("sender", it.sender).put("text", it.text).put("time", it.time)
                    .put("read", it.read).put("edited", it.edited).put("reply", it.replyTo)
                    .put("kind", it.kind).put("media", it.media).put("extra", it.extra)
                    .put("liked", it.liked).put("pin", it.pinnedMsg).put("fwd", it.forwarded)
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
        profile = if (p != null) {
            Profile(p.getString("name"), p.optString("username"), p.optString("bio"), p.optString("phone"))
        } else {
            null
        }
        notifications = root.optBoolean("notifications", true)
        readReceipts = root.optBoolean("readReceipts", true)
        lastSeenVisible = root.optBoolean("lastSeen", true)
        accentIndex = root.optInt("accent", 0)
        bigText = root.optBoolean("big", false)

        val cs = root.getJSONArray("contacts")
        for (i in 0 until cs.length()) {
            val o = cs.getJSONObject(i)
            contacts.add(
                Contact(o.getLong("id"), o.getString("name"), o.optString("username"),
                    o.optString("phone"), o.optInt("color"), o.optBoolean("blocked"))
            )
        }

        val ch = root.getJSONArray("chats")
        for (i in 0 until ch.length()) {
            val o = ch.getJSONObject(i)
            val arr = o.getJSONArray("members")
            val members = List(arr.length()) { arr.getLong(it) }
            chats.add(
                Chat(o.getLong("id"), o.getString("title"), o.getBoolean("group"), members,
                    o.optBoolean("pinned"), o.optBoolean("muted"), o.optBoolean("archived"),
                    o.optInt("unread"), o.optInt("color"), o.optInt("wall"))
            )
        }

        val ms = root.getJSONArray("messages")
        for (i in 0 until ms.length()) {
            val o = ms.getJSONObject(i)
            messages.add(
                Msg(o.getLong("id"), o.getLong("chat"), o.getBoolean("me"), o.optString("sender"),
                    o.optString("text"), o.getLong("time"), o.optBoolean("read"), o.optBoolean("edited"),
                    o.optLong("reply", -1L), o.optString("kind", "text"), o.optString("media"),
                    o.optString("extra"), o.optBoolean("liked"), o.optBoolean("pin"), o.optBoolean("fwd"))
            )
        }
    }

    fun seed() {
        contacts.clear()
        chats.clear()
        messages.clear()
        contacts.add(Contact(1L, "Андрей", "andrey", "+79001112233", 2, false))
        contacts.add(Contact(2L, "Мария", "maria", "+79002223344", 4, false))
        contacts.add(Contact(3L, "Дмитрий", "dmitry", "+79003334455", 5, false))
        chats.add(Chat(10L, "Избранное", false, listOf(ME), true, false, false, 0, 0, 0))
        chats.add(Chat(11L, "Андрей", false, listOf(1L), false, false, false, 1, 2, 1))
        chats.add(Chat(12L, "Мария", false, listOf(2L), false, false, false, 0, 4, 2))
        chats.add(Chat(13L, "Команда Lumio", true, listOf(1L, 2L, 3L), false, true, false, 3, 6, 3))

        val now = System.currentTimeMillis()
        fun seedMsg(chat: Long, me: Boolean, sender: String, text: String, minAgo: Long) {
            messages.add(
                Msg(newId(), chat, me, sender, text, now - minAgo * 60_000L, true, false,
                    -1L, "text", "", "", false, false, false)
            )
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
}
