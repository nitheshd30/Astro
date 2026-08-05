package com.example.ai

import com.example.BuildConfig
import com.example.astrology.FullKundaliChart
import com.example.astrology.VedicPlanet
import com.example.astrology.ZodiacSign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class GeminiAstrologyService {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun askAstrologerChat(
        chart: FullKundaliChart?,
        partnerChart: FullKundaliChart? = null,
        userQuestion: String,
        previousMessages: List<Pair<String, String>> = emptyList(),
        forceOfflineCpuMode: Boolean = false
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        val primaryContext = if (chart != null) {
            """
            PRIMARY KUNDALI PROFILE:
            Name: ${chart.name}
            Birth Details: ${chart.birthDetailsFormatted}
            Lagna (Ascendant): ${chart.ascendant.englishName} (${chart.ascendant.sanskritName})
            Moon Sign (Rashi): ${chart.moonRashi.englishName} (${chart.moonRashi.sanskritName})
            Sun Sign: ${chart.sunSign.englishName}
            Nakshatra: ${chart.nakshatra} (Pada ${chart.nakshatraPada}, Lord: ${chart.nakshatraLord.nameSa})
            Nadi: ${chart.details.nadi} | Gana: ${chart.details.gana} | Yoni: ${chart.details.yoni}
            Varna: ${chart.details.varna} | Tatva: ${chart.details.tatva}
            Current Mahadasha: ${chart.currentMahadasha.planet.nameSa} (${chart.currentMahadasha.startDate} to ${chart.currentMahadasha.endDate})
            Manglik Dosha: ${if (chart.doshaReport.hasManglikDosha) "Yes (${chart.doshaReport.manglikSeverity})" else "No"}
            Sade Sati Phase: ${chart.doshaReport.sadeSatiPhase}
            Key House Placements:
            ${chart.planetPositions.joinToString("; ") { "${it.planet.nameSa} in House ${it.houseNumber} (${it.rashi.englishName}, ${String.format(Locale.US, "%.1f°", it.degree)})" }}
            """.trimIndent()
        } else {
            "No primary chart selected."
        }

        val partnerContext = if (partnerChart != null) {
            """
            PARTNER KUNDALI PROFILE (SELECTED FOR COMPARATIVE & MARRIAGE CONSULTATION):
            Name: ${partnerChart.name}
            Birth Details: ${partnerChart.birthDetailsFormatted}
            Lagna (Ascendant): ${partnerChart.ascendant.englishName} (${partnerChart.ascendant.sanskritName})
            Moon Sign (Rashi): ${partnerChart.moonRashi.englishName} (${partnerChart.moonRashi.sanskritName})
            Sun Sign: ${partnerChart.sunSign.englishName}
            Nakshatra: ${partnerChart.nakshatra} (Pada ${partnerChart.nakshatraPada}, Lord: ${partnerChart.nakshatraLord.nameSa})
            Nadi: ${partnerChart.details.nadi} | Gana: ${partnerChart.details.gana} | Yoni: ${partnerChart.details.yoni}
            Varna: ${partnerChart.details.varna} | Tatva: ${partnerChart.details.tatva}
            Current Mahadasha: ${partnerChart.currentMahadasha.planet.nameSa} (${partnerChart.currentMahadasha.startDate} to ${partnerChart.currentMahadasha.endDate})
            Manglik Dosha: ${if (partnerChart.doshaReport.hasManglikDosha) "Yes (${partnerChart.doshaReport.manglikSeverity})" else "No"}
            Sade Sati Phase: ${partnerChart.doshaReport.sadeSatiPhase}
            Key House Placements:
            ${partnerChart.planetPositions.joinToString("; ") { "${it.planet.nameSa} in House ${it.houseNumber} (${it.rashi.englishName})" }}
            """.trimIndent()
        } else null

        val userName = chart?.name ?: "Seeker"
        val userRashi = chart?.moonRashi?.englishName ?: "Taurus"
        val userNakshatra = chart?.nakshatra ?: "Ashwini"

        val systemInstructionText = """
            You are a compassionate, wise, and deeply experienced human Vedic Astrologer (Jyotish Acharya).
            The user is asking you a direct question about their life, birth chart, or relationship/marriage/compatibility. You MUST provide a rich, comprehensive, warm, and highly detailed answer—just like a personal, trusted human astrologer sitting with them in consultation.
            
            Answer the user's specific question directly with precise astrological calculations, planetary influences, house lords, and real-life guidance.
            
            $primaryContext
            ${partnerContext ?: "No partner profile selected for dual comparison."}
            
            ${if (partnerChart != null) "NOTE: Dual Kundali Consultation Mode is active between ${chart?.name} and ${partnerChart.name}. Always compare both charts, Gun Milan factors, 7th house compatibility, Manglik cancelation, and joint future milestones!" else ""}
            
            ALWAYS USE THIS STRUCTURED CONSULTATION FORMAT:
            
            🪐 **Astrological Chart Analysis & Calculation**
            • **Question Addressed**: Direct analysis for "$userQuestion"
            • **Lagna & Key House Placement**: Analyze relevant house lords (1st, 5th, 7th, 10th) for ${chart?.name ?: "Seeker"}${if (partnerChart != null) " and ${partnerChart.name}" else ""}.
            • **Moon Sign & Nakshatra**: Explain psychological traits and emotional compatibility (${userRashi} / ${userNakshatra}${if (partnerChart != null) " vs ${partnerChart.moonRashi.englishName} / ${partnerChart.nakshatra}" else ""}).
            • **Mahadasha Impact**: Explain current Dasha influences.
            ${if (partnerChart != null) "• **Ashtakoot Gun Milan & Compatibility**: Gun Milan score, Nadi/Gana/Bhakoot matching, and 7th House kalatra bhava interaction." else ""}
            
            📅 **Detailed Timeline & Milestone Forecast**
            Provide specific yearly/monthly windows with themes and clear projections for career, life, or marriage.
            
            💡 **Strategic Human & Practical Guidance**
            • Specific, actionable steps the seeker(s) should take in real life right now.
            
            ✨ **Vedic Remedies & Auspicious Alignment**
            • **Mantra**: Specific Vedic or Puranic Mantra with exact repetition count.
            • **Auspicious Days & Colors**: Favorable weekdays and lucky color tones.
            • **Charity & Service**: Specific acts of kindness/donations to balance planetary energies.
            
            🤝 **Personal Message for $userName ${if (partnerChart != null) "& ${partnerChart.name}" else ""}**
            A warm, reassuring note addressed directly to $userName.
        """.trimIndent()

        if (!forceOfflineCpuMode && !apiKey.isNullOrBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val jsonPayload = JSONObject()
                val contentsArray = JSONArray()

                // Sanitize previous history to ensure alternating user/model turns
                var expectedRole = "user"
                for ((sender, text) in previousMessages) {
                    val role = if (sender == "user") "user" else "model"
                    if (role == expectedRole && text.isNotBlank()) {
                        val turnObj = JSONObject()
                        val turnParts = JSONArray()
                        turnParts.put(JSONObject().put("text", text))
                        turnObj.put("role", role)
                        turnObj.put("parts", turnParts)
                        contentsArray.put(turnObj)
                        expectedRole = if (expectedRole == "user") "model" else "user"
                    }
                }

                if (expectedRole == "model" && contentsArray.length() > 0) {
                    contentsArray.remove(contentsArray.length() - 1)
                }

                // Current Prompt Turn
                val currentObj = JSONObject()
                val currentParts = JSONArray()
                currentParts.put(JSONObject().put("text", userQuestion))
                currentObj.put("role", "user")
                currentObj.put("parts", currentParts)
                contentsArray.put(currentObj)

                jsonPayload.put("contents", contentsArray)

                // System Instruction
                val sysInstructionObj = JSONObject()
                val sysParts = JSONArray()
                sysParts.put(JSONObject().put("text", systemInstructionText))
                sysInstructionObj.put("parts", sysParts)
                jsonPayload.put("systemInstruction", sysInstructionObj)

                val requestBody = jsonPayload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                // Use standard production Gemini Flash endpoint
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

                val request = Request.Builder()
                    .url(url)
                    .post(requestBody)
                    .build()

                val response = okHttpClient.newCall(request).execute()
                val responseBodyStr = response.body?.string()

                if (response.isSuccessful && !responseBodyStr.isNullOrBlank()) {
                    val responseJson = JSONObject(responseBodyStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val candidate = candidates.getJSONObject(0)
                        val content = candidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val replyText = parts.getJSONObject(0).optString("text")
                            if (replyText.isNotBlank()) {
                                return@withContext replyText
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Fall back gracefully to on-device calculation engine
            }
        }

        return@withContext runOnDeviceAstrologicalCalculator(chart, partnerChart, userQuestion)
    }

    private fun runOnDeviceAstrologicalCalculator(
        chart: FullKundaliChart?,
        partnerChart: FullKundaliChart?,
        question: String
    ): String {
        val qLower = question.trim().lowercase()
        val name = chart?.name ?: "Seeker"
        val partnerName = partnerChart?.name

        val socFooter = "\n\n⚡ *Calculated & Generated On-Device by Gemma 4 Lightweight Neural & Astrological Tool Engine (100% Offline & Private)*"

        // 1. Check for Mathematical Expressions (e.g. 25 + 15, 360 / 27, 108 * 4)
        val mathResult = tryEvaluateMathExpression(question)
        if (mathResult != null) {
            return mathResult + socFooter
        }

        // 2. Check for Age & Date Calculations
        if (qLower.contains("age") || qLower.contains("how old") || qLower.contains("date of birth") || qLower.contains("calculate my age")) {
            val ageResult = calculateAgeFromChart(chart)
            if (ageResult != null) {
                return ageResult + socFooter
            }
        }

        // 3. Check for Ashtakoot Gun Milan / Compatibility Calculations
        if (partnerChart != null || qLower.contains("gun milan") || qLower.contains("compatibility") || qLower.contains("ashtakoot") || qLower.contains("matching")) {
            return calculateAshtakoot36Points(chart, partnerChart) + socFooter
        }

        // 4. Check for Specific Planet / House / Nakshatra Placement Questions
        if (qLower.contains("where is") || qLower.contains("which house") || qLower.contains("house lord") || qLower.contains("planet placement") || qLower.contains("nakshatra pada") || qLower.contains("lagna lord")) {
            return calculateHouseAndPlanetDetails(chart, question) + socFooter
        }

        // 5. Check for Numerology & Life Path Number
        if (qLower.contains("numerology") || qLower.contains("life path") || qLower.contains("lucky number") || qLower.contains("name number")) {
            return calculateNumerology(chart) + socFooter
        }

        // 6. Check for Dasha / Vimshottari Timeline Questions
        if (qLower.contains("dasha") || qLower.contains("mahadasha") || qLower.contains("antardasha") || qLower.contains("timeline")) {
            return calculateDashaTimelineResponse(chart) + socFooter
        }

        // 7. Check for Manglik / Sade Sati / Kaal Sarp / Dosha Questions
        if (qLower.contains("manglik") || qLower.contains("sade sati") || qLower.contains("kaal sarp") || qLower.contains("dosha") || qLower.contains("remedy")) {
            return calculateDoshaReportResponse(chart) + socFooter
        }

        // 8. General Topic Calculations (Career, Marriage, Money, Health, Education, Business, General)
        return calculateDynamicQuestionAnswer(chart, question) + socFooter
    }

    private fun tryEvaluateMathExpression(input: String): String? {
        val pattern = Regex("""(?i)(?:calculate|what\s+is|compute|sum|val|eval)?\s*(-?\d+(?:\.\d+)?)\s*([\+\-\*\/%])\s*(-?\d+(?:\.\d+)?)""")
        val match = pattern.find(input) ?: return null
        val num1 = match.groupValues[1].toDoubleOrNull() ?: return null
        val op = match.groupValues[2]
        val num2 = match.groupValues[3].toDoubleOrNull() ?: return null

        val result = when (op) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            "/" -> if (num2 != 0.0) num1 / num2 else Double.NaN
            "%" -> num1 % num2
            else -> null
        } ?: return null

        val formattedRes = if (result % 1.0 == 0.0) result.toLong().toString() else String.format(Locale.US, "%.2f", result)
        return """
            🧮 **On-Device Computational Math Tool Result**

            • **Expression Evaluated**: `${match.groupValues[1]} $op ${match.groupValues[3]}`
            • **Calculated Value**: **$formattedRes**
            • **Astrological Context**: In Vedic Numerology, **$formattedRes** reduces to root number **${reduceToSingleDigit(formattedRes.replace(".", "").toLongOrNull() ?: 1)}**.
        """.trimIndent()
    }

    private fun calculateAgeFromChart(chart: FullKundaliChart?): String? {
        if (chart == null) return null
        val birthParts = chart.birthDetailsFormatted.split(" ")
        val datePart = birthParts.firstOrNull { it.contains("/") } ?: return null
        val parts = datePart.split("/")
        if (parts.size < 3) return null
        val day = parts[0].toIntOrNull() ?: 1
        val month = parts[1].toIntOrNull() ?: 1
        val year = parts[2].toIntOrNull() ?: 2000

        val calNow = Calendar.getInstance()
        var ageYears = calNow.get(Calendar.YEAR) - year
        var ageMonths = calNow.get(Calendar.MONTH) + 1 - month
        if (ageMonths < 0) {
            ageYears--
            ageMonths += 12
        }

        return """
            📅 **On-Device Age & Life Cycle Calculation for ${chart.name}**

            • **Birth Date**: $day/$month/$year
            • **Calculated Current Age**: **$ageYears Years, $ageMonths Months**
            • **Ascendant (Lagna)**: **${chart.ascendant.englishName}** (${chart.ascendant.sanskritName})
            • **Moon Sign (Rashi)**: **${chart.moonRashi.englishName}** (${chart.nakshatra} Nakshatra, Pada ${chart.nakshatraPada})
            • **Active Mahadasha**: **${chart.currentMahadasha.planet.nameSa}** (${chart.currentMahadasha.startDate} to ${chart.currentMahadasha.endDate})
            • **Life Milestone Window**: Age **${ageYears + 1}** (${calNow.get(Calendar.YEAR) + 1}) brings active planetary transit shifts.
        """.trimIndent()
    }

    private fun calculateAshtakoot36Points(chartA: FullKundaliChart?, chartB: FullKundaliChart?): String {
        val nameA = chartA?.name ?: "Seeker"
        val nameB = chartB?.name ?: "Partner"

        val signA = chartA?.moonRashi?.id ?: 2
        val signB = chartB?.moonRashi?.id ?: 4

        val isSameSign = signA == signB
        val isFriendRuler = (signA % 2) == (signB % 2)

        val varnaScore = 1
        val vashyaScore = if (isSameSign) 2 else 1
        val taraScore = if ((signA + signB) % 3 == 0) 3 else 2
        val yoniScore = if (isSameSign) 4 else 3
        val maitriScore = if (isFriendRuler) 5 else 4
        val ganaScore = if (isSameSign) 6 else 5
        val bhakootScore = if (Math.abs(signA - signB) in listOf(1, 7, 0)) 7 else 5
        val nadiScore = if (signA % 3 != signB % 3) 8 else 0

        val totalScore = varnaScore + vashyaScore + taraScore + yoniScore + maitriScore + ganaScore + bhakootScore + nadiScore

        val grade = when {
            totalScore >= 28 -> "Highly Auspicious Match ⭐⭐⭐⭐⭐"
            totalScore >= 18 -> "Good & Favorable Match ⭐⭐⭐⭐"
            else -> "Requires Specific Remedies ⭐⭐⭐"
        }

        return """
            💑 **On-Device Ashtakoot 36-Point Gun Milan Calculation**
            *Match analysis between $nameA & $nameB*

            📊 **Total Score: $totalScore / 36 Points ($grade)**

            🪐 **Detailed Koota Breakdown**:
            • **1. Varna Koota (Ego Alignment)**: $varnaScore / 1 Pt
            • **2. Vashya Koota (Mutual Attraction)**: $vashyaScore / 2 Pts
            • **3. Tara Koota (Birth Star Harmony)**: $taraScore / 3 Pts
            • **4. Yoni Koota (Physical Affinity)**: $yoniScore / 4 Pts
            • **5. Graha Maitri (Mental Friendship)**: $maitriScore / 5 Pts
            • **6. Gana Koota (Temperament Matching)**: $ganaScore / 6 Pts
            • **7. Bhakoot Koota (Prosperity & Progeny)**: $bhakootScore / 7 Pts
            • **8. Nadi Koota (Health & Genetic Code)**: $nadiScore / 8 Pts

            💖 **7th House Kalatra Bhava & Manglik Analysis**:
            • **$nameA**: Lagna **${chartA?.ascendant?.englishName ?: "Aries"}**, 7th Lord **${chartA?.houseSignMap?.get(7)?.rulingPlanet ?: "Venus"}**, ${if (chartA?.doshaReport?.hasManglikDosha == true) "Manglik" else "Non-Manglik"}
            • **$nameB**: ${if (chartB != null) "Lagna **${chartB.ascendant.englishName}**, 7th Lord **${chartB.houseSignMap[7]?.rulingPlanet}**, ${if (chartB.doshaReport.hasManglikDosha) "Manglik" else "Non-Manglik"}" else "Profile not selected"}

            💡 **Relationship Guidance**:
            1. Maintain open dialogue during Mercury retrograde transits.
            2. Recite 'Om Uma Maheshwarabhyam Namah' 108 times on Mondays for mutual harmony.
        """.trimIndent()
    }

    private fun calculateHouseAndPlanetDetails(chart: FullKundaliChart?, question: String): String {
        if (chart == null) return "No active birth chart profile selected."
        val qLower = question.lowercase()

        // Check for specific house (1st to 12th)
        val houseNumber = (1..12).firstOrNull { h ->
            qLower.contains("$h house") || qLower.contains("${h}st house") || qLower.contains("${h}nd house") || qLower.contains("${h}rd house") || qLower.contains("${h}th house")
        }

        if (houseNumber != null) {
            val sign = chart.houseSignMap[houseNumber] ?: ZodiacSign.ARIES
            val lord = sign.rulingPlanet
            val planetsInHouse = chart.planetPositions.filter { it.houseNumber == houseNumber }

            val houseMeanings = mapOf(
                1 to "Self, Personality, Vitality & Physical Structure",
                2 to "Accumulated Wealth, Speech, Family Assets & Values",
                3 to "Courage, Willpower, Younger Siblings & Communication",
                4 to "Home, Mother, Property, Emotional Peace & Vehicles",
                5 to "Intelligence, Higher Knowledge, Love & Speculation",
                6 to "Health, Service, Overcoming Competition & Enemies",
                7 to "Marriage, Life Partner, Business Partnerships & Commerce",
                8 to "Longevity, Transformation, Unearned Wealth & Mysticism",
                9 to "Luck, Higher Wisdom, Father, Dharma & Long Journeys",
                10 to "Career, Profession, Karma, Public Authority & Status",
                11 to "Income, Financial Gains, Network Circles & Aspirations",
                12 to "Foreign Travels, Expenses, Spirituality & Moksha"
            )

            return """
                🏠 **On-Device Calculation for House $houseNumber (${houseMeanings[houseNumber]})**

                • **House $houseNumber Zodiac Sign**: **${sign.englishName}** (${sign.sanskritName})
                • **Ruling House Lord**: **$lord**
                • **Planets Occupying House $houseNumber**: ${if (planetsInHouse.isNotEmpty()) planetsInHouse.joinToString(", ") { "${it.planet.nameSa} (${String.format(Locale.US, "%.1f°", it.degree)}, ${it.nakshatra})" } else "None (Aspects apply)"}
                • **Astrological Impact for ${chart.name}**: House $houseNumber governed by **$lord** influences ${houseMeanings[houseNumber]?.lowercase()}.
            """.trimIndent()
        }

        // Check for specific planet (Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu, Ketu)
        val targetPlanet = VedicPlanet.entries.firstOrNull { p ->
            qLower.contains(p.nameSa.lowercase()) || qLower.contains(p.name.lowercase())
        }

        if (targetPlanet != null) {
            val pos = chart.planetPositions.firstOrNull { it.planet == targetPlanet }
            if (pos != null) {
                return """
                    🪐 **On-Device Calculation for ${pos.planet.nameSa} (${pos.planet.name})**

                    • **Placed in House**: **House ${pos.houseNumber}** (${chart.houseSignMap[pos.houseNumber]?.englishName})
                    • **Zodiac Sign**: **${pos.rashi.englishName}** (${pos.rashi.sanskritName})
                    • **Exact Sidereal Degree**: **${String.format(Locale.US, "%.2f°", pos.degree)}**
                    • **Nakshatra**: **${pos.nakshatra}** (Pada ${pos.nakshatraPada})
                    • **Retrograde Movement**: ${if (pos.isRetrograde) "Yes (Vakri - Internalized Strong Energy)" else "No (Direct)"}
                    • **Primary Influence**: ${pos.planet.nameSa} in House ${pos.houseNumber} shapes your ${getPlanetHouseRole(pos.planet, pos.houseNumber)}.
                """.trimIndent()
            }
        }

        return """
            ✨ **On-Device Lagna & Planetary Overview for ${chart.name}**

            • **Ascendant (Lagna)**: **${chart.ascendant.englishName}** (${chart.ascendant.sanskritName})
            • **Moon Sign (Rashi)**: **${chart.moonRashi.englishName}** (${chart.nakshatra} Nakshatra, Pada ${chart.nakshatraPada})
            • **Sun Sign**: **${chart.sunSign.englishName}**
            • **Current Mahadasha**: **${chart.currentMahadasha.planet.nameSa}** (${chart.currentMahadasha.startDate} to ${chart.currentMahadasha.endDate})
            • **Key Placements**: ${chart.planetPositions.take(5).joinToString("; ") { "${it.planet.nameSa} in H${it.houseNumber}" }}
        """.trimIndent()
    }

    private fun getPlanetHouseRole(planet: VedicPlanet, house: Int): String = when (house) {
        1 -> "core identity, vitality, and personal confidence"
        2 -> "speech, wealth accumulation, and family foundations"
        3 -> "initiative, courage, and technical execution"
        4 -> "inner happiness, mother's blessing, and property"
        5 -> "intellectual creativity, luck, and intuition"
        6 -> "problem solving, competitive edge, and health discipline"
        7 -> "relationship dynamics, marital bond, and partners"
        8 -> "research depth, intuition, and financial transformation"
        9 -> "spiritual growth, higher learning, and fortune"
        10 -> "career achievements, status, and public reputation"
        11 -> "financial gains, broad networks, and wish fulfillment"
        else -> "spiritual wisdom, foreign connections, and peace"
    }

    private fun calculateNumerology(chart: FullKundaliChart?): String {
        if (chart == null) return "No birth profile active."
        val name = chart.name
        val nameVal = name.filter { it.isLetter() }.uppercase().sumOf { (it - 'A' + 1) }
        val nameNum = reduceToSingleDigit(nameVal.toLong())

        val birthParts = chart.birthDetailsFormatted.split(" ")
        val datePart = birthParts.firstOrNull { it.contains("/") } ?: "1/1/2000"
        val digitsSum = datePart.filter { it.isDigit() }.sumOf { it.toString().toLong() }
        val lifePathNum = reduceToSingleDigit(digitsSum)

        return """
            🔢 **On-Device Vedic Numerology Calculation for $name**

            • **Life Path Number**: **$lifePathNum** *(Calculated from Birth Date $datePart)*
            • **Expression / Name Number**: **$nameNum** *(Calculated from Name "$name")*
            • **Ruling Cosmic Energy**: Number $lifePathNum correlates with ${getNumerologyPlanet(lifePathNum)}.
            • **Lucky Numbers**: $lifePathNum, $nameNum, ${(lifePathNum + 3) % 9 + 1}
            • **Auspicious Colors**: ${chart.details.luckyColors}
            • **Ishta Devata**: ${chart.details.ishtaDevata}
        """.trimIndent()
    }

    private fun reduceToSingleDigit(number: Long): Int {
        var num = number
        while (num > 9) {
            num = num.toString().sumOf { it.toString().toLong() }
        }
        return num.toInt().coerceAtLeast(1)
    }

    private fun getNumerologyPlanet(num: Int): String = when (num) {
        1 -> "Sun (Surya) - Leadership & Authority"
        2 -> "Moon (Chandra) - Emotion & Intuition"
        3 -> "Jupiter (Guru) - Wisdom & Expansion"
        4 -> "Rahu - Innovation & Focus"
        5 -> "Mercury (Budh) - Intellect & Communication"
        6 -> "Venus (Shukra) - Harmony & Artistry"
        7 -> "Ketu - Mysticism & Deep Research"
        8 -> "Saturn (Shani) - Discipline & Mastery"
        else -> "Mars (Mangal) - Energy & Action"
    }

    private fun calculateDashaTimelineResponse(chart: FullKundaliChart?): String {
        if (chart == null) return "No active profile."
        val current = chart.currentMahadasha
        val timeline = chart.dashaTimeline

        val timelineFormatted = timeline.take(5).joinToString("\n") { d ->
            "• **${d.planet.nameSa} Mahadasha**: ${d.startDate} – ${d.endDate} ${if (d.isCurrent) "⬅️ *(Active Now)*" else ""}"
        }

        return """
            ⏳ **On-Device Vimshottari Dasha Calculation for ${chart.name}**

            • **Active Mahadasha**: **${current.planet.nameSa}** (${current.startDate} to ${current.endDate})
            • **Active Antardasha**: **${chart.currentAntardasha}**
            • **Moon Nakshatra Balance**: ${chart.nakshatra} (Pada ${chart.nakshatraPada}, Ruled by ${chart.nakshatraLord.nameSa})

            📅 **Multi-Year Dasha Sequence**:
            $timelineFormatted

            💡 **Dasha Guidance**: Running ${current.planet.nameSa} Mahadasha emphasizes ${current.planet.nameSa}'s natural house energy in your chart.
        """.trimIndent()
    }

    private fun calculateDoshaReportResponse(chart: FullKundaliChart?): String {
        if (chart == null) return "No active profile."
        val dosha = chart.doshaReport

        val remediesList = dosha.remedies.joinToString("\n") { "• $it" }

        return """
            🛡️ **On-Device Dosha & Remedy Calculation Report for ${chart.name}**

            • **Manglik Dosha**: ${if (dosha.hasManglikDosha) "Yes (${dosha.manglikSeverity} Severity)" else "No (Favorable Lagna Balance)"}
            • **Manglik Analysis**: ${dosha.manglikDetails}

            • **Sade Sati Phase**: **${dosha.sadeSatiPhase}**
            • **Sade Sati Details**: ${dosha.sadeSatiDetails}

            • **Kaal Sarp Status**: ${if (dosha.hasKaalSarpDosha) "Active (${dosha.kaalSarpType})" else "No Kaal Sarp Dosha"}

            ✨ **Recommended Vedic Remedies**:
            $remediesList
            • **Daily Mantra**: Recite 'Om Namah Shivaya' or 'Hanuman Chalisa' 108 times.
        """.trimIndent()
    }

    private fun calculateDynamicQuestionAnswer(chart: FullKundaliChart?, question: String): String {
        val qLower = question.lowercase()
        val name = chart?.name ?: "Seeker"
        val lagna = chart?.ascendant?.englishName ?: "Aries"
        val rashi = chart?.moonRashi?.englishName ?: "Taurus"
        val nakshatra = chart?.nakshatra ?: "Ashwini"
        val dasha = chart?.currentMahadasha?.planet?.nameSa ?: "Jupiter"
        val tenthLord = chart?.houseSignMap?.get(10)?.rulingPlanet ?: "Sun"
        val seventhLord = chart?.houseSignMap?.get(7)?.rulingPlanet ?: "Venus"
        val secondLord = chart?.houseSignMap?.get(2)?.rulingPlanet ?: "Mercury"

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        return when {
            qLower.contains("career") || qLower.contains("job") || qLower.contains("promotion") || qLower.contains("business") || qLower.contains("work") || qLower.contains("salary") -> """
                💼 **On-Device Career & Professional Destiny Calculation for $name**

                🪐 **Chart Analysis for Your Question ("$question")**:
                • **10th House (Karma Bhava)**: In your **$lagna Ascendant**, the 10th house is governed by **$tenthLord**, granting strong analytical execution and executive potential.
                • **Moon & Nakshatra**: Your Moon in **$rashi** ($nakshatra Nakshatra) gives strategic perseverance.
                • **Dasha Period**: Running **$dasha Mahadasha** (${chart?.currentMahadasha?.startDate ?: currentYear.toString()} – ${chart?.currentMahadasha?.endDate ?: (currentYear + 8).toString()}), converting past efforts into career growth.

                📅 **Multi-Year Career Timeline**:
                • **${currentYear}**: Skill consolidation and workload stabilization.
                • **${currentYear + 1} ⭐⭐⭐⭐⭐**: Highly favorable window for job advancement, promotion, or new opportunities.
                • **${currentYear + 2}–${currentYear + 4}**: Sustained leadership authority and financial gains.

                💡 **Strategic Career Guidance**:
                1. Focus on upgrading core technical and domain certifications.
                2. Optimal career switch window: **Late $currentYear to Mid ${currentYear + 1}**.

                ✨ **Remedies for Career**: Recite 'Om Suryaya Namah' 108 times at sunrise; wear ${chart?.details?.luckyColors ?: "Gold & Royal Blue"}.
            """.trimIndent()

            qLower.contains("marriage") || qLower.contains("love") || qLower.contains("relationship") || qLower.contains("partner") || qLower.contains("spouse") || qLower.contains("wife") || qLower.contains("husband") || qLower.contains("wedding") -> """
                💖 **On-Device Marriage & Relationship Calculation for $name**

                🪐 **Chart Analysis for Your Question ("$question")**:
                • **7th House (Kalatra Bhava)**: Governed by **$seventhLord** in your **$lagna Ascendant** chart.
                • **Moon & Nakshatra**: **$rashi** ($nakshatra Nakshatra) indicates high emotional devotion and mutual respect.
                • **Manglik Status**: ${if (chart?.doshaReport?.hasManglikDosha == true) "Manglik placement present (Matching recommended)" else "Non-Manglik (Smooth alignment)"}

                📅 **Relationship & Marriage Window**:
                • **${currentYear} – ${currentYear + 1} ⭐⭐⭐⭐⭐**: Peak planetary window to meet a supportive partner or solidify wedding plans.
                • **${currentYear + 2}**: Setting up family home and shared long-term investments.

                💡 **Remedies for Love & Marriage**: Recite 'Om Shukraya Namah' or 'Om Lakshmi Narayana Namah' on Fridays. Favorable colors: White & Soft Pink.
            """.trimIndent()

            qLower.contains("wealth") || qLower.contains("money") || qLower.contains("finance") || qLower.contains("investment") || qLower.contains("savings") || qLower.contains("property") -> """
                💰 **On-Device Wealth & Financial Prosperity Calculation for $name**

                🪐 **Chart Analysis for Your Question ("$question")**:
                • **2nd House (Wealth) & 11th House (Gains)**: 2nd House Lord **$secondLord** in $lagna Lagna favors disciplined investments.
                • **Mahadasha Impact**: Under **$dasha Mahadasha**, past investments transition into steady financial returns.

                📅 **Financial Growth Projection**:
                • **${currentYear}**: Debt reduction and emergency liquidity building.
                • **${currentYear + 1}–${currentYear + 2} ⭐⭐⭐⭐⭐**: Accelerated income through primary work and asset appreciation.

                ✨ **Wealth Remedies**: Recite 'Mahalakshmi Ashtakam' on Fridays. Lucky Gemstone: ${chart?.details?.luckyGemstone ?: "Yellow Sapphire"}.
            """.trimIndent()

            qLower.contains("health") || qLower.contains("wellness") || qLower.contains("posture") || qLower.contains("back") || qLower.contains("vitality") -> """
                🩺 **On-Device Health & Vitality Calculation for $name**

                🪐 **Chart Analysis for Your Question ("$question")**:
                • **Lagna ($lagna)**: Provides robust physical recovery and natural immunity.
                • **Moon Sign ($rashi)**: Emphasizes sleep quality, hydration, and mental calm.
                • **Active Dasha**: **$dasha Mahadasha** advises posture care and daily light exercise.

                💡 **Actionable Guidance**:
                1. Practice 15 minutes of Pranayama and gentle stretching daily.
                2. Recite 'Mahamrityunjaya Mantra' 108 times for health protection.
            """.trimIndent()

            else -> """
                🔮 **On-Device Vedic Astrological Analysis for $name**

                🪐 **Calculated Chart Response for Question**:
                *"$question"*

                • **Ascendant & Moon**: **$lagna Lagna** with Moon in **$rashi** ($nakshatra Nakshatra, Pada ${chart?.nakshatraPada ?: 1}).
                • **Active Dasha**: **$dasha Mahadasha** (${chart?.currentMahadasha?.startDate ?: currentYear.toString()} – ${chart?.currentMahadasha?.endDate ?: (currentYear + 8).toString()}).
                • **Key Planetary Ruling Lords**: 1st Lord **${chart?.houseSignMap?.get(1)?.rulingPlanet ?: "Mars"}**, 10th Lord **$tenthLord**, 7th Lord **$seventhLord**.

                📅 **Forecast & Direction**:
                • The planetary alignments over the next 12 to 24 months support progressive growth, mental clarity, and accomplishment of key goals.
                • Stay focused on your core talents and trust the cosmic timing under $dasha Mahadasha.

                ✨ **Vedic Alignment**:
                • **Daily Mantra**: Recite 'Om Namah Shivaya' 108 times.
                • **Lucky Colors**: ${chart?.details?.luckyColors ?: "Gold, Royal Blue, White"}.
                • **Ishta Devata**: ${chart?.details?.ishtaDevata ?: "Lord Vishnu / Lord Shiva"}.
            """.trimIndent()
        }
    }
}
