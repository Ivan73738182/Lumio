package com.ivan.lumio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        color = accent(),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String? = null,
    danger: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = if (danger) DangerColor else TextColor, fontSize = 16.sp)
            if (subtitle != null) Text(subtitle, color = SubColor, fontSize = 13.sp)
        }
        trailing()
    }
}

@Composable
fun SettingsScreen(onEditProfile: () -> Unit) {
    var confirmReset by remember { mutableStateOf(false) }
    val p = Store.profile

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SettingRow(
            title = p?.name ?: "",
            subtitle = "@${p?.username ?: ""}",
            onClick = onEditProfile,
            trailing = { Avatar(p?.name ?: "?", Math.abs((p?.name ?: "").hashCode()), 52) }
        )

        SectionTitle("Уведомления")
        SettingRow(
            title = "Уведомления о сообщениях",
            trailing = {
                Switch(
                    checked = Store.notifications,
                    onCheckedChange = {
                        Store.notifications = it
                        Store.persist()
                    }
                )
            }
        )

        SectionTitle("Оформление")
        SettingRow(
            title = "Цвет акцента",
            trailing = {}
        )
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ACCENTS.forEachIndexed { i, c ->
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(c))
                        .clickable {
                            Store.accentIndex = i
                            Store.persist()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (i == Store.accentIndex) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        SettingRow(
            title = "Крупный текст",
            trailing = {
                Switch(
                    checked = Store.bigText,
                    onCheckedChange = {
                        Store.bigText = it
                        Store.persist()
                    }
                )
            }
        )

        SectionTitle("Данные")
        SettingRow(
            title = "Удалить все данные",
            subtitle = "Чаты, контакты и профиль будут стёрты с телефона",
            danger = true,
            onClick = { confirmReset = true }
        )

        SectionTitle("О приложении")
        SettingRow(
            title = "Lumio 0.2",
            subtitle = "Версия без сервера: сообщения хранятся на этом устройстве"
        )
        Spacer(Modifier.height(24.dp))
    }

    if (confirmReset) {
        ConfirmDialog(
            title = "Удалить все данные?",
            text = "Это действие нельзя отменить.",
            confirm = "Удалить",
            onConfirm = {
                confirmReset = false
                Store.resetAll()
            },
            onDismiss = { confirmReset = false }
        )
    }
}
