package com.ivan.lumio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.io.File

fun mediaDir(ctx: Context): File = File(ctx.filesDir, "media").apply { mkdirs() }

fun clearMedia(ctx: Context) {
    try {
        mediaDir(ctx).deleteRecursively()
    } catch (e: Exception) {
    }
}

fun copyText(ctx: Context, text: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("message", text))
}

fun copyImage(ctx: Context, uri: Uri): String? {
    return try {
        val out = File(mediaDir(ctx), "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { input.copyTo(it) }
        }
        if (out.length() > 0L) out.absolutePath else null
    } catch (e: Exception) {
        null
    }
}

fun displayName(ctx: Context, uri: Uri): String {
    val cursor = ctx.contentResolver.query(uri, null, null, null, null)
    cursor?.use { c ->
        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (c.moveToFirst() && idx >= 0) {
            val name = c.getString(idx)
            if (!name.isNullOrBlank()) return name.replace("/", "_")
        }
    }
    return "Файл"
}

fun copyFile(ctx: Context, uri: Uri): Pair<String, String>? {
    return try {
        val name = displayName(ctx, uri)
        val out = File(mediaDir(ctx), "file_${System.currentTimeMillis()}_$name")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { input.copyTo(it) }
        }
        if (out.length() > 0L) Pair(out.absolutePath, name) else null
    } catch (e: Exception) {
        null
    }
}

fun decodeSample(path: String, sample: Int): android.graphics.Bitmap? = try {
    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
} catch (e: Exception) {
    null
}

object VoiceRecorder {
    private var recorder: MediaRecorder? = null
    private var path: String = ""
    private var startedAt: Long = 0L

    fun isRecording(): Boolean = recorder != null

    fun elapsed(): Long = if (recorder == null) 0L else System.currentTimeMillis() - startedAt

    fun start(ctx: Context): Boolean {
        return try {
            path = File(mediaDir(ctx), "voice_${System.currentTimeMillis()}.m4a").absolutePath
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(path)
            r.prepare()
            r.start()
            recorder = r
            startedAt = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            recorder = null
            false
        }
    }

    fun stopAndSave(): Pair<String, Long>? {
        val r = recorder ?: return null
        recorder = null
        val duration = System.currentTimeMillis() - startedAt
        return try {
            r.stop()
            r.release()
            if (duration > 700L) {
                Pair(path, duration)
            } else {
                File(path).delete()
                null
            }
        } catch (e: Exception) {
            r.release()
            File(path).delete()
            null
        }
    }

    fun cancel() {
        val r = recorder ?: return
        recorder = null
        try {
            r.stop()
        } catch (e: Exception) {
        }
        r.release()
        File(path).delete()
    }
}

object VoicePlayer {
    private var player: MediaPlayer? = null
    var playingPath by mutableStateOf("")

    fun toggle(path: String) {
        if (playingPath == path) {
            stop()
            return
        }
        stop()
        try {
            val p = MediaPlayer()
            p.setDataSource(path)
            p.setOnCompletionListener { stop() }
            p.prepare()
            p.start()
            player = p
            playingPath = path
        } catch (e: Exception) {
            stop()
        }
    }

    fun stop() {
        try {
            player?.stop()
        } catch (e: Exception) {
        }
        try {
            player?.release()
        } catch (e: Exception) {
        }
        player = null
        playingPath = ""
    }
}

@Composable
fun ChatImage(path: String, onClick: () -> Unit) {
    val bmp = remember(path) { decodeSample(path, 4) }
    Box(
        Modifier
            .widthIn(max = 240.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x33000000))
            .clickable { onClick() }
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.widthIn(max = 240.dp)
            )
        } else {
            Text("Фото недоступно", color = SubColor, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
fun ImageViewer(path: String, onDismiss: () -> Unit) {
    val bmp = remember(path) { decodeSample(path, 2) }
    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier.fillMaxSize().background(Color.Black).clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun VoiceBubble(path: String, durationMs: Long) {
    val playing = VoicePlayer.playingPath == path
    Row(
        Modifier.widthIn(min = 190.dp).clickable { VoicePlayer.toggle(path) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = "Слушать", tint = Color.White)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                if (playing) "Воспроизводится" else "Голосовое сообщение",
                color = Color.White,
                fontSize = 14.sp
            )
            Text(durationText(durationMs), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        }
    }
}
