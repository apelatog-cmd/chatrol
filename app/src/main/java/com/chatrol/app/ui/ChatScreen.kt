package com.chatrol.app.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.chatrol.app.data.AppState
import com.chatrol.app.data.ChatMsg
import com.chatrol.app.data.LlmClient
import com.chatrol.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(id: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val ch = AppState.characters.find { it.id == id }
    val msgs = remember(id) { mutableStateListOf<ChatMsg>() }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var tocado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val estado = rememberLazyListState()

    LaunchedEffect(id) {
        if (msgs.isEmpty() && ch != null) msgs.add(ChatMsg(ch.greetings.random(), false))
    }

    LaunchedEffect(msgs.size) {
        if (msgs.isNotEmpty()) estado.animateScrollToItem(msgs.size - 1)
    }

    if (ch == null) return

    fun pedir() {
        if (busy) return
        busy = true
        scope.launch {
            val r = LlmClient.reply(msgs.toList(), ch)
            msgs.add(ChatMsg(r, false))
            busy = false
            if (!tocado) { tocado = true; AppState.incrementChats(ctx, id) }
        }
    }

    Column(Modifier.fillMaxSize().background(Fondo)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ArrowBack, null, tint = Texto,
                modifier = Modifier.size(22.dp).clickable { onBack() }
            )
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(36.dp).clip(CircleShape).background(Borde)) {
                if (ch.photoUri != null) {
                    AsyncImage(
                        model = Uri.parse(ch.photoUri), contentDescription = null,
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(ch.name, color = Texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("${LlmClient.model}", color = Apagado, fontSize = 10.sp)
            }
        }

        LazyColumn(
            state = estado,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(msgs) { i, m ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = if (m.mine) Arrangement.End else Arrangement.Start
                ) {
                    Column(horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start) {
                        Box(
                            Modifier
                                .widthIn(max = 310.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (m.mine) Acento else Superficie)
                                .padding(horizontal = 13.dp, vertical = 10.dp)
                        ) {
                            Text(
                                m.text, fontSize = 14.sp, lineHeight = 21.sp,
                                color = if (m.mine) Fondo else Texto
                            )
                        }
                        if (!m.mine && i == msgs.lastIndex && !busy) {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                Modifier.clickable {
                                    if (msgs.isNotEmpty()) msgs.removeAt(msgs.lastIndex)
                                    pedir()
                                }.padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Refresh, null, tint = Apagado, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Otra respuesta", color = Apagado, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            if (busy) {
                item {
                    Text("escribiendo…", color = Apagado, fontSize = 11.sp)
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Superficie)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.weight(1f)) {
                if (input.isEmpty()) Text("Escribe…", color = Apagado, fontSize = 13.sp)
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = TextStyle(fontSize = 13.sp, color = Texto),
                    cursorBrush = SolidColor(Acento),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Icon(
                Icons.Default.Send, null,
                tint = if (busy) Apagado else Acento,
                modifier = Modifier.size(18.dp).clickable {
                    if (input.isBlank() || busy) return@clickable
                    msgs.add(ChatMsg(input.trim(), true))
                    input = ""
                    pedir()
                }
            )
        }
    }
}
