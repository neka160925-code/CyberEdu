package com.example.data

import com.example.model.RouterLabState
import java.security.MessageDigest

/**
 * Simulated defensive virtual filesystem, Python script outputs, and diagnostic
 * handlers supporting all 9 modules of CyberLab AI multi-phase labs.
 */
internal object SimulatedTerminalLabFiles {

    fun buildVirtualFiles(labState: RouterLabState): Map<String, String> = mapOf(
        "auth.log" to """
            2026-12-05 10:01:02 sshd[412]: Accepted key for estudiante from 192.168.1.10
            2026-12-05 10:02:11 httpd[80]: FAIL login admin from 192.168.1.88
            2026-12-05 10:02:13 httpd[80]: FAIL login root from 192.168.1.88
            2026-12-05 10:02:15 httpd[80]: FAIL login admin from 192.168.1.88
            2026-12-05 10:04:00 sshd[419]: Accepted key for ana from 192.168.1.15
        """.trimIndent(),
        "router_config.cfg" to """
            ssid=${labState.ssid}
            gateway=${labState.gatewayIp}
            encryption=${labState.encryption.name}
            wps=${labState.wpsEnabled}
            firewall_spi=${labState.firewallEnabled}
            remote_wan_8080=${labState.remoteWanEnabled}
        """.trimIndent(),
        "notas_auditoria.txt" to "Objetivo autorizado: 192.168.1.0/24 (CasaLab_WiFi). Verificar puertos 23, 8080 y 4444.",
        "sshd_config" to """
            # Configuración OpenSSH (CasaLab)
            Port 22
            Protocol 2
            PermitRootLogin no
            PasswordAuthentication yes
            PubkeyAuthentication yes
            MaxAuthTries 3
        """.trimIndent(),
        "mfa_policy.conf" to """
            # Política de Autenticación Multifactor (MFA)
            RequireFido2ForAdmin=true
            TotpBackupEnabled=true
            PasswordAuthentication=yes
            SessionTimeoutMinutes=15
        """.trimIndent(),
        "firmware_info.txt" to """
            Device: Generic IoT Cam (192.168.1.45)
            CurrentVersion: 1.4.2-legacy
            TargetPatch: 2.1.0-hardened (Deshabilita telnetd y fuerza TLS 1.3)
        """.trimIndent(),
        "correo_muestra.eml" to """
            From: "Soporte TI" <soporte@cyberlab.edu>
            Return-Path: <alertas@soporte-verificacion-externa.example>
            Received: from mail-ext.example (203.0.113.45) by mx.cyberlab.edu
            Subject: Verificación urgente de cuenta corporativa
            Authentication-Results: mx.cyberlab.edu; spf=fail; dkim=none; dmarc=fail (p=reject)
            Body: Enlace detectado -> http://portal.local/verificacion
        """.trimIndent(),
        "cert_portal.pem" to """
            -----BEGIN CERTIFICATE-----
            Subject: CN=portal.local, O=CasaLab Defensa, C=ES
            Issuer: CN=CasaLab Internal Root CA
            Validity: 2026-01-01 to 2027-01-01 | Signature: sha256WithRSAEncryption
            -----END CERTIFICATE-----
        """.trimIndent(),
        "web_headers.conf" to """
            # Perfil de Cabeceras de Seguridad Web
            Strict-Transport-Security: max-age=31536000; includeSubDomains
            Content-Security-Policy: default-src 'self'; script-src 'self'
            X-Frame-Options: DENY
            X-Content-Type-Options: nosniff
            Set-Cookie: session_id=demo; HttpOnly; Secure; SameSite=Strict
        """.trimIndent(),
        "nginx_sec.conf" to """
            server {
                listen 443 ssl http2;
                server_name portal.local;
                add_header Content-Security-Policy "default-src 'self'; object-src 'none'" always;
                add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
                add_header X-Frame-Options "DENY" always;
            }
        """.trimIndent(),
        "db_query.py" to """
            # Auditoría defensiva de consultas parametrizadas (Prepared Statements)
            def buscar_usuario_seguro(cursor, nombre_usuario):
                sql = "SELECT id, rol FROM usuarios WHERE usuario = ?"
                cursor.execute(sql, (nombre_usuario,))
                return cursor.fetchall()

            print("[OK] Consulta parametrizada ejecutada: entrada tratada como dato literal.")
        """.trimIndent(),
        "ioc_feed.txt" to """
            # Feed local de Indicadores de Compromiso (IOCs)
            192.168.1.88 | Dispositivo no reconocido en LAN | Puerto 4444
            203.0.113.45 | Origen correo con SPF fail
        """.trimIndent(),
        "app_manifest.xml" to """
            <manifest package="com.demo.rastreador">
                <uses-permission android:name="android.permission.INTERNET" />
                <uses-permission android:name="android.permission.BIND_ACCESSIBILITY_SERVICE" />
                <uses-permission android:name="android.permission.READ_SMS" />
            </manifest>
        """.trimIndent(),
        "shared_prefs_audit.xml" to """
            <!-- Auditoría OWASP M9 -->
            <map>
                <boolean name="allowBackup" value="true" />
                <string name="session_token">tok_demo_sin_cifrar_migrar_a_keystore</string>
            </map>
        """.trimIndent(),
        "network_security_config.xml" to """
            <network-security-config>
                <base-config cleartextTrafficPermitted="false" />
                <domain-config>
                    <domain includeSubdomains="true">portal.local</domain>
                    <pin-set expiration="2027-01-01">
                        <pin digest="SHA-256">47DEQpj8HBSa+/TImW+5JCeuQeRkm5NMpJWZG3hSuFU=</pin>
                    </pin-set>
                </domain-config>
            </network-security-config>
        """.trimIndent(),
        "parse_ips.py" to """
            # Extractor defensivo de IPs desde auth.log
            with open("auth.log") as f:
                for line in f:
                    if "from " in line:
                        print("IP detectada:", line.split("from ")[1].strip())
        """.trimIndent(),
        "filter_iocs.py" to """
            # Clasificador de eventos FAIL por dirección IP
            print("[ALERTA] 192.168.1.88 -> 3 eventos FAIL (Recomendación: bloquear en UFW)")
        """.trimIndent(),
        "audit_ports.py" to """
            # Auditor de puertos críticos en CasaLab_WiFi
            puertos_criticos = {23: "Telnet", 8080: "Admin WAN", 4444: "Servicio no reconocido"}
            for p, desc in puertos_criticos.items():
                print(f"[REVISAR] Puerto {p}/tcp -> {desc}")
        """.trimIndent(),
        "check_pass.py" to """
            # Verificador de robustez de contraseñas
            print("[CRÍTICO] admin -> 23.5 bits (Cambiar de inmediato con passwd)")
            print("[SEGURO]  CasaLab#Defensa2026 -> 114.2 bits")
        """.trimIndent(),
        "gen_report.py" to """
            # Generador de reporte ejecutivo de auditoría
            print("Reporte generado en reporte_auditoria.txt (3 hallazgos priorizados).")
        """.trimIndent(),
        "log_parser.py" to """
            # Parser estructurado Blue Team para auth.log
            print("[PARSED] 2026-12-05 | httpd | FAIL | 192.168.1.88 (3 eventos)")
            print("[PARSED] 2026-12-05 | sshd  | OK   | 192.168.1.10, 192.168.1.15")
        """.trimIndent(),
        "bruteforce_detector.py" to """
            # Detector de umbral de intentos fallidos (>= 3)
            print("[ALERTA UMBRAL] 192.168.1.88 superó 3 intentos FAIL -> Aplicar ufw deny from 192.168.1.88")
        """.trimIndent(),
        "fim_baseline.py" to """
            # Monitor de Integridad de Archivos (FIM SHA-256)
            print("[FIM OK] router_config.cfg -> Huella verificada contra línea base")
            print("[FIM OK] sshd_config       -> Huella verificada contra línea base")
        """.trimIndent(),
        "ioc_correlator.py" to """
            # Correlacionador de IOCs (ioc_feed.txt vs auth.log)
            print("[COINCIDENCIA IOC] 192.168.1.88 hallada en auth.log y ioc_feed.txt -> Contener en firewall")
        """.trimIndent(),
        "playbook_soc.py" to """
            # Playbook automatizado Blue Team (Triage -> Contención -> Reporte)
            print("[1/3] Triage completado: 1 IP anómala (192.168.1.88)")
            print("[2/3] Contención recomendada: ufw deny from 192.168.1.88")
            print("[3/3] Reporte exportado a reporte_auditoria.txt")
        """.trimIndent(),
        "reporte_auditoria.txt" to """
            === REPORTE DE AUDITORÍA DEFENSIVA CASALAB ===
            Red auditada: 192.168.1.0/24
            Hallazgos clave:
              1. Puerto 8080 WAN en 192.168.1.254 -> Cerrar con UFW
              2. Puerto 23 Telnet en 192.168.1.45 -> Deshabilitar telnetd
              3. Origen 192.168.1.88 (3 FAIL en auth.log) -> Bloquear
        """.trimIndent()
    )

    fun runPythonScript(scriptName: String): TerminalCommandResult {
        val clean = scriptName.substringAfterLast('/').lowercase()
        val output = when (clean) {
            "parse_ips.py" -> """
                Ejecutando parse_ips.py...
                IPs detectadas en auth.log:
                  - 192.168.1.10 (Accepted)
                  - 192.168.1.88 (FAIL x3) [ANÓMALA]
                  - 192.168.1.15 (Accepted)
            """.trimIndent()
            "filter_iocs.py" -> """
                Ejecutando filter_iocs.py...
                [ALERTA] 192.168.1.88 -> 3 intentos fallidos detectados (umbral >= 3).
                Acción sugerida: ufw deny from 192.168.1.88
            """.trimIndent()
            "audit_ports.py" -> """
                Ejecutando audit_ports.py...
                [CRÍTICO] 192.168.1.45:23   -> telnetd (texto plano)
                [ALERTA]  192.168.1.254:8080 -> Admin WAN expuesta
                [SEGURO]  192.168.1.10:22   -> OpenSSH 8.9
            """.trimIndent()
            "check_pass.py" -> """
                Ejecutando check_pass.py...
                admin               => 23.5 bits -> DÉBIL (Cambiar con passwd admin)
                CasaLab#Defensa2026 => 114.2 bits -> FUERTE
            """.trimIndent()
            "gen_report.py" -> """
                Ejecutando gen_report.py...
                [OK] Reporte consolidado generado en reporte_auditoria.txt
                Siguiente paso: verifica su integridad con sha256sum reporte_auditoria.txt
            """.trimIndent()
            "db_query.py" -> """
                Ejecutando pruebas unitarias defensivas de db_query.py...
                [OK] Prepared Statement (SELECT ... WHERE usuario = ?): entrada tratada como dato literal.
                [OK] 0 alteraciones de estructura SQL permitidas.
            """.trimIndent()
            "log_parser.py" -> """
                Ejecutando log_parser.py...
                [OK] 5 registros normalizados desde auth.log:
                  192.168.1.10 | sshd  | Accepted (1)
                  192.168.1.88 | httpd | FAIL (3)
                  192.168.1.15 | sshd  | Accepted (1)
            """.trimIndent()
            "bruteforce_detector.py" -> """
                Ejecutando bruteforce_detector.py...
                [ALERTA UMBRAL] 192.168.1.88 registró 3 eventos FAIL consecutivos.
                Acción defensiva recomendada: ufw deny from 192.168.1.88
            """.trimIndent()
            "fim_baseline.py" -> """
                Ejecutando fim_baseline.py...
                [ÍNTEGRO] router_config.cfg -> SHA-256 coincide con línea base.
                [ÍNTEGRO] sshd_config       -> SHA-256 coincide con línea base.
            """.trimIndent()
            "ioc_correlator.py" -> """
                Ejecutando ioc_correlator.py...
                [COINCIDENCIA IOC] 192.168.1.88 aparece en ioc_feed.txt y auth.log (3 eventos).
                Recomendación: bloquear origen con ufw deny from 192.168.1.88
            """.trimIndent()
            "playbook_soc.py" -> """
                Ejecutando playbook_soc.py...
                [1/3] Triage completado: 1 origen anómalo (192.168.1.88)
                [2/3] Plan de contención generado (ufw deny from 192.168.1.88)
                [3/3] Reporte ejecutivo guardado en reporte_auditoria.txt
            """.trimIndent()
            else -> return TerminalCommandResult(
                "python3: no se encontró el script '$scriptName'. Usa 'ls' para ver scripts del laboratorio.",
                isError = true
            )
        }
        return TerminalCommandResult(output)
    }

    fun sha256Hex(content: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(content.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
