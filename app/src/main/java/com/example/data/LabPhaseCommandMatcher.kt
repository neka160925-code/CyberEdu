package com.example.data

import com.example.model.LabPhaseStep
import com.example.model.PhaseCommandMatcher

/**
 * Flexible CLI matcher for 3-step chained multi-phase labs.
 * Normalizes `sudo` prefixes, quotes, combined short flags (e.g. `-tulnp` -> `-t`, `-u`, `-l`, `-n`, `-p`),
 * attached port arguments (`-p23` -> `-p`, `23`), and argument order.
 */
object LabPhaseCommandMatcher {

    fun matchesPhase(
        phase: LabPhaseStep,
        rawCommand: String,
        terminalOutput: String,
        isError: Boolean
    ): Boolean {
        if (isError) return false
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return false
        return matchesRule(phase.matcher, trimmed, terminalOutput) ||
            phase.matcher.alternativeMatchers.any { alt -> matchesRule(alt, trimmed, terminalOutput) }
    }

    fun matchesAnyLaterPhase(
        phases: List<LabPhaseStep>,
        currentPhaseIndex: Int,
        rawCommand: String,
        terminalOutput: String
    ): LabPhaseStep? {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return null
        return phases.drop(currentPhaseIndex + 1).firstOrNull { phase ->
            matchesPhase(
                phase = phase,
                rawCommand = trimmed,
                terminalOutput = terminalOutput,
                isError = false
            )
        }
    }

    private fun matchesRule(
        rule: PhaseCommandMatcher,
        rawCommand: String,
        terminalOutput: String
    ): Boolean {
        val rawTokens = tokenize(rawCommand)
        if (rawTokens.isEmpty()) return false

        val effectiveTokens = if (rawTokens.first().equals("sudo", ignoreCase = true) && rawTokens.size > 1) {
            rawTokens.drop(1)
        } else {
            rawTokens
        }
        val tool = effectiveTokens.first().lowercase()
        val accepted = rule.acceptedTools.map { it.lowercase() }.toSet()
        if (accepted.isNotEmpty() && tool !in accepted) {
            return false
        }

        val normalizedArgs = expandArgTokens(effectiveTokens.drop(1))
        val fullLowerCommand = rawCommand.lowercase()

        for (orGroup in rule.requiredArgGroups) {
            if (orGroup.isEmpty()) continue
            val groupMatched = orGroup.any { expected ->
                val expLower = expected.lowercase()
                expLower in normalizedArgs ||
                    normalizedArgs.any { arg -> arg == expLower || arg.endsWith("/$expLower") } ||
                    (expLower.length >= 4 && fullLowerCommand.contains(expLower))
            }
            if (!groupMatched) return false
        }

        if (rule.requiredOutputKeywords.isNotEmpty() && terminalOutput.isNotBlank()) {
            val allKeywordsPresent = rule.requiredOutputKeywords.all { keyword ->
                terminalOutput.contains(keyword, ignoreCase = true)
            }
            if (!allKeywordsPresent) return false
        }

        return true
    }

    private fun tokenize(input: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inSingle = false
        var inDouble = false
        for (ch in input) {
            when {
                ch == '\'' && !inDouble -> inSingle = !inSingle
                ch == '"' && !inSingle -> inDouble = !inDouble
                ch.isWhitespace() && !inSingle && !inDouble -> {
                    if (current.isNotEmpty()) {
                        result += current.toString()
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            result += current.toString()
        }
        return result
    }

    private fun expandArgTokens(args: List<String>): Set<String> {
        val expanded = mutableSetOf<String>()
        for (token in args) {
            val clean = token.trim().trim('"', '\'')
            if (clean.isEmpty()) continue
            val lower = clean.lowercase()
            expanded += lower

            // Normalize attached port flag like -p23 -> -p and 23
            if (lower.startsWith("-p") && lower.length > 2 && lower.substring(2).all { it.isDigit() || it == ',' || it == '-' }) {
                expanded += "-p"
                expanded += lower.substring(2)
            }

            // Expand combined short flags like -tulnp -> -t, -u, -l, -n, -p
            if (lower.startsWith("-") &&
                !lower.startsWith("--") &&
                lower.length > 2 &&
                !lower.contains('=') &&
                lower.substring(1).all { it.isLetter() }
            ) {
                for (ch in lower.substring(1)) {
                    expanded += "-$ch"
                }
            }
        }
        return expanded
    }
}
