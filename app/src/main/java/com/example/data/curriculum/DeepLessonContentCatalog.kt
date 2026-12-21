package com.example.data.curriculum

import com.example.model.CourseModule
import com.example.model.LessonDeepStudyContent

/**
 * Orquestador central del contenido técnico profundo (4 bloques ampliados)
 * para las 48 lecciones de los 10 módulos de CyberLab AI.
 */
object DeepLessonContentCatalog {

    private val entriesByLessonId: Map<String, LessonDeepStudyContent> by lazy {
        buildMap {
            putAll(DeepStudyModules1To2.getEntries())
            putAll(DeepStudyModules3To4.getEntries())
            putAll(DeepStudyModules5To6.getEntries())
            putAll(DeepStudyModules7To8.getEntries())
            putAll(DeepStudyModule9.getEntries())
            putAll(DeepStudyModule10.getEntries())
        }
    }

    fun getForLesson(lessonId: String): LessonDeepStudyContent? = entriesByLessonId[lessonId]

    fun enrichModules(modules: List<CourseModule>): List<CourseModule> =
        modules.map { module ->
            module.copy(
                lessons = module.lessons.map { lesson ->
                    val deep = entriesByLessonId[lesson.id]
                    if (deep != null) lesson.copy(deepStudy = deep) else lesson
                }
            )
        }
}
