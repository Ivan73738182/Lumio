package com.ivan.lumio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {
    val p = Store.profile
    var editing by remember { mutableStateOf(false) }
    val name = p?.name ?: ""
    val sent = Store.messages.count { it.fromMe }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 110.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        Avatar(name.ifBlank { "?" }, Math.abs(name.hashCode()), 112)
        Spacer(Modifier.height(14.dp))
        Text(name, color = TextColor, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("@${p?.username ?: ""}", color = SubColor, fontSize = 15.sp)
        val phoneText = p?.phone ?: ""
        val bioText = p?.bio ?: ""
        if (phoneText.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(phoneText, color = SubColor, fontSize = 14.sp)
        }
        if (bioText.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(
                bioText,
                color = TextColor,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }

        Spacer(Modifier.height(18.dp))
        RoundCard {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem("Чаты", Store.chats.size.toString())
                StatItem("Контакты", Store.contacts.size.toString())
                StatItem("Отправлено", sent.toString())
            }
        }

        Spacer(Modifier.height(18.dp))
        PillButton("Редактировать профиль", onClick = { editing = true }, modifier = Modifier.padding(horizontal = 24.dp))
    }

    if (editing && p != null) {
        EditProfileDialog(
            name = p.name,
            username = p.username,
            bio = p.bio,
            phone = p.phone,
            onDismiss = { editing = false },
            onSave = { n, u, b, ph ->
                Store.setProfile(n, u, b, ph)
                editing = false
            }
        )
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = accent(), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = SubColor, fontSize = 12.sp)
    }
}

@Composable
fun EditProfileDialog(
    name: String,
    username: String,
    bio: String,
    phone: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var n by remember { mutableStateOf(name) }
    var u by remember { mutableStateOf(username) }
    var b by remember { mutableStateOf(bio) }
    var ph by remember { mutableStateOf(phone) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardColor,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Профиль") },
        text = {
            Column {
                RoundField(value = n, onChange = { n = it }, placeholder = "Имя")
                Spacer(Modifier.height(10.dp))
                RoundField(
                    value = u,
                    onChange = { u = it.filter { c -> c.isLetterOrDigit() || c == '_' } },
                    placeholder = "Логин (без @)"
                )
                Spacer(Modifier.height(10.dp))
                RoundField(
                    value = ph,
                    onChange = { ph = it.filter { c -> c.isDigit() || c == '+' } },
                    placeholder = "Телефон"
                )
                Spacer(Modifier.height(10.dp))
                RoundField(
                    value = b,
                    onChange = { b = it },
                    placeholder = "О себе",
                    singleLine = false,
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (n.isNotBlank()) onSave(n, u, b, ph) }) {
                Text("Сохранить", color = accent())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
