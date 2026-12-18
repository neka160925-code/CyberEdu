package com.example

import com.example.data.BeginnerAcademyRepository
import com.example.data.CtfRepository
import com.example.data.CyberAdvancedModules
import com.example.data.CyberCourseRepository
import com.example.data.CyberForensicRepository
import com.example.data.CyberToolsEngine
import com.example.data.DailyChallengeRepository
import com.example.data.GitHubUpdateChecker
import com.example.data.LocalVulnerableHttpServer
import com.example.data.PacketInspectorRepository
import com.example.data.PacketProtocol
import com.example.data.PentestSandboxRepository
import com.example.data.PortRiskLevel
import com.example.data.RealNetworkAuditEngine
import com.example.data.RedTeamOpsRepository
import com.example.data.RedTeamPythonLabsRepository
import com.example.data.RouterRiskRating
import com.example.data.SimulatedTerminalEngine
import com.example.data.SslCertificateInfo
import com.example.data.TcpPortScanResult
import com.example.model.LabValidationRule
import com.example.model.PracticeTarget
import com.example.model.RouterLabState
import com.example.model.WifiEncryption
import com.example.viewmodel.LabValidationEvaluator
import kotlinx.coroutines.runBlocking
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
    fun curriculumIncludesNineModulesFortyFourLessonsWithValidQuizzes() {
        val modules = CyberCourseRepository.getModules()
        assertEquals(9, modules.size)
        val allLessons = modules.flatMap { it.lessons }
        assertEquals(44, allLessons.size)

        modules.forEach { module ->
            val expectedLessons = if (module.number == 9) 4 else 5
            assertEquals("Módulo ${module.id} debe tener $expectedLessons clases", expectedLessons, module.lessons.size)
            module.lessons.forEach { lesson ->
                assertTrue("Diagrama vacío en ${lesson.id}", lesson.diagram.isNotBlank())
                assertTrue("Desglose vacío en ${lesson.id}", lesson.lineByLineBreakdown.isNotEmpty())
                assertTrue("Defensa vacía en ${lesson.id}", lesson.caseStudy.defenseSteps.isNotEmpty())
                assertTrue("Objetivo lab vacío en ${lesson.id}", lesson.practice.objective.isNotBlank())
                if (module.number <= 8) {
                    assertEquals("Deben existir 5 preguntas en ${lesson.id}", 5, lesson.quizzes.size)
                } else {
                    assertTrue("Debe existir al menos 1 pregunta en ${lesson.id}", lesson.quizzes.isNotEmpty())
                }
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
        assertEquals(6, CyberAdvancedModules.getPhishingCases().size)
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

    @Test
    fun ctfChallengesCaesarCipherAndQuickTemplatesWorkOffline() {
        val challenges = CtfRepository.getChallenges()
        assertEquals(6, challenges.size)
        assertTrue(challenges.all { it.expectedFlag.startsWith("FLAG{") && it.expectedFlag.endsWith("}") })
        assertTrue(challenges.all { it.hints.size >= 2 })

        // Verify Base64, Hex, SHA-256 and Caesar math consistency
        val hexChallenge = challenges.first { it.id == "ctf_hex_02" }
        val decodedHex = CyberToolsEngine.decodeHex(hexChallenge.artifactText).getOrThrow()
        assertEquals(hexChallenge.expectedFlag, decodedHex)

        val hashChallenge = challenges.first { it.id == "ctf_hash_04" }
        val sha = CyberToolsEngine.computeHashesAndEncodings("clave_auditoria_2026").sha256
        assertTrue(hashChallenge.artifactText.contains(sha))

        val caesarChallenge = challenges.first { it.id == "ctf_caesar_06" }
        val decryptedCaesar = CyberToolsEngine.caesarCipher(caesarChallenge.artifactText, -7)
        assertEquals(caesarChallenge.expectedFlag, decryptedCaesar)

        // Caesar cipher round-trip
        val encrypted = CyberToolsEngine.caesarCipher("Hola Mundo 2026!", 3)
        assertEquals("Krod Pxqgr 2026!", encrypted)
        assertEquals("Hola Mundo 2026!", CyberToolsEngine.caesarCipher(encrypted, -3))

        // Flag validator & output extractor
        val b64Challenge = challenges.first { it.id == "ctf_b64_01" }
        assertTrue(CtfRepository.validateFlag(b64Challenge, "FLAG{base64_decode_defensivo}"))
        assertFalse(CtfRepository.validateFlag(b64Challenge, "FLAG{incorrecta}"))
        assertEquals(
            "FLAG{base64_decode_defensivo}",
            CtfRepository.extractFlagFromOutput("Resultado: FLAG{base64_decode_defensivo}\nFin")
        )

        // Quick Python templates cover password generator, entropy, Base64/Hex codec, and log parser
        val templates = CyberCourseRepository.getPythonTemplates()
        assertEquals(7, templates.size)
        assertTrue(templates.any { it.id == "tpl_gen_password" })
        assertTrue(templates.any { it.id == "tpl_entropy" })
        assertTrue(templates.any { it.id == "tpl_codec_b64_hex" })
        assertTrue(templates.any { it.id == "tpl_log_parser" })
    }

    @Test
    fun packetInspectorCoversAllFourProtocolsWithSafeAndInsecureCaptures() {
        val packets = PacketInspectorRepository.getCapturedPackets()
        assertEquals(8, packets.size)
        assertEquals(PacketProtocol.entries.toSet(), packets.map { it.protocol }.toSet())
        assertTrue(packets.any { it.isInsecure })
        assertTrue(packets.any { !it.isInsecure })
    }

    @Test
    fun dailyChallengeGeneratesFiveUniqueQuestionsAndComputesAnalystRanks() {
        val round0 = DailyChallengeRepository.getDailyQuestions("2026-12-16", 0)
        assertEquals(5, round0.size)
        assertEquals(5, round0.map { it.id }.distinct().size)

        assertEquals("Novato", DailyChallengeRepository.computeAnalystRank(0).currentTier.title)
        assertEquals("Operador Junior", DailyChallengeRepository.computeAnalystRank(250).currentTier.title)
        assertEquals("Analista SOC", DailyChallengeRepository.computeAnalystRank(600).currentTier.title)
        assertEquals("Cazador de Amenazas", DailyChallengeRepository.computeAnalystRank(1100).currentTier.title)
        assertEquals("Especialista", DailyChallengeRepository.computeAnalystRank(1650).currentTier.title)
    }

    @Test
    fun pentestSandboxMachinesAndCryptoAuditsProduceExpectedFlags() {
        val machines = PentestSandboxRepository.getTargetMachines()
        assertEquals(3, machines.size)
        val initialLab = RouterLabState(devices = CyberCourseRepository.getInitialDevices())

        machines.forEach { machine ->
            val finalCmd = machine.suggestedCommands.last()
            val sandboxRes = PentestSandboxRepository.executeSandboxCommand(machine.id, finalCmd)
            assertFalse(sandboxRes.isError)
            assertTrue(
                "La máquina ${machine.id} no arrojó su bandera con '$finalCmd'",
                sandboxRes.output.contains(machine.expectedFlag)
            )
            // Also verify routing through main SimulatedTerminalEngine
            val routedRes = SimulatedTerminalEngine.execute(finalCmd, initialLab)
            assertTrue(
                "SimulatedTerminalEngine no enrutó '$finalCmd'",
                routedRes.output.contains(machine.expectedFlag)
            )
        }

        val cryptoAudits = PentestSandboxRepository.getCryptoAudits()
        assertEquals(3, cryptoAudits.size)
        // Verify Hex -> Base64 multilayer audit math
        val multilayer = cryptoAudits.first { it.id == "pc_01_multilayer" }
        val midB64 = CyberToolsEngine.decodeHex(multilayer.ctfChallenge.artifactText).getOrThrow()
        val decodedFlag = CyberToolsEngine.decodeBase64(midB64).getOrThrow()
        assertEquals(multilayer.ctfChallenge.expectedFlag, decodedFlag)

        // Verify weak hash dictionary audit math
        val weakAudit = cryptoAudits.first { it.id == "pc_02_weak_hash_dict" }
        val expectedSha = CyberToolsEngine.computeHashesAndEncodings("empresa2026").sha256
        assertTrue(weakAudit.ctfChallenge.artifactText.contains(expectedSha))
    }

    @Test
    fun beginnerAcademyHasSevenAnalogiesThreeMiniQuestionsAndThirtyGlossaryTerms() {
        val concepts = BeginnerAcademyRepository.getLevelZeroConcepts()
        assertEquals(7, concepts.size)
        assertTrue(concepts.all { it.everydayAnalogy.isNotBlank() && it.visualDiagram.isNotBlank() })

        val miniQuiz = BeginnerAcademyRepository.getLevelZeroQuiz()
        assertEquals(3, miniQuiz.size)
        assertTrue(miniQuiz.all { it.correctIndex in it.options.indices })

        assertTrue(BeginnerAcademyRepository.getTerminalGuidedSteps().size >= 3)
        assertTrue(BeginnerAcademyRepository.getPythonGuidedSteps().size >= 3)

        val glossary = BeginnerAcademyRepository.getGlossaryTerms()
        assertEquals(30, glossary.size)
        assertEquals(30, glossary.map { it.id }.distinct().size)
        assertTrue(glossary.all { it.simpleDefinition.isNotBlank() && it.defenseTip.isNotBlank() })
    }

    @Test
    fun githubUpdateCheckerComparesSemverAndEnforcesDownloadLock() {
        assertEquals(listOf(1, 0, 28), GitHubUpdateChecker.parseVersionParts("v1.0.28"))
        assertEquals(listOf(1, 0, 28), GitHubUpdateChecker.parseVersionParts("v1.0.28-rc1"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.0", "1.0"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.0.28", "1.0.28"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v1.0.27", "1.0.28"))
        assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("v0.9.9", "1.0"))
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("v1.0.29", "1.0.28"))
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("v1.0.1", "1.0"))
        assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("v1.10", "1.2"))

        GitHubUpdateChecker.resetDownloadLockForTest()
        assertTrue(GitHubUpdateChecker.tryAcquireDownloadLock(10_000L))
        assertFalse(GitHubUpdateChecker.tryAcquireDownloadLock(11_000L))
        assertTrue(GitHubUpdateChecker.tryAcquireDownloadLock(15_000L))

        val tempCache = java.nio.file.Files.createTempDirectory("cyberlab_apk_test").toFile()
        try {
            val target = GitHubUpdateChecker.getApkTargetFile(tempCache, "v1.0.29")
            target.writeBytes(byteArrayOf(0x00, 0x01))
            assertEquals(null, GitHubUpdateChecker.findExistingDownloadedApk(tempCache, "v1.0.29"))

            val fakeValidApk = ByteArray(60_000)
            fakeValidApk[0] = 0x50 // 'P'
            fakeValidApk[1] = 0x4B // 'K'
            target.writeBytes(fakeValidApk)
            assertEquals(target, GitHubUpdateChecker.findExistingDownloadedApk(tempCache, "v1.0.29"))
        } finally {
            tempCache.deleteRecursively()
        }
    }

    @Test
    fun realNetworkAuditEngineEvaluatesRouterWebHeadersAndChecklist() {
        assertTrue(RealNetworkAuditEngine.isValidIpv4("192.168.1.254"))
        assertFalse(RealNetworkAuditEngine.isValidIpv4("999.168.1.1"))

        val criticalPorts = listOf(
            TcpPortScanResult(23, "Telnet", true, 5L, PortRiskLevel.HIGH, "Desactiva Telnet"),
            TcpPortScanResult(80, "HTTP", true, 5L, PortRiskLevel.MEDIUM, "Usa HTTPS")
        )
        val routerEval = RealNetworkAuditEngine.evaluateRouterGatewayRisk("192.168.1.254", criticalPorts)
        assertEquals(RouterRiskRating.CRITICAL, routerEval.riskRating)
        assertEquals("http://192.168.1.254", routerEval.adminPanelUrl)

        val cert = SslCertificateInfo(
            subject = "cloudflare.com",
            issuer = "DigiCert",
            validFrom = "01/01/2026",
            validUntil = "01/01/2027",
            daysRemaining = 120L,
            isExpired = false,
            cipherSuite = "TLS_AES_256_GCM_SHA384"
        )
        val fullHeaders = mapOf(
            "strict-transport-security" to "max-age=31536000",
            "content-security-policy" to "default-src 'self'",
            "x-frame-options" to "DENY",
            "x-content-type-options" to "nosniff",
            "referrer-policy" to "strict-origin-when-cross-origin"
        )
        val webAudit = RealNetworkAuditEngine.evaluateWebHeadersAndScore("https://cloudflare.com", 200, cert, fullHeaders)
        assertEquals(100, webAudit.scorePercent)

        val checklist = RealNetworkAuditEngine.getHomeAuditChecklist()
        assertEquals(5, checklist.size)
    }

    @Test
    fun localVulnerableHttpServerHandlesSqliXssAndWeakAdminOnLoopback() = runBlocking {
        val server = LocalVulnerableHttpServer(port = 0)
        val boundPort = server.start().getOrThrow()
        assertTrue(boundPort > 0)
        try {
            val sqliResp = server.sendClientRequest(
                method = "POST",
                endpoint = "/login",
                formParams = mapOf("user" to "admin' OR '1'='1", "pass" to "x")
            ).getOrThrow()
            assertEquals(200, sqliResp.statusCode)
            assertEquals(LocalVulnerableHttpServer.CHALLENGE_SQLI, sqliResp.capturedChallengeId)
            assertEquals(LocalVulnerableHttpServer.FLAG_SQLI, sqliResp.flagFound)

            val xssResp = server.sendClientRequest(
                method = "GET",
                endpoint = "/search",
                formParams = mapOf("q" to "<script>alert(1)</script>")
            ).getOrThrow()
            assertEquals(200, xssResp.statusCode)
            assertEquals(LocalVulnerableHttpServer.CHALLENGE_XSS, xssResp.capturedChallengeId)
            assertEquals(LocalVulnerableHttpServer.FLAG_XSS, xssResp.flagFound)

            val adminResp = server.sendClientRequest(
                method = "POST",
                endpoint = "/admin",
                formParams = mapOf("user" to "admin", "pass" to "admin123")
            ).getOrThrow()
            assertEquals(200, adminResp.statusCode)
            assertEquals(LocalVulnerableHttpServer.CHALLENGE_ADMIN, adminResp.capturedChallengeId)
            assertEquals(LocalVulnerableHttpServer.FLAG_ADMIN, adminResp.flagFound)

            val robotsResp = server.sendClientRequest(
                method = "GET",
                endpoint = "/robots.txt"
            ).getOrThrow()
            assertEquals(200, robotsResp.statusCode)
            assertTrue(robotsResp.rawHtml.contains("/.env"))

            val envResp = server.sendClientRequest(
                method = "GET",
                endpoint = "/.env"
            ).getOrThrow()
            assertEquals(200, envResp.statusCode)
            assertEquals(LocalVulnerableHttpServer.CHALLENGE_FUZZER, envResp.capturedChallengeId)
            assertEquals(LocalVulnerableHttpServer.FLAG_FUZZER, envResp.flagFound)
        } finally {
            server.stop()
        }
    }

    @Test
    fun cyberChefJwtInspectorDetectsAlgNoneAndValidHs256() {
        // Header: {"alg":"none","typ":"JWT"}, Payload: {"sub":"user","role":"guest"}
        val insecureJwt = "eyJhbGciOiJub25lIiwidHlwIjoiSldUIn0.eyJzdWIiOiJ1c2VyIiwicm9sZSI6Imd1ZXN0In0."
        val insecureResult = CyberToolsEngine.inspectJwtToken(insecureJwt).getOrThrow()
        assertEquals("none", insecureResult.algorithm)
        assertTrue(insecureResult.hasWeakOrNoSignature)
        assertTrue(insecureResult.findings.any { it.contains("alg: none") })

        // Header: {"alg":"HS256","typ":"JWT"}, Payload: {"sub":"audit","exp":1799999999}
        val hs256Jwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhdWRpdCIsImV4cCI6MTc5OTk5OTk5OX0.c2lnbmF0dXJlX2RlbW8"
        val hs256Result = CyberToolsEngine.inspectJwtToken(hs256Jwt).getOrThrow()
        assertEquals("HS256", hs256Result.algorithm)
        assertFalse(hs256Result.hasWeakOrNoSignature)
        assertTrue(hs256Result.payloadJson.contains("audit"))
    }

    @Test
    fun redTeamPythonWorkshopAndOpsRepositoriesAreComplete() {
        val labs = RedTeamPythonLabsRepository.getLabs()
        assertEquals(4, labs.size)
        assertEquals(4, labs.map { it.id }.distinct().size)
        assertEquals(4, labs.map { it.expectedOutputMarker }.distinct().size)
        assertTrue(labs.all { it.starterCode.isNotBlank() && it.defenseLesson.isNotBlank() })

        val nodes = RedTeamOpsRepository.getAdGraphNodes()
        assertEquals(5, nodes.size)
        val steps = RedTeamOpsRepository.getAdAttackSteps()
        assertEquals(4, steps.size)
        assertTrue(steps.all { step -> step.options.any { it.isStealthy } && step.options.any { !it.isStealthy } })

        val flatBeacons = RedTeamOpsRepository.calculateBeaconIntervals(sleepSeconds = 30, jitterPercent = 0)
        assertEquals(8, flatBeacons.size)
        assertTrue(flatBeacons.all { it == 30.0f })

        val jitteredBeacons = RedTeamOpsRepository.calculateBeaconIntervals(sleepSeconds = 30, jitterPercent = 25)
        assertEquals(8, jitteredBeacons.size)
        assertTrue(jitteredBeacons.distinct().size > 1)

        assertEquals(3, RedTeamOpsRepository.getLinuxPersistenceCases().size)
        assertEquals(3, RedTeamOpsRepository.getWafEducationalCases().size)
        assertEquals(7, RedTeamOpsRepository.getMitreTacticMissions().size)
    }

    @Test
    fun fieldSwissKnifeBannerWolHttpAndKAnonymityWorkCorrectly() = runBlocking {
        // 1. Wake-on-LAN 102-byte magic packet verification
        val (macNorm, magic) = com.example.data.FieldSwissKnifeEngine.buildMagicPacket("aa-bb-cc-dd-ee-ff").getOrThrow()
        assertEquals("AA:BB:CC:DD:EE:FF", macNorm)
        assertEquals(102, magic.size)
        assertTrue((0 until 6).all { magic[it] == 0xFF.toByte() })
        assertEquals(0xAA.toByte(), magic[6])
        assertEquals(0xFF.toByte(), magic[11])
        assertTrue(com.example.data.FieldSwissKnifeEngine.buildMagicPacket("invalid-mac").isFailure)

        // 2. SHA-1 k-Anonymity calculation & HIBP suffix parser
        val sha1 = com.example.data.FieldSwissKnifeEngine.computeSha1Upper("123456")
        assertEquals("7C4A8D09CA3762AF61E59520943DC26494F8941B", sha1)
        val prefix5 = sha1.take(5)
        val suffix35 = sha1.substring(5)
        assertEquals("7C4A8", prefix5)
        val mockHibpBody = "00000000000000000000000000000000001:4\r\n$suffix35:29123456\r\n"
        assertEquals(
            29123456L,
            com.example.data.FieldSwissKnifeEngine.parsePwnedRangeResponse(suffix35, mockHibpBody)
        )
        assertEquals(
            0L,
            com.example.data.FieldSwissKnifeEngine.parsePwnedRangeResponse("FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF", mockHibpBody)
        )

        // 3. Banner formatting for SSH & HTTP
        val sshBanner = RealNetworkAuditEngine.formatBannerBytes(
            "SSH-2.0-OpenSSH_9.6p1 Ubuntu-3ubuntu13\r\n".toByteArray(),
            isHttpPort = false
        )
        assertTrue(sshBanner?.contains("OpenSSH_9.6p1") == true)

        // 4. Socket banner grabbing & Custom HTTP Client (GET / POST / OPTIONS) against loopback server
        val server = LocalVulnerableHttpServer(port = 0)
        val boundPort = server.start().getOrThrow()
        try {
            val grabbedBanner = RealNetworkAuditEngine.grabServiceBanner("127.0.0.1", boundPort)
            assertTrue(grabbedBanner?.contains("HTTP/1.1 200 OK") == true)
            assertTrue(grabbedBanner?.contains("CyberLab-Loopback-HTTP/1.0") == true)

            val optionsResp = com.example.data.FieldSwissKnifeEngine.executeHttpApiRequest(
                com.example.data.CustomHttpRequestSpec(
                    method = "OPTIONS",
                    url = "http://127.0.0.1:$boundPort/login",
                    userAgent = "CyberLabTestAgent/2.0",
                    authorization = "Bearer demo_token",
                    cookie = "sid=abc123"
                )
            ).getOrThrow()
            assertEquals(204, optionsResp.statusCode)
            val headersMap = optionsResp.responseHeaders.associate { it.first.lowercase() to it.second }
            assertTrue(headersMap["allow"]?.contains("OPTIONS") == true)
            assertEquals("CyberLabTestAgent/2.0", headersMap["x-received-user-agent"])
            assertEquals("true", headersMap["x-auth-header-detected"])
            assertEquals("true", headersMap["x-cookie-header-detected"])

            val postResp = com.example.data.FieldSwissKnifeEngine.executeHttpApiRequest(
                com.example.data.CustomHttpRequestSpec(
                    method = "POST",
                    url = "http://127.0.0.1:$boundPort/login",
                    body = "user=admin' OR '1'='1&pass=demo"
                )
            ).getOrThrow()
            assertEquals(200, postResp.statusCode)
            assertTrue(postResp.rawBody.contains(LocalVulnerableHttpServer.FLAG_SQLI))
        } finally {
            server.stop()
        }
    }

    @Test
    fun commandAnatomyEngineParsesTokensDiagnosesErrorsAndComputesProgressivePath() {
        val nmapBlocks = com.example.data.CommandAnatomyEngine.parseCommandAnatomy("nmap -sV 192.168.1.45")
        assertEquals(3, nmapBlocks.size)
        assertEquals(com.example.data.CommandTokenRole.TOOL, nmapBlocks[0].role)
        assertEquals(com.example.data.CommandTokenRole.FLAG, nmapBlocks[1].role)
        assertEquals(com.example.data.CommandTokenRole.TARGET, nmapBlocks[2].role)

        val termuxBlocks = com.example.data.CommandAnatomyEngine.parseCommandAnatomy("pkg install nmap -y")
        assertEquals(4, termuxBlocks.size)
        assertEquals(com.example.data.CommandTokenRole.TOOL, termuxBlocks[0].role)
        assertEquals(com.example.data.CommandTokenRole.FLAG, termuxBlocks[1].role)

        val upperDiag = com.example.data.CommandAnatomyEngine.diagnoseFailedCommand(
            enteredCommand = "NMAP 192.168.1.0/24",
            expectedCommand = "nmap 192.168.1.0/24"
        )
        assertTrue(upperDiag.headline.contains("mayúsculas", ignoreCase = true))
        assertEquals("nmap 192.168.1.0/24", upperDiag.suggestedCommand)

        val typoDiag = com.example.data.CommandAnatomyEngine.diagnoseFailedCommand(
            enteredCommand = "nmpa 192.168.1.0/24",
            expectedCommand = "nmap 192.168.1.0/24"
        )
        assertTrue(typoDiag.explanation.contains("nmap", ignoreCase = true))

        val modules = CyberCourseRepository.getModules()
        val firstStep = com.example.data.CommandAnatomyEngine.computeNextRecommendedStep(
            modules = modules,
            completedLessonIds = emptySet(),
            levelZeroCompleted = false,
            pentestSolvedCount = 0,
            realServerSolvedCount = 0,
            homeAuditChecklistCount = 0,
            redTeamPythonLabsCount = 0,
            hasEarnedDiploma = false
        )
        assertEquals(com.example.data.RecommendedDestination.LEVEL_ZERO, firstStep.destination)

        val lockedLevels = com.example.data.CommandAnatomyEngine.computeProgressiveLevels(
            freeExplorationMode = false,
            levelZeroCompleted = false,
            completedLessonsCount = 0,
            pentestSolvedCount = 0,
            solvedCtfCount = 0,
            level1Progress = 0f,
            level2Progress = 0f,
            level3Progress = 0f,
            level4Progress = 0f
        )
        assertTrue(lockedLevels[0].isUnlocked)
        assertFalse(lockedLevels[1].isUnlocked)
        assertFalse(lockedLevels[2].isUnlocked)
        assertFalse(lockedLevels[3].isUnlocked)

        val freeLevels = com.example.data.CommandAnatomyEngine.computeProgressiveLevels(
            freeExplorationMode = true,
            levelZeroCompleted = false,
            completedLessonsCount = 0,
            pentestSolvedCount = 0,
            solvedCtfCount = 0,
            level1Progress = 0f,
            level2Progress = 0f,
            level3Progress = 0f,
            level4Progress = 0f
        )
        assertTrue(freeLevels.all { it.isUnlocked })
    }

    @Test
    fun mobileAuditEngineScoresInstalledAppsAndValidatesSimulatedApkLab() {
        val riskyApp = com.example.data.MobileAuditEngine.evaluateAppRisk(
            appName = "Limpiador Sospechoso",
            packageName = "com.fake.cleaner",
            isSystemApp = false,
            grantedPermissions = setOf(
                "android.permission.READ_SMS",
                "android.permission.ACCESS_BACKGROUND_LOCATION"
            ),
            isAccessibilityActive = true
        )
        assertEquals(com.example.data.PrivacyExposureLevel.CRITICAL, riskyApp.riskLevel)
        assertEquals(3, riskyApp.grantedCriticalPermissions.size)

        val cleanApp = com.example.data.MobileAuditEngine.evaluateAppRisk(
            appName = "Calculadora Limpia",
            packageName = "com.clean.calc",
            isSystemApp = false,
            grantedPermissions = setOf("android.permission.INTERNET"),
            isAccessibilityActive = false
        )
        assertEquals(com.example.data.PrivacyExposureLevel.LOW, cleanApp.riskLevel)
        assertTrue(cleanApp.grantedCriticalPermissions.isEmpty())

        val report = com.example.data.MobileAuditEngine.summarizeAuditReport(listOf(cleanApp, riskyApp))
        assertEquals(2, report.userAppsCount)
        assertEquals(1, report.flaggedAppsCount)
        assertTrue(report.overallExposureScore >= 60)
        assertEquals("com.fake.cleaner", report.apps.first().packageName)

        val apkCase = com.example.data.MobileAuditEngine.getSimulatedApkCase()
        assertEquals(3, apkCase.questions.size)
        assertTrue(apkCase.manifestXml.contains("BIND_ACCESSIBILITY_SERVICE"))
        assertTrue(apkCase.sourceCodeSnippet.contains("raw_password"))
        assertTrue(apkCase.questions.all { it.correctIndex in it.options.indices && it.remediationCode.isNotBlank() })
    }

    @Test
    fun termuxBridgeFormatsBashPythonAndSetupCommandCorrectly() {
        val bashArg = com.example.data.TermuxBridge.buildBashArgument("nmap -sV 192.168.1.1")
        assertTrue(bashArg.startsWith("nmap -sV 192.168.1.1;"))
        assertTrue(bashArg.contains("read -p 'Presiona Enter para volver...'"))

        val sampleScript = "print('hola cyberlab ñáéíóú')"
        val pythonCmd = com.example.data.TermuxBridge.buildPythonTermuxCommand(sampleScript)
        assertTrue(pythonCmd.contains("mkdir -p ~/cyberlab_scripts"))
        assertTrue(pythonCmd.contains("base64 -d > ~/cyberlab_scripts/script_actual.py"))
        assertTrue(pythonCmd.endsWith("python3 ~/cyberlab_scripts/script_actual.py"))

        val encoded = com.example.data.TermuxBridge.encodeBase64Utf8(sampleScript)
        assertEquals(sampleScript, com.example.data.TermuxBridge.decodeBase64Utf8(encoded))

        assertEquals(
            "com.termux.permission.RUN_COMMAND",
            com.example.data.TermuxBridge.TERMUX_RUN_COMMAND_PERMISSION
        )
        assertTrue(
            com.example.data.TermuxBridge.SETUP_EXTERNAL_APPS_COMMAND.contains("allow-external-apps = true")
        )
        assertTrue(
            com.example.data.TermuxBridge.SETUP_EXTERNAL_APPS_COMMAND.contains("termux-reload-settings")
        )
    }

    @Test
    fun pythonWorkshopCodecTemplatesAndGeminiParserWorkCorrectly() {
        val allTemplates = CyberCourseRepository.getAllPythonWorkshopTemplates()
        assertEquals(12, allTemplates.size)
        assertEquals(5, allTemplates.count { it.isTermuxRecommended })
        assertTrue(allTemplates.any { it.fileName == "analizador_logs_ssh.py" })
        assertTrue(allTemplates.any { it.fileName == "monitor_integridad_sha256.py" })

        val scripts = listOf(
            com.example.model.SavedPythonScript(
                id = "s1",
                title = "auditor_ssl.py",
                code = "# Comentario ético\nprint('ok|piped')\n",
                updatedAtMs = 2000L
            ),
            com.example.model.SavedPythonScript(
                id = "s2",
                title = "logs_ssh.py",
                code = "import re\nprint('listo')",
                updatedAtMs = 1000L
            )
        )
        val encoded = com.example.data.SavedPythonScriptCodec.encodeList(scripts)
        val decoded = com.example.data.SavedPythonScriptCodec.decodeList(encoded)
        assertEquals(2, decoded.size)
        assertEquals("auditor_ssl.py", decoded[0].title)
        assertEquals("# Comentario ético\nprint('ok|piped')\n", decoded[0].code)
        assertEquals("logs_ssh.py", decoded[1].title)

        val extracted = com.example.ai.GeminiScriptGenerator.extractPythonCodeFromMarkdown(
            "Aquí tienes:\n```python\nprint('seguro')\n```\n"
        )
        assertEquals("print('seguro')", extracted)

        val suggested = com.example.ai.GeminiScriptGenerator.suggestScriptFileName(
            "Crea un script para auditar cabeceras HTTPS"
        )
        assertTrue(suggested.endsWith(".py"))
        assertTrue(suggested.contains("auditar"))
    }

    @Test
    fun pedagogySpacedRepetitionStreakWriteupCodecsAndSocraticHintsWork() {
        // 1. Daily study streak computation
        val activeDates = setOf("2026-12-16", "2026-12-17", "2026-12-18")
        val streakToday = com.example.data.PedagogyEngine.computeStudyStreak(
            activeDates = activeDates,
            savedBestStreak = 2,
            todayKey = "2026-12-18"
        )
        assertEquals(3, streakToday.currentStreakDays)
        assertEquals(3, streakToday.bestStreakDays)
        assertTrue(streakToday.studiedToday)

        // Preserves streak if studied yesterday but not yet today
        val streakYesterday = com.example.data.PedagogyEngine.computeStudyStreak(
            activeDates = setOf("2026-12-16", "2026-12-17"),
            savedBestStreak = 5,
            todayKey = "2026-12-18"
        )
        assertEquals(2, streakYesterday.currentStreakDays)
        assertEquals(5, streakYesterday.bestStreakDays)
        assertFalse(streakYesterday.studiedToday)

        // Broken streak if 2+ days missed
        val broken = com.example.data.PedagogyEngine.computeStudyStreak(
            activeDates = setOf("2026-12-15"),
            savedBestStreak = 4,
            todayKey = "2026-12-18"
        )
        assertEquals(0, broken.currentStreakDays)
        assertEquals(4, broken.bestStreakDays)

        // 2. Spaced repetition review scheduling & mastery at streak 3
        val now = 1_700_000_000_000L
        var wp = com.example.data.PedagogyEngine.inferWeakPointFromTerminalCommand("NMAP -sv 192.168.1.1")
        assertEquals("wp_cmd_nmap", wp.id)
        assertFalse(wp.isMastered)

        wp = com.example.data.PedagogyEngine.applyReviewOutcome(wp, remembered = true, nowMs = now)
        assertEquals(1, wp.masteryStreak)
        assertFalse(wp.isMastered)

        wp = com.example.data.PedagogyEngine.applyReviewOutcome(wp, remembered = true, nowMs = now)
        assertEquals(2, wp.masteryStreak)
        assertFalse(wp.isMastered)

        wp = com.example.data.PedagogyEngine.applyReviewOutcome(wp, remembered = true, nowMs = now)
        assertEquals(3, wp.masteryStreak)
        assertTrue(wp.isMastered)

        val missedAgain = com.example.data.PedagogyEngine.applyReviewOutcome(wp, remembered = false, nowMs = now)
        assertEquals(0, missedAgain.masteryStreak)
        assertFalse(missedAgain.isMastered)
        assertEquals(2, missedAgain.mistakeCount)

        // Deck prioritizes user mistakes and fills to 6 cards
        val deck = com.example.data.PedagogyEngine.buildTwoMinuteReviewDeck(
            savedWeakPoints = listOf(missedAgain),
            nowMs = now,
            maxCards = 6
        )
        assertEquals(6, deck.size)
        assertEquals("wp_cmd_nmap", deck.first().id)

        // 3. Pure-Kotlin Base64 codecs preserve UTF-8 accents and pipe chars
        val encodedWp = com.example.data.PedagogyEngine.encodeWeakPoints(listOf(missedAgain))
        val decodedWp = com.example.data.PedagogyEngine.decodeWeakPoints(encodedWp)
        assertEquals(1, decodedWp.size)
        assertEquals(missedAgain.topic, decodedWp.first().topic)
        assertEquals(missedAgain.expectedAnswer, decodedWp.first().expectedAnswer)

        val writeup = com.example.data.RedTeamWriteup(
            id = "wu_1",
            labTitle = "Auditoría Puerto 23 | Router",
            category = "Laboratorio Real",
            findingsNote = "Detecté Telnet abierto en 192.168.1.1 (texto plano).",
            defenseTakeaway = "Desactivar Telnet y usar SSH en red local.",
            createdAtMs = now
        )
        val decodedWu = com.example.data.PedagogyEngine.decodeWriteups(
            com.example.data.PedagogyEngine.encodeWriteups(listOf(writeup))
        )
        assertEquals(1, decodedWu.size)
        assertEquals(writeup.labTitle, decodedWu.first().labTitle)
        assertEquals(writeup.defenseTakeaway, decodedWu.first().defenseTakeaway)

        // 4. Socratic Tutor 3-level progressive hints (offline/no-key fallback)
        val linuxCtx = com.example.ai.SocraticChallengeContext(
            challengeId = "linux_test",
            domain = "Linux",
            title = "Escaneo de red",
            goal = "Descubrir equipos en 192.168.1.0/24"
        )
        val h1 = com.example.ai.SocraticTutorAi.buildLocalFallbackHint(linuxCtx, 1)
        val h2 = com.example.ai.SocraticTutorAi.buildLocalFallbackHint(linuxCtx, 2)
        val h3 = com.example.ai.SocraticTutorAi.buildLocalFallbackHint(linuxCtx, 3)
        assertTrue(h1.contains("Nivel 1"))
        assertTrue(h2.contains("Nivel 2"))
        assertTrue(h3.contains("Nivel 3"))
        assertFalse(h1 == h2)
        assertFalse(h2 == h3)

        val noKeyResult = runBlocking {
            com.example.ai.SocraticTutorAi.requestSocraticHint(
                apiKey = "",
                context = linuxCtx,
                hintLevel = 1
            )
        }
        assertFalse(noKeyResult.usedGeminiApi)
        assertEquals(1, noKeyResult.level)
        assertEquals(h1, noKeyResult.hintText)
    }
}
