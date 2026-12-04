package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBack: () -> Unit, onOpen: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    val q = query.trim()
    val chatHits = if (q.isEmpty()) emptyList() else Store.chats.filter { it.title.contains(q, true) }
    val msgHits = if (q.isEmpty()) emptyList() else
        Store.messages.filter { it.text.contains(q, true) }.sortedByDescending { it.time }.take(50)

    Scaffold(
        containerColor = BgColor,
        topBar = { LumioTopBar(title = "Поиск", onBack = onBack) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            SearchField(query, { query = it }, "Чаты и сообщения")
            LazyColumn(Modifier.fillMaxSize()) {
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
            if (q.isNotEmpty() && chatHits.isEmpty() && msgHits.isEmpty()) {
                EmptyState("Ничего не найдено")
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
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(chatTitle, color = accent(), fontSize = 14.sp, maxLines = 1, modifier = Modifier.weight(1f))
            Text(listTime(m.time), color = SubColor, fontSize = 12.sp)
        }
        Text(m.text, color = TextColor, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}
