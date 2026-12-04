package com.ivan.lumio

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        setContent {
            LumioTheme { LumioRoot() }
        }
    }
}

sealed class Route {
    object Main : Route()
    data class Open(val id: Long) : Route()
    object New : Route()
    object Find : Route()
}

@Composable
fun LumioRoot() {
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    var route by remember { mutableStateOf<Route>(Route.Main) }
    var tab by remember { mutableStateOf(0) }

    BackHandler(enabled = route !is Route.Main) { route = Route.Main }

    if (Store.profile == null) {
        OnboardingScreen()
        return
    }

    when (val r = route) {
        is Route.Open -> ChatScreen(chatId = r.id, onBack = { route = Route.Main })
        is Route.New -> NewChatScreen(onBack = { route = Route.Main }, onOpen = { route = Route.Open(it) })
        is Route.Find -> SearchScreen(onBack = { route = Route.Main }, onOpen = { route = Route.Open(it) })
        is Route.Main -> MainScaffold(
            tab = tab,
            onTab = { tab = it },
            onOpenChat = { route = Route.Open(it) },
            onNew = { route = Route.New },
            onSearch = { route = Route.Find }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    tab: Int,
    onTab: (Int) -> Unit,
    onOpenChat: (Long) -> Unit,
    onNew: () -> Unit,
    onSearch: () -> Unit
) {
    Scaffold(
        containerColor = BgColor,
        topBar = {
            LumioTopBar(
                title = TAB_TITLES[tab],
                actions = {
                    if (tab == 0) {
                        IconButton(onClick = onSearch) {
                            Icon(Icons.Filled.Search, contentDescription = "Поиск")
                        }
                    }
                }
            )
        },
        bottomBar = { TabBar(selected = tab, onSelect = onTab) },
        floatingActionButton = {
            if (tab == 0) {
                FloatingActionButton(onClick = onNew, containerColor = accent(), contentColor = androidx.compose.ui.graphics.Color.White) {
                    Icon(Icons.Filled.Add, contentDescription = "Новый чат")
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> ChatsScreen(onOpen = onOpenChat)
                1 -> ContactsScreen(onOpenChat = onOpenChat)
                2 -> SettingsScreen(onEditProfile = { onTab(3) })
                else -> ProfileScreen()
            }
        }
    }
}
