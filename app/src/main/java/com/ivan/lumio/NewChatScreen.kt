package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NewChatScreen(onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val selected = remember { mutableStateListOf<Long>() }
    var title by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(BgColor)) {
        LumioHeader(
            title = "Новый чат",
            subtitle = if (selected.isEmpty()) "Выберите участников" else "Выбрано: ${selected.size}",
            onBack = onBack
        )
        if (Store.contacts.isEmpty()) {
            EmptyState("Контактов нет. Добавьте их во вкладке Контакты")
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(Store.contacts.filter { !it.blocked }.sortedBy { it.name }, key = { it.id }) { c ->
                    val checked = selected.contains(c.id)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                if (checked) selected.remove(c.id) else selected.add(c.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Avatar(c.name, c.colorIndex, 46)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, color = TextColor, fontSize = 16.sp)
                            Text("@${c.username}", color = SubColor, fontSize = 13.sp)
                        }
                        Checkbox(checked = checked, onCheckedChange = null)
                    }
                }
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .background(BarColor)
                .padding(14.dp)
        ) {
            if (selected.size >= 2) {
                RoundField(value = title, onChange = { title = it }, placeholder = "Название группы")
                Spacer(Modifier.height(10.dp))
            }
            PillButton(
                text = if (selected.size >= 2) "Создать группу" else "Написать",
                enabled = selected.isNotEmpty(),
                onClick = {
                    if (selected.size >= 2) {
                        val name = title.trim().ifEmpty {
                            selected.mapNotNull { Store.contact(it)?.name }.take(3).joinToString(", ")
                        }
                        onOpen(Store.createGroup(name, selected.toList()))
                    } else {
                        val c = Store.contact(selected.first())
                        if (c != null) onOpen(Store.openPrivate(c))
                    }
                }
            )
        }
    }
}
