package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
    var menuChat by remember { mutableStateOf<Chat?>(null) }
    var deleteTarget by remember { mutableStateOf<Chat?>(null) }

    val shown = Store.chats
        .filter { it.title.contains(query, ignoreCase = true) }
        .sortedWith(compareByDescending<Chat> { it.pinned }.thenByDescending { Store.lastTime(it.id) })

    Column(Modifier.fillMaxSize()) {
        SearchField(query, { query = it }, "Поиск")
        if (shown.isEmpty()) {
            EmptyState(if (query.isEmpty()) "Чатов пока нет" else "Ничего не найдено")
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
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
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLong)
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                if (chat.pinned) {
                    Icon(Icons.Filled.Star, contentDescription = "Закреплён", tint = SubColor, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (last != null && last.fromMe) {
                    Text(
                        if (last.read) "✓✓ " else "✓ ",
                        color = if (last.read) ReadColor else SubColor,
                        fontSize = 13.sp
                    )
                }
                Text(
                    previewLine(chat, last),
                    color = SubColor,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
                Spacer(Modifier.height(4.dp))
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
