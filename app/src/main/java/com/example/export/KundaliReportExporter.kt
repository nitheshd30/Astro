package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.astrology.FullKundaliChart
import java.io.File
import java.io.FileOutputStream

object KundaliReportExporter {

    fun generateKundaliTextReport(chart: FullKundaliChart): String {
        val sb = StringBuilder()
        sb.append("✨ VEDIC KUNDALI & BIRTH CHART REPORT ✨\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("👤 Name: ${chart.name}\n")
        sb.append("📅 Birth Details: ${chart.birthDetailsFormatted}\n")
        sb.append("🌟 Ascendant (Lagna): ${chart.ascendant.englishName} (${chart.ascendant.sanskritName})\n")
        sb.append("🌙 Moon Rashi: ${chart.moonRashi.englishName} (${chart.moonRashi.sanskritName})\n")
        sb.append("☀️ Sun Sign: ${chart.sunSign.englishName}\n")
        sb.append("✨ Nakshatra: ${chart.nakshatra} (Pada ${chart.nakshatraPada})\n")
        sb.append("🪐 Nakshatra Lord: ${chart.nakshatraLord.nameSa}\n\n")

        sb.append("🧬 KUNDALI ATTRIBUTES:\n")
        sb.append(" • Nadi: ${chart.details.nadi}\n")
        sb.append(" • Gana: ${chart.details.gana}\n")
        sb.append(" • Yoni: ${chart.details.yoni}\n")
        sb.append(" • Varna: ${chart.details.varna}\n")
        sb.append(" • Vashya: ${chart.details.vashya}\n")
        sb.append(" • Tatva (Element): ${chart.details.tatva}\n\n")

        sb.append("🌟 LUCKY ELEMENTS & DEITIES:\n")
        sb.append(" • Lucky Days: ${chart.details.luckyDays}\n")
        sb.append(" • Lucky Numbers: ${chart.details.luckyNumbers}\n")
        sb.append(" • Lucky Colors: ${chart.details.luckyColors}\n")
        sb.append(" • Lucky Metal: ${chart.details.luckyMetal}\n")
        sb.append(" • Lucky Gemstone: ${chart.details.luckyGemstone}\n")
        sb.append(" • Lucky Direction: ${chart.details.luckyDirection}\n")
        sb.append(" • Ishta Devata: ${chart.details.ishtaDevata}\n\n")

        sb.append("📊 PLANETARY POSITIONS:\n")
        chart.planetPositions.forEach { p ->
            sb.append(" • ${p.planet.nameSa} (${p.planet.nameEn}): House ${p.houseNumber} | ${p.rashi.englishName} (${String.format("%.1f", p.degree)}°)\n")
        }

        sb.append("\n⏳ VIMSHOTTARI DASHA:\n")
        sb.append(" • Current Mahadasha: ${chart.currentMahadasha.planet.nameSa} (${chart.currentMahadasha.startDate} - ${chart.currentMahadasha.endDate})\n")
        sb.append(" • Current Antardasha: ${chart.currentAntardasha}\n\n")

        sb.append("⚠️ DOSHA ANALYSIS:\n")
        sb.append(" • Manglik Dosha: ${if (chart.doshaReport.hasManglikDosha) "Present (${chart.doshaReport.manglikSeverity})" else "None"}\n")
        sb.append(" • Kaal Sarp Yog: ${if (chart.doshaReport.hasKaalSarpDosha) "Present (${chart.doshaReport.kaalSarpType})" else "None"}\n")
        sb.append(" • Sade Sati Phase: ${chart.doshaReport.sadeSatiPhase}\n\n")

        sb.append("🔮 ASTROLOGICAL OUTLOOK:\n")
        sb.append(" • Personality: ${chart.personalityOverview}\n")
        sb.append(" • Career: ${chart.careerOutlook}\n")
        sb.append(" • Marriage: ${chart.loveMarriageOutlook}\n")
        sb.append(" • Wealth: ${chart.wealthOutlook}\n\n")

        sb.append("✨ VEDIC REMEDIES:\n")
        chart.doshaReport.remedies.forEach { r ->
            sb.append(" • $r\n")
        }

        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Generated with AstroKundali AI App 🌌")
        return sb.toString()
    }

    fun generateKundaliImageReport(context: Context, chart: FullKundaliChart): File? {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        val bgPaint = Paint().apply {
            color = Color.parseColor("#0B0E20")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Header Card
        val cardPaint = Paint().apply {
            color = Color.parseColor("#171B38")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(40f, 40f, (width - 40).toFloat(), 340f, 24f, 24f, cardPaint)

        // Header Title
        val titlePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 52f
            isFakeBoldText = true
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText("AstroKundali Birth Chart", 80f, 120f, titlePaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = 34f
        }
        val goldPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 34f
            isFakeBoldText = true
        }

        canvas.drawText("Name: ${chart.name}", 80f, 180f, textPaint)
        canvas.drawText("Birth Details: ${chart.birthDetailsFormatted}", 80f, 230f, textPaint)
        canvas.drawText("Lagna: ${chart.ascendant.englishName}  |  Moon: ${chart.moonRashi.englishName}  |  Nakshatra: ${chart.nakshatra}", 80f, 280f, goldPaint)

        // Draw North Indian Kundali Diamond Chart in Image
        val chartTop = 380f
        val chartSize = 680f
        val chartLeft = (width - chartSize) / 2f
        val chartRight = chartLeft + chartSize
        val chartBottom = chartTop + chartSize

        val linePaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            strokeWidth = 5f
            style = Paint.Style.STROKE
        }
        val chartBgPaint = Paint().apply {
            color = Color.parseColor("#121633")
            style = Paint.Style.FILL
        }

        canvas.drawRect(chartLeft, chartTop, chartRight, chartBottom, chartBgPaint)
        canvas.drawRect(chartLeft, chartTop, chartRight, chartBottom, linePaint)

        // Inner Diamond
        val midX = chartLeft + chartSize / 2f
        val midY = chartTop + chartSize / 2f
        canvas.drawLine(midX, chartTop, chartRight, midY, linePaint)
        canvas.drawLine(chartRight, midY, midX, chartBottom, linePaint)
        canvas.drawLine(midX, chartBottom, chartLeft, midY, linePaint)
        canvas.drawLine(chartLeft, midY, midX, chartTop, linePaint)

        // Diagonals
        canvas.drawLine(chartLeft, chartTop, chartRight, chartBottom, linePaint)
        canvas.drawLine(chartRight, chartTop, chartLeft, chartBottom, linePaint)

        // Draw House numbers & Planet badges inside chart
        val planetTextPaint = Paint().apply {
            color = Color.parseColor("#FFEA00")
            textSize = 28f
            isFakeBoldText = true
        }
        canvas.drawText("H1 (${chart.houseSignMap[1]?.sanskritName})", midX - 80f, chartTop + 90f, planetTextPaint)

        var houseOffset = 1100f
        canvas.drawRoundRect(40f, houseOffset, (width - 40).toFloat(), houseOffset + 420f, 24f, 24f, cardPaint)

        val sectionPaint = Paint().apply {
            color = Color.parseColor("#A855F7")
            textSize = 40f
            isFakeBoldText = true
        }
        canvas.drawText("Planetary Positions & Dasha", 80f, houseOffset + 60f, sectionPaint)

        var pY = houseOffset + 120f
        chart.planetPositions.take(6).forEach { p ->
            canvas.drawText("${p.planet.nameSa} (${p.planet.nameEn}): House ${p.houseNumber} in ${p.rashi.englishName}", 80f, pY, textPaint)
            pY += 45f
        }

        val footerY = 1820f
        canvas.drawText("Generated by AstroKundali AI • Personal Vedic Astrology Report", 80f, footerY, goldPaint)

        return try {
            val cacheDir = File(context.cacheDir, "reports")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "Kundali_${chart.name.replace(" ", "_")}.png")
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            null
        }
    }

    fun shareKundaliReport(context: Context, chart: FullKundaliChart, shareAsImage: Boolean = true) {
        val textReport = generateKundaliTextReport(chart)

        if (shareAsImage) {
            val file = generateKundaliImageReport(context, chart)
            if (file != null && file.exists()) {
                val authority = "${context.packageName}.fileprovider"
                val uri: Uri = FileProvider.getUriForFile(context, authority, file)

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, textReport)
                    putExtra(Intent.EXTRA_SUBJECT, "${chart.name}'s Vedic Kundali Birth Chart")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Share Kundali Report via"))
                return
            }
        }

        // Fallback or text share
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, textReport)
            putExtra(Intent.EXTRA_SUBJECT, "${chart.name}'s Vedic Kundali Birth Chart")
        }
        context.startActivity(Intent.createChooser(intent, "Share Kundali Report via"))
    }
}
