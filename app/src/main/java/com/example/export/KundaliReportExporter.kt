package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.astrology.FullKundaliChart
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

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

        sb.append("⚠️ DOSHA ANALYSIS & TIMELINE:\n")
        sb.append(" • Manglik Dosha: ${if (chart.doshaReport.hasManglikDosha) "Present (${chart.doshaReport.manglikSeverity})" else "None"}\n")
        if (chart.doshaReport.manglikAnalysis.isNotBlank()) {
            sb.append("   - Manglik Analysis: ${chart.doshaReport.manglikAnalysis}\n")
        }
        sb.append(" • Kaal Sarp Yog: ${if (chart.doshaReport.hasKaalSarpDosha) "Present (${chart.doshaReport.kaalSarpType})" else "None"}\n")
        sb.append(" • Sade Sati Phase: ${chart.doshaReport.sadeSatiPhase}\n")
        if (chart.doshaReport.doshaCompletionTime.isNotBlank()) {
            sb.append("   - Completion Timeline:\n${chart.doshaReport.doshaCompletionTime.prependIndent("     ")}\n")
        }
        sb.append("\n")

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

    fun generateKundaliPdfReport(context: Context, chart: FullKundaliChart): File? {
        val pdfDocument = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842

        val sectionPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 12f
            isFakeBoldText = true
        }
        val textPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 9.5f
        }
        val boldTextPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 9.5f
            isFakeBoldText = true
        }
        val boxPaint = Paint().apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val goldBorderPaint = Paint().apply {
            color = Color.parseColor("#D4AF37")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }

        // --- PAGE 1 ---
        val pageInfo1 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        val canvas1 = page1.canvas

        // Header Banner
        canvas1.drawRect(0f, 0f, pageWidth.toFloat(), 65f, Paint().apply { color = Color.parseColor("#0F172A") })
        canvas1.drawText("✨ ASTROKUNDALI VEDIC BIRTH CHART REPORT", 30f, 35f, Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 15f
            isFakeBoldText = true
        })
        canvas1.drawText("Comprehensive Vedic Astrology & Planetary Calculation • 100% Free Edition", 30f, 52f, Paint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 9.5f
        })

        var y = 85f

        // Section 1: Personal Birth Details Card
        canvas1.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 100f, 8f, 8f, boxPaint)
        canvas1.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 100f, 8f, 8f, borderPaint)

        canvas1.drawText("👤 PERSONAL & BIRTH DETAILS", 38f, y + 20f, sectionPaint)
        canvas1.drawText("Name: ${chart.name}", 38f, y + 40f, boldTextPaint)
        canvas1.drawText("Birth Details: ${chart.birthDetailsFormatted}", 38f, y + 56f, textPaint)
        canvas1.drawText("Lagna (Ascendant): ${chart.ascendant.englishName} (${chart.ascendant.sanskritName})", 38f, y + 72f, textPaint)

        canvas1.drawText("Moon Sign (Rashi): ${chart.moonRashi.englishName} (${chart.moonRashi.sanskritName})", 300f, y + 40f, textPaint)
        canvas1.drawText("Sun Sign: ${chart.sunSign.englishName}", 300f, y + 56f, textPaint)
        canvas1.drawText("Nakshatra: ${chart.nakshatra} (Pada ${chart.nakshatraPada}, Lord: ${chart.nakshatraLord.nameSa})", 300f, y + 72f, textPaint)

        y += 115f

        // Section 2: Kundali Kootas & Attributes
        canvas1.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 75f, 8f, 8f, boxPaint)
        canvas1.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 75f, 8f, 8f, borderPaint)

        canvas1.drawText("🧬 VEDIC KOOTAS & ATTRIBUTES", 38f, y + 20f, sectionPaint)
        canvas1.drawText("• Nadi: ${chart.details.nadi}", 38f, y + 40f, textPaint)
        canvas1.drawText("• Gana: ${chart.details.gana}", 38f, y + 56f, textPaint)
        canvas1.drawText("• Yoni: ${chart.details.yoni}", 200f, y + 40f, textPaint)
        canvas1.drawText("• Varna: ${chart.details.varna}", 200f, y + 56f, textPaint)
        canvas1.drawText("• Vashya: ${chart.details.vashya}", 360f, y + 40f, textPaint)
        canvas1.drawText("• Tatva (Element): ${chart.details.tatva}", 360f, y + 56f, textPaint)

        y += 90f

        // Section 3: Planetary Positions Table
        canvas1.drawText("📊 PLANETARY POSITIONS (GRAHA STHITI)", 25f, y, sectionPaint)
        y += 10f

        val tableTop = y
        val rowHeight = 20f
        val headers = listOf("Planet", "House", "Zodiac Sign", "Degree", "Nakshatra")
        val colWidths = floatArrayOf(110f, 65f, 130f, 85f, 155f)

        // Header
        canvas1.drawRect(25f, tableTop, (pageWidth - 25).toFloat(), tableTop + rowHeight, Paint().apply { color = Color.parseColor("#0F172A") })
        var headerX = 35f
        for (i in headers.indices) {
            canvas1.drawText(headers[i], headerX, tableTop + 14f, Paint().apply {
                color = Color.WHITE
                textSize = 9.5f
                isFakeBoldText = true
            })
            headerX += colWidths[i]
        }

        y = tableTop + rowHeight
        chart.planetPositions.forEachIndexed { index, p ->
            val bgCol = if (index % 2 == 0) Color.parseColor("#F8FAFC") else Color.WHITE
            canvas1.drawRect(25f, y, (pageWidth - 25).toFloat(), y + rowHeight, Paint().apply { color = bgCol })

            var cellX = 35f
            canvas1.drawText("${p.planet.nameSa} (${p.planet.nameEn})", cellX, y + 14f, boldTextPaint)
            cellX += colWidths[0]
            canvas1.drawText("House ${p.houseNumber}", cellX, y + 14f, textPaint)
            cellX += colWidths[1]
            canvas1.drawText("${p.rashi.englishName} (${p.rashi.sanskritName})", cellX, y + 14f, textPaint)
            cellX += colWidths[2]
            canvas1.drawText(String.format(Locale.US, "%.2f°", p.degree), cellX, y + 14f, textPaint)
            cellX += colWidths[3]
            canvas1.drawText("${p.nakshatra} (P${p.nakshatraPada})", cellX, y + 14f, textPaint)

            canvas1.drawLine(25f, y + rowHeight, (pageWidth - 25).toFloat(), y + rowHeight, borderPaint)
            y += rowHeight
        }

        y += 15f

        // Section 4: Vimshottari Dasha
        canvas1.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 105f, 8f, 8f, boxPaint)
        canvas1.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 105f, 8f, 8f, borderPaint)

        canvas1.drawText("⏳ VIMSHOTTARI DASHA TIMELINE", 38f, y + 20f, sectionPaint)
        canvas1.drawText("• Active Mahadasha: ${chart.currentMahadasha.planet.nameSa} (${chart.currentMahadasha.startDate} to ${chart.currentMahadasha.endDate})", 38f, y + 38f, boldTextPaint)
        canvas1.drawText("• Active Antardasha: ${chart.currentAntardasha}", 38f, y + 54f, textPaint)

        canvas1.drawText("Multi-Year Sequence:", 38f, y + 74f, boldTextPaint)
        var dashaX = 38f
        chart.dashaTimeline.take(4).forEach { d ->
            canvas1.drawText("${d.planet.nameSa}: ${d.startDate.takeLast(4)}-${d.endDate.takeLast(4)}", dashaX, y + 90f, textPaint)
            dashaX += 125f
        }

        // Footer Page 1
        canvas1.drawText("Page 1 of 2 • AstroKundali AI Free Vedic Report", pageWidth / 2f - 90f, pageHeight - 18f, textPaint)

        pdfDocument.finishPage(page1)

        // --- PAGE 2 ---
        val pageInfo2 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        val canvas2 = page2.canvas

        // Header
        canvas2.drawRect(0f, 0f, pageWidth.toFloat(), 50f, Paint().apply { color = Color.parseColor("#0F172A") })
        canvas2.drawText("✨ DOSHA ANALYSIS, HOROSCOPE OUTLOOK & VEDIC REMEDIES", 30f, 32f, Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 13.5f
            isFakeBoldText = true
        })

        y = 65f

        // Section 5: Dosha Report Card
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 110f, 8f, 8f, boxPaint)
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 110f, 8f, 8f, borderPaint)

        canvas2.drawText("⚠️ DOSHA & PLANETARY AFFLICTION REPORT", 38f, y + 20f, sectionPaint)
        val manglikStr = if (chart.doshaReport.hasManglikDosha) "Present (${chart.doshaReport.manglikSeverity} Severity)" else "None (Balanced)"
        canvas2.drawText("• Manglik Dosha: $manglikStr", 38f, y + 38f, boldTextPaint)
        canvas2.drawText("${chart.doshaReport.manglikDetails}", 38f, y + 52f, textPaint)

        canvas2.drawText("• Sade Sati Phase: ${chart.doshaReport.sadeSatiPhase}", 38f, y + 72f, boldTextPaint)
        canvas2.drawText("${chart.doshaReport.sadeSatiDetails}", 38f, y + 86f, textPaint)

        val kaalSarpStr = if (chart.doshaReport.hasKaalSarpDosha) "Present (${chart.doshaReport.kaalSarpType})" else "None"
        canvas2.drawText("• Kaal Sarp Yog: $kaalSarpStr", 300f, y + 38f, boldTextPaint)

        y += 125f

        // Section 6: Astrological Outlook & Predictions
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 230f, 8f, 8f, boxPaint)
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 230f, 8f, 8f, borderPaint)

        canvas2.drawText("🔮 ASTROLOGICAL OUTLOOK & PREDICTIONS", 38f, y + 22f, sectionPaint)

        canvas2.drawText("• Personality & Core Traits:", 38f, y + 42f, boldTextPaint)
        drawWrappedText(canvas2, chart.personalityOverview, 38f, y + 56f, (pageWidth - 76).toFloat(), textPaint, lineSpacing = 13f)

        canvas2.drawText("• Career & Professional Destiny:", 38f, y + 96f, boldTextPaint)
        drawWrappedText(canvas2, chart.careerOutlook, 38f, y + 110f, (pageWidth - 76).toFloat(), textPaint, lineSpacing = 13f)

        canvas2.drawText("• Love & Marriage Compatibility:", 38f, y + 150f, boldTextPaint)
        drawWrappedText(canvas2, chart.loveMarriageOutlook, 38f, y + 164f, (pageWidth - 76).toFloat(), textPaint, lineSpacing = 13f)

        canvas2.drawText("• Wealth & Asset Prosperity:", 38f, y + 204f, boldTextPaint)
        drawWrappedText(canvas2, chart.wealthOutlook, 38f, y + 218f, (pageWidth - 76).toFloat(), textPaint, lineSpacing = 13f)

        y += 245f

        // Section 7: Lucky Elements & Deities
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 95f, 8f, 8f, boxPaint)
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 95f, 8f, 8f, borderPaint)

        canvas2.drawText("🌟 LUCKY ALIGNMENTS & DEITIES", 38f, y + 20f, sectionPaint)
        canvas2.drawText("• Lucky Days: ${chart.details.luckyDays}", 38f, y + 38f, textPaint)
        canvas2.drawText("• Lucky Numbers: ${chart.details.luckyNumbers}", 38f, y + 54f, textPaint)
        canvas2.drawText("• Lucky Colors: ${chart.details.luckyColors}", 38f, y + 70f, textPaint)

        canvas2.drawText("• Lucky Gemstone: ${chart.details.luckyGemstone}", 300f, y + 38f, textPaint)
        canvas2.drawText("• Lucky Metal: ${chart.details.luckyMetal}", 300f, y + 54f, textPaint)
        canvas2.drawText("• Ishta Devata: ${chart.details.ishtaDevata}", 300f, y + 70f, boldTextPaint)

        y += 110f

        // Section 8: Vedic Remedies Card
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 115f, 8f, 8f, boxPaint)
        canvas2.drawRoundRect(25f, y, (pageWidth - 25).toFloat(), y + 115f, 8f, 8f, goldBorderPaint)

        canvas2.drawText("✨ RECOMMENDED VEDIC REMEDIES", 38f, y + 22f, sectionPaint)
        var remY = y + 42f
        chart.doshaReport.remedies.take(4).forEach { rem ->
            canvas2.drawText("• $rem", 38f, remY, textPaint)
            remY += 16f
        }

        // Footer Page 2
        canvas2.drawText("Page 2 of 2 • Generated by AstroKundali AI • 100% Free & Open-Source Edition", 120f, pageHeight - 18f, textPaint)

        pdfDocument.finishPage(page2)

        return try {
            val cacheDir = File(context.cacheDir, "reports")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "Kundali_${chart.name.replace(" ", "_")}.pdf")
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            fos.flush()
            fos.close()
            pdfDocument.close()
            file
        } catch (e: Exception) {
            pdfDocument.close()
            null
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineSpacing: Float = 14f
    ) {
        val words = text.split(" ")
        var currentLine = ""
        var currentY = startY

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val measure = paint.measureText(testLine)
            if (measure > maxWidth) {
                canvas.drawText(currentLine, x, currentY, paint)
                currentLine = word
                currentY += lineSpacing
            } else {
                currentLine = testLine
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, currentY, paint)
        }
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

    fun shareKundaliPdf(context: Context, chart: FullKundaliChart) {
        val pdfFile = generateKundaliPdfReport(context, chart)
        if (pdfFile != null && pdfFile.exists()) {
            val authority = "${context.packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, pdfFile)

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${chart.name}'s Vedic Kundali Birth Chart (PDF)")
                putExtra(Intent.EXTRA_TEXT, "Attached is the full Vedic Kundali Birth Chart PDF report for ${chart.name}, generated with AstroKundali AI.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Full Kundali PDF via"))
        } else {
            shareKundaliReport(context, chart, shareAsImage = true)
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

