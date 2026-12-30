package com.chatrol.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.chatrol.app.data.AppState
import com.chatrol.app.data.Character
import com.chatrol.app.data.CharacterRepo
import com.chatrol.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onOpenChat: (String) -> Unit, onOpenSettings: () -> Unit) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Character?>(null) }

    val allTags = remember { CharacterRepo.all.flatMap { it.tags }.distinct().sorted() }

    val filtered: List<Character> = AppState.characters.filter { c ->
        val matchQ = query.isBlank() || c.name.contains(query, true) ||
                c.hook.contains(query, true) || c.tags.any { it.contains(query, true) }
        val matchT = filter.isBlank() || c.tags.contains(filter)
        matchQ && matchT
    }

    Column(Modifier.fillMaxSize().background(Fondo)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ChatRol", color = Texto, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, null, tint = Texto)
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Buscar personaje...", color = Apagado) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Apagado) },
            singleLine = true,
            shape = RoundedCornerShape(999.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Superficie,
                unfocusedContainerColor = Superficie,
                focusedBorderColor = Borde,
                unfocusedBorderColor = Borde,
                focusedTextColor = Texto,
                unfocusedTextColor = Texto
            )
        )

        LazyRowTags(allTags, filter) { filter = it }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            itemsIndexed(
                items = filtered,
                key = { _, c -> c.id }
            ) { _, c ->
                CharacterCard(c) { selected = c }
            }
        }
    }

    selected?.let { c ->
        CharacterDetailSheet(
            character = c,
            onDismiss = { selected = null },
            onChat = {
                onOpenChat(c.id)
                selected = null
            }
        )
    }
}

@Composable
private fun LazyRowTags(tags: List<String>, current: String, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = current.isBlank(),
                onClick = { onSelect("") },
                label = { Text("Todos") },
                colors = chipColors(current.isBlank())
            )
        }
        items(tags.size) { i ->
            val t = tags[i]
            FilterChip(
                selected = current == t,
                onClick = { onSelect(if (current == t) "" else t) },
                label = { Text(t) },
                colors = chipColors(current == t)
            )
        }
    }
}

@Composable
private fun chipColors(selected: Boolean) = FilterChipDefaults.filterChipColors(
    containerColor = Superficie,
    labelColor = Apagado,
    selectedContainerColor = Acento,
    selectedLabelColor = Fondo
)

@Composable
private fun CharacterCard(c: Character, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Superficie)
            .border(1.dp, Borde, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.85f)
                .clip(RoundedCornerShape(12.dp))
                .background(Borde)
        ) {
            if (c.photoUri != null) {
                AsyncImage(
                    model = Uri.parse(c.photoUri),
                    contentDescription = c.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        c.name.take(1).uppercase(),
                        color = Apagado,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            c.name,
            color = Texto,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            c.hook,
            color = Apagado,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ChatBubbleOutline, null, tint = Apagado, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(AppState.formatChats(c.chats), color = Apagado, fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            if (c.tags.isNotEmpty()) {
                Text("#${c.tags.first()}", color = Apagado, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterDetailSheet(
    character: Character,
    onDismiss: () -> Unit,
    onChat: () -> Unit
) {
    val ctx = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            AppState.setPhoto(ctx, character.id, uri.toString())
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Superficie
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                Box(
                    Modifier
                        .size(130.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Borde),
                    contentAlignment = Alignment.Center
                ) {
                    val cur = AppState.characters.find { it.id == character.id } ?: character
                    if (cur.photoUri != null) {
                        AsyncImage(
                            model = Uri.parse(cur.photoUri),
                            contentDescription = cur.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            cur.name.take(1).uppercase(),
                            color = Apagado,
                            fontSize = 52.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = 6.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Acento)
                        .clickable { picker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Edit, "Cambiar foto", tint = Fondo, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(character.name, color = Texto, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(character.hook, color = Apagado, fontSize = 14.sp)

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ChatBubbleOutline, null, tint = Apagado, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(AppState.formatChats(character.chats), color = Apagado, fontSize = 13.sp)
            }

            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                character.tags.forEach { t ->
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Borde)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(t, color = Texto, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Descripción", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Text(character.description, color = Apagado, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(14.dp))
            Text("Situación", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Text(character.situation, color = Apagado, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(14.dp))
            Text("Primer mensaje", color = Texto, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Fondo)
                    .padding(12.dp)
            ) {
                Text(
                    "\"${character.greetings.firstOrNull() ?: ""}\"",
                    color = Texto,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onChat,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Acento, contentColor = Fondo)
            ) {
                Icon(Icons.Default.ChatBubble, null)
                Spacer(Modifier.width(8.dp))
                Text("Chatear", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}
