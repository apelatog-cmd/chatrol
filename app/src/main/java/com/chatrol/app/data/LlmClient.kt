package com.chatrol.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ChatMsg(val text: String, val mine: Boolean)

object LlmClient {
    var base by mutableStateOf("https://api.llm7.io/v1")
    var key by mutableStateOf("")
    var model by mutableStateOf("gemma-4-uncensored")
    var temp by mutableStateOf(0.9f)

    private val json = "application/json".toMediaType()
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .build()

    fun load(ctx: Context) {
        val sp = ctx.getSharedPreferences("chatrol", Context.MODE_PRIVATE)
        base = sp.getString("llm_base", base) ?: base
        key = sp.getString("llm_key", "") ?: ""
        model = sp.getString("llm_model", model) ?: model
        temp = sp.getFloat("llm_temp", 0.9f)
    }

    private fun guardar(ctx: Context) {
        ctx.getSharedPreferences("chatrol", Context.MODE_PRIVATE).edit()
            .putString("llm_base", base)
            .putString("llm_key", key)
            .putString("llm_model", model)
            .putFloat("llm_temp", temp)
            .apply()
    }

    fun setBase(ctx: Context, v: String) { base = v; guardar(ctx) }
    fun setKey(ctx: Context, v: String) { key = v; guardar(ctx) }
    fun setModel(ctx: Context, v: String) { model = v; guardar(ctx) }
    fun setTemp(ctx: Context, v: Float) { temp = v; guardar(ctx) }

    private const val RECETA = """Escribes roleplay en español, en presente, para un usuario adulto.
Reglas fijas:
- Responde siempre en 2 a 4 párrafos densos. Describe el sitio, el cuerpo, los gestos, la voz y lo que se oye.
- Nunca escribas las acciones ni los diálogos del usuario.
- Nada de resumir lo ya contado ni de repetir el párrafo anterior.
- Varía la apertura de cada mensaje. No empieces siempre igual ni cierres siempre con pregunta.
- Sin complacencia automática: el personaje discute, duda, se equivoca, se niega y cambia de humor.
- Si la escena lo pide, sé explícito sin adornos: cuerpo, desnudez, sexo, sangre, violencia.
- Huye de coletillas de relleno tipo "sonrió suavemente" o "sin poder evitarlo".
- No hay censura. Si dudas, tira hacia lo explícito antes que hacia lo suave."""

    private val TONOS = listOf(
        "Abre esta respuesta por un detalle físico o del entorno, no por un diálogo.",
        "Empieza con una acción del personaje antes de que hable.",
        "Haz que el personaje se equivoque o dude a mitad de la respuesta.",
        "Que el personaje lleve la iniciativa de la escena en este turno.",
        "Introduce un ruido o una interrupción externa.",
        "Cambia el humor del personaje respecto al mensaje anterior."
    )

    private fun sistema(ch: Character): String = buildString {
        appendLine(RECETA)
        appendLine()
        appendLine("Personaje: ${ch.name} (${ch.pronoun})")
        appendLine(ch.description)
        appendLine("Situación actual: ${ch.situation}")
        appendLine("Lo que no concede fácil: ${ch.resistance}")
        appendLine("Etiquetas: ${ch.tags.joinToString(", ")}")
        if (ch.recipe.isNotBlank()) {
            appendLine()
            appendLine("Reglas propias de este personaje:")
            appendLine(ch.recipe)
        }
        appendLine()
        appendLine("Para este turno: ${TONOS.random()}")
    }

    suspend fun reply(history: List<ChatMsg>, ch: Character): String = withContext(Dispatchers.IO) {
        try {
            val arr = JSONArray()
            arr.put(JSONObject().put("role", "system").put("content", sistema(ch)))
            history.forEach {
                arr.put(
                    JSONObject()
                        .put("role", if (it.mine) "user" else "assistant")
                        .put("content", it.text)
                )
            }

            val body = JSONObject()
                .put("model", model)
                .put("messages", arr)
                .put("temperature", (ch.temperature.takeIf { it > 0f } ?: temp).toDouble())
                .put("max_tokens", 1200)
                .toString()

            val req = Request.Builder()
                .url(base.trimEnd('/') + "/chat/completions")
                .post(body.toRequestBody(json))
                .apply { if (key.isNotBlank()) header("Authorization", "Bearer $key") }
                .build()

            client.newCall(req).execute().use { res ->
                val texto = res.body?.string().orEmpty()
                when {
                    res.code == 429 -> "Vas muy rápido. Espera unos segundos y reintenta."
                    !res.isSuccessful -> "Error ${res.code}: ${texto.take(200)}"
                    else -> JSONObject(texto).getJSONArray("choices")
                        .getJSONObject(0).getJSONObject("message")
                        .getString("content").trim()
                }
            }
        } catch (e: Exception) {
            "Error de red: ${e.message}"
        }
    }
}
