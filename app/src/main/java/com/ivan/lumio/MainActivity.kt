package com.ivan.lumio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

val BgColor = Color(0xFF17212B)
val BarColor = Color(0xFF232E3C)
val AccentColor = Color(0xFF5288C1)
val SubtextColor = Color(0xFF708499)
val BubbleOut = Color(0xFF2B5278)
val BubbleIn = Color(0xFF182533)
val FieldColor = Color(0xFF1C2733)
val TextColor = Color(0xFFF5F5F5)

val avatarColors = listOf(
    Color(0xFFE17076),
    Color(0xFFFAA774),
    Color(0xFFA695E7),
    Color(0xFF6EC9CB),
    Color(0xFF7BC862),
    Color(0xFF65AADD)
)

val tabs = listOf("💬" to "Чаты", "👥" to "Контакты", "⚙️" to "Настройки", "👤" to "Профиль")

data class Chat(
    val id: Int,
    val name: String,
    val lastMessage: String,
    val time: String,
    val unread: Int,
    val lastFromMe: Boolean,
    val online: Boolean
)

data class Message(val text: String, val fromMe: Boolean, val time: String)

val demoChats = listOf(
    Chat(1, "Избранное", "Заметки для себя", "10:12", 0, true, false),
    Chat(2, "Друг", "Привет! Как дела?", "09:40", 2, false, true),
    Chat(3, "Команда Lumio", "Релиз через неделю", "вчера", 5, false, false)
)

val demoMessages = listOf(
    Message("Привет! Как дела?", false, "09:38"),
    Message("Всё отлично, пишу мессенджер", true, "09:40"),
    Message("Круто! Покажешь?", false, "09:41")
)

fun nowTime(): String =
    java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AccentColor,
                    background = BgColor,
                    surface = BgColor,
                    onSurface = TextColor,
                    onBackground = TextColor
                )
            ) {
                LumioApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumioApp() {
    val chats = remember { mutableStateListOf<Chat>().apply { addAll(demoChats) } }
    val messages = remember { mutableStateMapOf(2 to demoMessages) }
    var openId by remember { mutableStateOf<Int?>(null) }
    var tab by remember { mutableStateOf(0) }
    val openChat = chats.firstOrNull { it.id == openId }

    BackHandler(enabled = openChat != null) {
        openId = null
    }

    if (openChat != null) {
        ChatScreen(
            chat = openChat,
            messages = messages[openChat.id] ?: emptyList(),
            onSend = { text ->
                val now = nowTime()
                messages[openChat.id] = (messages[openChat.id] ?: emptyList()) + Message(text, true, now)
                val idx = chats.indexOfFirst { it.id == openChat.id }
                if (idx >= 0) {
                    chats[idx] = chats[idx].copy(lastMessage = text, time = now, lastFromMe = true, unread = 0)
                }
            },
            onBack = { openId = null }
        )
    } else {
        Scaffold(
            containerColor = BgColor,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BarColor,
                        titleContentColor = TextColor
                    ),
                    title = { Text(tabs[tab].second, fontWeight = FontWeight.SemiBold) }
                )
            },
            bottomBar = { BottomBar(selected = tab, onSelect = { tab = it }) },
            floatingActionButton = {
                if (tab == 0) {
                    FloatingActionButton(
                        onClick = {},
                        containerColor = AccentColor,
                        contentColor = Color.White
                    ) {
                        Text("✎", fontSize = 22.sp)
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                if (tab == 0) {
                    ChatsTab(chats = chats, onOpen = { openId = it.id })
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("${tabs[tab].second} — скоро", color = SubtextColor)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    NavigationBar(containerColor = BarColor) {
        tabs.forEachIndexed { i, (icon, label) ->
            NavigationBarItem(
                selected = selected == i,
                onClick = { onSelect(i) },
                icon = { Text(icon, fontSize = 20.sp) },
                label = { Text(label, fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF2B3A4D),
                    selectedTextColor = AccentColor,
                    unselectedTextColor = SubtextColor
                )
            )
        }
    }
}

@Composable
fun Avatar(name: String, size: Int = 54) {
    val color = avatarColors[Math.abs(name.hashCode()) % avatarColors.size]
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.take(1).uppercase(),
            color = Color.White,
            fontSize = (size / 2).sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ChatsTab(chats: List<Chat>, onOpen: (Chat) -> Unit) {
    var query by remember { mutableStateOf("") }
    val shown = chats.filter { it.name.contains(query, ignoreCase = true) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Поиск", color = SubtextColor) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldColor,
                unfocusedContainerColor = FieldColor,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = TextColor,
                unfocusedTextColor = TextColor,
                cursorColor = AccentColor
            )
        )

        LazyColumn {
            items(shown, key = { it.id }) { chat ->
                ChatRow(chat = chat, onClick = { onOpen(chat) })
            }
        }
    }
}

@Composable
fun ChatRow(chat: Chat, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(chat.name)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                chat.name,
                color = TextColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                (if (chat.lastFromMe) "✓✓ " else "") + chat.lastMessage,
                color = SubtextColor,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                chat.time,
                color = if (chat.unread > 0) AccentColor else SubtextColor,
                fontSize = 13.sp
            )
            if (chat.unread > 0) {
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(AccentColor)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text("${chat.unread}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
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
        containerColor = BgColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BarColor,
                    titleContentColor = TextColor
                ),
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("←", color = TextColor, fontSize = 22.sp)
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(chat.name, 36)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(chat.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (chat.online) "в сети" else "был(а) недавно",
                                color = if (chat.online) AccentColor else SubtextColor,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(BarColor)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {}) {
                    Text("📎", fontSize = 20.sp)
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Сообщение", color = SubtextColor) },
                    shape = RoundedCornerShape(20.dp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = FieldColor,
                        unfocusedContainerColor = FieldColor,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextColor,
                        unfocusedTextColor = TextColor,
                        cursorColor = AccentColor
                    )
                )
                TextButton(onClick = {
                    if (text.isNotBlank()) {
                        onSend(text.trim())
                        text = ""
                    }
                }) {
                    Text("➤", color = AccentColor, fontSize = 20.sp)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(messages.reversed()) { msg ->
                Bubble(msg)
            }
        }
    }
}

@Composable
fun Bubble(msg: Message) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (msg.fromMe) BubbleOut else BubbleIn)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(msg.text, color = TextColor, fontSize = 16.sp)
            Text(
                "${msg.time}${if (msg.fromMe) " ✓✓" else ""}",
                color = SubtextColor,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}
