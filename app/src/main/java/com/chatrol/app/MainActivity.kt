package com.chatrol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chatrol.app.data.AppState
import com.chatrol.app.data.LlmClient
import com.chatrol.app.ui.ChatScreen
import com.chatrol.app.ui.HomeScreen
import com.chatrol.app.ui.SettingsScreen
import com.chatrol.app.ui.theme.ChatRolTheme
import com.chatrol.app.ui.theme.Fondo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatRolTheme {
                val ctx = LocalContext.current
                LaunchedEffect(Unit) {
                    AppState.load(ctx)
                    LlmClient.load(ctx)
                }
                Surface(color = Fondo, modifier = Modifier.fillMaxSize()) {
                    val nav = rememberNavController()
                    NavHost(nav, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                onOpenChat = { nav.navigate("chat/$it") },
                                onOpenSettings = { nav.navigate("settings") }
                            )
                        }
                        composable(
                            "chat/{id}",
                            arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { e ->
                            ChatScreen(
                                id = e.arguments?.getString("id").orEmpty(),
                                onBack = { nav.popBackStack() }
                            )
                        }
                        composable("settings") {
                            SettingsScreen(onBack = { nav.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
