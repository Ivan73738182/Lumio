package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingScreen() {
    var name by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(BgColor).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Lumio", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = accent())
        Spacer(Modifier.height(8.dp))
        Text("Придумайте имя и логин", color = SubColor, fontSize = 15.sp)
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            singleLine = true,
            placeholder = { Text("Имя", color = SubColor) },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = user,
            onValueChange = { user = it },
            singleLine = true,
            placeholder = { Text("Логин (без @)", color = SubColor) },
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors()
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                if (name.isNotBlank()) {
                    Store.setProfile(name, user.ifBlank { name.lowercase().replace(" ", "") }, "")
                }
            },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Начать")
        }
    }
}
