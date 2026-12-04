package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ContactsScreen(onOpenChat: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf<Contact?>(null) }

    val shown = Store.contacts
        .filter { it.name.contains(query, true) || it.username.contains(query, true) }
        .sortedBy { it.name }

    Column(Modifier.fillMaxSize()) {
        SearchField(query, { query = it }, "Поиск контактов")
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { showAdd = true }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(accent()),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить", tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Text("Добавить контакт", color = accent(), fontSize = 16.sp)
        }
        if (shown.isEmpty()) {
            EmptyState("Контактов нет")
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(shown, key = { it.id }) { c ->
                    ContactRow(c, onClick = { onOpenChat(Store.openPrivate(c)) }, onLong = { menu = c })
                }
            }
        }
    }

    if (showAdd) {
        AddContactDialog(
            onDismiss = { showAdd = false },
            onSave = { name, user ->
                Store.addContact(name, user)
                showAdd = false
            }
        )
    }

    val m = menu
    if (m != null) {
        ActionSheet(
            items = listOf(
                SheetItem("Написать") { onOpenChat(Store.openPrivate(m)) },
                SheetItem("Удалить контакт", danger = true) { Store.deleteContact(m.id) }
            ),
            onDismiss = { menu = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactRow(c: Contact, onClick: () -> Unit, onLong: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLong)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(c.name, c.colorIndex, 50)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(c.name, color = TextColor, fontSize = 16.sp)
            Text("@${c.username}", color = SubColor, fontSize = 13.sp)
        }
    }
}

@Composable
fun AddContactDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BarColor,
        title = { Text("Новый контакт") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text("Имя") },
                    colors = fieldColors()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = user,
                    onValueChange = { user = it },
                    singleLine = true,
                    placeholder = { Text("Логин (без @)") },
                    colors = fieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onSave(name, user) }) {
                Text("Добавить", color = accent())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
