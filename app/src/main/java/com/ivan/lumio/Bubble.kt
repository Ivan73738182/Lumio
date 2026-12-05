package com.ivan.lumio

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Bubble(msg: Msg, group: Boolean, onImage: (String) -> Unit, onLongPress: () -> Unit) {
    val quote = if (msg.replyTo >= 0L) Store.messages.firstOrNull { it.id == msg.replyTo } else null
    val out = accent()
    val shape = if (msg.fromMe) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
    }
    val ticked = msg.read && Store.readReceipts

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
        horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(if (msg.fromMe) out else BubbleIn)
                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (group && !msg.fromMe) {
                Text(msg.sender, color = accent(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (msg.forwarded) {
                Text("Переслано", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            if (quote != null) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x33000000))
                        .padding(8.dp)
                ) {
                    Text(
                        if (quote.fromMe) "Вы" else quote.sender,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        quote.preview(),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
            when (msg.kind) {
                "image" -> {
                    ChatImage(msg.media) { onImage(msg.media) }
                    if (msg.text.isNotEmpty()) Spacer(Modifier.height(6.dp))
                }
                "voice" -> VoiceBubble(msg.media, (msg.extra.toLongOrNull() ?: 0L) * 1000L)
                "file" -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("ФАЙЛ", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        msg.extra,
                        color = Color.White,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 220.dp)
                    )
                }
                else -> Unit
            }
            if (msg.text.isNotEmpty()) {
                Text(msg.text, color = TextColor, fontSize = bodySp().sp)
            }
            Row(
                Modifier.align(Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (msg.liked) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Нравится", tint = Color(0xFFFF6B8A), modifier = Modifier.size(12.dp))
                }
                if (msg.pinnedMsg) {
                    Icon(Icons.Filled.Star, contentDescription = "Закреплено", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
                }
                if (msg.edited) {
                    Text("изменено", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
                Text(hhmm(msg.time), color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                if (msg.fromMe) {
                    Text(
                        if (ticked) "✓✓" else "✓",
                        color = if (ticked) ReadColor else Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
