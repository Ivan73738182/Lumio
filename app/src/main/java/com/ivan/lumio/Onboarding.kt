package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OnboardingFlow() {
    var step by remember { mutableStateOf(0) }
    var digits by remember { mutableStateOf("") }
    val bg = Brush.verticalGradient(listOf(Color(0xFF1E3A56), BgColor))
    Box(Modifier.fillMaxSize().background(bg)) {
        when (step) {
            0 -> WelcomeStep(onStart = { step = 1 })
            1 -> FeaturesStep(onDone = { step = 2 })
            2 -> PhoneStep(digits = digits, onDigits = { digits = it }, onNext = { step = 3 })
            3 -> CodeStep(digits = digits, onNext = { step = 4 }, onBack = { step = 2 })
            else -> ProfileSetupStep(phone = "+7$digits")
        }
    }
}

@Composable
fun WelcomeStep(onStart: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(120.dp).clip(RoundedCornerShape(36.dp)).background(accent()),
            contentAlignment = Alignment.Center
        ) {
            Text("L", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(28.dp))
        Text(
            "Добро пожаловать",
            color = TextColor,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Привет! Это Lumio: переписка, группы, фото, голосовые и файлы в одном месте.",
            color = SubColor,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(40.dp))
        PillButton("Начать", onClick = onStart)
    }
}

@Composable
fun FeaturesStep(onDone: () -> Unit) {
    var index by remember { mutableStateOf(0) }
    val last = index == FEATURES.size - 1
    val title = FEATURES[index].first
    val desc = FEATURES[index].second
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDone) { Text("Пропустить", color = SubColor) }
        }
        Spacer(Modifier.weight(1f))
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(120.dp).clip(RoundedCornerShape(36.dp)).background(accent()),
                contentAlignment = Alignment.Center
            ) {
                Text("${index + 1}", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
            Text(
                title,
                color = TextColor,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(desc, color = SubColor, fontSize = 16.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FEATURES.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(if (i == index) 22.dp else 8.dp, 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i == index) accent() else FieldColor)
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PillButton(
            if (last) "Продолжить" else "Далее",
            onClick = {
                if (last) {
                    onDone()
                } else {
                    index += 1
                }
            }
        )
    }
}

@Composable
fun PhoneStep(digits: String, onDigits: (String) -> Unit, onNext: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Ваш номер телефона", color = TextColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Мы отправим код подтверждения. Пока без сервера, подойдёт любой номер.",
            color = SubColor,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(FieldColor)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("+7", color = TextColor, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(10.dp))
            RoundField(
                value = formatPhone(digits),
                onChange = { onDigits(it.filter { c -> c.isDigit() }.take(10)) },
                placeholder = "900 123-45-67",
                modifier = Modifier.weight(1f),
                keyboardType = KeyboardType.Phone
            )
        }
        Spacer(Modifier.height(24.dp))
        PillButton("Далее", onClick = onNext, enabled = digits.isNotEmpty())
    }
}

@Composable
fun CodeStep(digits: String, onNext: () -> Unit, onBack: () -> Unit) {
    var code by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Введите код", color = TextColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Код отправлен на +7 ${formatPhone(digits)}", color = SubColor, fontSize = 15.sp)
        Spacer(Modifier.height(28.dp))
        RoundField(
            value = code,
            onChange = { code = it.filter { c -> c.isDigit() }.take(6) },
            placeholder = "Код из SMS",
            keyboardType = KeyboardType.Number
        )
        Spacer(Modifier.height(10.dp))
        Text("Пока без сервера: подойдёт любой код", color = SubColor, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        PillButton("Войти", onClick = onNext)
        TextButton(onClick = onBack) { Text("Изменить номер", color = accent()) }
    }
}

@Composable
fun ProfileSetupStep(phone: String) {
    var name by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Avatar(name.ifBlank { "?" }, Math.abs(name.hashCode()), 104)
        Spacer(Modifier.height(20.dp))
        Text("Как вас зовут?", color = TextColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Имя увидят собеседники", color = SubColor, fontSize = 15.sp)
        Spacer(Modifier.height(24.dp))
        RoundField(value = name, onChange = { name = it }, placeholder = "Имя")
        Spacer(Modifier.height(12.dp))
        RoundField(
            value = user,
            onChange = { user = it.filter { c -> c.isLetterOrDigit() || c == '_' } },
            placeholder = "Логин (необязательно)"
        )
        Spacer(Modifier.height(24.dp))
        PillButton(
            "Готово",
            enabled = name.isNotBlank(),
            onClick = {
                val login = user.ifBlank { name.lowercase().replace(" ", "") }
                Store.setProfile(name, login, "", phone)
            }
        )
    }
}
