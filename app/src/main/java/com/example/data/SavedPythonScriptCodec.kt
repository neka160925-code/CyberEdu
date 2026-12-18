package com.example.data

import com.example.model.SavedPythonScript

/**
 * Pure-Kotlin lossless serializer for persisting custom user Python scripts in DataStore.
 * Each record is stored as: id|base64(title)|base64(code)|updatedAtMs
 */
object SavedPythonScriptCodec {

    fun encodeList(scripts: List<SavedPythonScript>): String {
        if (scripts.isEmpty()) return ""
        return scripts.joinToString("\n") { script ->
            val safeId = script.id.replace("|", "_").replace("\n", "")
            val titleB64 = TermuxBridge.encodeBase64Utf8(script.title)
            val codeB64 = TermuxBridge.encodeBase64Utf8(script.code)
            "$safeId|$titleB64|$codeB64|${script.updatedAtMs}"
        }
    }

    fun decodeList(raw: String?): List<SavedPythonScript> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size != 4) return@mapNotNull null
                val id = parts[0]
                val title = TermuxBridge.decodeBase64Utf8(parts[1])
                val code = TermuxBridge.decodeBase64Utf8(parts[2])
                val updatedAt = parts[3].toLongOrNull() ?: 0L
                if (id.isBlank() || title.isBlank()) null
                else SavedPythonScript(id = id, title = title, code = code, updatedAtMs = updatedAt)
            }
            .sortedByDescending { it.updatedAtMs }
            .toList()
    }
}
