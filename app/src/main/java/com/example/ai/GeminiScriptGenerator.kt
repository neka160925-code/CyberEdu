package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class GeneratedPythonScript(
    val fileName: String,
    val code: String
)

object GeminiScriptGenerator {

    const val MODEL_NAME = "gemini-2.5-flash"
    const val ENDPOINT_BASE =
        "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private const val SYSTEM_INSTRUCTION = """
Eres un instructor experto en ciberseguridad defensiva, administración de redes y Python 3 para Android/Termux dentro de CyberLab AI.
REGLAS ESTRICTAS:
1. Genera EXCLUSIVAMENTE código Python 3 ético, defensivo y orientado a auditoría autorizada de redes, servidores o archivos propios.
2. Rechaza de forma segura cualquier solicitud de malware, ransomware, robo de credenciales o ataques no autorizados; en su lugar devuelve un script educativo en Python que explique cómo defenderse de ese riesgo.
3. Usa preferentemente la biblioteca estándar de Python 3 (socket, ssl, urllib, hashlib, json, os, subprocess, datetime, re) para que corra directo en Termux sin instalar dependencias complejas. Si usas termux-notification, envuélvelo en try/except con aviso claro en consola.
4. Comenta el código línea por línea en español claro para principiantes e incluye un encabezado breve con instrucciones de uso ético.
5. Responde únicamente con el código Python listo para ejecutar (puedes usar un bloque ```python ... ``` sin texto extra innecesario).
"""

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    suspend fun generateDefensiveScript(
        apiKey: String,
        userPrompt: String
    ): Result<GeneratedPythonScript> = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        val cleanPrompt = userPrompt.trim()
        if (cleanKey.isEmpty()) {
            return@withContext Result.failure(
                IllegalArgumentException("Configura primero tu GEMINI_API_KEY personal en el Taller Python o en Perfil y Ajustes.")
            )
        }
        if (cleanPrompt.length < 6) {
            return@withContext Result.failure(
                IllegalArgumentException("Describe en al menos unas palabras qué herramienta defensiva en Python necesitas.")
            )
        }

        try {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val url = "$ENDPOINT_BASE?key=$encodedKey"
            val payload = JSONObject().apply {
                put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", SYSTEM_INSTRUCTION.trim()))
                    )
                )
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put(
                                        "text",
                                        "Crea un script en Python 3 compatible con Termux y comentado línea por línea en español para la siguiente necesidad defensiva:\n$cleanPrompt"
                                    )
                                )
                            )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.3)
                        .put("maxOutputTokens", 1800)
                )
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val request = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val friendly = when (response.code) {
                        400, 401, 403 -> "La GEMINI_API_KEY no es válida o no tiene acceso al modelo $MODEL_NAME (HTTP ${response.code}). Verifica tu clave en Google AI Studio."
                        429 -> "Límite temporal de peticiones gratuitas alcanzado (HTTP 429). Espera unos segundos e inténtalo nuevamente."
                        else -> "Gemini respondió con error HTTP ${response.code}. Revisa tu conexión e intenta de nuevo."
                    }
                    return@withContext Result.failure(IOException(friendly))
                }

                val text = parseCandidateText(rawBody)
                if (text.isBlank()) {
                    return@withContext Result.failure(
                        IOException("La IA no devolvió código en esta respuesta. Intenta reformular tu solicitud con más detalle defensivo.")
                    )
                }

                val cleanCode = extractPythonCodeFromMarkdown(text)
                val suggestedFile = suggestScriptFileName(cleanPrompt)
                Result.success(
                    GeneratedPythonScript(
                        fileName = suggestedFile,
                        code = cleanCode
                    )
                )
            }
        } catch (e: IOException) {
            Result.failure(
                IOException("Error de red al conectar con Gemini: ${e.localizedMessage ?: "verifica tu conexión a internet."}")
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("No se pudo generar el script: ${e.localizedMessage ?: "error inesperado"}")
            )
        }
    }

    private fun parseCandidateText(jsonRaw: String): String {
        val root = JSONObject(jsonRaw)
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val first = candidates.optJSONObject(0) ?: return ""
        val content = first.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i) ?: continue
            val chunk = part.optString("text", "")
            if (chunk.isNotEmpty()) sb.append(chunk)
        }
        return sb.toString()
    }

    fun extractPythonCodeFromMarkdown(raw: String): String {
        val trimmed = raw.trim()
        val fenceRegex = Regex("```(?:python|py)?\\s*\\n([\\s\\S]*?)```", RegexOption.IGNORE_CASE)
        val match = fenceRegex.find(trimmed)
        val extracted = if (match != null) match.groupValues[1] else trimmed
        return extracted.trim()
    }

    fun suggestScriptFileName(prompt: String): String {
        val normalized = prompt.lowercase()
            .replace("á", "a").replace("é", "e").replace("í", "i")
            .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
        val stopWords = setOf(
            "quiero", "necesito", "crea", "crear", "haz", "hazme", "un", "una",
            "script", "python", "que", "para", "con", "por", "los", "las", "del",
            "de", "en", "mi", "mis", "el", "la", "y", "o", "me", "si", "se"
        )
        val tokens = Regex("[a-z0-9]+")
            .findAll(normalized)
            .map { it.value }
            .filter { it.length >= 3 && it !in stopWords }
            .take(3)
            .toList()
        val base = if (tokens.isEmpty()) "script_ia_etico" else tokens.joinToString("_")
        return "${base.take(28)}.py"
    }
}
