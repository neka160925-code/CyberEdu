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

        const val SETUP_EXTERNAL_APPS_COMMAND =
            "mkdir -p ~/.termux && echo \"allow-external-apps = true\" >> ~/.termux/termux.properties && termux-reload-settings"

        fun buildBashArgument(command: String): String {
            val clean = command.trim()
            return "$clean; echo ''; read -p 'Presiona Enter para volver...'"
        }

        fun buildPythonTermuxCommand(pythonScript: String): String {
            val escaped = pythonScript.trim().replace("'", "'\"'\"'")
            return "python3 -c '$escaped'"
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
