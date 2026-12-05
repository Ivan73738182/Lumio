package com.ivan.lumio

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        setContent {
            LumioTheme {
                LumioRoot()
            }
        }
    }
}

sealed class Route {
    object Main : Route()
    data class Open(val id: Long) : Route()
    data class Info(val id: Long) : Route()
    object New : Route()
    object Find : Route()
    object Features : Route()
}

@Composable
fun LumioRoot() {
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (Store.profile == null) {
        OnboardingFlow()
        return
    }

    val stack = remember { mutableStateListOf<Route>(Route.Main) }
    var tab by remember { mutableStateOf(0) }
    val current = stack[stack.size - 1]

    fun go(r: Route) {
        stack.add(r)
    }

    fun back() {
        if (stack.size > 1) stack.removeAt(stack.size - 1)
    }

    fun replaceTop(r: Route) {
        stack[stack.size - 1] = r
    }

    BackHandler(enabled = stack.size > 1) { back() }

    when (current) {
        is Route.Main -> MainScaffold(
            tab = tab,
            onTab = { tab = it },
            onOpen = { go(Route.Open(it)) },
            onNew = { go(Route.New) },
            onSearch = { go(Route.Find) },
            onFeatures = { go(Route.Features) }
        )
        is Route.Open -> ChatScreen(
            chatId = current.id,
            onBack = { back() },
            onInfo = { go(Route.Info(current.id)) }
        )
        is Route.Info -> ChatInfoScreen(chatId = current.id, onBack = { back() })
        is Route.New -> NewChatScreen(
            onBack = { back() },
            onOpen = { replaceTop(Route.Open(it)) }
        )
        is Route.Find -> SearchScreen(
            onBack = { back() },
            onOpen = { replaceTop(Route.Open(it)) }
        )
        is Route.Features -> FeaturesScreen(onBack = { back() })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    tab: Int,
    onTab: (Int) -> Unit,
    onOpen: (Long) -> Unit,
    onNew: () -> Unit,
    onSearch: () -> Unit,
    onFeatures: () -> Unit
) {
    Scaffold(
        containerColor = BgColor,
        topBar = {
            LumioHeader(
                title = TAB_TITLES[tab],
                subtitle = if (tab == 0) "${Store.chats.size} чатов" else null,
                actions = {
                    if (tab == 0) {
                        IconButton(onClick = onSearch) {
                            Icon(Icons.Filled.Search, contentDescription = "Поиск", tint = TextColor)
                        }
                    }
                }
            )
        },
        bottomBar = {
            LumioTabBar(selected = tab, onSelect = onTab)
        },
        floatingActionButton = {
            if (tab == 0) {
                FloatingActionButton(
                    onClick = onNew,
                    shape = RoundedCornerShape(20.dp),
                    containerColor = accent(),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Новый чат")
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> ChatsScreen(onOpen = onOpen)
                1 -> ContactsScreen(onOpenChat = onOpen)
                2 -> SettingsScreen(onEditProfile = { onTab(3) }, onFeatures = onFeatures)
                else -> ProfileScreen()
            }
        }
    }
}
