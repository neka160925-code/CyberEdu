package com.example

import com.example.data.CyberAdvancedModules
import com.example.data.CyberCourseRepository
import com.example.data.CyberForensicRepository
import com.example.data.CyberToolsEngine
import com.example.data.SimulatedTerminalEngine
import com.example.model.LabValidationRule
import com.example.model.PracticeTarget
import com.example.model.RouterLabState
import com.example.model.WifiEncryption
import com.example.viewmodel.LabValidationEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CyberLabLogicTest {

    @Test
    fun nmapScanTriggersDiscoveryAndListsSuspiciousDevice() {
        val initialLab = RouterLabState(devices = CyberCourseRepository.getInitialDevices())
        val result = SimulatedTerminalEngine.execute("nmap 192.168.1.0/24", initialLab)

        assertFalse(result.isError)
        assertTrue(result.triggeredNetworkScan)
        assertTrue(result.output.contains("192.168.1.254"))
        assertTrue(result.output.contains("192.168.1.88"))
    }

    @Test
    fun hardeningAllRouterControlsReachesMaxSecurityScore() {
        val devices = CyberCourseRepository.getInitialDevices().map { dev ->
            if (dev.isSuspicious) dev.copy(isBlocked = true) else dev
        }
        val hardened = RouterLabState(
            networkScanCompleted = true,
            adminPasswordHardened = true,
            adminPassword = "C4s4Lab_Segura2026",
            encryption = WifiEncryption.WPA3_SAE,
            wpsEnabled = false,
            firewallEnabled = true,
            remoteWanEnabled = false,
            guestIsolationEnabled = true,
            devices = devices
        )

        assertEquals(100, hardened.securityScore)
        assertTrue(hardened.missions.all { it.isCompleted })
    }

    @Test
    fun curriculumIncludesEightBootcampModulesFortyLessonsWithFiveQuizQuestions() {
        val modules = CyberCourseRepository.getModules()
        assertEquals(8, modules.size)
        val allLessons = modules.flatMap { it.lessons }
        assertEquals(40, allLessons.size)

        modules.forEach { module ->
            assertEquals("Módulo ${module.id} debe tener 5 clases", 5, module.lessons.size)
            module.lessons.forEach { lesson ->
                assertTrue("Diagrama vacío en ${lesson.id}", lesson.diagram.isNotBlank())
                assertTrue("Desglose vacío en ${lesson.id}", lesson.lineByLineBreakdown.isNotEmpty())
                assertTrue("Defensa vacía en ${lesson.id}", lesson.caseStudy.defenseSteps.isNotEmpty())
                assertTrue("Objetivo lab vacío en ${lesson.id}", lesson.practice.objective.isNotBlank())
                assertEquals("Deben existir 5 preguntas en ${lesson.id}", 5, lesson.quizzes.size)
                lesson.quizzes.forEachIndexed { qIdx, q ->
                    assertTrue(
                        "Faltan opciones en ${lesson.id} Q${qIdx + 1}",
                        q.options.size >= 3
                    )
                    assertTrue(
                        "correctIndex fuera de rango en ${lesson.id} Q${qIdx + 1}",
                        q.correctIndex in q.options.indices
                    )
                    assertEquals(
                        "Explicaciones por opción desalineadas en ${lesson.id} Q${qIdx + 1}",
                        q.options.size,
                        q.optionExplanations.size
                    )
                    assertTrue(
                        "Explicación vacía en ${lesson.id} Q${qIdx + 1}",
                        q.optionExplanations.all { it.isNotBlank() }
                    )
                }
            }
        }

        assertTrue(CyberAdvancedModules.getCheatSheetItems().size >= 10)
        assertEquals(5, CyberAdvancedModules.getPhishingCases().size)
        assertEquals(3, CyberAdvancedModules.getSamplePhotos().size)
    }

    @Test
    fun allTerminalClassLabsValidateAgainstSimulatedTerminalEngine() {
        val initialLab = RouterLabState(devices = CyberCourseRepository.getInitialDevices())
        val terminalLessons = CyberCourseRepository.getModules()
            .flatMap { it.lessons }
            .filter { it.practice.targetTab == PracticeTarget.TERMINAL }

        assertTrue(terminalLessons.isNotEmpty())
        terminalLessons.forEach { lesson ->
            val result = SimulatedTerminalEngine.execute(lesson.practice.payload, initialLab)
            assertFalse("Error ejecutando payload de ${lesson.id}: ${lesson.practice.payload}", result.isError)
            val passed = LabValidationEvaluator.evaluate(
                rule = lesson.practice.validationRule,
                userInput = lesson.practice.payload,
                output = result.output,
                hasError = result.isError
            )
            assertTrue(
                "El lab Terminal de ${lesson.id} (${lesson.practice.payload}) no validó contra salida:\n${result.output}",
                passed
            )
        }
    }

    @Test
    fun labValidationEvaluatorRejectsErrorsAndMissingFragments() {
        val rule = LabValidationRule(
            expectedKeywordsInOutput = listOf("192.168.1.88", "4444"),
            requireAnyKeyword = false,
            requiredInputFragment = "nmap",
            successMessage = "OK"
        )
        assertFalse(LabValidationEvaluator.evaluate(rule, "ping 192.168.1.88", "192.168.1.88 4444", false))
        assertFalse(LabValidationEvaluator.evaluate(rule, "nmap 192.168.1.88", "192.168.1.88", false))
        assertFalse(LabValidationEvaluator.evaluate(rule, "nmap 192.168.1.88", "192.168.1.88 4444", true))
        assertTrue(LabValidationEvaluator.evaluate(rule, "nmap 192.168.1.88", "Host 192.168.1.88 puerto 4444", false))
    }

    @Test
    fun xpProgressionReachesAuditorEticoRank() {
        assertEquals("Principiante", CyberAdvancedModules.computeRankInfo(0).title)
        assertEquals("Explorador de Red", CyberAdvancedModules.computeRankInfo(300).title)
        assertEquals("Programador Ético", CyberAdvancedModules.computeRankInfo(700).title)
        assertEquals("Defensor Digital", CyberAdvancedModules.computeRankInfo(1200).title)
        assertEquals("Auditor Ético", CyberAdvancedModules.computeRankInfo(1650).title)
    }

    @Test
    fun cyberToolsSubnetUrlAndPasswordLogicWorksOffline() {
        val subnet = CyberToolsEngine.calculateSubnet("192.168.1.0/24").getOrThrow()
        assertEquals("255.255.255.0", subnet.subnetMask)
        assertEquals("192.168.1.1", subnet.firstHost)
        assertEquals("192.168.1.254", subnet.lastHost)
        assertEquals(254L, subnet.usableHosts)

        val phishingUrl = CyberToolsEngine.inspectUrl("http://banc0-seguro-alerta.com/verificar")
        assertTrue(phishingUrl.riskScore >= 50)

        val safeUrl = CyberToolsEngine.inspectUrl("https://myaccount.google.com/security")
        assertEquals(0, safeUrl.riskScore)

        val weakPass = CyberToolsEngine.analyzePassword("admin")
        assertEquals("Muy Débil", weakPass.strengthLabel)

        val generated = CyberToolsEngine.generateSecurePassword(16, true, true, true)
        assertEquals(16, generated.length)
        assertTrue(CyberToolsEngine.analyzePassword(generated).entropyBits > 70.0)
        assertTrue(CyberToolsEngine.getPortDictionary().any { it.port == 4444 && it.isHighRisk })
    }

    @Test
    fun forensicCasesChecklistAndFinalExamAreComplete() {
        val checklist = CyberForensicRepository.getAndroidSecurityChecklist()
        assertEquals(8, checklist.size)

        val exam = CyberForensicRepository.getFinalExamQuestions()
        assertEquals(10, exam.size)

        val devices = CyberCourseRepository.getInitialDevices().map { dev ->
            if (dev.isSuspicious) dev.copy(isBlocked = true) else dev
        }
        val solvedLab = RouterLabState(
            networkScanCompleted = true,
            adminPasswordHardened = true,
            adminPassword = "C4s4Lab_Segura2026",
            encryption = WifiEncryption.WPA3_SAE,
            wpsEnabled = false,
            firewallEnabled = true,
            remoteWanEnabled = false,
            guestIsolationEnabled = true,
            devices = devices
        )
        val cases = CyberForensicRepository.buildForensicCases(
            labState = solvedLab,
            executedTerminalCommands = setOf("nmap 192.168.1.0/24", "nmap -sV 192.168.1.45", "curl 192.168.1.254"),
            hasRunPython = true
        )
        assertEquals(3, cases.size)
        assertTrue(cases.all { it.isSolved })
    }
}
