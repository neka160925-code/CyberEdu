package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.WifiEncryption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cyberDataStore: DataStore<Preferences> by preferencesDataStore(name = "cyberlab_prefs")

data class PersistedCyberState(
    val completedLessonIds: Set<String> = emptySet(),
    val validatedLabLessonIds: Set<String> = emptySet(),
    val passedQuizLessonIds: Set<String> = emptySet(),
    val xpPoints: Int = 0,
    val awardedXpKeys: Set<String> = emptySet(),
    val solvedChallengesCount: Int = 0,
    val networkScanCompleted: Boolean = false,
    val adminPasswordHardened: Boolean = false,
    val adminPassword: String = "admin",
    val encryption: WifiEncryption = WifiEncryption.WEP,
    val wpsEnabled: Boolean = true,
    val firewallEnabled: Boolean = false,
    val remoteWanEnabled: Boolean = true,
    val guestIsolationEnabled: Boolean = false,
    val blockedDeviceIds: Set<String> = emptySet(),
    val savedPythonCode: String? = null,
    val executedTerminalCommands: Set<String> = emptySet(),
    val hasRunPython: Boolean = false,
    val checkedAndroidChecklistIds: Set<String> = emptySet(),
    val certificateHolderName: String = "",
    val certificateFolio: String = "",
    val certificateScore: Int = 0,
    val certificateDate: String = ""
)

class CyberPreferencesRepository(private val context: Context) {

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("completed_lessons")
        val VALIDATED_LAB_LESSONS = stringSetPreferencesKey("validated_lab_lessons")
        val PASSED_QUIZ_LESSONS = stringSetPreferencesKey("passed_quiz_lessons")
        val XP_POINTS = intPreferencesKey("xp_points")
        val AWARDED_XP_KEYS = stringSetPreferencesKey("awarded_xp_keys")
        val SOLVED_CHALLENGES_COUNT = intPreferencesKey("solved_challenges_count")
        val NETWORK_SCAN_DONE = booleanPreferencesKey("network_scan_done")
        val ADMIN_HARDENED = booleanPreferencesKey("admin_hardened")
        val ADMIN_PASSWORD = stringPreferencesKey("admin_password")
        val WIFI_ENCRYPTION = stringPreferencesKey("wifi_encryption")
        val WPS_ENABLED = booleanPreferencesKey("wps_enabled")
        val FIREWALL_ENABLED = booleanPreferencesKey("firewall_enabled")
        val REMOTE_WAN_ENABLED = booleanPreferencesKey("remote_wan_enabled")
        val GUEST_ISOLATION = booleanPreferencesKey("guest_isolation")
        val BLOCKED_DEVICES = stringSetPreferencesKey("blocked_devices")
        val SAVED_PYTHON_CODE = stringPreferencesKey("saved_python_code")
        val EXECUTED_TERMINAL_CMDS = stringSetPreferencesKey("executed_terminal_cmds")
        val HAS_RUN_PYTHON = booleanPreferencesKey("has_run_python")
        val ANDROID_CHECKLIST_IDS = stringSetPreferencesKey("android_checklist_ids")
        val CERT_HOLDER_NAME = stringPreferencesKey("cert_holder_name")
        val CERT_FOLIO = stringPreferencesKey("cert_folio")
        val CERT_SCORE = intPreferencesKey("cert_score")
        val CERT_DATE = stringPreferencesKey("cert_date")
    }

    val stateFlow: Flow<PersistedCyberState> = context.cyberDataStore.data.map { prefs ->
        val encName = prefs[Keys.WIFI_ENCRYPTION] ?: WifiEncryption.WEP.name
        val encryption = WifiEncryption.entries.find { it.name == encName } ?: WifiEncryption.WEP
        PersistedCyberState(
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS] ?: emptySet(),
            validatedLabLessonIds = prefs[Keys.VALIDATED_LAB_LESSONS] ?: emptySet(),
            passedQuizLessonIds = prefs[Keys.PASSED_QUIZ_LESSONS] ?: emptySet(),
            xpPoints = prefs[Keys.XP_POINTS] ?: 0,
            awardedXpKeys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet(),
            solvedChallengesCount = prefs[Keys.SOLVED_CHALLENGES_COUNT] ?: 0,
            networkScanCompleted = prefs[Keys.NETWORK_SCAN_DONE] ?: false,
            adminPasswordHardened = prefs[Keys.ADMIN_HARDENED] ?: false,
            adminPassword = prefs[Keys.ADMIN_PASSWORD] ?: "admin",
            encryption = encryption,
            wpsEnabled = prefs[Keys.WPS_ENABLED] ?: true,
            firewallEnabled = prefs[Keys.FIREWALL_ENABLED] ?: false,
            remoteWanEnabled = prefs[Keys.REMOTE_WAN_ENABLED] ?: true,
            guestIsolationEnabled = prefs[Keys.GUEST_ISOLATION] ?: false,
            blockedDeviceIds = prefs[Keys.BLOCKED_DEVICES] ?: emptySet(),
            savedPythonCode = prefs[Keys.SAVED_PYTHON_CODE],
            executedTerminalCommands = prefs[Keys.EXECUTED_TERMINAL_CMDS] ?: emptySet(),
            hasRunPython = prefs[Keys.HAS_RUN_PYTHON] ?: false,
            checkedAndroidChecklistIds = prefs[Keys.ANDROID_CHECKLIST_IDS] ?: emptySet(),
            certificateHolderName = prefs[Keys.CERT_HOLDER_NAME] ?: "",
            certificateFolio = prefs[Keys.CERT_FOLIO] ?: "",
            certificateScore = prefs[Keys.CERT_SCORE] ?: 0,
            certificateDate = prefs[Keys.CERT_DATE] ?: ""
        )
    }

    suspend fun awardXpOnce(rewardKey: String, amount: Int): Boolean {
        var awarded = false
        context.cyberDataStore.edit { prefs ->
            val currentKeys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (rewardKey !in currentKeys) {
                prefs[Keys.AWARDED_XP_KEYS] = currentKeys + rewardKey
                val currentXp = prefs[Keys.XP_POINTS] ?: 0
                prefs[Keys.XP_POINTS] = currentXp + amount
                awarded = true
            }
        }
        return awarded
    }

    suspend fun recordSolvedChallenge(challengeId: String, xpReward: Int): Boolean {
        var awarded = false
        context.cyberDataStore.edit { prefs ->
            val key = "challenge:$challengeId"
            val currentKeys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in currentKeys) {
                prefs[Keys.AWARDED_XP_KEYS] = currentKeys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpReward
                prefs[Keys.SOLVED_CHALLENGES_COUNT] = (prefs[Keys.SOLVED_CHALLENGES_COUNT] ?: 0) + 1
                awarded = true
            }
        }
        return awarded
    }

    data class LessonMilestoneOutcome(
        val xpEarned: Int,
        val lessonJustCompleted: Boolean
    )

    suspend fun markLessonLabValidated(lessonId: String): LessonMilestoneOutcome {
        var xpEarned = 0
        var lessonJustCompleted = false
        context.cyberDataStore.edit { prefs ->
            val validatedLabs = prefs[Keys.VALIDATED_LAB_LESSONS] ?: emptySet()
            if (lessonId !in validatedLabs) {
                prefs[Keys.VALIDATED_LAB_LESSONS] = validatedLabs + lessonId
            }

            val awardedKeys = (prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()).toMutableSet()
            var xp = prefs[Keys.XP_POINTS] ?: 0

            val labKey = "lab:$lessonId"
            if (labKey !in awardedKeys) {
                awardedKeys.add(labKey)
                xp += 50
                xpEarned += 50
            }

            val passedQuizzes = prefs[Keys.PASSED_QUIZ_LESSONS] ?: emptySet()
            val completed = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            if (lessonId in passedQuizzes && lessonId !in completed) {
                prefs[Keys.COMPLETED_LESSONS] = completed + lessonId
                val lessonKey = "lesson:$lessonId"
                if (lessonKey !in awardedKeys) {
                    awardedKeys.add(lessonKey)
                    xp += 50
                    xpEarned += 50
                }
                lessonJustCompleted = true
            }

            prefs[Keys.AWARDED_XP_KEYS] = awardedKeys
            prefs[Keys.XP_POINTS] = xp
        }
        return LessonMilestoneOutcome(xpEarned = xpEarned, lessonJustCompleted = lessonJustCompleted)
    }

    suspend fun markLessonQuizPassed(lessonId: String): LessonMilestoneOutcome {
        var xpEarned = 0
        var lessonJustCompleted = false
        context.cyberDataStore.edit { prefs ->
            val passedQuizzes = prefs[Keys.PASSED_QUIZ_LESSONS] ?: emptySet()
            if (lessonId !in passedQuizzes) {
                prefs[Keys.PASSED_QUIZ_LESSONS] = passedQuizzes + lessonId
            }

            val awardedKeys = (prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()).toMutableSet()
            var xp = prefs[Keys.XP_POINTS] ?: 0

            val quizKey = "quiz:$lessonId"
            if (quizKey !in awardedKeys) {
                awardedKeys.add(quizKey)
                xp += 50
                xpEarned += 50
            }

            val validatedLabs = prefs[Keys.VALIDATED_LAB_LESSONS] ?: emptySet()
            val completed = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            if (lessonId in validatedLabs && lessonId !in completed) {
                prefs[Keys.COMPLETED_LESSONS] = completed + lessonId
                val lessonKey = "lesson:$lessonId"
                if (lessonKey !in awardedKeys) {
                    awardedKeys.add(lessonKey)
                    xp += 50
                    xpEarned += 50
                }
                lessonJustCompleted = true
            }

            prefs[Keys.AWARDED_XP_KEYS] = awardedKeys
            prefs[Keys.XP_POINTS] = xp
        }
        return LessonMilestoneOutcome(xpEarned = xpEarned, lessonJustCompleted = lessonJustCompleted)
    }

    suspend fun markLessonCompleted(lessonId: String): Boolean {
        var newlyCompleted = false
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS] ?: emptySet()
            if (lessonId !in current) {
                prefs[Keys.COMPLETED_LESSONS] = current + lessonId
                val key = "lesson:$lessonId"
                val awardedKeys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
                if (key !in awardedKeys) {
                    prefs[Keys.AWARDED_XP_KEYS] = awardedKeys + key
                    prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 100
                    newlyCompleted = true
                }
            }
        }
        return newlyCompleted
    }

    suspend fun recordExecutedTerminalCommand(normalizedCommand: String) {
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.EXECUTED_TERMINAL_CMDS] ?: emptySet()
            if (normalizedCommand !in current) {
                prefs[Keys.EXECUTED_TERMINAL_CMDS] = (current + normalizedCommand).take(40).toSet()
            }
        }
    }

    suspend fun markPythonExecuted() {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.HAS_RUN_PYTHON] = true
        }
    }

    suspend fun toggleAndroidChecklistItem(itemId: String) {
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.ANDROID_CHECKLIST_IDS] ?: emptySet()
            prefs[Keys.ANDROID_CHECKLIST_IDS] = if (itemId in current) current - itemId else current + itemId
        }
    }

    suspend fun saveCertificate(
        holderName: String,
        folio: String,
        scorePercent: Int,
        dateLabel: String
    ) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.CERT_HOLDER_NAME] = holderName
            if ((prefs[Keys.CERT_FOLIO] ?: "").isBlank()) {
                prefs[Keys.CERT_FOLIO] = folio
            }
            val prevScore = prefs[Keys.CERT_SCORE] ?: 0
            if (scorePercent >= prevScore) {
                prefs[Keys.CERT_SCORE] = scorePercent
            }
            if ((prefs[Keys.CERT_DATE] ?: "").isBlank()) {
                prefs[Keys.CERT_DATE] = dateLabel
            }
        }
    }

    suspend fun updateCertificateHolderName(holderName: String) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.CERT_HOLDER_NAME] = holderName
        }
    }

    suspend fun setNetworkScanCompleted(done: Boolean) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.NETWORK_SCAN_DONE] = done
        }
    }

    suspend fun updateAdminPassword(newPassword: String) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.ADMIN_PASSWORD] = newPassword
            prefs[Keys.ADMIN_HARDENED] = true
        }
    }

    suspend fun setWifiEncryption(encryption: WifiEncryption) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.WIFI_ENCRYPTION] = encryption.name
        }
    }

    suspend fun setWpsEnabled(enabled: Boolean) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.WPS_ENABLED] = enabled
        }
    }

    suspend fun setFirewallEnabled(enabled: Boolean) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.FIREWALL_ENABLED] = enabled
        }
    }

    suspend fun setRemoteWanEnabled(enabled: Boolean) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.REMOTE_WAN_ENABLED] = enabled
        }
    }

    suspend fun setGuestIsolationEnabled(enabled: Boolean) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.GUEST_ISOLATION] = enabled
        }
    }

    suspend fun toggleDeviceBlocked(deviceId: String, blocked: Boolean) {
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.BLOCKED_DEVICES] ?: emptySet()
            prefs[Keys.BLOCKED_DEVICES] = if (blocked) current + deviceId else current - deviceId
        }
    }

    suspend fun savePythonCode(code: String) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.SAVED_PYTHON_CODE] = code
        }
    }

    suspend fun resetRouterLab() {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.NETWORK_SCAN_DONE] = false
            prefs[Keys.ADMIN_HARDENED] = false
            prefs[Keys.ADMIN_PASSWORD] = "admin"
            prefs[Keys.WIFI_ENCRYPTION] = WifiEncryption.WEP.name
            prefs[Keys.WPS_ENABLED] = true
            prefs[Keys.FIREWALL_ENABLED] = false
            prefs[Keys.REMOTE_WAN_ENABLED] = true
            prefs[Keys.GUEST_ISOLATION] = false
            prefs[Keys.BLOCKED_DEVICES] = emptySet()
        }
    }
}
