package com.ivan.lumio

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(chatId: Long, onBack: () -> Unit, onInfo: () -> Unit) {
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
    var attachOpen by remember { mutableStateOf(false) }
    var forwardId by remember { mutableStateOf<Long?>(null) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var viewer by remember { mutableStateOf<String?>(null) }
    var recording by remember { mutableStateOf(false) }
    var elapsed by remember { mutableStateOf(0L) }

    LaunchedEffect(chatId, msgs.size) { Store.markRead(chatId) }
    DisposableEffect(chatId) {
        Store.openChatId = chatId
        onDispose {
            Store.openChatId = -1L
            if (VoiceRecorder.isRecording()) VoiceRecorder.cancel()
        }
    }
    LaunchedEffect(recording) {
        while (recording) {
            elapsed = VoiceRecorder.elapsed()
            delay(300L)
        }
    }

    fun startRec() {
        if (VoiceRecorder.start(context)) {
            recording = true
            elapsed = 0L
        }
    }

    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRec()
    }

    fun toggleRecord() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) startRec() else micPermission.launch(Manifest.permission.RECORD_AUDIO)
    }

    fun cancelVoice() {
        VoiceRecorder.cancel()
        recording = false
    }

    fun sendVoice() {
        val res = VoiceRecorder.stopAndSave()
        recording = false
        if (res != null) {
            val seconds = (res.second / 1000L).coerceAtLeast(1L).toString()
            Store.send(chatId, "", replyId ?: -1L, "voice", res.first, seconds)
        }
        replyId = null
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

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val path = copyImage(context, uri)
            if (path != null) {
                Store.send(chatId, text, replyId ?: -1L, "image", path)
                text = ""
                replyId = null
            }
        }
    }

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val res = copyFile(context, uri)
            if (res != null) {
                Store.send(chatId, "", replyId ?: -1L, "file", res.first, res.second)
                replyId = null
            }
        }
    }

    val replyTarget = replyId?.let { id -> Store.messages.firstOrNull { it.id == id } }
    val pinned = msgs.lastOrNull { it.pinnedMsg }
    val typing = Store.typingIds.contains(chatId)
    val shown = if (searching && query.isNotBlank()) {
        msgs.filter { it.text.contains(query, ignoreCase = true) }
    } else {
        msgs
    }
    val subtitle = when {
        typing -> "печатает..."
        chat.isSaved() -> "Ваши заметки"
        chat.isGroup -> "${chat.members.size + 1} участников"
        else -> "был(а) недавно"
    }
    val wp = WALLPAPERS[chat.wallpaper.coerceIn(0, WALLPAPERS.size - 1)]
    val wallBrush = Brush.verticalGradient(listOf(Color(wp.first), Color(wp.second)))

    Box(Modifier.fillMaxSize().background(wallBrush)) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                LumioHeader(
                    title = chat.title,
                    subtitle = subtitle,
                    onBack = onBack,
                    actions = {
                        IconButton(onClick = {
                            searching = !searching
                            query = ""
                        }) {
                            Icon(Icons.Filled.Search, contentDescription = "Поиск", tint = TextColor)
                        }
                        IconButton(onClick = onInfo) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Информация", tint = TextColor)
                        }
                    }
                )
            },
            bottomBar = {
                Column(Modifier.fillMaxWidth()) {
                    if (pinned != null && !searching) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BarColor)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = accent(), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Закреплено: " + pinned.preview(),
                                color = TextColor,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { Store.togglePinMsg(pinned.id) }) {
                                Icon(Icons.Filled.Close, contentDescription = "Открепить", tint = SubColor)
                            }
                        }
                    }
                    if (replyTarget != null || editId != null) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp)).background(BarColor).padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.width(3.dp).height(34.dp).clip(RoundedCornerShape(2.dp)).background(accent()))
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                val label = if (editId != null) {
                                    "Редактирование"
                                } else if (replyTarget?.fromMe == true) {
                                    "Ответ: Вы"
                                } else {
                                    "Ответ: " + (replyTarget?.sender ?: "")
                                }
                                Text(label, color = accent(), fontSize = 13.sp, maxLines = 1)
                                Text(
                                    replyTarget?.preview() ?: "",
                                    color = SubColor,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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
                        Modifier.fillMaxWidth().background(BarColor).padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (recording) {
                            Row(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(FieldColor)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(DangerColor))
                                Spacer(Modifier.width(10.dp))
                                Text(durationText(elapsed), color = TextColor, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                TextButton(onClick = { cancelVoice() }) { Text("Отмена", color = SubColor) }
                            }
                            IconButton(onClick = { sendVoice() }) {
                                Icon(Icons.Filled.Send, contentDescription = "Отправить запись", tint = accent())
                            }
                        } else {
                            IconButton(onClick = { attachOpen = true }) {
                                Icon(Icons.Filled.Add, contentDescription = "Вложения", tint = SubColor)
                            }
                            RoundField(
                                value = text,
                                onChange = { text = it },
                                placeholder = "Сообщение",
                                modifier = Modifier.weight(1f),
                                singleLine = false,
                                maxLines = 5
                            )
                            Spacer(Modifier.width(4.dp))
                            if (text.isBlank()) {
                                Box(
                                    Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(accent())
                                        .clickable { toggleRecord() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(Modifier.size(14.dp).clip(CircleShape).background(Color.White))
                                }
                            } else {
                                IconButton(onClick = { sendNow() }) {
                                    Icon(Icons.Filled.Send, contentDescription = "Отправить", tint = accent())
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize()) {
                if (searching) {
                    SearchField(query, { query = it }, "Поиск в чате")
                }
                if (shown.isEmpty()) {
                    EmptyState(if (searching) "Ничего не найдено" else "Напишите первое сообщение")
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        reverseLayout = true,
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        items(shown.reversed(), key = { it.id }) { m ->
                            val idx = msgs.indexOfFirst { it.id == m.id }
                            val prev = if (idx > 0) msgs[idx - 1] else null
                            Column {
                                if (prev == null || dayKey(prev.time) != dayKey(m.time)) {
                                    DateChip(dayLabel(m.time))
                                }
                                Bubble(
                                    msg = m,
                                    group = chat.isGroup,
                                    onImage = { viewer = it },
                                    onLongPress = { actionMsg = m }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val v = viewer
    if (v != null) {
        ImageViewer(v) { viewer = null }
    }

    val am = actionMsg
    if (am != null) {
        val items = mutableListOf<SheetItem>()
        items.add(SheetItem("Ответить") {
            replyId = am.id
            editId = null
        })
        if (am.fromMe && am.kind == "text") {
            items.add(SheetItem("Изменить") {
                editId = am.id
                replyId = null
                text = am.text
            })
        }
        if (am.text.isNotEmpty()) {
            items.add(SheetItem("Копировать") { copyText(context, am.text) })
        }
        items.add(SheetItem("Переслать") { forwardId = am.id })
        items.add(SheetItem(if (am.liked) "Убрать отметку" else "Нравится") { Store.toggleLike(am.id) })
        items.add(SheetItem(if (am.pinnedMsg) "Открепить" else "Закрепить") { Store.togglePinMsg(am.id) })
        items.add(SheetItem("Удалить", danger = true) { Store.deleteMsg(am.id) })
        ActionSheet(items = items, onDismiss = { actionMsg = null })
    }

    val fid = forwardId
    if (fid != null) {
        val targets = Store.chats.filter { it.id != chatId }
        val items = if (targets.isEmpty()) {
            listOf(SheetItem("Нет других чатов") {})
        } else {
            targets.map { target -> SheetItem(target.title) { Store.forward(fid, target.id) } }
        }
        ActionSheet(items = items, onDismiss = { forwardId = null })
    }

    if (attachOpen) {
        ActionSheet(
            items = listOf(
                SheetItem("Фото") { pickImage.launch("image/*") },
                SheetItem("Файл") { pickFile.launch("*/*") },
                SheetItem("Голосовое сообщение") { toggleRecord() }
            ),
            onDismiss = { attachOpen = false }
        )
    }
}
