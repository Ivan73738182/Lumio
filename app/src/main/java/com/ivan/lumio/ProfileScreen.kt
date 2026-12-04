package com.ivan.lumio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {
    val p = Store.profile
    var editing by remember { mutableStateOf(false) }
    val name = p?.name ?: ""

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Avatar(name.ifEmpty { "?" }, Math.abs(name.hashCode()), 110)
        Spacer(Modifier.height(12.dp))
        Text(name, color = TextColor, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("@${p?.username ?: ""}", color = SubColor, fontSize = 15.sp)
        if (p != null && p.bio.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(p.bio, color = TextColor, fontSize = 15.sp)
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = { editing = true }) { Text("Редактировать") }
    }

    if (editing && p != null) {
        EditProfileDialog(
            name = p.name,
            username = p.username,
            bio = p.bio,
            onDismiss = { editing = false },
            onSave = { n, u, b ->
                Store.setProfile(n, u, b)
                editing = false
            }
        )
    }
}

@Composable
fun EditProfileDialog(
    name: String,
    username: String,
    bio: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var n by remember { mutableStateOf(name) }
    var u by remember { mutableStateOf(username) }
    var b by remember { mutableStateOf(bio) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BarColor,
        title = { Text("Профиль") },
        text = {
            Column {
                OutlinedTextField(value = n, onValueChange = { n = it }, singleLine = true,
                    placeholder = { Text("Имя") }, colors = fieldColors())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = u, onValueChange = { u = it }, singleLine = true,
                    placeholder = { Text("Логин (без @)") }, colors = fieldColors())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = b, onValueChange = { b = it }, maxLines = 3,
                    placeholder = { Text("О себе") }, colors = fieldColors())
            }
        },
        confirmButton = {
            TextButton(onClick = { if (n.isNotBlank()) onSave(n, u, b) }) { Text("Сохранить", color = accent()) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
