package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier as M

@Composable
fun ChatInfoScreen(chatId: Long, onBack: () -> Unit) {
    val chat = Store.chats.firstOrNull { it.id == chatId }
    if (chat == null) {
        LaunchedEffect(chatId) { onBack() }
        return
    }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var addOpen by remember { mutableStateOf(false) }

    val members = chat.members.mapNotNull { Store.contact(it) }
    val subtitle = when {
        chat.isSaved() -> "Ваши заметки"
        chat.isGroup -> "${members.size + 1} участников"
        else -> "Личный чат"
    }

    Column(Modifier.fillMaxSize().background(BgColor)) {
        LumioHeader(title = "Информация", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(20.dp))
            Avatar(chat.title, chat.colorIndex, 104, saved = chat.isSaved())
            Spacer(Modifier.height(12.dp))
            Text(chat.title, color = TextColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = SubColor, fontSize = 14.sp)

            val peer = members.firstOrNull()
            if (!chat.isGroup && !chat.isSaved() && peer != null) {
                SectionTitle("Контакт")
                RoundCard {
                    SettingRow(title = "@${peer.username}", subtitle = "Логин")
                    SettingRow(
                        title = if (peer.phone.isEmpty()) "Не указан" else peer.phone,
                        subtitle = "Телефон"
                    )
                }
            }

            if (chat.isGroup) {
                SectionTitle("Участники (${members.size})")
                RoundCard {
                    SettingRow(
                        title = "Добавить участников",
                        onClick = { addOpen = true },
                        trailing = { Icon(Icons.Filled.Add, contentDescription = null, tint = accent()) }
                    )
                    members.forEach { m ->
                        SettingRow(
                            title = m.name,
                            subtitle = "@${m.username}",
                            trailing = {
                                TextButton(onClick = { Store.removeMember(chatId, m.id) }) {
                                    Text("Убрать", color = DangerColor)
                                }
                            }
                        )
                    }
                }
            }

            SectionTitle("Настройки чата")
            RoundCard {
                SettingRow(
                    title = "Без звука",
                    trailing = { Switch(checked = chat.muted, onCheckedChange = { Store.toggleMute(chatId) }) }
                )
                SettingRow(
                    title = "Закрепить чат",
                    trailing = { Switch(checked = chat.pinned, onCheckedChange = { Store.togglePin(chatId) }) }
                )
                SettingRow(
                    title = "В архиве",
                    trailing = { Switch(checked = chat.archived, onCheckedChange = { Store.toggleArchive(chatId) }) }
                )
            }

            SectionTitle("Фон чата")
            RoundCard {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WALLPAPERS.forEachIndexed { i, wp ->
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.verticalGradient(listOf(Color(wp.first), Color(wp.second))))
                                .clickable { Store.setWallpaper(chatId, i) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (i == chat.wallpaper) {
                                Icon(Icons.Filled.Check, contentDescription = WALLPAPER_NAMES[i], tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            SectionTitle("Действия")
            RoundCard {
                SettingRow(title = "Очистить историю", danger = true, onClick = { confirmClear = true })
                SettingRow(
                    title = if (chat.isGroup) "Покинуть группу" else "Удалить чат",
                    danger = true,
                    onClick = { confirmDelete = true }
                )
            }
        }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Очистить историю?",
            text = "Все сообщения в этом чате будут удалены.",
            confirm = "Очистить",
            onConfirm = {
                Store.clearHistory(chatId)
                confirmClear = false
            },
            onDismiss = { confirmClear = false }
        )
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = if (chat.isGroup) "Покинуть группу?" else "Удалить чат?",
            text = "Чат и все сообщения в нём будут удалены с этого устройства.",
            confirm = if (chat.isGroup) "Покинуть" else "Удалить",
            onConfirm = {
                confirmDelete = false
                Store.deleteChat(chatId)
                onBack()
            },
            onDismiss = { confirmDelete = false }
        )
    }

    if (addOpen) {
        AddMembersDialog(chatId = chatId, onDismiss = { addOpen = false })
    }
}

@Composable
fun AddMembersDialog(chatId: Long, onDismiss: () -> Unit) {
    val picked = remember { mutableStateListOf<Long>() }
    val chat = Store.chats.firstOrNull { it.id == chatId }
    val candidates = if (chat == null) {
        emptyList()
    } else {
        Store.contacts.filter { !chat.members.contains(it.id) && !it.blocked }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Добавить участников") },
        text = {
            if (candidates.isEmpty()) {
                Text("Нет контактов для добавления", color = SubColor)
            } else {
                Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                    candidates.forEach { c ->
                        val on = picked.contains(c.id)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (on) picked.remove(c.id) else picked.add(c.id)
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Avatar(c.name, c.colorIndex, 40)
                            Spacer(Modifier.width(10.dp))
                            Text(c.name, color = TextColor, modifier = Modifier.weight(1f))
                            Checkbox(checked = on, onCheckedChange = null)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    Store.addMembers(chatId, picked.toList())
                    onDismiss()
                },
                enabled = picked.isNotEmpty()
            ) {
                Text("Добавить", color = accent())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
