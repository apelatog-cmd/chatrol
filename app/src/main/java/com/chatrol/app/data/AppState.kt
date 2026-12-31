package com.chatrol.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object AppState {
    val characters = mutableStateListOf<Character>()
    var apiKey by mutableStateOf("")
    var model by mutableStateOf("gemma-4-uncensored")
    private var loaded = false

    private val hombres = setOf("amigo-declaracion", "companero-insoportable")

    fun retrato(id: String): String {
        val n = (id.hashCode() and 0x7fffffff) % 99
        val carpeta = if (hombres.contains(id)) "men" else "women"
        return "https://randomuser.me/api/portraits/$carpeta/$n.jpg"
    }

    fun load(ctx: Context) {
        if (loaded) return
        val prefs = ctx.getSharedPreferences("chatrol", Context.MODE_PRIVATE)
        apiKey = prefs.getString("apiKey", "") ?: ""
        model = prefs.getString("model", "gemma-4-uncensored") ?: "gemma-4-uncensored"

        val saved = loadPhotos(ctx)
        val savedCounts = loadCounts(ctx)
        characters.clear()
        for (c in CharacterRepo.all) {
            characters.add(
                c.copy(
                    photoUri = saved[c.id] ?: retrato(c.id),
                    chats = savedCounts[c.id] ?: c.chats
                )
            )
        }
        loaded = true
    }

    fun saveKey(ctx: Context, key: String) {
        apiKey = key
        ctx.getSharedPreferences("chatrol", Context.MODE_PRIVATE).edit().putString("apiKey", key).apply()
    }

    fun saveModel(ctx: Context, m: String) {
        model = m
        ctx.getSharedPreferences("chatrol", Context.MODE_PRIVATE).edit().putString("model", m).apply()
    }

    fun setPhoto(ctx: Context, id: String, uri: String?) {
        val idx = characters.indexOfFirst { it.id == id }
        if (idx >= 0) characters[idx] = characters[idx].copy(photoUri = uri)
        savePhotos(ctx)
    }

    fun incrementChats(ctx: Context, id: String) {
        val idx = characters.indexOfFirst { it.id == id }
        if (idx >= 0) {
            characters[idx] = characters[idx].copy(chats = characters[idx].chats + 1)
            saveCounts(ctx)
        }
    }

    private fun file(ctx: Context, name: String) = File(ctx.filesDir, name)

    private fun loadPhotos(ctx: Context): Map<String, String> {
        val f = file(ctx, "photos.json")
        if (!f.exists()) return emptyMap()
        val map = mutableMapOf<String, String>()
        val arr = JSONArray(f.readText())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            map[o.getString("id")] = o.getString("uri")
        }
        return map
    }

    private fun savePhotos(ctx: Context) {
        val arr = JSONArray()
        for (c in characters) {
            val p = c.photoUri
            if (p != null && !p.startsWith("https://randomuser")) {
                arr.put(JSONObject().put("id", c.id).put("uri", p))
            }
        }
        file(ctx, "photos.json").writeText(arr.toString())
    }

    private fun loadCounts(ctx: Context): Map<String, Int> {
        val f = file(ctx, "counts.json")
        if (!f.exists()) return emptyMap()
        val map = mutableMapOf<String, Int>()
        val arr = JSONArray(f.readText())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            map[o.getString("id")] = o.getInt("count")
        }
        return map
    }

    private fun saveCounts(ctx: Context) {
        val arr = JSONArray()
        for (c in characters) {
            arr.put(JSONObject().put("id", c.id).put("count", c.chats))
        }
        file(ctx, "counts.json").writeText(arr.toString())
    }

    fun formatChats(n: Int): String {
        return when {
            n >= 1_000_000 -> "${
                "%.1f".format(n / 1_000_000f)
            }m"
            n >= 1_000 -> "${"%.1f".format(n / 1_000f)}k"
            else -> n.toString()
        }
    }
}
