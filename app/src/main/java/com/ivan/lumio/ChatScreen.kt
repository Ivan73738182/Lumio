package com.ivan.lumio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

fun copyText(ctx: Context, text: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("message", text))
}

fun copyToStorage(ctx: Context, uri: Uri): String? {
    return try {
        val dir = File(ctx.filesDir, "media")
        dir.mkdirs()
        val out = File(dir, "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)?.use { input ->
            out.outputStream().use { input.copyTo(it) }
        }
        if (out.exists() && out.length() > 0L) out.absolutePath else null
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(chatId: Long, onBack: () -> Unit) {
    val chat = Store.chats.firstOrNull { it.id == chatId }
    if (chat == null) {
        LaunchedEffect(chatId) { onBack() }
        return
    }
    val context = LocalContext.current
    val msgs = Store.messages.filter { it.chatId == chatId }
    var text by remember { mutableStateOf("") }
    var replyId by remember { mutableStateOf<Long?>(null) }
    var editId by remember { mutableStateOf<Long?>(null) }
    var actionMsg by remember { mutableStateOf<Msg?>(null) }
    var showChatMenu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(chatId, msgs.size) { Store.markRead(chatId) }
    DisposableEffect(chatId) {
        Store.openChatId = chatId
        onDispose { Store.openChatId = -1L }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val path = copyToStorage(context, uri)
            if (path != null) {
                Store.send(chatId, text, replyId ?: -1L, path)
                text = ""
                replyId = null
            }
        }
    }

    fun sendNow() {
        val t = text.trim()
        if (t.isEmpty()) return
        val e = editId
        if (e != null) {
            Store.editMsg(e, t)
            editId = null
        } else {
            Store.send(chatId, t, replyId ?: -1L)
        }
        text = ""
        replyId = null
    }

    val replyTarget = replyId?.let { id -> Store.messages.firstOrNull { it.id == id } }
    val subtitle = when {
        chat.isSaved() -> "Ваши заметки"
        chat.isGroup -> "${chat.members.size + 1} участников"
        else -> "был(а) недавно"
    }
    val barLabel = when {
        editId != null -> "Редактирование"
        replyTarget?.fromMe == true -> "Ответ: Вы"
        else -> "Ответ: " + (replyTarget?.sender ?: "")
    }

    Scaffold(
        containerColor = BgColor,
        topBar = {
            LumioTopBar(
                title = chat.title,
                subtitle = subtitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showChatMenu = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Меню")
                    }
                }
            )
        },
        bottomBar = {
            Column(Modifier.fillMaxWidth().background(BarColor)) {
                if (replyTarget != null || editId != null) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(barLabel, color = accent(), fontSize = 13.sp)
                            Text(
                                replyTarget?.let { previewOf(it) } ?: "",
                                color = SubColor,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                        IconButton(onClick = {
                            replyId = null
                            editId = null
                            text = ""
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Отменить", tint = SubColor)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { picker.launch("image/*") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Фото", tint = SubColor)
                    }
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Сообщение", color = SubColor) },
                        shape = RoundedCornerShape(22.dp),
                        maxLines = 5,
                        colors = fieldColors()
                    )
                    IconButton(onClick = { sendNow() }) {
                        Icon(Icons.Filled.Send, contentDescription = "Отправить", tint = accent())
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            reverseLayout = true,
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(msgs.reversed(), key = { it.id }) { m ->
                val idx = msgs.indexOfFirst { it.id == m.id }
                val prev = if (idx > 0) msgs[idx - 1] else null
                Column {
                    if (prev == null || dayKey(prev.time) != dayKey(m.time)) DateChip(dayLabel(m.time))
                    Bubble(m, chat.isGroup) { actionMsg = m }
                }
            }
        }
    }

    val am = actionMsg
    if (am != null) {
        val items = mutableListOf<SheetItem>()
        items.add(SheetItem("Ответить") { replyId = am.id })
        if (am.fromMe && am.image.isEmpty()) {
            items.add(SheetItem("Изменить") {
                editId = am.id
                replyId = null
                text = am.text
            })
        }
        if (am.text.isNotEmpty()) {
            items.add(SheetItem("Копировать") { copyText(context, am.text) })
        }
        items.add(SheetItem("Удалить", danger = true) { Store.deleteMsg(am.id) })
        ActionSheet(items = items, onDismiss = { actionMsg = null })
    }

    if (showChatMenu) {
        ActionSheet(
            items = listOf(
                SheetItem(if (chat.pinned) "Открепить" else "Закрепить") { Store.togglePin(chat.id) },
                SheetItem(if (chat.muted) "Включить звук" else "Отключить звук") { Store.toggleMute(chat.id) },
                SheetItem("Удалить чат", danger = true) { confirmDelete = true }
            ),
            onDismiss = { showChatMenu = false }
        )
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Удалить чат?",
            text = "Все сообщения будут удалены.",
            confirm = "Удалить",
            onConfirm = {
                confirmDelete = false
                Store.deleteChat(chatId)
                onBack()
            },
            onDismiss = { confirmDelete = false }
        )
    }
}
