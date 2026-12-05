package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChatsScreen(onOpen: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    var folder by remember { mutableStateOf(0) }
    var menuChat by remember { mutableStateOf<Chat?>(null) }
    var deleteTarget by remember { mutableStateOf<Chat?>(null) }

    val folders = listOf("Все", "Личные", "Группы", "Архив")
    val base = Store.chats.filter { c ->
        when (folder) {
            0 -> !c.archived
            1 -> !c.archived && !c.isGroup
            2 -> !c.archived && c.isGroup
            else -> c.archived
        }
    }
    val shown = base
        .filter { it.title.contains(query, ignoreCase = true) }
        .sortedWith(compareByDescending<Chat> { it.pinned }.thenByDescending { Store.lastTime(it.id) })

    Column(Modifier.fillMaxSize()) {
        SearchField(query, { query = it }, "Поиск чатов")
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            folders.forEachIndexed { i, name ->
                FolderChip(name, folder == i) { folder = i }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (shown.isEmpty()) {
            EmptyState(
                when {
                    query.isNotEmpty() -> "Ничего не найдено"
                    folder == 3 -> "Архив пуст"
                    else -> "Чатов пока нет. Нажмите + чтобы начать"
                }
            )
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 90.dp)) {
                items(shown, key = { it.id }) { chat ->
                    ChatRow(chat, onClick = { onOpen(chat.id) }, onLong = { menuChat = chat })
                }
            }
        }
    }

    val m = menuChat
    if (m != null) {
        ActionSheet(
            items = listOf(
                SheetItem(if (m.pinned) "Открепить" else "Закрепить") { Store.togglePin(m.id) },
                SheetItem(if (m.muted) "Включить звук" else "Отключить звук") { Store.toggleMute(m.id) },
                SheetItem(if (m.archived) "Вернуть из архива" else "В архив") { Store.toggleArchive(m.id) },
                SheetItem("Удалить чат", danger = true) { deleteTarget = m }
            ),
            onDismiss = { menuChat = null }
        )
    }

    val d = deleteTarget
    if (d != null) {
        ConfirmDialog(
            title = "Удалить чат?",
            text = "Чат «${d.title}» и все сообщения в нём будут удалены.",
            confirm = "Удалить",
            onConfirm = {
                Store.deleteChat(d.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRow(chat: Chat, onClick: () -> Unit, onLong: () -> Unit) {
    val last = Store.lastMsg(chat.id)
    val typing = Store.typingIds.contains(chat.id)
    val ticked = last != null && last.fromMe && last.read && Store.readReceipts

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (chat.pinned) FieldColor else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLong)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(chat.title, chat.colorIndex, 54, saved = chat.isSaved())
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    chat.title,
                    color = TextColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (chat.muted) {
                    Text("без звука", color = SubColor, fontSize = 11.sp)
                    Spacer(Modifier.width(6.dp))
                }
                if (chat.pinned) {
                    Icon(Icons.Filled.Star, contentDescription = "Закреплён", tint = SubColor, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (typing) {
                    Text("печатает...", color = accent(), fontSize = 14.sp, maxLines = 1)
                } else {
                    if (last != null && last.fromMe) {
                        Text(
                            if (ticked) "✓✓ " else "✓ ",
                            color = if (ticked) ReadColor else SubColor,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        previewLine(chat, last),
                        color = SubColor,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                listTime(last?.time ?: 0L),
                color = if (chat.unread > 0 && !chat.muted) accent() else SubColor,
                fontSize = 13.sp
            )
            if (chat.unread > 0) {
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(if (chat.muted) SubColor else accent())
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text("${chat.unread}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

fun previewLine(chat: Chat, last: Msg?): String {
    if (last == null) return "Нет сообщений"
    val body = last.preview()
    return when {
        chat.isGroup && last.fromMe -> "Вы: $body"
        chat.isGroup -> "${last.sender}: $body"
        else -> body
    }
}
