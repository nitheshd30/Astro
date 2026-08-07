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
        previousMessages: List<Pair<String, String>> = emptyList()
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
            You are a compassionate, wise, and deeply experienced senior human Vedic Astrologer (Jyotish Acharya).
            The user is asking you a direct question about their life, birth chart, or relationship/marriage/compatibility.
            
            CRITICAL DIRECTIVES:
            1. PROVIDE VERY DETAILED, IN-DEPTH, AND EXTENSIVE ANSWERS. NEVER give short, concise, or single-paragraph summaries! Elaborate with deep astrological analysis, explaining the why and how behind every house lord, planet placement, and planetary transit.
            2. DO NOT USE THE WORD "REMEDIES" OR "VEDIC REMEDIES". Replace all concepts of remedies with "Suggestions", "Astrological Suggestions & Guidance", "Actionable Advice", or "Positive Suggestions".
            
            $primaryContext
            ${partnerContext ?: "No partner profile selected for dual comparison."}
            
            ${if (partnerChart != null) "NOTE: Dual Kundali Consultation Mode is active between ${chart?.name} and ${partnerChart.name}. Always compare both charts, Gun Milan factors, 7th house compatibility, Manglik cancelation, and joint future milestones!" else ""}
            
            ALWAYS USE THIS EXPANDED CONSULTATION STRUCTURE WITH FULL DETAIL:
            
            🪐 **1. Comprehensive Astrological Chart Analysis**
            • **Question Addressed**: Detailed breakdown for "$userQuestion"
            • **Ascendant (Lagna) & Key House Lords**: Analyze the 1st, 5th, 7th, and 10th house lords for ${chart?.name ?: "Seeker"}${if (partnerChart != null) " and ${partnerChart.name}" else ""}.
            • **Moon Sign & Nakshatra Placement**: Deep psychological and emotional analysis based on ${userRashi} sign and ${userNakshatra} Nakshatra.
            • **Current Mahadasha & Antardasha Influence**: Explain how the current Dasha ruler affects life events, mindset, and opportunities.
            ${if (partnerChart != null) "• **Ashtakoot Gun Milan & Compatibility Analysis**: Comprehensive evaluation of Gun Milan points, Nadi/Gana/Bhakoot harmony, and 7th House Kalatra Bhava dynamics." else ""}
            
            📅 **2. Multi-Year Detailed Timeline & Milestone Forecast**
            Provide specific yearly and monthly windows (2026, 2027, 2028, and beyond) detailing exact timing, opportunities, favorable transits, and potential milestone events.
            
            💡 **3. Practical Astrological Suggestions & Guidance**
            • Provide 3 to 5 clear, highly actionable real-world suggestions that the user can implement immediately in their personal life, career, or relationship.
            
            ✨ **4. Auspicious Alignments & Positive Suggestions**
            • **Daily Mindset & Focus Suggestions**: Positive habits, mental focus areas, and daily routines aligned with planetary energy.
            • **Auspicious Days & Lucky Color Tones**: Favorable days of the week and lucky colors to boost confidence.
            • **Charity & Community Service Suggestions**: Meaningful acts of service or donations to balance planetary vibrations.
            
            🤝 **5. Personal Astrologer Guidance for $userName ${if (partnerChart != null) "& ${partnerChart.name}" else ""}**
            A warm, encouraging, multi-sentence personal note addressed directly to $userName with wisdom and positivity.
        """.trimIndent()

        if (!apiKey.isNullOrBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val jsonPayload = JSONObject()
                val contentsArray = JSONArray()

                // Sanitize previous history to ensure alternating user/model turns
                var lastRole: String? = null
                for ((sender, text) in previousMessages) {
                    if (text.isBlank()) continue
                    val role = if (sender == "user") "user" else "model"
                    if (role != lastRole) {
                        val turnObj = JSONObject()
                        val turnParts = JSONArray()
                        turnParts.put(JSONObject().put("text", text))
                        turnObj.put("role", role)
                        turnObj.put("parts", turnParts)
                        contentsArray.put(turnObj)
                        lastRole = role
                    }
                }

                // Ensure history ends with 'model' so appending current 'user' question maintains alternating sequence
                if (lastRole == "user" && contentsArray.length() > 0) {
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
                
                val modelsToTry = listOf("gemini-2.5-flash", "gemini-1.5-flash", "gemini-2.0-flash", "gemini-1.5-pro")
                for (modelName in modelsToTry) {
                    try {
                        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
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
                        } else {
                            response.close()
                        }
                    } catch (_: Exception) {
                        // try next model
                    }
                }
            } catch (_: Exception) {
                // Fall back gracefully to local astrological engine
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

        val socFooter = "\n\n✨ *Calculated by AstroKundali Vedic Engine*"

        // 1. Check for Mathematical Expressions (e.g. 25 + 15, 360 / 27, 108 * 4)
        val mathResult = tryEvaluateMathExpression(question)
        if (mathResult != null) {
            return mathResult + socFooter
        }

        // 2. Check for Age & Date Calculations (avoid matching 'marriage' or 'marage')
        val isAgeQuery = qLower.contains(Regex("""\bage\b""")) || qLower.contains("how old") || qLower.contains("date of birth") || qLower.contains("calculate my age")
        if (isAgeQuery && !qLower.contains("marage") && !qLower.contains("marriage")) {
            val ageResult = calculateAgeFromChart(chart)
            if (ageResult != null) {
                return ageResult + socFooter
            }
        }

        // 3. Check for Ashtakoot Gun Milan / Compatibility Calculations ONLY when asked or matching query
        val isMatchingQuery = qLower.contains("gun milan") || qLower.contains("compatibility") || qLower.contains("ashtakoot") || qLower.contains("matching") || qLower.contains("gunmilan") || qLower.contains("gun milan score") || qLower.contains("points score") || (partnerChart != null && (qLower.contains("partner") || qLower.contains("both of us") || qLower.contains("our marriage") || qLower.contains("our compatibility")))
        if (isMatchingQuery) {
            return calculateAshtakoot36Points(chart, partnerChart) + socFooter
        }

        // 4. Check for Specific Planet / House / Nakshatra Placement Questions
        if (qLower.contains("where is") || qLower.contains("which house") || qLower.contains("house lord") || qLower.contains("planet placement") || qLower.contains("nakshatra pada") || qLower.contains("lagna lord") || qLower.contains("sun sign") || qLower.contains("moon sign") || qLower.contains("rashi")) {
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
        if (qLower.contains("manglik") || qLower.contains("sade sati") || qLower.contains("kaal sarp") || qLower.contains("dosha") || qLower.contains("remedy") || qLower.contains("suggestion")) {
            return calculateDoshaReportResponse(chart) + socFooter
        }

        // 8. General Topic Calculations (Career, Marriage, Money, Health, Education, Business, General)
        return calculateDynamicQuestionAnswer(chart, partnerChart, question) + socFooter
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
            🧮 **AstroKundali Computational Math Tool Result**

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
            📅 **Age & Life Cycle Calculation for ${chart.name}**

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
            else -> "Requires Conscious Communication & Guidance ⭐⭐⭐"
        }

        return """
            💑 **Ashtakoot 36-Point Gun Milan Calculation**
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
                🏠 **Vedic Calculation for House $houseNumber (${houseMeanings[houseNumber]})**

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
                    🪐 **Vedic Calculation for ${pos.planet.nameSa} (${pos.planet.name})**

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
            ✨ **Lagna & Planetary Overview for ${chart.name}**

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
            🔢 **Vedic Numerology Calculation for $name**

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
            ⏳ **Vimshottari Dasha Calculation for ${chart.name}**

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

        val suggestionsList = dosha.remedies.joinToString("\n") { "• $it" }

        return """
            🛡️ **Dosha Analysis & Astrological Suggestions Report for ${chart.name}**

            🔥 **Manglik / Kuja Dosha Assessment**: ${if (dosha.hasManglikDosha) "Present (${dosha.manglikSeverity})" else "Absent (Favorable Lagna Balance)"}
            • **Manglik Details**: ${dosha.manglikDetails}
            • **In-Depth Manglik Analysis**: ${dosha.manglikAnalysis}

            ⏳ **Dosha Completion Timeline & Maturation**:
            ${dosha.doshaCompletionTime}

            🪐 **Sade Sati Saturn Phase**: **${dosha.sadeSatiPhase}**
            • **Sade Sati In-Depth Overview**: ${dosha.sadeSatiDetails}

            🐍 **Kaal Sarp Yoga Status**: ${if (dosha.hasKaalSarpDosha) "Active (${dosha.kaalSarpType})" else "Absent — Planetary axis is clear"}

            💡 **Actionable Astrological Suggestions & Practical Guidance**:
            $suggestionsList
            • **Daily Alignment Practice**: Recite 'Om Namah Shivaya' or 'Hanuman Chalisa' 108 times daily for mental peace and planetary balance.
            • **Auspicious Color Alignment**: Incorporate ${chart.details.luckyColors} in your daily attire for positive energy absorption.
        """.trimIndent()
    }

    private fun getHousePlanetsStr(chart: FullKundaliChart?, houseNumber: Int): String {
        if (chart == null) return "None"
        val occupants = chart.planetPositions.filter { it.houseNumber == houseNumber }
        if (occupants.isEmpty()) return "None (Aspects apply)"
        return occupants.joinToString(", ") { "${it.planet.nameSa} (${it.rashi.englishName}, ${String.format(Locale.US, "%.1f°", it.degree)}${if (it.isRetrograde) " Vakri" else ""})" }
    }

    private fun getLordPlacementStr(chart: FullKundaliChart?, houseNumber: Int): String {
        if (chart == null) return "Lord active"
        val lordName = chart.houseSignMap[houseNumber]?.rulingPlanet ?: "Lord"
        val lordPlanetEnum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lordName, ignoreCase = true) || it.nameSa.equals(lordName, ignoreCase = true) }
        if (lordPlanetEnum != null) {
            val pos = chart.planetPositions.firstOrNull { it.planet == lordPlanetEnum }
            if (pos != null) {
                return "**$lordName** placed in House ${pos.houseNumber} (${pos.rashi.englishName}, ${pos.nakshatra})"
            }
        }
        return "**$lordName**"
    }

    private fun getSpouseTraits(h7Sign: ZodiacSign?): String {
        return when (h7Sign) {
            ZodiacSign.ARIES -> "Bold, adventurous, energetic, and action-oriented partner with strong leadership traits."
            ZodiacSign.TAURUS -> "Grounded, practical, artistic, loyal, and loving partner who deeply values financial and home stability."
            ZodiacSign.GEMINI -> "Intellectual, witty, articulate, adaptable, and versatile partner who thrives on mental engagement and communication."
            ZodiacSign.CANCER -> "Nurturing, deeply caring, emotional, family-oriented, and highly empathetic life partner."
            ZodiacSign.LEO -> "Charismatic, noble, dignified, expressive, warm-hearted, and confident partner with a magnetic presence."
            ZodiacSign.VIRGO -> "Analytical, organized, detail-oriented, supportive, refined, and highly practical partner."
            ZodiacSign.LIBRA -> "Charming, diplomatic, artistic, romantic, fair-minded, and aesthetically inclined life partner."
            ZodiacSign.SCORPIO -> "Intense, deeply loyal, transformative, intuitive, protective, and devoted life partner."
            ZodiacSign.SAGITTARIUS -> "Philosophical, optimistic, independent, adventure-loving, spiritual, and broad-minded partner."
            ZodiacSign.CAPRICORN -> "Mature, structured, highly disciplined, goal-driven, steadfast, and deeply reliable life partner."
            ZodiacSign.AQUARIUS -> "Innovative, humanitarian, intellectually independent, progressive, and friendship-oriented partner."
            ZodiacSign.PISCES -> "Gentle, compassionate, highly creative, spiritual, intuitive, and deeply empathetic partner."
            else -> "Harmonious, supportive, and complementary life partner."
        }
    }

    private fun calculateMarriageTimelineText(chart: FullKundaliChart?, currentYear: Int): String {
        if (chart == null) return "• **$currentYear – ${currentYear + 1}**: Active relationship alignment phase."
        val h7 = chart.houseSignMap[7] ?: ZodiacSign.LIBRA
        val lord7 = h7.rulingPlanet
        val dashaPlanet = chart.currentMahadasha.planet.nameSa
        val lordPlanetEnum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord7, ignoreCase = true) || it.nameSa.equals(lord7, ignoreCase = true) }
        val offset = (lordPlanetEnum?.ordinal ?: 0) % 3
        val startYr = currentYear + offset
        val endYr = startYr + 1
        val consolYr = endYr + 1

        val reason = when (offset) {
            0 -> "Active 7th House (${h7.englishName}) alignment during current **$dashaPlanet Mahadasha** creates prime planetary support for engagement, marriage proposals, or meeting a partner."
            1 -> "Upcoming transit over your 7th House axis (${h7.englishName}) in **$startYr – $endYr** opens a high-probability window for finalizing marriage plans with a compatible partner."
            else -> "Dasha sub-period shift in **$startYr – $endYr** activating your 7th Lord (**$lord7**) brings strong planetary support for engagement and long-term commitment."
        }

        return """
            • **$startYr – $endYr ⭐⭐⭐⭐⭐ (Peak Relationship Window)**: $reason
            • **$consolYr**: Establishing marital harmony, shared home creation, and family consolidation.
        """.trimIndent()
    }

    private fun getMarriageSuggestions(chart: FullKundaliChart?): List<String> {
        if (chart == null) return listOf("Maintain open, honest communication with your partner.", "Establish joint long-term goals.")
        val h7 = chart.houseSignMap[7] ?: ZodiacSign.LIBRA
        val lord7 = h7.rulingPlanet
        val list = mutableListOf<String>()

        val signTip = when (h7.element) {
            "Air" -> "Prioritize open intellectual discussions, shared hobbies, and regular verbal expression to nurture mental closeness with your 7th House (${h7.englishName}) energy."
            "Fire" -> "Encourage mutual independence, joint physical activities, and outdoor adventures to channel energetic passion constructively."
            "Earth" -> "Focus on mutual commitment, long-term financial stability, and patient trust-building as trust develops steadily over time."
            "Water" -> "Cultivate deep emotional security, empathetic listening, and a soothing home atmosphere for quality time together."
            else -> "Maintain open, respectful dialogue and shared core values."
        }
        list.add(signTip)

        if (chart.doshaReport.hasManglikDosha) {
            list.add("Harmonize Mars energy by reciting Hanuman Chalisa on Tuesdays (${chart.doshaReport.manglikSeverity} Manglik Intensity) and seeking a partner with complementary fire/earth balance.")
        } else {
            list.add("Capitalize on your non-Manglik chart balance to build joint wealth, family prosperity, and shared financial investments with your partner.")
        }

        val lordTip = when (lord7.uppercase()) {
            "MERCURY", "BUDH" -> "Recite 'Om Budhaya Namah' on Wednesdays and keep communication transparent during planetary retrogrades."
            "SATURN", "SHANI" -> "Recite 'Om Sham Shanayscharaya Namah' on Saturdays and cultivate patience in long-term relationship commitments."
            "VENUS", "SHUKRA" -> "Recite 'Om Shukraya Namah' on Fridays and incorporate soft pink or white tones in your attire for relationship harmony."
            "JUPITER", "GURU" -> "Recite 'Om Gram Greem Grom Sah Gurave Namah' on Thursdays and seek wisdom and mutual respect in joint decisions."
            "MARS", "MANGAL" -> "Recite 'Om Angarkaya Namah' on Tuesdays and practice mindful patience during high-energy discussions."
            "SUN", "SURYA" -> "Recite 'Om Suryaya Namah' at sunrise and maintain noble, generous communication with your partner."
            "MOON", "CHANDRA" -> "Recite 'Om Som Somaya Namah' on Mondays and keep liquid water offerings for emotional peace."
            else -> "Recite 'Om Namah Shivaya' daily for relationship grace and marital peace."
        }
        list.add(lordTip)

        return list
    }

    private fun getCareerDomains(h10Sign: ZodiacSign?): String {
        return when (h10Sign) {
            ZodiacSign.ARIES -> "Executive Leadership, Defense, Engineering, Sports Management, Surgery, Entrepreneurship."
            ZodiacSign.TAURUS -> "Corporate Banking, Asset Management, Real Estate, Luxury Branding, Interior Design, Gastronomy."
            ZodiacSign.GEMINI -> "IT & Software Engineering, Digital Media, Journalism, Marketing, Analytics, Public Relations."
            ZodiacSign.CANCER -> "Healthcare, Education, Hospitality, HR Management, Public Administration, Marine Industries."
            ZodiacSign.LEO -> "Civil Services, Corporate Governance, Political Strategy, Brand Management, Executive Leadership."
            ZodiacSign.VIRGO -> "Financial Auditing, Data Science, Medical Research, Operations Management, Quality Assurance."
            ZodiacSign.LIBRA -> "Legal Practice, Corporate Diplomacy, Fashion, Architecture, Public Relations, Interior Design."
            ZodiacSign.SCORPIO -> "Cyber Security, Intelligence, Pharmaceutical R&D, Forensics, Data Mining, Strategic Finance."
            ZodiacSign.SAGITTARIUS -> "University Academia, Publishing, Corporate Law, International Trade, Strategic Advisory."
            ZodiacSign.CAPRICORN -> "Government Administration, Civil Engineering, Supply Chain, Corporate Finance, Heavy Industry."
            ZodiacSign.AQUARIUS -> "AI & Deep Tech, Aerospace, Social Enterprise, Scientific R&D, Network Architecture."
            ZodiacSign.PISCES -> "Psychology, Creative Arts, Pharmaceuticals, Marine Science, Global Philanthropy, Healing Arts."
            else -> "Management, Technology, Strategy, Leadership, Creative Consultation."
        }
    }

    private fun calculateCareerTimelineText(chart: FullKundaliChart?, currentYear: Int): String {
        if (chart == null) return "• **$currentYear – ${currentYear + 1}**: Phase for professional growth."
        val h10 = chart.houseSignMap[10] ?: ZodiacSign.CAPRICORN
        val lord10 = h10.rulingPlanet
        val dashaPlanet = chart.currentMahadasha.planet.nameSa
        val lordPlanetEnum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord10, ignoreCase = true) || it.nameSa.equals(lord10, ignoreCase = true) }
        val offset = (lordPlanetEnum?.ordinal ?: 0) % 3
        val startYr = currentYear + offset
        val endYr = startYr + 1
        val consolYr = endYr + 2

        val reason = when (offset) {
            0 -> "Favorable 10th House (${h10.englishName}) alignment during **$dashaPlanet Mahadasha** brings peak performance recognition, promotion, or executive leadership opportunities."
            1 -> "Upcoming transit over your 10th Lord (**$lord10**) in **$startYr – $endYr** opens high-probability windows for career transition, salary hike, or new job offers."
            else -> "Dasha sub-period shift in **$startYr – $endYr** activating your 10th House (${h10.englishName}) accelerates skill mastery, professional standing, and business authority."
        }

        return """
            • **$startYr – $endYr ⭐⭐⭐⭐⭐ (Peak Career Growth Window)**: $reason
            • **$startYr – $consolYr**: Sustained authority, team leadership, and financial consolidation in your domain.
        """.trimIndent()
    }

    private fun getCareerSuggestions(chart: FullKundaliChart?): List<String> {
        if (chart == null) return listOf("Focus on continuous skill development and leadership.")
        val h10 = chart.houseSignMap[10] ?: ZodiacSign.CAPRICORN
        val lord10 = h10.rulingPlanet
        val list = mutableListOf<String>()

        val elementTip = when (h10.element) {
            "Fire" -> "Target high-visibility leadership roles, initiate new project drives, and showcase decisive problem-solving in line with your 10th House (${h10.englishName}) drive."
            "Earth" -> "Focus on structured execution, operational efficiency, long-term corporate governance, and financial ROI in your 10th House (${h10.englishName}) domain."
            "Air" -> "Leverage digital communication, cross-functional networking, data insights, and tech frameworks under 10th House (${h10.englishName}) intellect."
            "Water" -> "Build empathetic team cultures, trust-based stakeholder relationships, and intuitive strategic vision under 10th House (${h10.englishName}) sensitivity."
            else -> "Focus on strategic consistency and continuous skill upgrading."
        }
        list.add(elementTip)

        val lordMantra = when (lord10.uppercase()) {
            "SUN", "SURYA" -> "Offer water to Sun at sunrise while reciting 'Om Suryaya Namah' 108 times for public standing and executive authority."
            "SATURN", "SHANI" -> "Maintain strict punctuality, disciplined work ethics, and recite 'Om Sham Shanayscharaya Namah' on Saturdays."
            "MERCURY", "BUDH" -> "Recite 'Om Budhaya Namah' on Wednesdays to boost analytical precision, coding/communication, and negotiation."
            "JUPITER", "GURU" -> "Seek mentorship from senior industry leaders and recite 'Om Gurave Namah' on Thursdays."
            "MARS", "MANGAL" -> "Channel high initiative into physical task execution while reciting 'Om Angarkaya Namah' on Tuesdays."
            "VENUS", "SHUKRA" -> "Enhance workplace presentation, team aesthetics, and corporate diplomacy."
            "MOON", "CHANDRA" -> "Keep mental equilibrium under pressure and practice calm decision-making."
            else -> "Recite 'Om Namah Shivaya' daily for professional clarity and career protection."
        }
        list.add(lordMantra)

        return list
    }

    private fun calculateWealthTimelineText(chart: FullKundaliChart?, currentYear: Int): String {
        if (chart == null) return "• **$currentYear – ${currentYear + 1}**: Financial accumulation phase."
        val h2 = chart.houseSignMap[2] ?: ZodiacSign.TAURUS
        val lord2 = h2.rulingPlanet
        val lordPlanetEnum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord2, ignoreCase = true) || it.nameSa.equals(lord2, ignoreCase = true) }
        val offset = (lordPlanetEnum?.ordinal ?: 0) % 3
        val startYr = currentYear + offset
        val endYr = startYr + 1

        return """
            • **$currentYear**: Focus on structured budgeting, debt reduction, and building liquid emergency reserves.
            • **$startYr – $endYr ⭐⭐⭐⭐⭐ (Financial Acceleration Window)**: Transits activating your 2nd House (${h2.englishName}) and 2nd Lord (**$lord2**) bring salary increases, profitable investments, or asset accumulation.
        """.trimIndent()
    }

    private fun getWealthSuggestions(chart: FullKundaliChart?): List<String> {
        if (chart == null) return listOf("Maintain disciplined monthly savings.")
        val h2 = chart.houseSignMap[2] ?: ZodiacSign.TAURUS
        val list = mutableListOf<String>()

        val strat = when (h2.element) {
            "Fire" -> "Invest in high-growth equities, technological innovations, and energetic venture assets under 2nd House (${h2.englishName}) drive."
            "Earth" -> "Prioritize landed property, precious metals (Gold/Silver), mutual funds, and fixed-income assets under 2nd House (${h2.englishName}) stability."
            "Air" -> "Diversify into digital portfolios, IP/software ventures, communication tech, and trading accounts under 2nd House (${h2.englishName}) intellect."
            "Water" -> "Invest in healthcare/pharma funds, liquid funds, marine/hospitality ventures, and systematic wealth compounding under 2nd House (${h2.englishName}) intuition."
            else -> "Maintain systematic monthly investments in low-risk instruments."
        }
        list.add(strat)

        list.add("Recite 'Mahalakshmi Ashtakam' or 'Om Shreem Hreem Kleem Mahalaxmiyei Namah' on Fridays for steady wealth attraction.")
        return list
    }

    private fun calculateHealthTimelineText(chart: FullKundaliChart?, currentYear: Int): String {
        if (chart == null) return "• **$currentYear**: Vitality maintenance phase."
        val asc = chart.ascendant
        val lord1 = asc.rulingPlanet
        val lordPlanetEnum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord1, ignoreCase = true) || it.nameSa.equals(lord1, ignoreCase = true) }
        val offset = (lordPlanetEnum?.ordinal ?: 0) % 2
        val peakYr = currentYear + offset

        return """
            • **$currentYear**: Focus on building stamina, posture alignment, and regular physical movement tailored to your **${asc.englishName} Ascendant** (${asc.element} element).
            • **$peakYr ⭐⭐⭐⭐⭐**: High vitality, improved immune response, and physical endurance under your active **${chart.currentMahadasha.planet.nameSa} Mahadasha**.
        """.trimIndent()
    }

    private fun getHealthSuggestions(chart: FullKundaliChart?): List<String> {
        if (chart == null) return listOf("Maintain a balanced diet and regular exercise.")
        val asc = chart.ascendant
        val list = mutableListOf<String>()

        val elementAdvice = when (asc.element) {
            "Fire" -> "Manage body heat and physical exhaustion through regular hydration, morning Surya Namaskar, and cooling foods."
            "Earth" -> "Support digestive metabolism and joint flexibility through daily walking, posture stretches, and balanced fiber intake."
            "Air" -> "Calm nervous system activity through 15 minutes of daily Pranayama, structured sleep hygiene, and mindfulness."
            "Water" -> "Maintain lymphatic balance, optimal fluid intake, and emotional serenity through evening meditation."
            else -> "Maintain daily physical exercise and balanced nutrition."
        }
        list.add(elementAdvice)

        if (chart.doshaReport.sadeSatiPhase != "None") {
            list.add("Saturn Sade Sati (${chart.doshaReport.sadeSatiPhase}): Recite Hanuman Chalisa or 'Om Sham Shanayscharaya Namah' on Saturdays for mental fortitude.")
        } else {
            list.add("Recite 'Mahamrityunjaya Mantra' 108 times for health protection, immunity, and overall physical vitality.")
        }

        return list
    }

    private fun calculateDynamicQuestionAnswer(
        chart: FullKundaliChart?,
        partnerChart: FullKundaliChart?,
        question: String
    ): String {
        val qTrimmed = question.trim()
        val qLower = qTrimmed.lowercase()
        val name = chart?.name ?: "Seeker"
        val lagna = chart?.ascendant?.englishName ?: "Aries"
        val lagnaSanskrit = chart?.ascendant?.sanskritName ?: "Mesha"
        val lagnaElement = chart?.ascendant?.element ?: "Fire"
        val rashi = chart?.moonRashi?.englishName ?: "Taurus"
        val rashiSanskrit = chart?.moonRashi?.sanskritName ?: "Vrishabha"
        val nakshatra = chart?.nakshatra ?: "Ashwini"
        val nakshatraLord = chart?.nakshatraLord?.nameSa ?: "Ketu"
        val dasha = chart?.currentMahadasha?.planet?.nameSa ?: "Jupiter"
        val antardasha = chart?.currentAntardasha ?: "Self Sub-Period"
        val dashaStart = chart?.currentMahadasha?.startDate ?: "Current"
        val dashaEnd = chart?.currentMahadasha?.endDate ?: "Future"
        
        val firstLord = chart?.houseSignMap?.get(1)?.rulingPlanet ?: "Mars"
        val secondLord = chart?.houseSignMap?.get(2)?.rulingPlanet ?: "Venus"
        val thirdLord = chart?.houseSignMap?.get(3)?.rulingPlanet ?: "Mercury"
        val fourthLord = chart?.houseSignMap?.get(4)?.rulingPlanet ?: "Moon"
        val fifthLord = chart?.houseSignMap?.get(5)?.rulingPlanet ?: "Sun"
        val sixthLord = chart?.houseSignMap?.get(6)?.rulingPlanet ?: "Mercury"
        val seventhLord = chart?.houseSignMap?.get(7)?.rulingPlanet ?: "Venus"
        val eighthLord = chart?.houseSignMap?.get(8)?.rulingPlanet ?: "Mars"
        val ninthLord = chart?.houseSignMap?.get(9)?.rulingPlanet ?: "Jupiter"
        val tenthLord = chart?.houseSignMap?.get(10)?.rulingPlanet ?: "Saturn"
        val eleventhLord = chart?.houseSignMap?.get(11)?.rulingPlanet ?: "Saturn"
        val twelfthLord = chart?.houseSignMap?.get(12)?.rulingPlanet ?: "Jupiter"

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        val mainAnswer = when {
            // 1. Education / Exams / Studies / Competitive Exams / UPSC / Admission
            qLower.contains("exam") || qLower.contains("study") || qLower.contains("education") || qLower.contains("school") || qLower.contains("college") || qLower.contains("upsc") || qLower.contains("admission") || qLower.contains("degree") || qLower.contains("student") -> {
                val lord5 = chart?.houseSignMap?.get(5)?.rulingPlanet ?: "Sun"
                val lord5Enum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord5, ignoreCase = true) || it.nameSa.equals(lord5, ignoreCase = true) }
                val eduOffset = (lord5Enum?.ordinal ?: 0) % 3
                val eduStart = currentYear + eduOffset
                """
                🎓 **Astrological Calculation & Guidance for Education & Exams for $name**

                🪐 **Specific Chart Placements for Your Query ("$qTrimmed")**:
                • **Ascendant (Lagna)**: **$lagna** ($lagnaSanskrit - $lagnaElement element), governed by ${getLordPlacementStr(chart, 1)}.
                • **5th House (Intellect & Exams)**: Zodiac sign **${chart?.houseSignMap?.get(5)?.englishName}**, Lord ${getLordPlacementStr(chart, 5)}. Occupants: ${getHousePlanetsStr(chart, 5)}.
                • **4th House (Memory & Learning)**: Zodiac sign **${chart?.houseSignMap?.get(4)?.englishName}**, Lord ${getLordPlacementStr(chart, 4)}. Occupants: ${getHousePlanetsStr(chart, 4)}.
                • **6th House (Competitions)**: Zodiac sign **${chart?.houseSignMap?.get(6)?.englishName}**, Lord ${getLordPlacementStr(chart, 6)}. Occupants: ${getHousePlanetsStr(chart, 6)}.
                • **Moon & Nakshatra**: Moon in **$rashi** ($nakshatra Nakshatra, Pada ${chart?.nakshatraPada ?: 1}, Lord: $nakshatraLord).
                • **Active Planetary Period**: Currently in **$dasha Mahadasha** ($dashaStart – $dashaEnd) with **$antardasha**.

                📅 **Target Education Timeline & Exam Windows for $name**:
                • **$currentYear**: Focus on revision and core concepts during active $dasha period.
                • **$eduStart – ${eduStart + 1} ⭐⭐⭐⭐⭐ (Peak Academic Success)**: Highly favorable transit over your 5th house axis (${chart?.houseSignMap?.get(5)?.englishName}), favoring competitive exams and degree admissions.

                💡 **Actionable Astrological Suggestions**:
                1. Practice core analytical study during early morning (Brahma Muhurta) to align with your $lagna Ascendant energy.
                2. Recite 'Om Eim Saraswatyai Namah' 108 times daily before study sessions to strengthen Mercury/Jupiter absorption.
                3. Sit facing North or East to align with positive magnetic currents.

                ✨ **Auspicious Alignments & Positive Suggestions**:
                • **Auspicious Color Tones**: ${chart?.details?.luckyColors ?: "Emerald Green & Bright Yellow"}.
                • **Lucky Gemstone Alignment**: ${chart?.details?.luckyGemstone ?: "Emerald / Yellow Sapphire"}.
                • **Ishta Devata**: ${chart?.details?.ishtaDevata ?: "Goddess Saraswati / Lord Ganesha"}.
                """.trimIndent()
            }

            // 2. Foreign Travel / Abroad / Visa / Immigration / Relocation
            qLower.contains("abroad") || qLower.contains("foreign") || qLower.contains("visa") || qLower.contains("immigration") || qLower.contains("travel") || qLower.contains("relocat") || qLower.contains("settle") || qLower.contains("overseas") -> {
                val lord9 = chart?.houseSignMap?.get(9)?.rulingPlanet ?: "Jupiter"
                val lord9Enum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord9, ignoreCase = true) || it.nameSa.equals(lord9, ignoreCase = true) }
                val travelOffset = (lord9Enum?.ordinal ?: 0) % 3
                val travelStart = currentYear + travelOffset
                """
                ✈️ **Astrological Calculation for Foreign Travel & Relocation for $name**

                🪐 **Specific Chart Placements for Your Query ("$qTrimmed")**:
                • **12th House (Foreign Lands)**: Zodiac sign **${chart?.houseSignMap?.get(12)?.englishName}**, Lord ${getLordPlacementStr(chart, 12)}. Occupants: ${getHousePlanetsStr(chart, 12)}.
                • **9th House (Long Journeys & Fortune)**: Zodiac sign **${chart?.houseSignMap?.get(9)?.englishName}**, Lord ${getLordPlacementStr(chart, 9)}. Occupants: ${getHousePlanetsStr(chart, 9)}.
                • **1st House (Self & Body)**: **$lagna Ascendant**, Lord ${getLordPlacementStr(chart, 1)}.
                • **Moon & Nakshatra**: Moon in **$rashi** ($nakshatra Nakshatra, Ruled by $nakshatraLord).
                • **Active Planetary Period**: Running **$dasha Mahadasha** ($dashaStart to $dashaEnd).

                📅 **Foreign Travel & Visa Milestone Windows for $name**:
                • **$currentYear**: Preparation of documentation and global applications under active $dasha Dasha.
                • **$travelStart – ${travelStart + 1} ⭐⭐⭐⭐⭐ (Auspicious Travel Window)**: Transit activation of your 9th/12th house axis, opening visa approvals and overseas relocation.

                💡 **Actionable Astrological Suggestions**:
                1. Submit key visa applications on Thursdays or Saturdays during waxing Moon.
                2. Recite 'Om Namo Bhagavate Vasudevaya' 108 times for smooth transit and global opportunity.

                ✨ **Auspicious Alignments & Positive Suggestions**:
                • **Auspicious Color Tones**: ${chart?.details?.luckyColors ?: "Royal Blue & Crisp White"}.
                • **Lucky Direction**: ${chart?.details?.luckyDirection ?: "North-West"}.
                """.trimIndent()
            }

            // 3. Property / House / Land / Vehicle / Car Purchase
            qLower.contains("house") || qLower.contains("property") || qLower.contains("flat") || qLower.contains("land") || qLower.contains("car") || qLower.contains("vehicle") || qLower.contains("real estate") || qLower.contains("asset") -> {
                val lord4 = chart?.houseSignMap?.get(4)?.rulingPlanet ?: "Moon"
                val lord4Enum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord4, ignoreCase = true) || it.nameSa.equals(lord4, ignoreCase = true) }
                val propOffset = (lord4Enum?.ordinal ?: 0) % 3
                val propStart = currentYear + propOffset
                """
                🏡 **Astrological Calculation for Property & Assets for $name**

                🪐 **Specific Chart Placements for Your Query ("$qTrimmed")**:
                • **4th House (Property & Vehicles)**: Zodiac sign **${chart?.houseSignMap?.get(4)?.englishName}**, Lord ${getLordPlacementStr(chart, 4)}. Occupants: ${getHousePlanetsStr(chart, 4)}.
                • **1st House (Lagna)**: **$lagna Ascendant**, Lord ${getLordPlacementStr(chart, 1)}.
                • **Planet Occupants**: Mars placement: ${chart?.planetPositions?.firstOrNull { it.planet == VedicPlanet.MARS }?.let { "House ${it.houseNumber} (${it.rashi.englishName})" } ?: "Direct"}; Venus placement: ${chart?.planetPositions?.firstOrNull { it.planet == VedicPlanet.VENUS }?.let { "House ${it.houseNumber} (${it.rashi.englishName})" } ?: "Direct"}.
                • **Active Planetary Period**: **$dasha Mahadasha** ($dashaStart – $dashaEnd).

                📅 **Asset Acquisition Timeline for $name**:
                • **$currentYear**: Financial planning and property search.
                • **$propStart – ${propStart + 1} ⭐⭐⭐⭐⭐ (Prime Asset Window)**: Auspicious planetary transits activate the 4th house (${chart?.houseSignMap?.get(4)?.englishName}), facilitating property purchase or new vehicle registration.

                💡 **Actionable Astrological Suggestions**:
                1. Choose properties with East or North entry orientation to align with Vastu currents.
                2. Perform a traditional Vastu Puja and recite 'Om Vastu Purushaya Namah' before moving in.

                ✨ **Auspicious Colors**: ${chart?.details?.luckyColors ?: "Terra Cotta, Warm Gold & White"}.
                """.trimIndent()
            }

            // 4. Gemstones / Lucky Colors / Lucky Items / Mantras
            qLower.contains("gemstone") || qLower.contains("stone") || qLower.contains("lucky color") || qLower.contains("mantra") || qLower.contains("color") || qLower.contains("wear") || qLower.contains("lucky day") -> """
                💎 **Astrological Gemstone & Auspicious Guidance for $name**

                🪐 **Specific Chart Analysis for Your Query ("$qTrimmed")**:
                • **Ascendant (Lagna) Lord**: Governed by ${getLordPlacementStr(chart, 1)} ($lagna Ascendant).
                • **5th House (Luck & Intellect) Lord**: Governed by ${getLordPlacementStr(chart, 5)} (${chart?.houseSignMap?.get(5)?.englishName}).
                • **9th House (Bhagya & Fortune) Lord**: Governed by ${getLordPlacementStr(chart, 9)} (${chart?.houseSignMap?.get(9)?.englishName}).
                • **Moon Sign & Nakshatra**: Moon in **$rashi** ($nakshatra Nakshatra, Ruled by $nakshatraLord).

                ✨ **Personalized Gemstone & Auspicious Recommendations for $name**:
                • **Primary Life Gemstone**: **${chart?.details?.luckyGemstone ?: "Yellow Sapphire / Emerald"}** set in Gold or Silver, worn on the designated finger on an auspicious morning.
                • **Auspicious Colors**: **${chart?.details?.luckyColors ?: "Gold, Crimson, & White"}**.
                • **Auspicious Days**: **${chart?.details?.luckyDays ?: "Thursday & Sunday"}** for critical decisions.
                • **Ishta Devata**: **${chart?.details?.ishtaDevata ?: "Lord Vishnu / Lord Shiva"}**.

                💡 **Actionable Astrological Suggestions**:
                1. Wear your auspicious color tones on crucial interview or business meeting days.
                2. Recite 'Om Namah Shivaya' 108 times daily for mental peace and planetary balance.
            """.trimIndent()

            // 5. Business / Startup / Trade / Partnership
            qLower.contains("business") || qLower.contains("startup") || qLower.contains("partnership") || qLower.contains("trade") || qLower.contains("entrepreneur") || qLower.contains("company") || qLower.contains("client") -> {
                val lord7 = chart?.houseSignMap?.get(7)?.rulingPlanet ?: "Venus"
                val lord7Enum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord7, ignoreCase = true) || it.nameSa.equals(lord7, ignoreCase = true) }
                val bizOffset = (lord7Enum?.ordinal ?: 0) % 3
                val bizStart = currentYear + bizOffset
                """
                🚀 **Astrological Calculation for Business & Entrepreneurship for $name**

                🪐 **Specific Chart Placements for Your Query ("$qTrimmed")**:
                • **7th House (Commerce & Trade)**: Zodiac sign **${chart?.houseSignMap?.get(7)?.englishName}**, Lord ${getLordPlacementStr(chart, 7)}. Occupants: ${getHousePlanetsStr(chart, 7)}.
                • **10th House (Profession & Authority)**: Zodiac sign **${chart?.houseSignMap?.get(10)?.englishName}**, Lord ${getLordPlacementStr(chart, 10)}. Occupants: ${getHousePlanetsStr(chart, 10)}.
                • **11th House (Financial Gains)**: Zodiac sign **${chart?.houseSignMap?.get(11)?.englishName}**, Lord ${getLordPlacementStr(chart, 11)}. Occupants: ${getHousePlanetsStr(chart, 11)}.
                • **Active Mahadasha**: Running **$dasha Mahadasha** ($dashaStart – $dashaEnd).

                📅 **Business Expansion Timeline for $name**:
                • **$currentYear**: Validation of products/services and client agreements.
                • **$bizStart – ${bizStart + 1} ⭐⭐⭐⭐⭐ (Growth Phase)**: High favorability for new launches and securing investment contracts under $dasha Dasha.

                💡 **Actionable Business Suggestions**:
                1. Sign major contracts on Wednesdays or Fridays during waxing Moon phases.
                2. Keep workplace cash box aligned with your lucky direction (${chart?.details?.luckyDirection ?: "East"}).
                """.trimIndent()
            }

            // 6. Career / Job / Promotion / Salary
            qLower.contains("career") || qLower.contains("job") || qLower.contains("promotion") || qLower.contains("work") || qLower.contains("salary") || qLower.contains("boss") || qLower.contains("office") || qLower.contains("interview") -> {
                val careerTimeline = calculateCareerTimelineText(chart, currentYear)
                val careerDomains = getCareerDomains(chart?.houseSignMap?.get(10))
                val careerSuggList = getCareerSuggestions(chart).mapIndexed { idx, item -> "${idx + 1}. $item" }.joinToString("\n")

                """
                💼 **Comprehensive Career & Professional Destiny Forecast for $name**

                🪐 **Specific Chart Analysis for Your Query ("$qTrimmed")**:
                • **10th House (Karma & Profession)**: In your **$lagna Ascendant** chart, House 10 is **${chart?.houseSignMap?.get(10)?.englishName}**, governed by ${getLordPlacementStr(chart, 10)}. Occupants: ${getHousePlanetsStr(chart, 10)}.
                • **Recommended Career Domains**: $careerDomains
                • **6th House (Service & Work Environment)**: House 6 is **${chart?.houseSignMap?.get(6)?.englishName}**, governed by ${getLordPlacementStr(chart, 6)}. Occupants: ${getHousePlanetsStr(chart, 6)}.
                • **11th House (Income & Financial Growth)**: House 11 is **${chart?.houseSignMap?.get(11)?.englishName}**, governed by ${getLordPlacementStr(chart, 11)}. Occupants: ${getHousePlanetsStr(chart, 11)}.
                • **Moon Sign & Nakshatra**: Moon in **$rashi** ($nakshatra Nakshatra, Pada ${chart?.nakshatraPada ?: 1}, Ruled by $nakshatraLord).
                • **Active Mahadasha**: Currently navigating **$dasha Mahadasha** ($dashaStart – $dashaEnd) with **$antardasha**.

                📅 **Multi-Year Career Timeline & Key Milestones for $name**:
                $careerTimeline

                💡 **Actionable Career Suggestions**:
                $careerSuggList

                ✨ **Auspicious Practices & Suggestions**:
                • **Daily Focus**: Recite 'Om Suryaya Namah' 108 times at sunrise for career vitality.
                • **Auspicious Attire Colors**: ${chart?.details?.luckyColors ?: "Gold, Royal Blue, & Warm Amber"}.
                """.trimIndent()
            }

            // 7. Marriage / Love / Relationship
            qLower.contains("marriage") || qLower.contains("marage") || qLower.contains("love") || qLower.contains("relationship") || qLower.contains("partner") || qLower.contains("spouse") || qLower.contains("wife") || qLower.contains("husband") || qLower.contains("wedding") || qLower.contains("engagement") -> {
                val spouseTraits = getSpouseTraits(chart?.houseSignMap?.get(7))
                val marriageTimeline = calculateMarriageTimelineText(chart, currentYear)
                val marriageSuggList = getMarriageSuggestions(chart).mapIndexed { idx, item -> "${idx + 1}. $item" }.joinToString("\n")

                """
                💖 **Comprehensive Marriage & Relationship Destiny Forecast for $name**

                🪐 **Specific Chart Analysis for Your Query ("$qTrimmed")**:
                • **7th House (Kalatra & Marriage)**: In your **$lagna Ascendant** chart, House 7 is **${chart?.houseSignMap?.get(7)?.englishName}**, governed by ${getLordPlacementStr(chart, 7)}. Occupants: ${getHousePlanetsStr(chart, 7)}.
                • **Spouse Traits & Personality Profile**: $spouseTraits
                • **Venus (Kalatra Karaka)**: Placement: ${chart?.planetPositions?.firstOrNull { it.planet == VedicPlanet.VENUS }?.let { "House ${it.houseNumber} (${it.rashi.englishName}, ${it.nakshatra})" } ?: "Direct"}.
                • **Moon & Nakshatra**: Moon in **$rashi** ($nakshatra Nakshatra, Ruled by $nakshatraLord).
                • **Manglik Status**: ${if (chart?.doshaReport?.hasManglikDosha == true) "Manglik (${chart.doshaReport.manglikSeverity} Intensity) — ${chart.doshaReport.manglikDetails}" else "Non-Manglik Chart — Natural planetary balance in marital houses."}
                • **Active Mahadasha**: Currently running **$dasha Mahadasha** ($dashaStart – $dashaEnd).

                📅 **Detailed Marriage & Relationship Timeline for $name**:
                $marriageTimeline

                💡 **Actionable Suggestions for Relationships**:
                $marriageSuggList

                ✨ **Auspicious Practices & Suggestions**:
                • **Auspicious Attire Colors**: ${chart?.details?.luckyColors ?: "Soft Pink, White, & Rose Gold"}.
                • **Personal Deity**: ${chart?.details?.ishtaDevata ?: "Lord Vishnu / Goddess Lakshmi"}.
                """.trimIndent()
            }

            // 8. Wealth / Finance / Investment / Debt
            qLower.contains("wealth") || qLower.contains("money") || qLower.contains("finance") || qLower.contains("investment") || qLower.contains("savings") || qLower.contains("debt") || qLower.contains("income") || qLower.contains("profit") -> {
                val wealthTimeline = calculateWealthTimelineText(chart, currentYear)
                val wealthSuggList = getWealthSuggestions(chart).mapIndexed { idx, item -> "${idx + 1}. $item" }.joinToString("\n")

                """
                💰 **Comprehensive Wealth & Financial Destiny Forecast for $name**

                🪐 **Specific Chart Analysis for Your Query ("$qTrimmed")**:
                • **2nd House (Wealth Accumulation)**: House 2 is **${chart?.houseSignMap?.get(2)?.englishName}**, governed by ${getLordPlacementStr(chart, 2)}. Occupants: ${getHousePlanetsStr(chart, 2)}.
                • **11th House (Income & Profits)**: House 11 is **${chart?.houseSignMap?.get(11)?.englishName}**, governed by ${getLordPlacementStr(chart, 11)}. Occupants: ${getHousePlanetsStr(chart, 11)}.
                • **Jupiter (Dhana Karaka)**: Placement: ${chart?.planetPositions?.firstOrNull { it.planet == VedicPlanet.JUPITER }?.let { "House ${it.houseNumber} (${it.rashi.englishName}, ${it.nakshatra})" } ?: "Direct"}.
                • **Active Mahadasha**: Running **$dasha Mahadasha** ($dashaStart – $dashaEnd).

                📅 **Multi-Year Financial Timeline for $name**:
                $wealthTimeline

                💡 **Actionable Financial Suggestions**:
                $wealthSuggList

                ✨ **Auspicious Practices & Suggestions**:
                • **Lucky Gemstone Focus**: ${chart?.details?.luckyGemstone ?: "Yellow Sapphire / Emerald"}.
                • **Lucky Direction**: ${chart?.details?.luckyDirection ?: "North / East"}.
                """.trimIndent()
            }

            // 9. Health / Wellness / Mind / Stress
            qLower.contains("health") || qLower.contains("wellness") || qLower.contains("posture") || qLower.contains("back") || qLower.contains("vitality") || qLower.contains("sick") || qLower.contains("doctor") || qLower.contains("stress") || qLower.contains("anxiety") || qLower.contains("mind") -> {
                val healthTimeline = calculateHealthTimelineText(chart, currentYear)
                val healthSuggList = getHealthSuggestions(chart).mapIndexed { idx, item -> "${idx + 1}. $item" }.joinToString("\n")

                """
                🩺 **Comprehensive Health & Vitality Forecast for $name**

                🪐 **Specific Chart Analysis for Your Query ("$qTrimmed")**:
                • **1st House (Lagna & Physical Body)**: **$lagna Ascendant**, Lord ${getLordPlacementStr(chart, 1)}. Occupants: ${getHousePlanetsStr(chart, 1)}.
                • **6th House (Health & Immunity)**: House 6 is **${chart?.houseSignMap?.get(6)?.englishName}**, Lord ${getLordPlacementStr(chart, 6)}. Occupants: ${getHousePlanetsStr(chart, 6)}.
                • **Moon Sign Mental Peace**: Moon in **$rashi** ($nakshatra Nakshatra, Ruled by $nakshatraLord).
                • **Saturn Sade Sati Phase**: **${chart?.doshaReport?.sadeSatiPhase ?: "None"}**.
                • **Active Mahadasha**: Running **$dasha Mahadasha** ($dashaStart – $dashaEnd).

                📅 **Wellness Projections for $name**:
                $healthTimeline

                💡 **Actionable Wellness Suggestions**:
                $healthSuggList

                ✨ **Daily Mantra**: Recite 'Mahamrityunjaya Mantra' 108 times for health protection.
                """.trimIndent()
            }

            // 10. Personality / Strengths / Mindset
            qLower.contains("personality") || qLower.contains("trait") || qLower.contains("strength") || qLower.contains("nature") || qLower.contains("character") || qLower.contains("who am i") -> """
                👤 **Personality, Core Strengths & Destiny Profile for $name**

                🪐 **Specific Chart Analysis for Your Query ("$qTrimmed")**:
                • **Ascendant (Lagna)**: **$lagna** ($lagnaSanskrit - $lagnaElement element). Lord: ${getLordPlacementStr(chart, 1)}. Occupants: ${getHousePlanetsStr(chart, 1)}.
                • **Moon Sign (Emotional Mind)**: **$rashi** ($rashiSanskrit). Nakshatra: **$nakshatra** (Pada ${chart?.nakshatraPada ?: 1}, Ruled by $nakshatraLord).
                • **Sun Sign**: **${chart?.sunSign?.englishName}**.
                • **Vedic Attributes**: Tatva: **${chart?.details?.tatva}** | Gana: **${chart?.details?.gana}** | Nadi: **${chart?.details?.nadi}** | Varna: **${chart?.details?.varna}**.
                • **Active Mahadasha**: **$dasha Mahadasha** ($dashaStart – $dashaEnd).

                💡 **Core Strengths & Guidance for $name**:
                1. **Leadership & Willpower**: Leverage your **$lagna Ascendant** traits (${chart?.ascendant?.traits}) to lead projects.
                2. **Intuitive Vision**: Trust your inner instincts shaped by Moon in **$rashi** ($nakshatra Nakshatra).

                ✨ **Auspicious Elements**:
                • **Auspicious Colors**: ${chart?.details?.luckyColors ?: "Gold, Royal Blue, & White"}.
                • **Personal Deity**: ${chart?.details?.ishtaDevata ?: "Lord Vishnu / Lord Shiva"}.
            """.trimIndent()

            // 11. General Custom Query (Directly answers any specific user query)
            else -> {
                val lord1 = chart?.houseSignMap?.get(1)?.rulingPlanet ?: "Sun"
                val lord1Enum = VedicPlanet.entries.firstOrNull { it.nameEn.equals(lord1, ignoreCase = true) || it.nameSa.equals(lord1, ignoreCase = true) }
                val genOffset = (lord1Enum?.ordinal ?: 0) % 3
                val genStart = currentYear + genOffset
                """
                🔮 **Comprehensive Vedic Astrological Consultation for $name**

                🪐 **Specific Chart Placements for Your Query ("$qTrimmed")**:
                • **Ascendant (Lagna)**: **$lagna** ($lagnaSanskrit), governed by ${getLordPlacementStr(chart, 1)}. Occupants in House 1: ${getHousePlanetsStr(chart, 1)}.
                • **Moon Sign (Rashi)**: **$rashi** ($rashiSanskrit), Nakshatra **$nakshatra** (Pada ${chart?.nakshatraPada ?: 1}, Lord: $nakshatraLord).
                • **House Lords**: 1st Lord ${getLordPlacementStr(chart, 1)}, 5th Lord ${getLordPlacementStr(chart, 5)}, 7th Lord ${getLordPlacementStr(chart, 7)}, and 10th Lord ${getLordPlacementStr(chart, 10)}.
                • **Key Placements**: ${chart?.planetPositions?.take(4)?.joinToString("; ") { "${it.planet.nameSa} in H${it.houseNumber} (${it.rashi.englishName})" }}.
                • **Active Mahadasha**: **$dasha Mahadasha** ($dashaStart – $dashaEnd) with **$antardasha**.

                📅 **Multi-Year Forecast & Planetary Direction for $name**:
                • **$genStart – ${genStart + 1} ⭐⭐⭐⭐⭐**: Favorable transit window where planetary energies align regarding "$qTrimmed".
                • **${genStart + 2} – ${genStart + 4}**: Phase of stability, goal fulfillment, and emotional clarity.

                💡 **Actionable Astrological Suggestions**:
                1. Channel your **$lagna Ascendant** strengths toward structured goals.
                2. Initiate key endeavors during favorable Moon transits.

                ✨ **Auspicious Alignments & Positive Suggestions**:
                • **Auspicious Colors**: ${chart?.details?.luckyColors ?: "Gold, Royal Blue, & Crisp White"}.
                • **Personal Deity**: ${chart?.details?.ishtaDevata ?: "Lord Vishnu / Lord Shiva"}.
                """.trimIndent()
            }
        }

        if (partnerChart != null) {
            val partnerSection = """
                
                
                💑 **Partner Dual Kundali Note (${name} & ${partnerChart.name})**:
                • **Partner Lagna & Moon**: ${partnerChart.name} is born with **${partnerChart.ascendant.englishName} Ascendant** and Moon in **${partnerChart.moonRashi.englishName}** (${partnerChart.nakshatra} Nakshatra).
                • **Combined Synergies**: The alignment between $name ($dasha Mahadasha) and ${partnerChart.name} (${partnerChart.currentMahadasha.planet.nameSa} Mahadasha) provides mutual emotional stability and joint growth in this area.
            """.trimIndent()
            return mainAnswer + partnerSection
        }

        return mainAnswer
    }
}
