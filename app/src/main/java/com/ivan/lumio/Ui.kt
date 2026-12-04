package com.ivan.lumio

import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BgColor = Color(0xFF17212B)
val BarColor = Color(0xFF232E3C)
val FieldColor = Color(0xFF1C2733)
val BubbleIn = Color(0xFF182533)
val BubbleOut = Color(0xFF2B5278)
val SubColor = Color(0xFF708499)
val TextColor = Color(0xFFF5F5F5)
val DangerColor = Color(0xFFE53935)
val ReadColor = Color(0xFF6AB3F3)

val TAB_TITLES = listOf("Чаты", "Контакты", "Настройки", "Профиль")

@Composable
fun accent(): Color = Color(ACCENTS[Store.accentIndex])

fun bodySp(): Int = if (Store.bigText) 18 else 16

@Composable
fun LumioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent(),
            secondary = accent(),
            background = BgColor,
            surface = BgColor,
            surfaceVariant = BubbleIn,
            onSurface = TextColor,
            onSurfaceVariant = SubColor,
            onBackground = TextColor
        ),
        content = content
    )
}

fun initials(name: String): String =
    name.trim().split(" ").filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.take(1).uppercase() }.ifEmpty { "?" }

@Composable
fun Avatar(name: String, colorIndex: Int, size: Int = 54, saved: Boolean = false) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(AVATAR_COLORS[colorIndex % AVATAR_COLORS.size])),
        contentAlignment = Alignment.Center
    ) {
        if (saved) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size((size / 2).dp))
        } else {
            Text(initials(name), color = Color.White, fontSize = (size * 0.38f).sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun fieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = FieldColor,
    unfocusedContainerColor = FieldColor,
    disabledContainerColor = FieldColor,
    focusedBorderColor = Color.Transparent,
    unfocusedBorderColor = Color.Transparent,
    focusedTextColor = TextColor,
    unfocusedTextColor = TextColor,
    cursorColor = accent()
)

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, hint: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(hint, color = SubColor) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SubColor) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = fieldColors()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LumioTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BarColor,
            titleContentColor = TextColor,
            navigationIconContentColor = TextColor,
            actionIconContentColor = TextColor
        ),
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад") }
            }
        },
        title = {
            Column {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, fontSize = 13.sp, color = SubColor, maxLines = 1)
            }
        },
        actions = actions
    )
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BarColor,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = DangerColor) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

data class SheetItem(val label: String, val danger: Boolean = false, val onClick: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionSheet(items: List<SheetItem>, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = BarColor) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            items.forEach { item ->
                Text(
                    item.label,
                    color = if (item.danger) DangerColor else TextColor,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { item.onClick(); onDismiss() }
                        .padding(horizontal = 24.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text, color = SubColor, fontSize = 15.sp)
    }
}

@Composable
fun DateChip(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.clip(RoundedCornerShape(12.dp)).background(BarColor).padding(horizontal = 10.dp, vertical = 3.dp)) {
            Text(text, color = SubColor, fontSize = 12.sp)
        }
    }
}

fun previewOf(m: Msg): String = when {
    m.image.isNotEmpty() && m.text.isEmpty() -> "Фото"
    m.image.isNotEmpty() -> "Фото: ${m.text}"
    else -> m.text
}

fun previewLine(chat: Chat, last: Msg?): String {
    if (last == null) return "Нет сообщений"
    val body = previewOf(last)
    return when {
        chat.isGroup && last.fromMe -> "Вы: $body"
        chat.isGroup -> "${last.sender}: $body"
        else -> body
    }
}

@Composable
fun ChatImage(path: String) {
    val bmp = remember(path) {
        try {
            BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = 4 })
        } catch (e: Exception) {
            null
        }
    }
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.widthIn(max = 260.dp).heightIn(max = 260.dp).clip(RoundedCornerShape(10.dp))
        )
    } else {
        Text("Фото недоступно", color = SubColor, fontSize = 13.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Bubble(msg: Msg, group: Boolean, onLongPress: () -> Unit) {
    val quote = if (msg.replyTo >= 0L) Store.messages.firstOrNull { it.id == msg.replyTo } else null
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = if (msg.fromMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            Modifier
                .widthIn(max = 290.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (msg.fromMe) BubbleOut else BubbleIn)
                .combinedClickable(onClick = {}, onLongClick = onLongPress)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            if (group && !msg.fromMe) {
                Text(msg.sender, color = accent(), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (quote != null) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0x221E2A36)).padding(6.dp)
                ) {
                    Text(if (quote.fromMe) "Вы" else quote.sender, color = accent(), fontSize = 13.sp, maxLines = 1)
                    Text(previewOf(quote), color = TextColor, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(4.dp))
            }
            if (msg.image.isNotEmpty()) {
                ChatImage(msg.image)
                if (msg.text.isNotEmpty()) Spacer(Modifier.height(4.dp))
            }
            if (msg.text.isNotEmpty()) {
                Text(msg.text, color = TextColor, fontSize = bodySp().sp)
            }
            Row(Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                if (msg.edited) Text("изменено  ", color = SubColor, fontSize = 11.sp)
                Text(hhmm(msg.time), color = SubColor, fontSize = 11.sp)
                if (msg.fromMe) {
                    Text(if (msg.read) " ✓✓" else " ✓", color = if (msg.read) ReadColor else SubColor, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun TabBar(selected: Int, onSelect: (Int) -> Unit) {
    val icons = listOf(Icons.Filled.Email, Icons.Filled.Person, Icons.Filled.Settings, Icons.Filled.AccountCircle)
    NavigationBar(containerColor = BarColor) {
        TAB_TITLES.forEachIndexed { i, title ->
            NavigationBarItem(
                selected = selected == i,
                onClick = { onSelect(i) },
                icon = { Icon(icons[i], contentDescription = title) },
                label = { Text(title, fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accent(),
                    selectedTextColor = accent(),
                    indicatorColor = Color(0xFF2B3A4D),
                    unselectedIconColor = SubColor,
                    unselectedTextColor = SubColor
                )
            )
        }
    }
}

