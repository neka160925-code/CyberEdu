package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SavedPythonScript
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
    val certificateDate: String = "",
    val solvedCtfIds: Set<String> = emptySet(),
    val unlockedCtfHints: Set<String> = emptySet(),
    val inspectedPacketIds: Set<String> = emptySet(),
    val dailyCompletedDates: Set<String> = emptySet(),
    val dailyStreakCount: Int = 0,
    val dailyBestScore: Int = 0,
    val dailyRoundsCompleted: Int = 0,
    val pentestSolvedIds: Set<String> = emptySet(),
    val pentestRemediatedIds: Set<String> = emptySet(),
    val levelZeroCompleted: Boolean = false,
    val homeAuditChecklistIds: Set<String> = emptySet(),
    val redTeamPythonLabIds: Set<String> = emptySet(),
    val adSolvedStepIds: Set<String> = emptySet(),
    val c2CompletedIds: Set<String> = emptySet(),
    val mitreCompletedIds: Set<String> = emptySet(),
    val socNoiseLevel: Int = 0,
    val selectedRoadmapLevel: Int = 1,
    val freeExplorationMode: Boolean = false,
    val updateTrackingTag: String = "",
    val updateDownloadId: Long = 0L,
    val updateLockTimestampMs: Long = 0L,
    val savedPythonScripts: List<SavedPythonScript> = emptyList(),
    val userGeminiApiKey: String = "",
    val memoryWeakPoints: List<MemoryWeakPointItem> = emptyList(),
    val redTeamWriteups: List<RedTeamWriteup> = emptyList(),
    val studyActiveDates: Set<String> = emptySet(),
    val studyBestStreak: Int = 0,
    val memorySessionsCompleted: Int = 0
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
        val SOLVED_CTF_IDS = stringSetPreferencesKey("solved_ctf_ids")
        val UNLOCKED_CTF_HINTS = stringSetPreferencesKey("unlocked_ctf_hints")
        val INSPECTED_PACKET_IDS = stringSetPreferencesKey("inspected_packet_ids")
        val DAILY_COMPLETED_DATES = stringSetPreferencesKey("daily_completed_dates")
        val DAILY_STREAK_COUNT = intPreferencesKey("daily_streak_count")
        val DAILY_BEST_SCORE = intPreferencesKey("daily_best_score")
        val DAILY_ROUNDS_COMPLETED = intPreferencesKey("daily_rounds_completed")
        val PENTEST_SOLVED_IDS = stringSetPreferencesKey("pentest_solved_ids")
        val PENTEST_REMEDIATED_IDS = stringSetPreferencesKey("pentest_remediated_ids")
        val LEVEL_ZERO_COMPLETED = booleanPreferencesKey("level_zero_completed")
        val HOME_AUDIT_CHECKLIST_IDS = stringSetPreferencesKey("home_audit_checklist_ids")
        val RED_TEAM_PYTHON_LAB_IDS = stringSetPreferencesKey("red_team_python_lab_ids")
        val AD_SOLVED_STEP_IDS = stringSetPreferencesKey("ad_solved_step_ids")
        val C2_COMPLETED_IDS = stringSetPreferencesKey("c2_completed_ids")
        val MITRE_COMPLETED_IDS = stringSetPreferencesKey("mitre_completed_ids")
        val SOC_NOISE_LEVEL = intPreferencesKey("soc_noise_level")
        val SELECTED_ROADMAP_LEVEL = intPreferencesKey("selected_roadmap_level")
        val FREE_EXPLORATION_MODE = booleanPreferencesKey("free_exploration_mode")
        val UPDATE_TRACKING_TAG = stringPreferencesKey("update_tracking_tag")
        val UPDATE_DOWNLOAD_ID = longPreferencesKey("update_download_id")
        val UPDATE_LOCK_TIMESTAMP_MS = longPreferencesKey("update_lock_timestamp_ms")
        val SAVED_PYTHON_SCRIPTS = stringPreferencesKey("saved_python_scripts_b64")
        val USER_GEMINI_API_KEY = stringPreferencesKey("user_gemini_api_key")
        val MEMORY_WEAK_POINTS = stringPreferencesKey("memory_weak_points_b64")
        val RED_TEAM_WRITEUPS = stringPreferencesKey("red_team_writeups_b64")
        val STUDY_ACTIVE_DATES = stringSetPreferencesKey("study_active_dates")
        val STUDY_BEST_STREAK = intPreferencesKey("study_best_streak")
        val MEMORY_SESSIONS_COMPLETED = intPreferencesKey("memory_sessions_completed")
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
            certificateDate = prefs[Keys.CERT_DATE] ?: "",
            solvedCtfIds = prefs[Keys.SOLVED_CTF_IDS] ?: emptySet(),
            unlockedCtfHints = prefs[Keys.UNLOCKED_CTF_HINTS] ?: emptySet(),
            inspectedPacketIds = prefs[Keys.INSPECTED_PACKET_IDS] ?: emptySet(),
            dailyCompletedDates = prefs[Keys.DAILY_COMPLETED_DATES] ?: emptySet(),
            dailyStreakCount = prefs[Keys.DAILY_STREAK_COUNT] ?: 0,
            dailyBestScore = prefs[Keys.DAILY_BEST_SCORE] ?: 0,
            dailyRoundsCompleted = prefs[Keys.DAILY_ROUNDS_COMPLETED] ?: 0,
            pentestSolvedIds = prefs[Keys.PENTEST_SOLVED_IDS] ?: emptySet(),
            pentestRemediatedIds = prefs[Keys.PENTEST_REMEDIATED_IDS] ?: emptySet(),
            levelZeroCompleted = prefs[Keys.LEVEL_ZERO_COMPLETED] ?: false,
            homeAuditChecklistIds = prefs[Keys.HOME_AUDIT_CHECKLIST_IDS] ?: emptySet(),
            redTeamPythonLabIds = prefs[Keys.RED_TEAM_PYTHON_LAB_IDS] ?: emptySet(),
            adSolvedStepIds = prefs[Keys.AD_SOLVED_STEP_IDS] ?: emptySet(),
            c2CompletedIds = prefs[Keys.C2_COMPLETED_IDS] ?: emptySet(),
            mitreCompletedIds = prefs[Keys.MITRE_COMPLETED_IDS] ?: emptySet(),
            socNoiseLevel = prefs[Keys.SOC_NOISE_LEVEL] ?: 0,
            selectedRoadmapLevel = (prefs[Keys.SELECTED_ROADMAP_LEVEL] ?: 1).coerceIn(1, 4),
            freeExplorationMode = prefs[Keys.FREE_EXPLORATION_MODE] ?: false,
            updateTrackingTag = prefs[Keys.UPDATE_TRACKING_TAG] ?: "",
            updateDownloadId = prefs[Keys.UPDATE_DOWNLOAD_ID] ?: 0L,
            updateLockTimestampMs = prefs[Keys.UPDATE_LOCK_TIMESTAMP_MS] ?: 0L,
            savedPythonScripts = SavedPythonScriptCodec.decodeList(prefs[Keys.SAVED_PYTHON_SCRIPTS]),
            userGeminiApiKey = prefs[Keys.USER_GEMINI_API_KEY] ?: "",
            memoryWeakPoints = PedagogyEngine.decodeWeakPoints(prefs[Keys.MEMORY_WEAK_POINTS]),
            redTeamWriteups = PedagogyEngine.decodeWriteups(prefs[Keys.RED_TEAM_WRITEUPS]),
            studyActiveDates = prefs[Keys.STUDY_ACTIVE_DATES] ?: emptySet(),
            studyBestStreak = prefs[Keys.STUDY_BEST_STREAK] ?: 0,
            memorySessionsCompleted = prefs[Keys.MEMORY_SESSIONS_COMPLETED] ?: 0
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

    suspend fun markCtfSolved(ctfId: String, xpReward: Int): Boolean {
        var newlySolved = false
        context.cyberDataStore.edit { prefs ->
            val currentSolved = prefs[Keys.SOLVED_CTF_IDS] ?: emptySet()
            if (ctfId !in currentSolved) {
                prefs[Keys.SOLVED_CTF_IDS] = currentSolved + ctfId
                newlySolved = true
            }
            val key = "ctf:$ctfId"
            val currentKeys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in currentKeys) {
                prefs[Keys.AWARDED_XP_KEYS] = currentKeys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpReward
            }
        }
        return newlySolved
    }

    suspend fun unlockCtfHint(ctfId: String, hintIndex: Int) {
        context.cyberDataStore.edit { prefs ->
            val key = "$ctfId:$hintIndex"
            val current = prefs[Keys.UNLOCKED_CTF_HINTS] ?: emptySet()
            if (key !in current) {
                prefs[Keys.UNLOCKED_CTF_HINTS] = current + key
            }
        }
    }

    suspend fun recordPacketClassified(packetId: String, totalPackets: Int): Int {
        var xpEarned = 0
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.INSPECTED_PACKET_IDS] ?: emptySet()
            val updated = current + packetId
            prefs[Keys.INSPECTED_PACKET_IDS] = updated

            val awardedKeys = (prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()).toMutableSet()
            var xp = prefs[Keys.XP_POINTS] ?: 0
            val pktKey = "pkt:$packetId"
            if (pktKey !in awardedKeys) {
                awardedKeys.add(pktKey)
                xp += 15
                xpEarned += 15
            }
            if (updated.size >= totalPackets && "pkt:all_complete" !in awardedKeys) {
                awardedKeys.add("pkt:all_complete")
                xp += 50
                xpEarned += 50
            }
            prefs[Keys.AWARDED_XP_KEYS] = awardedKeys
            prefs[Keys.XP_POINTS] = xp
        }
        return xpEarned
    }

    suspend fun recordDailyChallengeResult(
        dateKey: String,
        correctCount: Int,
        speedBonusXp: Int
    ): Int {
        var xpEarned = 0
        context.cyberDataStore.edit { prefs ->
            val dates = prefs[Keys.DAILY_COMPLETED_DATES] ?: emptySet()
            val isFirstToday = dateKey !in dates
            if (isFirstToday) {
                prefs[Keys.DAILY_COMPLETED_DATES] = dates + dateKey
                prefs[Keys.DAILY_STREAK_COUNT] = (prefs[Keys.DAILY_STREAK_COUNT] ?: 0) + 1
            }
            val prevBest = prefs[Keys.DAILY_BEST_SCORE] ?: 0
            if (correctCount > prevBest) {
                prefs[Keys.DAILY_BEST_SCORE] = correctCount
            }
            prefs[Keys.DAILY_ROUNDS_COMPLETED] = (prefs[Keys.DAILY_ROUNDS_COMPLETED] ?: 0) + 1

            val baseXp = correctCount * 20 + speedBonusXp + if (isFirstToday) 50 else 0
            val cappedXp = if (isFirstToday) baseXp else (correctCount * 10 + speedBonusXp / 2)
            xpEarned = cappedXp.coerceAtLeast(0)
            prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpEarned
        }
        return xpEarned
    }

    suspend fun markPentestFlagCaptured(targetId: String, xpReward: Int): Boolean {
        var newlyCaptured = false
        context.cyberDataStore.edit { prefs ->
            val solved = prefs[Keys.PENTEST_SOLVED_IDS] ?: emptySet()
            if (targetId !in solved) {
                prefs[Keys.PENTEST_SOLVED_IDS] = solved + targetId
                newlyCaptured = true
            }
            val key = "pentest_flag:$targetId"
            val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in keys) {
                prefs[Keys.AWARDED_XP_KEYS] = keys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpReward
            }
        }
        return newlyCaptured
    }

    suspend fun markPentestRemediationCompleted(targetId: String, bonusXp: Int): Boolean {
        var newlyCompleted = false
        context.cyberDataStore.edit { prefs ->
            val remediated = prefs[Keys.PENTEST_REMEDIATED_IDS] ?: emptySet()
            if (targetId !in remediated) {
                prefs[Keys.PENTEST_REMEDIATED_IDS] = remediated + targetId
                newlyCompleted = true
            }
            val key = "pentest_fix:$targetId"
            val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in keys) {
                prefs[Keys.AWARDED_XP_KEYS] = keys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + bonusXp
            }
        }
        return newlyCompleted
    }

    suspend fun markLevelZeroCompleted(): Boolean {
        var newlyCompleted = false
        context.cyberDataStore.edit { prefs ->
            val already = prefs[Keys.LEVEL_ZERO_COMPLETED] ?: false
            if (!already) {
                prefs[Keys.LEVEL_ZERO_COMPLETED] = true
                newlyCompleted = true
            }
            val key = "level_zero_done"
            val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in keys) {
                prefs[Keys.AWARDED_XP_KEYS] = keys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 100
            }
        }
        return newlyCompleted
    }

    suspend fun toggleHomeAuditChecklistItem(stepId: String, totalSteps: Int): Boolean {
        var allCompletedBonusAwarded = false
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.HOME_AUDIT_CHECKLIST_IDS] ?: emptySet()
            val updated = if (stepId in current) current - stepId else current + stepId
            prefs[Keys.HOME_AUDIT_CHECKLIST_IDS] = updated
            if (updated.size >= totalSteps) {
                val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
                if ("home_audit_5_steps" !in keys) {
                    prefs[Keys.AWARDED_XP_KEYS] = keys + "home_audit_5_steps"
                    prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 100
                    allCompletedBonusAwarded = true
                }
            }
        }
        return allCompletedBonusAwarded
    }

    suspend fun markRedTeamPythonLabCompleted(labId: String): Boolean {
        var newlyCompleted = false
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.RED_TEAM_PYTHON_LAB_IDS] ?: emptySet()
            if (labId !in current) {
                prefs[Keys.RED_TEAM_PYTHON_LAB_IDS] = current + labId
                newlyCompleted = true
            }
            val key = "rt_py:$labId"
            val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in keys) {
                prefs[Keys.AWARDED_XP_KEYS] = keys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 75
            }
        }
        return newlyCompleted
    }

    suspend fun recordAdStepAndNoise(stepId: String?, noiseDelta: Int): Boolean {
        var newlySolved = false
        context.cyberDataStore.edit { prefs ->
            val currentNoise = prefs[Keys.SOC_NOISE_LEVEL] ?: 0
            prefs[Keys.SOC_NOISE_LEVEL] = (currentNoise + noiseDelta).coerceIn(0, 100)
            if (stepId != null) {
                val solved = prefs[Keys.AD_SOLVED_STEP_IDS] ?: emptySet()
                if (stepId !in solved) {
                    prefs[Keys.AD_SOLVED_STEP_IDS] = solved + stepId
                    newlySolved = true
                }
                val key = "rt_ad:$stepId"
                val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
                if (key !in keys) {
                    prefs[Keys.AWARDED_XP_KEYS] = keys + key
                    prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 75
                }
            }
        }
        return newlySolved
    }

    suspend fun markC2ModuleCompleted(moduleId: String): Boolean {
        var newlyCompleted = false
        context.cyberDataStore.edit { prefs ->
            val current = prefs[Keys.C2_COMPLETED_IDS] ?: emptySet()
            if (moduleId !in current) {
                prefs[Keys.C2_COMPLETED_IDS] = current + moduleId
                newlyCompleted = true
            }
            val key = "rt_c2:$moduleId"
            val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if (key !in keys) {
                prefs[Keys.AWARDED_XP_KEYS] = keys + key
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 50
            }
        }
        return newlyCompleted
    }

    suspend fun recordMitreChoice(missionId: String?, noiseDelta: Int): Boolean {
        var newlySolved = false
        context.cyberDataStore.edit { prefs ->
            val currentNoise = prefs[Keys.SOC_NOISE_LEVEL] ?: 0
            prefs[Keys.SOC_NOISE_LEVEL] = (currentNoise + noiseDelta).coerceIn(0, 100)
            if (missionId != null) {
                val completed = prefs[Keys.MITRE_COMPLETED_IDS] ?: emptySet()
                if (missionId !in completed) {
                    prefs[Keys.MITRE_COMPLETED_IDS] = completed + missionId
                    newlySolved = true
                }
                val key = "rt_mitre:$missionId"
                val keys = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
                if (key !in keys) {
                    prefs[Keys.AWARDED_XP_KEYS] = keys + key
                    prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 50
                }
            }
        }
        return newlySolved
    }

    suspend fun resetSocNoiseLevel() {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.SOC_NOISE_LEVEL] = 0
        }
    }

    suspend fun setSelectedRoadmapLevel(level: Int) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.SELECTED_ROADMAP_LEVEL] = level.coerceIn(1, 4)
        }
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

    suspend fun tryLockUpdateForTag(
        tagName: String,
        trackingId: Long,
        nowMs: Long = System.currentTimeMillis(),
        lockWindowMs: Long = 30_000L
    ): Boolean {
        var acquired = false
        context.cyberDataStore.edit { prefs ->
            val currentTag = prefs[Keys.UPDATE_TRACKING_TAG] ?: ""
            val currentId = prefs[Keys.UPDATE_DOWNLOAD_ID] ?: 0L
            val lastLockMs = prefs[Keys.UPDATE_LOCK_TIMESTAMP_MS] ?: 0L
            val isSameActiveTag = currentTag == tagName &&
                currentId > 0L &&
                (nowMs - lastLockMs) in 0L until lockWindowMs
            if (!isSameActiveTag) {
                prefs[Keys.UPDATE_TRACKING_TAG] = tagName
                prefs[Keys.UPDATE_DOWNLOAD_ID] = trackingId
                prefs[Keys.UPDATE_LOCK_TIMESTAMP_MS] = nowMs
                acquired = true
            }
        }
        return acquired
    }

    suspend fun beginApkDownloadLock(
        tagName: String,
        downloadId: Long,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        var acquired = false
        context.cyberDataStore.edit { prefs ->
            val currentTag = prefs[Keys.UPDATE_TRACKING_TAG] ?: ""
            val currentId = prefs[Keys.UPDATE_DOWNLOAD_ID] ?: 0L
            val isAlreadyDownloading = currentTag == tagName && currentId > 0L
            if (!isAlreadyDownloading) {
                prefs[Keys.UPDATE_TRACKING_TAG] = tagName
                prefs[Keys.UPDATE_DOWNLOAD_ID] = downloadId
                prefs[Keys.UPDATE_LOCK_TIMESTAMP_MS] = nowMs
                acquired = true
            }
        }
        return acquired
    }

    suspend fun finishApkDownloadLock() {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.UPDATE_DOWNLOAD_ID] = 0L
        }
    }

    suspend fun clearUpdateLock() {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.UPDATE_TRACKING_TAG] = ""
            prefs[Keys.UPDATE_DOWNLOAD_ID] = 0L
            prefs[Keys.UPDATE_LOCK_TIMESTAMP_MS] = 0L
        }
    }

    suspend fun setFreeExplorationMode(enabled: Boolean) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.FREE_EXPLORATION_MODE] = enabled
        }
    }

    suspend fun saveUserGeminiApiKey(apiKey: String) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.USER_GEMINI_API_KEY] = apiKey.trim()
        }
    }

    suspend fun saveCustomPythonScript(
        title: String,
        code: String,
        nowMs: Long = System.currentTimeMillis()
    ): SavedPythonScript {
        val cleanTitle = title.trim().ifBlank { "mi_script.py" }
        var savedEntry = SavedPythonScript(
            id = "usr_${nowMs}",
            title = cleanTitle,
            code = code,
            updatedAtMs = nowMs
        )
        context.cyberDataStore.edit { prefs ->
            val existing = SavedPythonScriptCodec.decodeList(prefs[Keys.SAVED_PYTHON_SCRIPTS]).toMutableList()
            val matchIndex = existing.indexOfFirst { it.title.equals(cleanTitle, ignoreCase = true) }
            if (matchIndex >= 0) {
                savedEntry = existing[matchIndex].copy(
                    title = cleanTitle,
                    code = code,
                    updatedAtMs = nowMs
                )
                existing[matchIndex] = savedEntry
            } else {
                existing.add(0, savedEntry)
            }
            val capped = existing.sortedByDescending { it.updatedAtMs }.take(25)
            prefs[Keys.SAVED_PYTHON_SCRIPTS] = SavedPythonScriptCodec.encodeList(capped)
        }
        return savedEntry
    }

    suspend fun deleteCustomPythonScript(scriptId: String) {
        context.cyberDataStore.edit { prefs ->
            val updated = SavedPythonScriptCodec.decodeList(prefs[Keys.SAVED_PYTHON_SCRIPTS])
                .filterNot { it.id == scriptId }
            prefs[Keys.SAVED_PYTHON_SCRIPTS] = SavedPythonScriptCodec.encodeList(updated)
        }
    }

    suspend fun recordWeakPoint(
        item: MemoryWeakPointItem,
        nowMs: Long = System.currentTimeMillis()
    ) {
        context.cyberDataStore.edit { prefs ->
            val list = PedagogyEngine.decodeWeakPoints(prefs[Keys.MEMORY_WEAK_POINTS]).toMutableList()
            val idx = list.indexOfFirst { it.id == item.id }
            if (idx >= 0) {
                val prev = list[idx]
                list[idx] = prev.copy(
                    topic = item.topic,
                    category = item.category,
                    promptQuestion = item.promptQuestion,
                    expectedAnswer = item.expectedAnswer,
                    explanation = item.explanation,
                    mistakeCount = prev.mistakeCount + 1,
                    masteryStreak = 0,
                    lastMissedAtMs = nowMs,
                    nextReviewAtMs = nowMs,
                    isUserMistake = true
                )
            } else {
                list.add(
                    0,
                    item.copy(
                        mistakeCount = item.mistakeCount.coerceAtLeast(1),
                        masteryStreak = 0,
                        lastMissedAtMs = nowMs,
                        nextReviewAtMs = nowMs,
                        isUserMistake = true
                    )
                )
            }
            val capped = list
                .sortedWith(
                    compareBy<MemoryWeakPointItem> { it.isMastered }
                        .thenByDescending { it.lastMissedAtMs }
                )
                .take(40)
            prefs[Keys.MEMORY_WEAK_POINTS] = PedagogyEngine.encodeWeakPoints(capped)
        }
    }

    suspend fun applyMemoryReviewOutcome(
        item: MemoryWeakPointItem,
        remembered: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ) {
        context.cyberDataStore.edit { prefs ->
            val list = PedagogyEngine.decodeWeakPoints(prefs[Keys.MEMORY_WEAK_POINTS]).toMutableList()
            val idx = list.indexOfFirst { it.id == item.id }
            val updatedItem = PedagogyEngine.applyReviewOutcome(
                item = if (idx >= 0) list[idx] else item,
                remembered = remembered,
                nowMs = nowMs
            )
            if (idx >= 0) {
                list[idx] = updatedItem
            } else {
                list.add(0, updatedItem)
            }
            prefs[Keys.MEMORY_WEAK_POINTS] = PedagogyEngine.encodeWeakPoints(list.take(40))
        }
    }

    suspend fun recordMemoryReviewSessionCompleted(
        xpReward: Int = 40,
        todayKey: String = PedagogyEngine.todayDateKey()
    ) {
        context.cyberDataStore.edit { prefs ->
            prefs[Keys.MEMORY_SESSIONS_COMPLETED] = (prefs[Keys.MEMORY_SESSIONS_COMPLETED] ?: 0) + 1
            prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + xpReward
            val dates = (prefs[Keys.STUDY_ACTIVE_DATES] ?: emptySet()) + todayKey
            prefs[Keys.STUDY_ACTIVE_DATES] = dates
            val summary = PedagogyEngine.computeStudyStreak(
                activeDates = dates,
                savedBestStreak = prefs[Keys.STUDY_BEST_STREAK] ?: 0,
                todayKey = todayKey
            )
            prefs[Keys.STUDY_BEST_STREAK] = summary.bestStreakDays
        }
    }

    suspend fun saveRedTeamWriteup(
        labTitle: String,
        category: String,
        findingsNote: String,
        defenseTakeaway: String,
        nowMs: Long = System.currentTimeMillis(),
        todayKey: String = PedagogyEngine.todayDateKey(nowMs)
    ): RedTeamWriteup {
        val entry = RedTeamWriteup(
            id = "wu_$nowMs",
            labTitle = labTitle.trim().ifBlank { "Hallazgo de Laboratorio" },
            category = category.trim().ifBlank { "Laboratorio" },
            findingsNote = findingsNote.trim(),
            defenseTakeaway = defenseTakeaway.trim(),
            createdAtMs = nowMs
        )
        context.cyberDataStore.edit { prefs ->
            val current = PedagogyEngine.decodeWriteups(prefs[Keys.RED_TEAM_WRITEUPS]).toMutableList()
            current.add(0, entry)
            prefs[Keys.RED_TEAM_WRITEUPS] = PedagogyEngine.encodeWriteups(current.take(50))

            val awarded = prefs[Keys.AWARDED_XP_KEYS] ?: emptySet()
            if ("writeup:first" !in awarded) {
                prefs[Keys.AWARDED_XP_KEYS] = awarded + "writeup:first"
                prefs[Keys.XP_POINTS] = (prefs[Keys.XP_POINTS] ?: 0) + 25
            }

            val dates = (prefs[Keys.STUDY_ACTIVE_DATES] ?: emptySet()) + todayKey
            prefs[Keys.STUDY_ACTIVE_DATES] = dates
            val summary = PedagogyEngine.computeStudyStreak(
                activeDates = dates,
                savedBestStreak = prefs[Keys.STUDY_BEST_STREAK] ?: 0,
                todayKey = todayKey
            )
            prefs[Keys.STUDY_BEST_STREAK] = summary.bestStreakDays
        }
        return entry
    }

    suspend fun deleteRedTeamWriteup(writeupId: String) {
        context.cyberDataStore.edit { prefs ->
            val updated = PedagogyEngine.decodeWriteups(prefs[Keys.RED_TEAM_WRITEUPS])
                .filterNot { it.id == writeupId }
            prefs[Keys.RED_TEAM_WRITEUPS] = PedagogyEngine.encodeWriteups(updated)
        }
    }

    suspend fun recordDailyStudyActivity(todayKey: String = PedagogyEngine.todayDateKey()) {
        context.cyberDataStore.edit { prefs ->
            val currentDates = prefs[Keys.STUDY_ACTIVE_DATES] ?: emptySet()
            if (todayKey !in currentDates) {
                val updatedDates = currentDates + todayKey
                prefs[Keys.STUDY_ACTIVE_DATES] = updatedDates
                val summary = PedagogyEngine.computeStudyStreak(
                    activeDates = updatedDates,
                    savedBestStreak = prefs[Keys.STUDY_BEST_STREAK] ?: 0,
                    todayKey = todayKey
                )
                prefs[Keys.STUDY_BEST_STREAK] = summary.bestStreakDays
            }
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
