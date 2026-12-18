package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

sealed interface TermuxLaunchResult {
    data class Launched(val command: String) : TermuxLaunchResult
    data class PermissionRequired(val command: String) : TermuxLaunchResult
    data class TermuxNotInstalled(val command: String) : TermuxLaunchResult
    data class SetupWizardRequired(val command: String, val reason: String) : TermuxLaunchResult
}

class TermuxBridge(private val context: Context) {

    fun isTermuxInstalled(): Boolean = runCatching {
        val pm = context.packageManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(TERMUX_PACKAGE, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(TERMUX_PACKAGE, 0)
        }
        true
    }.getOrDefault(false)

    fun hasRunCommandPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            TERMUX_RUN_COMMAND_PERMISSION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun executeInTermux(rawCommand: String): TermuxLaunchResult {
        val cleanCmd = rawCommand.trim()
        if (cleanCmd.isEmpty()) {
            return TermuxLaunchResult.SetupWizardRequired(
                command = "",
                reason = "Escribe o selecciona primero un comando para ejecutarlo en Termux."
            )
        }

        if (!isTermuxInstalled()) {
            return TermuxLaunchResult.TermuxNotInstalled(cleanCmd)
        }

        if (!hasRunCommandPermission()) {
            return TermuxLaunchResult.PermissionRequired(cleanCmd)
        }

        return try {
            val intent = buildRunCommandIntent(cleanCmd)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            TermuxLaunchResult.Launched(cleanCmd)
        } catch (se: SecurityException) {
            TermuxLaunchResult.SetupWizardRequired(
                command = cleanCmd,
                reason = "Android o Termux bloquearon el lanzamiento (SecurityException). Verifica allow-external-apps y el permiso adicional de Termux."
            )
        } catch (ise: IllegalStateException) {
            TermuxLaunchResult.SetupWizardRequired(
                command = cleanCmd,
                reason = "No se pudo iniciar el servicio de Termux en primer plano (IllegalStateException). Abre Termux una vez y habilita allow-external-apps."
            )
        } catch (e: Exception) {
            TermuxLaunchResult.SetupWizardRequired(
                command = cleanCmd,
                reason = "No se pudo comunicar con Termux: ${e.localizedMessage ?: "error inesperado"}."
            )
        }
    }

    fun createAppSettingsIntent(): Intent {
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun createLaunchTermuxIntent(): Intent? {
        return context.packageManager.getLaunchIntentForPackage(TERMUX_PACKAGE)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    companion object {
        const val TERMUX_PACKAGE = "com.termux"
        const val TERMUX_SERVICE_CLASS = "com.termux.app.RunCommandService"
        const val ACTION_RUN_COMMAND = "com.termux.RUN_COMMAND"
        const val TERMUX_RUN_COMMAND_PERMISSION = "com.termux.permission.RUN_COMMAND"

        const val EXTRA_COMMAND_PATH = "com.termux.RUN_COMMAND_PATH"
        const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
        const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
        const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"

        const val TERMUX_BASH_PATH = "/data/data/com.termux/files/usr/bin/bash"
        const val TERMUX_HOME_DIR = "/data/data/com.termux/files/home"
        const val TERMUX_SCRIPTS_DIR = "~/cyberlab_scripts"
        const val TERMUX_SCRIPT_PATH = "~/cyberlab_scripts/script_actual.py"

        const val SETUP_EXTERNAL_APPS_COMMAND =
            "mkdir -p ~/.termux && echo \"allow-external-apps = true\" >> ~/.termux/termux.properties && termux-reload-settings"

        private const val BASE64_TABLE =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

        fun encodeBase64Utf8(text: String): String {
            val data = text.toByteArray(Charsets.UTF_8)
            if (data.isEmpty()) return ""
            val builder = StringBuilder(((data.size + 2) / 3) * 4)
            var idx = 0
            while (idx < data.size) {
                val byte0 = data[idx].toInt() and 0xFF
                val has1 = idx + 1 < data.size
                val has2 = idx + 2 < data.size
                val byte1 = if (has1) data[idx + 1].toInt() and 0xFF else 0
                val byte2 = if (has2) data[idx + 2].toInt() and 0xFF else 0
                val chunk = (byte0 shl 16) or (byte1 shl 8) or byte2
                builder.append(BASE64_TABLE[(chunk shr 18) and 0x3F])
                builder.append(BASE64_TABLE[(chunk shr 12) and 0x3F])
                builder.append(if (has1) BASE64_TABLE[(chunk shr 6) and 0x3F] else '=')
                builder.append(if (has2) BASE64_TABLE[chunk and 0x3F] else '=')
                idx += 3
            }
            return builder.toString()
        }

        fun decodeBase64Utf8(encoded: String): String {
            val clean = encoded.filterNot { it.isWhitespace() }
            if (clean.isEmpty()) return ""
            val result = ArrayList<Byte>((clean.length * 3) / 4)
            var idx = 0
            while (idx + 3 < clean.length) {
                val v0 = BASE64_TABLE.indexOf(clean[idx])
                val v1 = BASE64_TABLE.indexOf(clean[idx + 1])
                val v2 = if (clean[idx + 2] == '=') -1 else BASE64_TABLE.indexOf(clean[idx + 2])
                val v3 = if (clean[idx + 3] == '=') -1 else BASE64_TABLE.indexOf(clean[idx + 3])
                if (v0 < 0 || v1 < 0) break
                val combined = (v0 shl 18) or (v1 shl 12) or ((if (v2 >= 0) v2 else 0) shl 6) or (if (v3 >= 0) v3 else 0)
                result.add(((combined shr 16) and 0xFF).toByte())
                if (v2 >= 0) result.add(((combined shr 8) and 0xFF).toByte())
                if (v3 >= 0) result.add((combined and 0xFF).toByte())
                idx += 4
            }
            return result.toByteArray().toString(Charsets.UTF_8)
        }

        fun buildBashArgument(command: String): String {
            val clean = command.trim()
            return "$clean; echo ''; read -p 'Presiona Enter para volver...'"
        }

        fun buildPythonTermuxCommand(pythonScript: String): String {
            val sourceWithNewline = pythonScript.trimEnd() + "\n"
            val encodedScript = encodeBase64Utf8(sourceWithNewline)
            val prepareDir = "mkdir -p $TERMUX_SCRIPTS_DIR"
            val writeFile = "echo '$encodedScript' | base64 -d > $TERMUX_SCRIPT_PATH"
            val runScript = "python3 $TERMUX_SCRIPT_PATH"
            return "$prepareDir && $writeFile && $runScript"
        }

        fun buildRunCommandIntent(command: String): Intent {
            return Intent(ACTION_RUN_COMMAND).apply {
                component = ComponentName(TERMUX_PACKAGE, TERMUX_SERVICE_CLASS)
                putExtra(EXTRA_COMMAND_PATH, TERMUX_BASH_PATH)
                putExtra(EXTRA_ARGUMENTS, arrayOf("-c", buildBashArgument(command)))
                putExtra(EXTRA_WORKDIR, TERMUX_HOME_DIR)
                putExtra(EXTRA_BACKGROUND, false)
            }
        }
    }
}
