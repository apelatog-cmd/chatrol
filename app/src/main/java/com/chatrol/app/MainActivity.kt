package com.chatrol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatrol.app.data.AppState
import com.chatrol.app.ui.HomeScreen
import com.chatrol.app.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatRolTheme {
                val ctx = LocalContext.current
                LaunchedEffect(Unit) { AppState.load(ctx) }
                Surface(color = Fondo, modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        onOpenChat = { /* Chat se conecta en la siguiente tanda */ },
                        onOpenSettings = { /* Ajustes se conecta en la siguiente tanda */ }
                    )
                }
            }
        }
    }
}
