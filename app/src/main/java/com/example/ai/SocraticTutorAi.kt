package com.example.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class SocraticChallengeContext(
    val challengeId: String,
    val domain: String, // "Linux", "Python", "Red Team"
    val title: String,
    val goal: String,
    val userAttempt: String = "",
    val fallbackHints: List<String> = emptyList()
)

data class SocraticHintResult(
    val level: Int,
    val hintText: String,
    val usedGeminiApi: Boolean,
    val sourceBadge: String
)

object SocraticTutorAi {

    const val MODEL_NAME = "gemini-2.5-flash"
    private const val ENDPOINT_BASE =
        "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private const val SYSTEM_INSTRUCTION = """
Eres un Tutor Socrático de ciberseguridad ética y defensiva dentro de CyberLab AI.
REGLAS PEDAGÓGICAS ESTRICTAS:
1. Responde SIEMPRE en español claro, cercano y breve (máximo 90 palabras).
2. NUNCA regales la respuesta exacta ni el comando completo en el Nivel 1 ni en el Nivel 2.
3. Adapta tu respuesta al nivel de pista solicitado:
   - Nivel 1 (Concepto): Haz 1 pregunta guía y explica el principio técnico detrás del reto sin dar comandos ni código final.
   - Nivel 2 (Estructura): Muestra la estructura mental o qué herramienta/bandera/módulo investigar, pero deja que el alumno complete el argumento final.
   - Nivel 3 (Paso a paso): Explica claramente los pasos concretos para resolverlo y qué lección defensiva (Blue Team) deja.
4. Mantén un enfoque 100% ético, educativo y defensivo en entorno controlado.
"""

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    suspend fun requestSocraticHint(
        apiKey: String,
        context: SocraticChallengeContext,
        hintLevel: Int
    ): SocraticHintResult = withContext(Dispatchers.IO) {
        val level = hintLevel.coerceIn(1, 3)
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext SocraticHintResult(
                level = level,
                hintText = buildLocalFallbackHint(context, level),
                usedGeminiApi = false,
                sourceBadge = "Pista local (sin API Key)"
            )
        }

        try {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val url = "$ENDPOINT_BASE?key=$encodedKey"
            val userPrompt = buildString {
                appendLine("Dominio: ${context.domain}")
                appendLine("Reto: ${context.title}")
                appendLine("Objetivo: ${context.goal}")
                if (context.userAttempt.isNotBlank()) {
                    appendLine("Intento actual del estudiante: ${context.userAttempt.take(280)}")
                }
                appendLine("Nivel de pista solicitado: NIVEL $level de 3.")
            }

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
                                JSONArray().put(JSONObject().put("text", userPrompt))
                            )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.35)
                        .put("maxOutputTokens", 280)
                )
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val request = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val reason = if (response.code == 429) "límite 429" else "HTTP ${response.code}"
                    return@withContext SocraticHintResult(
                        level = level,
                        hintText = buildLocalFallbackHint(context, level),
                        usedGeminiApi = false,
                        sourceBadge = "Respaldo local ($reason)"
                    )
                }
                val rawBody = response.body?.string().orEmpty()
                val text = extractText(rawBody).trim()
                if (text.isBlank()) {
                    return@withContext SocraticHintResult(
                        level = level,
                        hintText = buildLocalFallbackHint(context, level),
                        usedGeminiApi = false,
                        sourceBadge = "Respaldo local"
                    )
                }
                SocraticHintResult(
                    level = level,
                    hintText = text,
                    usedGeminiApi = true,
                    sourceBadge = "Tutor IA · $MODEL_NAME"
                )
            }
        } catch (_: Exception) {
            SocraticHintResult(
                level = level,
                hintText = buildLocalFallbackHint(context, level),
                usedGeminiApi = false,
                sourceBadge = "Respaldo local offline"
            )
        }
    }

    fun buildLocalFallbackHint(context: SocraticChallengeContext, level: Int): String {
        val clamped = level.coerceIn(1, 3)
        val provided = context.fallbackHints.getOrNull(clamped - 1)
        if (!provided.isNullOrBlank()) return provided

        return when (context.domain.lowercase()) {
            "linux" -> when (clamped) {
                1 -> "Nivel 1 (Pregunta guía): Antes de escribir el comando, pregúntate qué quieres observar: ¿equipos en tu subred, puertos abiertos de una IP o líneas de un log? En Linux todo va en minúsculas."
                2 -> "Nivel 2 (Estructura): Recuerda la anatomía clásica: [herramienta] [bandera opcional] [objetivo]. Por ejemplo, usa 'nmap' para redes, 'arp -a' para MACs o 'grep PALABRA archivo' para buscar registros."
                else -> "Nivel 3 (Paso a paso): 1) Verifica primero tu red con 'ifconfig'. 2) Escanea el rango con 'nmap 192.168.1.0/24' o revisa el objetivo exacto que indica la misión. 3) Lee qué puerto riesgoso (23, 80, 4444) aparece para poder cerrarlo."
            }
            "python" -> when (clamped) {
                1 -> "Nivel 1 (Pregunta guía): ¿Qué datos entran a tu script y qué resultado exacto esperas ver con print()? Revisa si ya importaste el módulo estándar necesario (hashlib, base64, re o socket)."
                2 -> "Nivel 2 (Estructura): Divide el problema en 3 bloques: 1) Definir variable o lista de entrada, 2) Recorrer con un bucle 'for' aplicando una condición 'if', 3) Imprimir el hallazgo claro en consola."
                else -> "Nivel 3 (Paso a paso): Revisa la indentación de 4 espacios tras cada ':' y asegúrate de que los nombres de variables coincidan exactamente. Ejecuta primero en Skulpt para ver en qué línea ocurre el error."
            }
            else -> when (clamped) {
                1 -> "Nivel 1 (Pregunta guía Red Team): Piensa como un analista SOC antes de actuar: ¿qué técnica genera menos ruido en logs y cuál deja una alerta evidente en el SIEM?"
                2 -> "Nivel 2 (Estructura): Compara las opciones buscando técnicas de mínimo privilegio o consulta pasiva (bajo impacto en ruido SOC) frente a escaneos masivos o fuerza bruta ruidosa."
                else -> "Nivel 3 (Paso a paso): Elige siempre la alternativa discreta y controlada en el sandbox, observa el control Blue Team asociado y anota cómo bloquearías esa técnica en producción."
            }
        }
    }

    private fun extractText(rawJson: String): String {
        val root = JSONObject(rawJson)
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val chunk = parts.optJSONObject(i)?.optString("text", "").orEmpty()
            if (chunk.isNotEmpty()) sb.append(chunk)
        }
        return sb.toString()
    }
}
