package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FeaturesScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(BgColor)) {
        LumioHeader(title = "Что умеет Lumio", subtitle = "Возможности приложения", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Text(
                "Привет! Вот что уже работает в Lumio. Всё хранится на этом телефоне, а сервер добавим позже.",
                color = SubColor,
                fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)
            )
            FEATURES.forEachIndexed { i, feature ->
                RoundCard {
                    Row(
                        Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(46.dp).clip(CircleShape).background(accent()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${i + 1}", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(feature.first, color = TextColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(feature.second, color = SubColor, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
