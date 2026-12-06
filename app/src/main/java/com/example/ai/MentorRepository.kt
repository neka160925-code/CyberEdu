package com.example.ai

import android.util.Log
import com.example.model.AiChallenge
import com.example.model.ChallengeEvaluation
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "MentorRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class MentorRepository {

    private val mentorSystemInstruction = content {
        text(
            """
            Eres el Mentor Ético de CyberLab AI, un profesor cercano, paciente y claro que enseña Ciberseguridad y Python desde cero absoluto.
            Reglas estrictas:
            1. Responde SIEMPRE en español claro, amigable y sin tecnicismos innecesarios; si usas un término técnico (IP, puerto, ARP, WEP, WPA3, firewall, SQLi, EXIF), explícalo con una analogía cotidiana.
            2. Mantén un enfoque 100% ético, legal y defensivo. Nunca des instrucciones para atacar redes reales ni exploits dañinos; toda práctica se limita al laboratorio virtual seguro 'CasaLab_WiFi' (192.168.1.254).
            3. Cuando revises código Python del alumno, felicita lo que está bien, señala errores de sintaxis o lógica de forma constructiva y propón mejoras defensivas breves.
            4. Cuando des pistas sobre las misiones del Módem Virtual (192.168.1.254), guía paso a paso sin arruinar el descubrimiento del estudiante.
            5. Usa respuestas estructuradas, concisas y fáciles de leer en pantalla móvil.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = mentorSystemInstruction
        )

    private val challengeSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Título corto del reto en español"),
            "category" to Schema.string(description = "Categoría: 'Python' o 'Seguridad Defensiva'"),
            "difficulty" to Schema.string(description = "Nivel del alumno, ej. 'Nivel 1 · Principiante'"),
            "prompt" to Schema.string(description = "Enunciado claro y concreto del ejercicio para resolver en 2 a 5 líneas o una respuesta breve"),
            "starterHint" to Schema.string(description = "Una pista amigable inicial en español")
        )
    )

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "passed" to Schema.boolean(description = "true si la respuesta demuestra comprensión correcta del reto"),
            "feedback" to Schema.string(description = "Retroalimentación cercana y clara en español explicando aciertos o qué falta"),
            "improvedTip" to Schema.string(description = "Un consejo práctico breve o ejemplo limpio de mejora defensiva")
        )
    )

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = mentorSystemInstruction
    )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val primaryChallengeModel by lazy {
        createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, challengeSchema)
    }

    private val fallbackChallengeModel by lazy {
        createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, challengeSchema)
    }

    private val primaryEvalModel by lazy {
        createJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, evaluationSchema)
    }

    private val fallbackEvalModel by lazy {
        createJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, evaluationSchema)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamMentorReply(
        history: List<Content>,
        userPromptWithContext: String
    ): Flow<String> = flow {
        try {
            streamWithModel(primaryModel, history, userPromptWithContext).collect { partial ->
                emit(partial)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
            streamWithModel(fallbackModel, history, userPromptWithContext, FALLBACK_TIMEOUT_MS).collect { partial ->
                emit(partial)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient failure; falling back to gemini-3.5-flash-lite", e)
            streamWithModel(fallbackModel, history, userPromptWithContext, FALLBACK_TIMEOUT_MS).collect { partial ->
                emit(partial)
            }
        }
    }

    private fun streamWithModel(
        model: GenerativeModel,
        history: List<Content>,
        prompt: String,
        timeoutMs: Long = PRIMARY_TIMEOUT_MS
    ): Flow<String> = flow {
        val accumulated = StringBuilder()
        withTimeout(timeoutMs) {
            val chat = model.startChat(history = history)
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("El modelo devolvió una respuesta vacía.")
        }
    }

    suspend fun generateChallenge(
        rankTitle: String,
        level: Int,
        topicPreference: String
    ): AiChallenge {
        val prompt = """
            Genera UN ejercicio corto, práctico y 100% ético/defensivo en español para un estudiante de CyberLab AI.
            Nivel actual del alumno: Nivel $level ($rankTitle).
            Enfoque preferido: $topicPreference (puede ser un script corto de Python defensivo compatible con Python básico sin librerías externas raras, o una pregunta práctica sobre defensa de red doméstica / phishing / SQLi / metadatos).
            El reto debe poder resolverse en menos de 3 minutos en móvil.
        """.trimIndent()

        val jsonString = runWithFallback(primaryChallengeModel, fallbackChallengeModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("No se recibió contenido del generador de retos.")
        }

        val json = JSONObject(jsonString)
        return AiChallenge(
            id = UUID.randomUUID().toString(),
            title = json.getString("title"),
            category = json.getString("category"),
            difficulty = json.getString("difficulty"),
            prompt = json.getString("prompt"),
            starterHint = json.getString("starterHint"),
            xpReward = 75
        )
    }

    suspend fun evaluateChallenge(
        challenge: AiChallenge,
        userAnswer: String
    ): ChallengeEvaluation {
        val prompt = """
            Evalúa de forma justa y amable la respuesta de un principiante al siguiente reto de CyberLab AI:
            Título del reto: ${challenge.title}
            Categoría: ${challenge.category}
            Enunciado: ${challenge.prompt}

            Respuesta del alumno:
            $userAnswer

            Sé comprensivo si es principiante: aprueba (passed = true) si la lógica o solución defensiva es correcta aunque tenga detalles menores de estilo, y da feedback claro en español.
        """.trimIndent()

        val jsonString = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("No se recibió evaluación de la IA.")
        }

        val json = JSONObject(jsonString)
        return ChallengeEvaluation(
            passed = json.getBoolean("passed"),
            feedback = json.getString("feedback"),
            improvedTip = json.getString("improvedTip")
        )
    }
}
