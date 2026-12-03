package com.ivan.lumio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Chat(val id: Int, val name: String, val lastMessage: String, val time: String)
data class Message(val text: String, val fromMe: Boolean)

val demoChats = listOf(
    Chat(1, "Избранное", "Заметки для себя", "10:12"),
    Chat(2, "Друг", "Привет! Как дела?", "09:40"),
    Chat(3, "Команда Lumio", "Релиз через неделю", "вчера")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                LumioApp()
            }
        }
    }
}

@Composable
fun LumioApp() {
    val chats = remember { mutableStateListOf<Chat>().apply { addAll(demoChats) } }
    val messages = remember { mutableStateMapOf<Int, List<Message>>() }
    var openId by remember { mutableStateOf<Int?>(null) }
    val openChat = chats.firstOrNull { it.id == openId }

    BackHandler(enabled = openChat != null) {
        openId = null
    }

    if (openChat == null) {
        ChatListScreen(chats = chats, onOpen = { openId = it.id })
    } else {
        ChatScreen(
            chat = openChat,
            messages = messages[openChat.id] ?: emptyList(),
            onSend = { text ->
                val current = messages[openChat.id] ?: emptyList()
                messages[openChat.id] = current + Message(text, fromMe = true)
            },
            onBack = { openId = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(chats: List<Chat>, onOpen: (Chat) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Lumio") }) }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(chats, key = { it.id }) { chat ->
                ListItem(
                    headlineContent = { Text(chat.name, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text(chat.lastMessage, maxLines = 1) },
                    trailingContent = { Text(chat.time) },
                    modifier = Modifier.clickable { onOpen(chat) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chat: Chat,
    messages: List<Message>,
    onSend: (String) -> Unit,
    onBack: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(chat.name) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("←") }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Сообщение") }
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    if (text.isNotBlank()) {
                        onSend(text.trim())
                        text = ""
                    }
                }) {
                    Text("→")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            reverseLayout = true
        ) {
            items(messages.reversed()) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (msg.fromMe) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(msg.text, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }
    }
}
