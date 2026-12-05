package com.ivan.lumio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val ME = 0L

val AVATAR_COLORS: List<Long> = listOf(
    0xFFE17076, 0xFFFAA774, 0xFFA695E7, 0xFF6EC9CB,
    0xFF7BC862, 0xFF65AADD, 0xFFF5A623, 0xFFEE6BA8
)

val ACCENTS: List<Long> = listOf(0xFF5288C1, 0xFF3FA7D6, 0xFF7E57C2, 0xFF2E9E6A, 0xFFE07B39)

val ACCENT_NAMES: List<String> = listOf("Синий", "Голубой", "Фиолетовый", "Зелёный", "Оранжевый")

val WALLPAPERS: List<Pair<Long, Long>> = listOf(
    Pair(0xFF17212B, 0xFF0E1621),
    Pair(0xFF1B2A3A, 0xFF2D3F55),
    Pair(0xFF1E2D2B, 0xFF233D36),
    Pair(0xFF2A1F33, 0xFF1A1426),
    Pair(0xFF33241C, 0xFF1F1612),
    Pair(0xFF0F2030, 0xFF1A3A4D)
)

val WALLPAPER_NAMES: List<String> = listOf("Ночь", "Океан", "Лес", "Сумерки", "Закат", "Глубина")

val FEATURES: List<Pair<String, String>> = listOf(
    Pair("Чаты и группы", "Личные переписки, группы, закреплённые чаты, архив и папки"),
    Pair("Сообщения", "Ответы, редактирование, пересылка, отметки и закрепление"),
    Pair("Медиа", "Фото, голосовые сообщения и файлы с просмотром на весь экран"),
    Pair("Контакты", "Добавление, редактирование, блокировка и поиск по логину"),
    Pair("Персонализация", "Цвет акцента, фон чатов и крупный текст"),
    Pair("Приватность", "Отчёты о прочтении, статус «в сети» и управление данными")
)

val REPLIES = listOf("Ок", "Понял, спасибо!", "Ахаха, норм", "Напишу позже", "Отлично, давай так", "Хорошо")

data class Profile(val name: String, val username: String, val bio: String, val phone: String)

data class Contact(
    val id: Long,
    val name: String,
    val username: String,
    val phone: String,
    val colorIndex: Int,
    val blocked: Boolean
)

data class Chat(
    val id: Long,
    val title: String,
    val isGroup: Boolean,
    val members: List<Long>,
    val pinned: Boolean,
    val muted: Boolean,
    val archived: Boolean,
    val unread: Int,
    val colorIndex: Int,
    val wallpaper: Int
)

data class Msg(
    val id: Long,
    val chatId: Long,
    val fromMe: Boolean,
    val sender: String,
    val text: String,
    val time: Long,
    val read: Boolean,
    val edited: Boolean,
    val replyTo: Long,
    val kind: String,
    val media: String,
    val extra: String,
    val liked: Boolean,
    val pinnedMsg: Boolean,
    val forwarded: Boolean
)

fun Chat.isSaved(): Boolean = !isGroup && members == listOf(ME)

fun Msg.preview(): String = when (kind) {
    "image" -> if (text.isEmpty()) "Фото" else "Фото: $text"
    "voice" -> "Голосовое сообщение"
    "file" -> "Файл: $extra"
    else -> text
}

object Notifier {
    private const val CHANNEL = "messages"

    fun show(ctx: Context, title: String, text: String, id: Int) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL, "Сообщения", NotificationManager.IMPORTANCE_HIGH)
                )
            }
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_email)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(ctx).notify(id, n)
        } catch (e: SecurityException) {
        }
    }
}

fun hhmm(ms: Long): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))

fun dayKey(ms: Long): Int {
    val c = Calendar.getInstance()
    c.timeInMillis = ms
    return c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)
}

fun dayLabel(ms: Long): String {
    val today = dayKey(System.currentTimeMillis())
    val d = dayKey(ms)
    return when (d) {
        today -> "Сегодня"
        today - 1 -> "Вчера"
        else -> SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru")).format(Date(ms))
    }
}

fun listTime(ms: Long): String {
    if (ms == 0L) return ""
    return if (dayKey(ms) == dayKey(System.currentTimeMillis())) hhmm(ms)
    else SimpleDateFormat("dd.MM", Locale.getDefault()).format(Date(ms))
}

fun durationText(ms: Long): String {
    val s = ms / 1000L
    return "%d:%02d".format(s / 60L, s % 60L)
}

fun formatPhone(digits: String): String {
    if (digits.isEmpty()) return ""
    val a = digits.take(3)
    val b = digits.drop(3).take(3)
    val c = digits.drop(6).take(2)
    val d = digits.drop(8).take(2)
    return buildString {
        append("(").append(a)
        if (a.length == 3) append(")")
        if (b.isNotEmpty()) append(" ").append(b)
        if (c.isNotEmpty()) append("-").append(c)
        if (d.isNotEmpty()) append("-").append(d)
    }
}
