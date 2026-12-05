package com.ivan.lumio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val BgColor = Color(0xFF17212B)
val BarColor = Color(0xFF1F2B38)
val CardColor = Color(0xFF1C2834)
val FieldColor = Color(0xFF243241)
val BubbleIn = Color(0xFF1E2C3A)
val SubColor = Color(0xFF8A9BAE)
val TextColor = Color(0xFFF2F5F8)
val DangerColor = Color(0xFFFF6B6B)
val ReadColor = Color(0xFF8FD3FF)

val TAB_TITLES = listOf("Чаты", "Контакты", "Настройки", "Профиль")

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun accent(): Color = Color(ACCENTS[Store.accentIndex.coerceIn(0, ACCENTS.size - 1)])

@Composable
fun accentSoft(): Color = accent().copy(alpha = 0.18f)

fun bodySp(): Int = if (Store.bigText) 18 else 16

@Composable
fun LumioTheme(content: @Composable () -> Unit) {
    val a = accent()
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = a,
            onPrimary = Color.White,
            secondary = a,
            background = BgColor,
            onBackground = TextColor,
            surface = BgColor,
            onSurface = TextColor,
            surfaceVariant = CardColor,
            onSurfaceVariant = SubColor,
            outline = SubColor,
            error = DangerColor
        ),
        shapes = AppShapes,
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
            .background(Color(AVATAR_COLORS[colorIndex.mod(AVATAR_COLORS.size)])),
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
fun RoundField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, color = SubColor) },
        singleLine = singleLine,
        maxLines = maxLines,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = fieldColors(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, hint: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        placeholder = { Text(hint, color = SubColor) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SubColor) },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        colors = fieldColors()
    )
}

@Composable
fun LumioHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Surface(
        color = BarColor,
        shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад", tint = TextColor) }
            } else {
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextColor,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) {
                    Text(subtitle, fontSize = 13.sp, color = SubColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            actions()
        }
    }
}

@Composable
fun LumioTabBar(selected: Int, onSelect: (Int) -> Unit) {
    val icons = listOf(Icons.Filled.Email, Icons.Filled.Person, Icons.Filled.Settings, Icons.Filled.AccountCircle)
    Surface(
        color = BarColor,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            TAB_TITLES.forEachIndexed { i, title ->
                val sel = selected == i
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (sel) accentSoft() else Color.Transparent)
                        .clickable { onSelect(i) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(icons[i], contentDescription = title, tint = if (sel) accent() else SubColor)
                    Text(title, fontSize = 11.sp, color = if (sel) accent() else SubColor, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent(), contentColor = Color.White),
        modifier = modifier.fillMaxWidth().height(54.dp)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun RoundCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(CardColor)
            .padding(vertical = 4.dp),
        content = content
    )
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        color = accent(),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 22.dp, top = 16.dp, bottom = 2.dp)
    )
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String? = null,
    danger: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {}
) {
    val base = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
    val mod = if (onClick != null) base.clickable { onClick() } else base
    Row(
        mod.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = if (danger) DangerColor else TextColor, fontSize = 16.sp)
            if (subtitle != null) Text(subtitle, color = SubColor, fontSize = 13.sp)
        }
        trailing()
    }
}

@Composable
fun FolderChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent() else FieldColor)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (selected) Color.White else SubColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DateChip(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.clip(RoundedCornerShape(12.dp)).background(BarColor).padding(horizontal = 12.dp, vertical = 4.dp)) {
            Text(text, color = SubColor, fontSize = 12.sp)
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text, color = SubColor, fontSize = 15.sp)
    }
}

data class SheetItem(val label: String, val danger: Boolean = false, val onClick: () -> Unit)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionSheet(items: List<SheetItem>, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = BarColor,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
                .padding(bottom = 28.dp)
        ) {
            items.forEach { item ->
                Text(
                    item.label,
                    color = if (item.danger) DangerColor else TextColor,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardColor)
                        .clickable {
                            item.onClick()
                            onDismiss()
                        }
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
fun ConfirmDialog(title: String, text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BarColor,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = DangerColor) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
