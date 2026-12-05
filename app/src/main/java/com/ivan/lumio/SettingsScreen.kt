package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(onEditProfile: () -> Unit, onFeatures: () -> Unit) {
    var confirmReset by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val p = Store.profile
    val name = p?.name ?: ""

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        RoundCard {
            SettingRow(
                title = name,
                subtitle = "@${p?.username ?: ""}",
                onClick = onEditProfile,
                trailing = { Avatar(name.ifBlank { "?" }, Math.abs(name.hashCode()), 52) }
            )
        }
        RoundCard {
            SettingRow(
                title = "Что умеет Lumio",
                subtitle = "Возможности приложения",
                onClick = onFeatures,
                trailing = { Icon(Icons.Filled.Info, contentDescription = null, tint = accent()) }
            )
        }

        SectionTitle("Уведомления")
        RoundCard {
            SettingRow(
                title = "Уведомления о сообщениях",
                trailing = {
                    Switch(
                        checked = Store.notifications,
                        onCheckedChange = {
                            Store.notifications = it
                            Store.saveSettings()
                        }
                    )
                }
            )
        }

        SectionTitle("Приватность")
        RoundCard {
            SettingRow(
                title = "Отчёты о прочтении",
                subtitle = "Двойные галочки у прочитанных сообщений",
                trailing = {
                    Switch(
                        checked = Store.readReceipts,
                        onCheckedChange = {
                            Store.readReceipts = it
                            Store.saveSettings()
                        }
                    )
                }
            )
            SettingRow(
                title = "Статус «в сети»",
                subtitle = "Показывать собеседникам, что вы онлайн",
                trailing = {
                    Switch(
                        checked = Store.lastSeenVisible,
                        onCheckedChange = {
                            Store.lastSeenVisible = it
                            Store.saveSettings()
                        }
                    )
                }
            )
        }

        SectionTitle("Оформление")
        RoundCard {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Цвет акцента", color = TextColor, fontSize = 16.sp)
                Text(ACCENT_NAMES[Store.accentIndex.coerceIn(0, ACCENT_NAMES.size - 1)], color = SubColor, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ACCENTS.forEachIndexed { i, c ->
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .clickable {
                                    Store.accentIndex = i
                                    Store.saveSettings()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (i == Store.accentIndex) {
                                Icon(Icons.Filled.Check, contentDescription = ACCENT_NAMES[i], tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
            SettingRow(
                title = "Крупный текст",
                subtitle = "Сообщения читаются легче",
                trailing = {
                    Switch(
                        checked = Store.bigText,
                        onCheckedChange = {
                            Store.bigText = it
                            Store.saveSettings()
                        }
                    )
                }
            )
        }

        SectionTitle("Данные")
        RoundCard {
            SettingRow(
                title = "Удалить медиафайлы",
                subtitle = "Фото, голосовые и файлы на устройстве",
                onClick = { confirmClear = true }
            )
            SettingRow(
                title = "Стереть все данные",
                subtitle = "Чаты, контакты и профиль",
                danger = true,
                onClick = { confirmReset = true }
            )
        }

        SectionTitle("Аккаунт")
        RoundCard {
            SettingRow(
                title = "Выйти из аккаунта",
                subtitle = "Данные останутся на устройстве",
                danger = true,
                onClick = { Store.logout() }
            )
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Lumio 0.3",
            color = SubColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Удалить медиафайлы?",
            text = "Фото, голосовые и файлы будут удалены. Сообщения останутся.",
            confirm = "Удалить",
            onConfirm = {
                clearMedia(ctx)
                confirmClear = false
            },
            onDismiss = { confirmClear = false }
        )
    }

    if (confirmReset) {
        ConfirmDialog(
            title = "Стереть все данные?",
            text = "Это действие нельзя отменить.",
            confirm = "Стереть",
            onConfirm = {
                confirmReset = false
                clearMedia(ctx)
                Store.resetAll()
            },
            onDismiss = { confirmReset = false }
        )
    }
}
