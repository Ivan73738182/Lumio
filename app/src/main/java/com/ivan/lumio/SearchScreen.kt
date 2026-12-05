package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SearchScreen(onBack: () -> Unit, onOpen: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val chatHits = if (q.isEmpty()) emptyList() else Store.chats.filter { it.title.contains(q, ignoreCase = true) }
    val msgHits = if (q.isEmpty()) {
        emptyList()
    } else {
        Store.messages.filter { it.text.contains(q, ignoreCase = true) }.sortedByDescending { it.time }.take(60)
    }

    Column(Modifier.fillMaxSize().background(BgColor)) {
        LumioHeader(title = "Поиск", onBack = onBack)
        SearchField(query, { query = it }, "Чаты и сообщения")
        if (q.isEmpty()) {
            EmptyState("Начните вводить название чата или текст сообщения")
        } else if (chatHits.isEmpty() && msgHits.isEmpty()) {
            EmptyState("Ничего не найдено")
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
                if (chatHits.isNotEmpty()) {
                    item { SectionTitle("Чаты") }
                    items(chatHits, key = { "c${it.id}" }) { c ->
                        ChatRow(c, onClick = { onOpen(c.id) }, onLong = {})
                    }
                }
                if (msgHits.isNotEmpty()) {
                    item { SectionTitle("Сообщения") }
                    items(msgHits, key = { "m${it.id}" }) { m ->
                        MsgHitRow(m, onClick = { onOpen(m.chatId) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MsgHitRow(m: Msg, onClick: () -> Unit) {
    val chatTitle = Store.chats.firstOrNull { it.id == m.chatId }?.title ?: ""
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardColor)
            .combinedClickable(onClick = onClick, onLongClick = {})
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(chatTitle, color = accent(), fontSize = 14.sp, maxLines = 1, modifier = Modifier.weight(1f))
            Text(listTime(m.time), color = SubColor, fontSize = 12.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(m.preview(), color = TextColor, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
