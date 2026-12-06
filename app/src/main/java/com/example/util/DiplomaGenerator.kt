package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object DiplomaGenerator {

    fun createAndShareDiploma(
        context: Context,
        studentName: String,
        folio: String,
        scorePercent: Int,
        dateLabel: String
    ) {
        val bitmap = renderDiplomaBitmap(
            studentName = studentName,
            folio = folio,
            scorePercent = scorePercent,
            dateLabel = dateLabel
        )
        val dir = File(context.cacheDir, "certificates").apply { mkdirs() }
        val file = File(dir, "diploma_cyberlab_$folio.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "¡Completé el programa de Ciberseguridad y Hacking Ético en CyberLab AI con $scorePercent%! Folio: $folio"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, "Compartir Diploma CyberLab AI")
        )
    }

    private fun renderDiplomaBitmap(
        studentName: String,
        folio: String,
        scorePercent: Int,
        dateLabel: String
    ): Bitmap {
        val width = 1600
        val height = 1000
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Dark Cyber Pitch background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#0A0F14"),
                    Color.parseColor("#111A24"),
                    Color.parseColor("#0A0F14")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Outer Neon Border
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                0f, 0f, width.toFloat(), 0f,
                Color.parseColor("#00E676"),
                Color.parseColor("#00B0FF"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 28f, 28f, outerBorderPaint)

        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#253545")
        }
        canvas.drawRoundRect(RectF(58f, 58f, width - 58f, height - 58f), 20f, 20f, innerBorderPaint)

        val centerX = width / 2f

        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00B0FF")
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("CYBERLAB AI · ACADEMIA DE CIBERSEGURIDAD ÉTICA", centerX, 150f, tagPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EBF2F7")
            textSize = 68f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("DIPLOMA DIGITAL", centerX, 240f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9FB0BF")
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("Se otorga el presente certificado de aprobación ética a:", centerX, 330f, subPaint)

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E676")
            textSize = 74f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(studentName.uppercase(), centerX, 450f, namePaint)

        // Underline under student name
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00B0FF")
            strokeWidth = 3f
        }
        canvas.drawLine(320f, 480f, width - 320f, 480f, linePaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EBF2F7")
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(
            "Por completar los 8 módulos formativos, prácticas de laboratorio",
            centerX, 565f, bodyPaint
        )
        canvas.drawText(
            "en red simulada, Python defensivo y aprobar el Examen Práctico Final.",
            centerX, 615f, bodyPaint
        )

        val scoreBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2E20")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(560f, 675f, 1040f, 755f), 18f, 18f, scoreBoxPaint)
        val scoreBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E676")
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(RectF(560f, 675f, 1040f, 755f), 18f, 18f, scoreBorder)

        val scoreTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E676")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("CALIFICACIÓN FINAL: $scorePercent%", centerX, 728f, scoreTextPaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9FB0BF")
            textSize = 26f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        metaPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("FOLIO ÚNICO: $folio", 120f, 885f, metaPaint)

        metaPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("FECHA DE EMISIÓN: $dateLabel", width - 120f, 885f, metaPaint)

        return bitmap
    }
}
