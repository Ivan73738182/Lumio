package com.ivan.lumio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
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

data class Profile(val name: String, val username: String, val bio: String)

data class Contact(val id: Long, val name: String, val username: String, val colorIndex: Int)

data class Chat(
    val id: Long,
    val title: String,
    val isGroup: Boolean,
    val members: List<Long>,
    val pinned: Boolean,
    val muted: Boolean,
    val unread: Int,
    val colorIndex: Int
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
    val image: String
)

fun Chat.isSaved(): Boolean = !isGroup && members == listOf(ME)

val REPLIES = listOf("Ок", "Понял, спасибо!", "Ахаха, норм", "Напишу позже", "Отлично, давай так", "Хорошо")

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
