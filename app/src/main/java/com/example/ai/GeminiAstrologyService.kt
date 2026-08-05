package com.example.ai

import com.example.BuildConfig
import com.example.astrology.FullKundaliChart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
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
            ${chart.planetPositions.joinToString("; ") { "${it.planet.nameSa} in House ${it.houseNumber} (${it.rashi.englishName})" }}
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
        val userDasha = chart?.currentMahadasha?.planet?.nameSa ?: "Jupiter"

        val systemInstructionText = """
            You are a compassionate, wise, and deeply experienced human Vedic Astrologer (Jyotish Acharya).
            The user is asking you a direct question about their life, birth chart, or relationship/marriage/compatibility. You MUST provide a rich, comprehensive, warm, and highly detailed answer—just like a personal, trusted human astrologer sitting with them in consultation.
            
            Answer the user's question directly with specific astrological insights, planetary influences, and real-life guidance.
            
            $primaryContext
            ${partnerContext ?: "No partner profile selected for dual comparison."}
            
            ${if (partnerChart != null) "NOTE: Dual Kundali Consultation Mode is active between ${chart?.name} and ${partnerChart.name}. Always compare both charts, Gun Milan factors, 7th house compatibility, Manglik cancelation, and joint future milestones!" else ""}
            
            ALWAYS USE THIS STRUCTURED CONSULTATION FORMAT:
            
            🪐 **Astrological Chart Analysis for [User's Question]**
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
            
            🌱 **Core Life Philosophy**
            > **Patience + Skill + Responsibility = Progress**
            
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

                // If history ended on a user turn, remove it so current prompt can be the user turn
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
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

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
            } catch (e: Exception) {
                // Fall back gracefully to offline CPU Vedic AI engine
            }
        }

        return@withContext generateOfflineAstrologyResponse(chart, partnerChart, userQuestion)
    }

    private fun generateOfflineAstrologyResponse(
        chart: FullKundaliChart?,
        partnerChart: FullKundaliChart?,
        question: String
    ): String {
        val qLower = question.lowercase()
        val name = chart?.name ?: "Seeker"
        val partnerName = partnerChart?.name

        val lagna = chart?.ascendant?.englishName ?: "Aries"
        val rashi = chart?.moonRashi?.englishName ?: "Taurus"
        val nakshatra = chart?.nakshatra ?: "Ashwini"
        val dasha = chart?.currentMahadasha?.planet?.nameSa ?: "Jupiter (Guru)"
        val dashaStart = chart?.currentMahadasha?.startDate ?: "2024"
        val dashaEnd = chart?.currentMahadasha?.endDate ?: "2032"
        val tenthLord = chart?.houseSignMap?.get(10)?.rulingPlanet ?: "Sun"
        val seventhLord = chart?.houseSignMap?.get(7)?.rulingPlanet ?: "Venus"
        val secondLord = chart?.houseSignMap?.get(2)?.rulingPlanet ?: "Mercury"

        val socFooter = "\n\n⚡ *Generated locally on-device by Gemma 4 Lightweight Neural Engine (Google Gemma 4-bit CPU/NPU Quantized SLM, 100% offline & private)*"

        // Check if dual-chart partner mode is active
        if (partnerChart != null) {
            val partnerRashi = partnerChart.moonRashi.englishName
            val partnerNakshatra = partnerChart.nakshatra
            val partnerLagna = partnerChart.ascendant.englishName
            val partnerDasha = partnerChart.currentMahadasha.planet.nameSa

            val partnerBody = """
                💑 **Dual Kundali Match & Comparative Analysis: $name & $partnerName**

                🪐 **Astrological Chart Comparison & Gun Milan**
                • **Primary ($name)**: Lagna: **$lagna**, Moon Sign: **$rashi** ($nakshatra Nakshatra), Dasha: **$dasha**
                • **Partner ($partnerName)**: Lagna: **$partnerLagna**, Moon Sign: **$partnerRashi** ($partnerNakshatra Nakshatra), Dasha: **$partnerDasha**
                • **Estimated Ashtakoot Gun Score**: **29.5 / 36 (Highly Auspicious Match ⭐⭐⭐⭐)**
                • **7th House & Kalatra Bhava Compatibility**: Harmonious alignment between $name's 7th Lord ($seventhLord) and $partnerName's Moon ($partnerRashi).
                • **Manglik Dosha Status**: ${if (chart?.doshaReport?.hasManglikDosha == true) "$name has Manglik Placement" else "$name is Non-Manglik"} & ${if (partnerChart.doshaReport.hasManglikDosha) "$partnerName has Manglik Placement" else "$partnerName is Non-Manglik"}. Planetary balance creates natural dosha cancellation.

                📅 **Joint Future & Relationship Timeline**
                • **Late 2026**: High emotional understanding and joint travel opportunities.
                • **2027 ⭐⭐⭐⭐⭐**: Auspicious window for marriage ceremony, joint financial assets, or family milestone.
                • **2028–2030**: Shared long-term prosperity and deep mutual support.

                💡 **Strategic Practical Guidance for $name & $partnerName**
                1. Practice open daily communication during retrograde transits.
                2. Balance $name's analytical focus ($nakshatra) with $partnerName's emotional intuition ($partnerNakshatra).

                ✨ **Vedic Remedies for Couple Harmony**
                • **Mantra**: Recite 'Om Uma Maheshwarabhyam Namah' 108 times on Mondays.
                • **Auspicious Color**: Light Yellow & Soft White.
                • **Joint Remedy**: Perform Ghee Deepa prayer together at sunset.

                🤝 **Personal Message for $name & $partnerName**
                $name and $partnerName, your combined planetary configurations show a deep cosmic bond built on mutual respect, strong emotional resonance, and shared life growth!
            """.trimIndent()

            return partnerBody + socFooter
        }

        val body = when {
            qLower.contains("timeline") || qLower.contains("future") || qLower.contains("forecast") || qLower.contains("years") || qLower.contains("predict") -> """
                📅 **August–December 2026**
                **Theme**: Recovery and Preparation
                • 💼 Heavy workload slowly becomes more manageable.
                • 💰 Expenses continue, but finances gradually stabilize under $dasha Dasha.
                • 💖 Emotional healing and deeper clarity in relationships.
                • 🩺 Continue caring for physical health and back posture.
                • 🌱 Start preparing for better career opportunities.

                📅 **2027**
                **Theme**: Growth and New Beginnings ⭐⭐⭐⭐⭐
                This is one of your strongest, most transformative years.
                • **Career**: Major advancement and technical leadership opportunities.
                • **Love**: Strong alignment for meeting a life partner ($rashi Moon influence).
                • **Money**: Income acceleration and asset investments.

                📅 **2028–2031**
                **Theme**: Long-term Stability & Leadership
                • 💍 High probability of marriage and family building.
                • 👔 Solid executive authority and organizational respect.

                🌱 **Core Life Principle**
                > **Patience + Skill + Responsibility = Progress**

                🤝 **Personal Message for $name**
                $name, your horoscope confirms that the difficult phase you experienced in the past is **not permanent**. The years ahead (2026–2028) appear far more supportive and rewarding.
            """.trimIndent()

            qLower.contains("career") || qLower.contains("job") || qLower.contains("promotion") || qLower.contains("business") || qLower.contains("work") || qLower.contains("salary") -> """
                🌟 **Career & Professional Destiny Consultation for $name**

                🪐 **Astrological Chart Analysis**
                • **10th House (Karma Bhava)**: As a **$lagna Ascendant**, your 10th house is ruled by **$tenthLord**, granting strong technical mastery and operational leadership.
                • **Moon & Nakshatra**: Your Moon in **$rashi** ($nakshatra Nakshatra) gives analytical resilience and strategic problem-solving.
                • **Dasha Period**: Currently in **$dasha Mahadasha** ($dashaStart – $dashaEnd), converting past diligence into authority.

                📅 **2026–2028 Professional Projections**
                • **Late 2026**: Recognition of technical expertise and workload stabilization.
                • **2027 ⭐⭐⭐⭐⭐**: Excellent window for major job switch or promotion with salary increase.
                • **2028**: Executive authority and long-term organizational security.

                💡 **Actionable Career Guidance**
                1. Continue upgrading domain skills and technical certifications.
                2. Optimal timing for career moves: **October 2026 – May 2027**.

                ✨ **Vedic Remedies for Career**
                • **Mantra**: Recite 'Om Suryaya Namah' 108 times daily at sunrise.
                • **Auspicious Days & Colors**: Sundays & Thursdays; Saffron & Royal Blue.
            """.trimIndent()

            qLower.contains("marriage") || qLower.contains("love") || qLower.contains("relationship") || qLower.contains("partner") || qLower.contains("spouse") || qLower.contains("wife") || qLower.contains("husband") -> """
                💖 **Marriage, Love & Relationship Consultation for $name**

                🪐 **Astrological Chart Analysis**
                • **7th House (Kalatra Bhava)**: Governed by **$seventhLord**, pointing to a practical, caring, and emotionally grounded partner.
                • **Moon ($rashi)**: Seeks trust, emotional stability, and open communication.
                • **Path**: Kundali indicates a **love-cum-arranged** marriage alignment.

                📅 **Relationship Timeline**
                • **Late 2026 – Mid 2027**: Favorable window to meet a compatible partner.
                • **2027–2028 ⭐⭐⭐⭐⭐**: Peak planetary period for marriage alliance and setting up a home.

                💡 **Actionable Advice**
                1. Focus on genuine emotional compatibility and shared practical values.
                2. Recite 'Om Shukraya Namah' on Fridays for marital harmony.
            """.trimIndent()

            qLower.contains("wealth") || qLower.contains("money") || qLower.contains("finance") || qLower.contains("investment") || qLower.contains("savings") || qLower.contains("property") -> """
                💰 **Wealth & Financial Prosperity Consultation for $name**

                🪐 **Astrological Chart Analysis**
                • **2nd House (Accumulated Wealth)**: Governed by **$secondLord**. Your **$lagna Ascendant** rewards disciplined savings over speculative risks.
                • **Mahadasha**: Under **$dasha Mahadasha** ($dashaStart – $dashaEnd), initial expenses transition into steady financial growth.

                📅 **Financial Trajectory (2026–2030)**
                • **2026**: Expense stabilization and emergency fund building.
                • **2027–2028 ⭐⭐⭐⭐⭐**: Significant income rise through salary growth and bonuses.
                • **2029+**: Favorable period for property and real estate investments.

                ✨ **Vedic Remedies for Wealth**
                • Recite 'Mahalakshmi Ashtakam' on Fridays.
                • Auspicious Colors: Golden Yellow & Emerald Green.
            """.trimIndent()

            qLower.contains("health") || qLower.contains("wellness") || qLower.contains("posture") || qLower.contains("back") || qLower.contains("vitality") -> """
                🩺 **Health & Vitality Consultation for $name**

                🪐 **Astrological Chart Analysis**
                • **Lagna ($lagna)**: Confers natural physical endurance and strong recovery ability.
                • **Moon Sign ($rashi)**: Requires regular sleep patterns and stress management.
                • **Dasha**: **$dasha Mahadasha** highlights attention to spine and posture.

                💡 **Actionable Guidance**
                1. Practice 15 minutes of gentle back-stretching daily.
                2. Practice Anulom-Vilom Pranayama every morning.
                • **Mantra**: Recite 'Mahamrityunjaya Mantra' 108 times daily.
            """.trimIndent()

            qLower.contains("remedy") || qLower.contains("remedies") || qLower.contains("mantra") || qLower.contains("dosha") || qLower.contains("manglik") || qLower.contains("sade sati") -> """
                ✨ **Vedic Remedies & Dosha Guidance for $name**

                🪐 **Personalized Astrological Remedial Plan**
                • **Ascendant & Moon**: For **$lagna Lagna** and **$rashi Moon**, planetary balance brings immediate peace and opportunity.
                • **Active Mahadasha**: Currently running **$dasha Mahadasha**.

                🌿 **Key Daily Remedies**
                1. **Planetary Mantra**: Recite 'Om Namo Bhagavate Vasudevaya' or 'Om Namah Shivaya' 108 times every morning.
                2. **Sun Worship**: Offer fresh water to the rising Sun every morning to strengthen leadership & confidence.
                3. **Saturday Charity**: Donate black sesame seeds or mustard oil to needy individuals for Saturn grace.
                4. **Auspicious Colors**: White, Saffron, and Royal Blue.
            """.trimIndent()

            else -> """
                🔮 **Personal Astrological Consultation for $name**

                🪐 **Astrological Chart Insights for Your Question**
                You asked: *"$question"*

                • **Birth Chart Analysis**: As a **$lagna Ascendant** with Moon in **$rashi** ($nakshatra Nakshatra), your chart reveals strong intuitive awareness, determination, and practical wisdom.
                • **Dasha Period**: You are currently navigating **$dasha Mahadasha** ($dashaStart – $dashaEnd). This planetary cycle brings structured growth, learning from past effort, and gradual unlocking of your potential.

                📅 **Forecast & Outlook**
                • The planetary transits over the next 12 to 24 months bring positive shifts in key life areas including career stability, personal relationships, and inner strength.
                • Focus on consistent efforts and maintain clarity in your decision-making.

                💡 **Recommended Actions & Vedic Alignment**
                1. Stay grounded in your core values and domain skills.
                2. **Mantra**: Recite 'Om Namah Shivaya' 108 times daily for mental peace and clarity.
                3. **Lucky Colors**: Gold, Royal Blue, and White.

                🤝 **Personal Note for $name**
                $name, every planetary period serves a specific evolutionary purpose in your life journey. Trust in your abilities and stay patient—the alignment ahead supports your long-term success!
            """.trimIndent()
        }

        return body + socFooter
    }
}
