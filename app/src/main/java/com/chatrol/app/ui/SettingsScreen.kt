package com.chatrol.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chatrol.app.data.LlmClient
import com.chatrol.app.ui.theme.*

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var base by remember { mutableStateOf(LlmClient.base) }
    var key by remember { mutableStateOf(LlmClient.key) }
    var model by remember { mutableStateOf(LlmClient.model) }
    var temp by remember { mutableStateOf(LlmClient.temp) }

    Column(
        Modifier.fillMaxSize().background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.ArrowBack, null, tint = Texto,
                modifier = Modifier.size(22.dp).clickable { onBack() }
            )
            Spacer(Modifier.width(12.dp))
            Text("Ajustes", color = Texto, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(20.dp))

        Campo("Servicio", base) { base = it; LlmClient.setBase(ctx, it) }
        Campo("Clave (opcional)", key) { key = it; LlmClient.setKey(ctx, it) }
        Campo("Modelo", model) { model = it; LlmClient.setModel(ctx, it) }

        Text("Temperatura ${"%.2f".format(temp)}", color = Texto, fontSize = 12.sp)
        Slider(
            value = temp,
            onValueChange = { temp = it; LlmClient.setTemp(ctx, it) },
            valueRange = 0.2f..1.3f
        )

        Spacer(Modifier.height(18.dp))
        Text(
            "Por defecto llm7 con gemma-4-uncensored. Sin clave funciona, con menos turnos por minuto. " +
                "La dirección del servicio no lleva /chat/completions al final.",
            color = Apagado, fontSize = 11.sp, lineHeight = 17.sp
        )
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun Campo(label: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Text(label, color = Acento, fontSize = 11.sp)
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Superficie)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(fontSize = 12.5.sp, color = Texto),
                cursorBrush = SolidColor(Acento), modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
