package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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

@Composable
fun ContactsScreen(onOpenChat: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    var addOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Contact?>(null) }
    var menu by remember { mutableStateOf<Contact?>(null) }

    val matches = Store.contacts.filter {
        it.name.contains(query, ignoreCase = true) || it.username.contains(query, ignoreCase = true)
    }
    val active = matches.filter { !it.blocked }.sortedBy { it.name }
    val blocked = matches.filter { it.blocked }.sortedBy { it.name }
    val groups = active.groupBy { it.name.take(1).uppercase() }

    Column(Modifier.fillMaxSize()) {
        SearchField(query, { query = it }, "Поиск по имени или логину")
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 100.dp)) {
            item {
                RoundCard {
                    SettingRow(
                        title = "Добавить контакт",
                        subtitle = "По имени, логину и номеру",
                        onClick = { addOpen = true },
                        trailing = {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(accent()),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                            }
                        }
                    )
                }
            }
            if (active.isEmpty() && blocked.isEmpty()) {
                item { EmptyState("Контактов пока нет") }
            }
            groups.forEach { (letter, list) ->
                item { SectionTitle(letter) }
                items(list, key = { it.id }) { c ->
                    ContactRow(c, onClick = { onOpenChat(Store.openPrivate(c)) }, onLong = { menu = c })
                }
            }
            if (blocked.isNotEmpty()) {
                item { SectionTitle("Заблокированные") }
                items(blocked, key = { it.id }) { c ->
                    ContactRow(c, onClick = { onOpenChat(Store.openPrivate(c)) }, onLong = { menu = c })
                }
            }
        }
    }

    if (addOpen) {
        ContactDialog(
            initial = null,
            onDismiss = { addOpen = false },
            onSave = { name, user, phone ->
                Store.addContact(name, user, phone)
                addOpen = false
            }
        )
    }

    val ed = editing
    if (ed != null) {
        ContactDialog(
            initial = ed,
            onDismiss = { editing = null },
            onSave = { name, user, phone ->
                Store.editContact(ed.id, name, user, phone)
                editing = null
            }
        )
    }

    val m = menu
    if (m != null) {
        ActionSheet(
            items = listOf(
                SheetItem("Написать") { onOpenChat(Store.openPrivate(m)) },
                SheetItem("Изменить") { editing = m },
                SheetItem(if (m.blocked) "Разблокировать" else "Заблокировать") { Store.toggleBlock(m.id) },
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
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLong)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(c.name, c.colorIndex, 50)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                c.name,
                color = if (c.blocked) SubColor else TextColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "@${c.username}" + if (c.phone.isNotEmpty()) "  ·  ${c.phone}" else "",
                color = SubColor,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (c.blocked) {
            Text("блок", color = DangerColor, fontSize = 12.sp)
        }
    }
}

@Composable
fun ContactDialog(
    initial: Contact?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var user by remember { mutableStateOf(initial?.username ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (initial == null) "Новый контакт" else "Изменить контакт") },
        text = {
            Column {
                RoundField(value = name, onChange = { name = it }, placeholder = "Имя")
                Spacer(Modifier.height(10.dp))
                RoundField(
                    value = user,
                    onChange = { user = it.filter { c -> c.isLetterOrDigit() || c == '_' } },
                    placeholder = "Логин (без @)"
                )
                Spacer(Modifier.height(10.dp))
                RoundField(
                    value = phone,
                    onChange = { phone = it.filter { c -> c.isDigit() || c == '+' } },
                    placeholder = "Телефон"
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onSave(name, user, phone) }) {
                Text("Сохранить", color = accent())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
