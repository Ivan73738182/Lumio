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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatScreen(onBack: () -> Unit, onOpen: (Long) -> Unit) {
    val selected = remember { mutableStateListOf<Long>() }
    var title by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BgColor,
        topBar = {
            LumioTopBar(
                title = "Новый чат",
                subtitle = if (selected.isEmpty()) "Выберите участников" else "Выбрано: ${selected.size}",
                onBack = onBack
            )
        },
        bottomBar = {
            Column(Modifier.fillMaxWidth().background(BarColor).padding(12.dp)) {
                if (selected.size >= 2) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        placeholder = { Text("Название группы", color = SubColor) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = fieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Button(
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
                    },
                    enabled = selected.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selected.size >= 2) "Создать группу" else "Написать")
                }
            }
        }
    ) { padding ->
        if (Store.contacts.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize()) {
                EmptyState("Контактов нет. Добавьте их во вкладке Контакты")
            }
        } else {
            LazyColumn(Modifier.padding(padding)) {
                items(Store.contacts, key = { it.id }) { c ->
                    val checked = selected.contains(c.id)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selected.remove(c.id) else selected.add(c.id)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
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
    }
}
