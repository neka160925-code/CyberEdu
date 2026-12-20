package com.example.data.curriculum

import com.example.model.CourseModule
import com.example.model.LabPhaseStep
import com.example.model.LabValidationRule
import com.example.model.PracticeTarget

data class MultiPhaseLabSpec(
    val lessonId: String,
    val missionSummary: String,
    val completionFlag: String,
    val phases: List<LabPhaseStep>
)

/**
 * Central registry that upgrades 100% of CyberLab AI courses, modules, and lessons
 * from single-command practices into 3-4 chained phase labs
 * (Reconocimiento -> Análisis/Auditoría -> Diagnóstico/Prueba Ética -> Mitigación Blue Team + FLAG).
 */
object MultiPhaseLabsCatalog {

    private val specsByLessonId: Map<String, MultiPhaseLabSpec> by lazy {
        (MultiPhaseLabsM1ToM3.getSpecs() +
            MultiPhaseLabsM4ToM6.getSpecs() +
            MultiPhaseLabsM7ToM9.getSpecs() +
            MultiPhaseLabsM10WebOwasp.getSpecs())
            .associateBy { it.lessonId }
    }

    fun getSpec(lessonId: String): MultiPhaseLabSpec? = specsByLessonId[lessonId]

    fun getAllSpecs(): Map<String, MultiPhaseLabSpec> = specsByLessonId

    fun enrichModules(rawModules: List<CourseModule>): List<CourseModule> =
        rawModules.map { module ->
            module.copy(
                lessons = module.lessons.map { lesson ->
                    val spec = specsByLessonId[lesson.id]
                    if (spec == null) {
                        lesson
                    } else {
                        val originalPythonSnippet = if (lesson.practice.targetTab == PracticeTarget.PYTHON) {
                            lesson.practice.payload
                        } else {
                            null
                        }
                        val firstPhase = spec.phases.first()
                        lesson.copy(
                            practice = lesson.practice.copy(
                                label = "Iniciar Misión (${spec.phases.size} Fases)",
                                targetTab = PracticeTarget.TERMINAL,
                                payload = firstPhase.referenceCommand,
                                objective = spec.missionSummary,
                                validationRule = LabValidationRule(
                                    expectedKeywordsInOutput = listOf(spec.completionFlag),
                                    requiredInputFragment = null,
                                    successMessage = "¡Misión completada (${spec.phases.size}/${spec.phases.size} fases)! Bandera capturada: ${spec.completionFlag}"
                                ),
                                phases = spec.phases,
                                completionFlag = spec.completionFlag,
                                optionalPythonSnippet = originalPythonSnippet
                            )
                        )
                    }
                }
            )
        }
}
