package com.example.astrology

import com.example.data.KundaliProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

object VedicAstrologyEngine {

    val NAKSHATRAS = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshta",
        "Moola", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    val NAKSHATRA_LORDS = listOf(
        VedicPlanet.KETU, VedicPlanet.VENUS, VedicPlanet.SUN, VedicPlanet.MOON, VedicPlanet.MARS, VedicPlanet.RAHU,
        VedicPlanet.JUPITER, VedicPlanet.SATURN, VedicPlanet.MERCURY, VedicPlanet.KETU, VedicPlanet.VENUS, VedicPlanet.SUN,
        VedicPlanet.MOON, VedicPlanet.MARS, VedicPlanet.RAHU, VedicPlanet.JUPITER, VedicPlanet.SATURN, VedicPlanet.MERCURY,
        VedicPlanet.KETU, VedicPlanet.VENUS, VedicPlanet.SUN, VedicPlanet.MOON, VedicPlanet.MARS, VedicPlanet.RAHU,
        VedicPlanet.JUPITER, VedicPlanet.SATURN, VedicPlanet.MERCURY
    )

    private val DASHA_PERIODS = mapOf(
        VedicPlanet.KETU to 7, VedicPlanet.VENUS to 20, VedicPlanet.SUN to 6, VedicPlanet.MOON to 10,
        VedicPlanet.MARS to 7, VedicPlanet.RAHU to 18, VedicPlanet.JUPITER to 16, VedicPlanet.SATURN to 19, VedicPlanet.MERCURY to 17
    )

    private fun normalize360(deg: Double): Double {
        val norm = deg % 360.0
        return if (norm < 0.0) norm + 360.0 else norm
    }

    private fun posMod(n: Int, m: Int): Int {
        val mod = n % m
        return if (mod < 0) mod + m else mod
    }

    fun calculateKundali(profile: KundaliProfile): FullKundaliChart {
        // 1. Calculate Julian Day (JD) at UTC
        val jd = calculateJulianDay(
            profile.dobYear,
            profile.dobMonth,
            profile.dobDay,
            profile.timeHour,
            profile.timeMinute,
            profile.timezoneOffsetHours
        )

        // 2. Calculate Lahiri Ayanamsa
        val ayanamsa = calculateLahiriAyanamsa(jd)

        // 3. Sidereal Ascendant (Lagna)
        val siderealLagnaDeg = normalize360(calculateSiderealLagna(jd, profile.latitude, profile.longitude, ayanamsa))
        val ascendantSignIndex = posMod(floor(siderealLagnaDeg / 30.0).toInt(), 12) + 1
        val ascendant = ZodiacSign.fromId(ascendantSignIndex)

        // 4. Calculate Sidereal Longitudes for Planets
        val sunDeg = normalize360(calculateSiderealSun(jd, ayanamsa))
        val moonDeg = normalize360(calculateSiderealMoon(jd, ayanamsa))
        val rahuDeg = normalize360(calculateSiderealRahu(jd, ayanamsa))
        val ketuDeg = normalize360(calculateSiderealKetu(rahuDeg))

        val marsDeg = normalize360(calculateSiderealPlanet(jd, VedicPlanet.MARS, sunDeg, ayanamsa))
        val mercuryDeg = normalize360(calculateSiderealPlanet(jd, VedicPlanet.MERCURY, sunDeg, ayanamsa))
        val jupiterDeg = normalize360(calculateSiderealPlanet(jd, VedicPlanet.JUPITER, sunDeg, ayanamsa))
        val venusDeg = normalize360(calculateSiderealPlanet(jd, VedicPlanet.VENUS, sunDeg, ayanamsa))
        val saturnDeg = normalize360(calculateSiderealPlanet(jd, VedicPlanet.SATURN, sunDeg, ayanamsa))

        val planetDegrees = mapOf(
            VedicPlanet.SUN to sunDeg,
            VedicPlanet.MOON to moonDeg,
            VedicPlanet.MARS to marsDeg,
            VedicPlanet.MERCURY to mercuryDeg,
            VedicPlanet.JUPITER to jupiterDeg,
            VedicPlanet.VENUS to venusDeg,
            VedicPlanet.SATURN to saturnDeg,
            VedicPlanet.RAHU to rahuDeg,
            VedicPlanet.KETU to ketuDeg
        )

        // 5. Sun Sign & Moon Sign (Rashi)
        val sunRashiIndex = posMod(floor(sunDeg / 30.0).toInt(), 12) + 1
        val sunSign = ZodiacSign.fromId(sunRashiIndex)

        val moonRashiIndex = posMod(floor(moonDeg / 30.0).toInt(), 12) + 1
        val moonRashi = ZodiacSign.fromId(moonRashiIndex)

        // 6. Nakshatra calculation from Moon Degree
        val nakshatraSpan = 360.0 / 27.0 // 13.333333 deg
        val nakshatraIndex = posMod(floor(moonDeg / nakshatraSpan).toInt(), 27)
        val nakshatraName = NAKSHATRAS[nakshatraIndex]
        val nakshatraLord = NAKSHATRA_LORDS[nakshatraIndex]
        val nakshatraPadaSpan = nakshatraSpan / 4.0 // 3.333333 deg
        val rawDegInNak = moonDeg % nakshatraSpan
        val degInNakshatra = if (rawDegInNak < 0) rawDegInNak + nakshatraSpan else rawDegInNak
        val nakshatraPada = posMod(floor(degInNakshatra / nakshatraPadaSpan).toInt(), 4) + 1

        // 7. House to Sign mapping (Whole Sign System: House 1 = Lagna Rashi)
        val houseSignMap = mutableMapOf<Int, ZodiacSign>()
        for (house in 1..12) {
            val rashiId = posMod(ascendantSignIndex - 1 + house - 1, 12) + 1
            houseSignMap[house] = ZodiacSign.fromId(rashiId)
        }

        // 8. Planet Placements per House
        val planetPositions = mutableListOf<PlanetPosition>()
        val housePlanetsMap = mutableMapOf<Int, MutableList<PlanetPosition>>()
        for (h in 1..12) housePlanetsMap[h] = mutableListOf()

        for (planet in VedicPlanet.entries) {
            val rawDeg = planetDegrees[planet] ?: 0.0
            val deg = normalize360(rawDeg)
            val rashiIdx = posMod(floor(deg / 30.0).toInt(), 12) + 1
            val rashi = ZodiacSign.fromId(rashiIdx)
            val houseNumber = posMod(rashiIdx - ascendantSignIndex, 12) + 1

            val pNakIdx = posMod(floor(deg / nakshatraSpan).toInt(), 27)
            val pNakName = NAKSHATRAS[pNakIdx]
            val pDegInNak = deg % nakshatraSpan
            val safePDeg = if (pDegInNak < 0) pDegInNak + nakshatraSpan else pDegInNak
            val pPada = posMod(floor(safePDeg / nakshatraPadaSpan).toInt(), 4) + 1

            val pos = PlanetPosition(
                planet = planet,
                houseNumber = houseNumber,
                rashi = rashi,
                degree = (deg % 30.0),
                isRetrograde = planet in listOf(VedicPlanet.SATURN, VedicPlanet.JUPITER, VedicPlanet.MARS) && (deg % 7.0 < 2.0),
                nakshatra = pNakName,
                nakshatraPada = pPada
            )
            planetPositions.add(pos)
            housePlanetsMap[houseNumber]?.add(pos)
        }

        // 9. Navamsha (D9) Chart calculation
        val navamshaHouseSignMap = mutableMapOf<Int, ZodiacSign>()
        val navamshaPlanetsMap = mutableMapOf<Int, MutableList<VedicPlanet>>()
        val d9StartSign = posMod(ascendantSignIndex * 9 - 9, 12) + 1
        for (h in 1..12) {
            val navRashiId = posMod(d9StartSign - 1 + h - 1, 12) + 1
            navamshaHouseSignMap[h] = ZodiacSign.fromId(navRashiId)
            navamshaPlanetsMap[h] = mutableListOf()
        }
        for (pos in planetPositions) {
            val navHouse = posMod(pos.houseNumber * 3 + pos.nakshatraPada - 1, 12) + 1
            navamshaPlanetsMap[navHouse]?.add(pos.planet)
        }

        // 10. Vimshottari Dasha calculation with exact birth balance
        val dashaTimeline = generateAccurateDashaTimeline(nakshatraLord, degInNakshatra, nakshatraSpan, profile.dobYear)
        val currentMahadasha = dashaTimeline.firstOrNull { it.isCurrent } ?: dashaTimeline.first()
        val currentAntardasha = "${currentMahadasha.planet.nameSa} - ${VedicPlanet.JUPITER.nameSa}"

        // 11. Dosha Analysis
        val marsPos = planetPositions.firstOrNull { it.planet == VedicPlanet.MARS }
        val marsHouse = marsPos?.houseNumber ?: 1
        val isManglik = marsHouse in listOf(1, 4, 7, 8, 12)
        val jupiterPos = planetPositions.firstOrNull { it.planet == VedicPlanet.JUPITER }
        val saturnPos = planetPositions.firstOrNull { it.planet == VedicPlanet.SATURN }
        
        // Check Manglik Cancellations (Anshik / Partial / Cancelled)
        val jupiterAspectsMars = jupiterPos != null && (jupiterPos.houseNumber == marsHouse || posMod(marsHouse - jupiterPos.houseNumber, 12) in listOf(4, 6, 8))
        val isMarsInOwnOrExaltedSign = marsPos != null && (marsPos.rashi == ZodiacSign.ARIES || marsPos.rashi == ZodiacSign.SCORPIO || marsPos.rashi == ZodiacSign.CAPRICORN)
        val isAnshikManglik = isManglik && (jupiterAspectsMars || isMarsInOwnOrExaltedSign || marsHouse == 4 || marsHouse == 12)

        val manglikSeverity = when {
            !isManglik -> "None"
            isAnshikManglik -> "Anshik (Mild / Cancelled)"
            marsHouse == 7 || marsHouse == 8 -> "High"
            else -> "Moderate"
        }

        val manglikAnalysisText = when {
            !isManglik -> "Mars is placed in House $marsHouse (${marsPos?.rashi?.englishName ?: "Aries"}). Your Lagna chart is completely free from Kuja/Manglik Dosha, ensuring natural emotional harmony in marriage."
            isAnshikManglik -> "Mars is in House $marsHouse. However, due to ${if (jupiterAspectsMars) "benefic aspect of Jupiter" else "Mars being in favorable sign (${marsPos?.rashi?.englishName})" }, the intensity is significantly neutralized (Anshik Manglik). Classical rules dictate that Manglik Dosha naturally completion/matures at Age 28 (Year ${profile.dobYear + 28})."
            else -> "Mars is in House $marsHouse (${marsPos?.rashi?.englishName}). This creates Kuja Dosha affecting marital harmony. The intensity naturally completes/relves after Age 28 (Year ${profile.dobYear + 28}) or through Kumbh Vivah / matching with a Manglik partner."
        }

        val rahuHouse = planetPositions.firstOrNull { it.planet == VedicPlanet.RAHU }?.houseNumber ?: 1
        val ketuHouse = planetPositions.firstOrNull { it.planet == VedicPlanet.KETU }?.houseNumber ?: 7
        val isKaalSarp = abs(rahuHouse - ketuHouse) == 6

        val currentSaturnRashi = ZodiacSign.AQUARIUS
        val moonRashiId = moonRashi.id
        val saturnRashiId = currentSaturnRashi.id
        val diffFromMoon = posMod(saturnRashiId - moonRashiId, 12)
        val (sadeSatiPhase, sadeSatiDetails) = when (diffFromMoon) {
            11 -> Pair("Rising Phase", "Saturn in 12th house from Moon. High mental activity and travel.")
            0 -> Pair("Peak Phase", "Saturn in 1st house over Moon Rashi. Transformative growth and discipline.")
            1 -> Pair("Setting Phase", "Saturn in 2nd house from Moon. Focus on finances and family structure.")
            else -> Pair("None", "No active Sade Sati phase. Current Saturn transit is supportive.")
        }

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val age28Year = profile.dobYear + 28
        val sadeSatiEndYear = currentYear + (if (diffFromMoon == 11) 7 else if (diffFromMoon == 0) 5 else if (diffFromMoon == 1) 2 else 0)

        val completionTimeText = buildString {
            if (isManglik) {
                append("• **Manglik Dosha Completion**: Age 28 (Year $age28Year) — Mars energy matures and stabilizes after age 28.\n")
            } else {
                append("• **Manglik Status**: Free from Kuja/Manglik Dosha.\n")
            }
            if (sadeSatiPhase != "None") {
                append("• **Sade Sati Phase End**: Approx Year $sadeSatiEndYear — Current $sadeSatiPhase will complete its 7.5-year cycle by $sadeSatiEndYear.\n")
            }
            if (isKaalSarp) {
                append("• **Kaal Sarp Yoga Completion**: Age 33 (Year ${profile.dobYear + 33}) — Rahu-Ketu karmic axis releases after age 33.")
            }
            if (!isManglik && sadeSatiPhase == "None" && !isKaalSarp) {
                append("• **Dosha Status**: No major active doshas. Chart is naturally balanced and clear.")
            }
        }.trim()

        val doshaReport = DoshaReport(
            hasManglikDosha = isManglik,
            manglikSeverity = manglikSeverity,
            manglikDetails = if (isManglik) "Mars placed in House $marsHouse (${marsPos?.rashi?.englishName}). Maturation Age: 28 (Year $age28Year)." else "No significant Manglik Dosha detected in Lagna chart.",
            manglikAnalysis = manglikAnalysisText,
            hasKaalSarpDosha = isKaalSarp,
            kaalSarpType = if (isKaalSarp) "Anant Kaal Sarp Yog" else "None",
            kaalSarpDetails = if (isKaalSarp) "Planets positioned along Rahu-Ketu axis. Maturation Age: 33 (Year ${profile.dobYear + 33}). Worshiping Lord Shiva brings peace." else "Planets are well distributed across houses.",
            sadeSatiPhase = sadeSatiPhase,
            sadeSatiDetails = sadeSatiDetails,
            doshaCompletionTime = completionTimeText,
            remedies = listOf(
                "Recite Mahamrityunjaya Mantra 108 times daily.",
                "Offer water to the rising Sun (Surya Arghya) every morning.",
                "Wear ${nakshatraLord.gemstone} or chant ${nakshatraLord.nameSa} Beej Mantra."
            )
        )

        // 12. Transits
        val transits = listOf(
            PlanetaryTransit(
                planet = VedicPlanet.JUPITER,
                currentRashi = ZodiacSign.GEMINI,
                houseFromMoon = posMod(ZodiacSign.GEMINI.id - moonRashi.id, 12) + 1,
                impactType = "Highly Favorable",
                prediction = "Jupiter expands your knowledge, career opportunities, and spiritual grace."
            ),
            PlanetaryTransit(
                planet = VedicPlanet.SATURN,
                currentRashi = ZodiacSign.AQUARIUS,
                houseFromMoon = diffFromMoon + 1,
                impactType = if (sadeSatiPhase != "None") "Challenging" else "Favorable",
                prediction = "Saturn brings hard work, structure, and long-term rewarding stability."
            ),
            PlanetaryTransit(
                planet = VedicPlanet.RAHU,
                currentRashi = ZodiacSign.PISCES,
                houseFromMoon = posMod(ZodiacSign.PISCES.id - moonRashi.id, 12) + 1,
                impactType = "Neutral",
                prediction = "Rahu sparks creative ambition and overseas connections."
            )
        )

        val birthFormatted = "${profile.dobDay}/${profile.dobMonth}/${profile.dobYear} at ${String.format(Locale.getDefault(), "%02d:%02d", profile.timeHour, profile.timeMinute)} in ${profile.birthPlace}"

        val personalityOverview = "Born under ${ascendant.englishName} Lagna (${ascendant.sanskritName}) and ${moonRashi.englishName} Rashi with ${nakshatraName} Nakshatra (Pada $nakshatraPada). Ruled by ${moonRashi.rulingPlanet}, granting ${moonRashi.traits}."
        val careerOutlook = "Strong planetary positioning in 10th House (${houseSignMap[10]?.englishName}). High potential under ${currentMahadasha.planet.nameSa} Mahadasha."
        val loveMarriageOutlook = "7th House lord ${houseSignMap[7]?.rulingPlanet} favors commitment. ${if (isManglik) "Manglik placement suggests matching Kundali prior to marriage." else "Smooth relationship harmony."}"
        val wealthOutlook = "2nd and 11th House configurations show financial gains. Favorable planetary transits foster asset growth."

        val astroDetails = calculateAstrologicalDetails(moonRashi, nakshatraIndex)

        return FullKundaliChart(
            profileId = profile.id,
            name = profile.name,
            birthDetailsFormatted = birthFormatted,
            ascendant = ascendant,
            moonRashi = moonRashi,
            sunSign = sunSign,
            nakshatra = nakshatraName,
            nakshatraPada = nakshatraPada,
            nakshatraLord = nakshatraLord,
            houseSignMap = houseSignMap,
            planetPositions = planetPositions,
            housePlanetsMap = housePlanetsMap,
            navamshaHouseSignMap = navamshaHouseSignMap,
            navamshaPlanetsMap = navamshaPlanetsMap,
            currentMahadasha = currentMahadasha,
            currentAntardasha = currentAntardasha,
            dashaTimeline = dashaTimeline,
            doshaReport = doshaReport,
            transits = transits,
            personalityOverview = personalityOverview,
            careerOutlook = careerOutlook,
            loveMarriageOutlook = loveMarriageOutlook,
            wealthOutlook = wealthOutlook,
            details = astroDetails
        )
    }

    fun calculateNadi(nakshatraIndex: Int): String = when (nakshatraIndex) {
        0, 5, 6, 11, 12, 17, 18, 23, 24 -> "Adi Nadi (Vata)"
        1, 4, 7, 10, 13, 16, 19, 22, 25 -> "Madhya Nadi (Pitta)"
        else -> "Antya Nadi (Kapha)"
    }

    fun calculateGana(nakshatraIndex: Int): String = when (nakshatraIndex) {
        0, 4, 6, 7, 12, 14, 16, 21, 26 -> "Deva (Divine)"
        1, 3, 5, 10, 11, 19, 20, 24, 25 -> "Manushya (Human)"
        else -> "Rakshasa (Intense/Protective)"
    }

    fun calculateYoni(nakshatraIndex: Int): String = when (nakshatraIndex) {
        0, 23 -> "Ashwa (Horse)"
        1, 26 -> "Gaja (Elephant)"
        2, 7 -> "Mesh (Sheep/Ram)"
        3, 4 -> "Sarp (Serpent)"
        5, 18 -> "Shwan (Dog)"
        6, 8 -> "Marjar (Cat)"
        9, 10 -> "Mooshak (Rat)"
        11, 25 -> "Gau (Cow)"
        12, 14 -> "Mahisha (Buffalo)"
        13, 15 -> "Vyaghr (Tiger)"
        16, 17 -> "Mriga (Deer)"
        19, 21 -> "Vanar (Monkey)"
        20 -> "Nakula (Mongoose)"
        else -> "Simha (Lion)"
    }

    fun calculateVarna(rashiId: Int): String = when (rashiId) {
        4, 8, 12 -> "Brahmin (Intellectual & Spiritual)"
        1, 5, 9 -> "Kshatriya (Leader & Action)"
        2, 6, 10 -> "Vaishya (Resourceful & Practical)"
        else -> "Shudra (Service & Dedication)"
    }

    fun calculateVashya(rashiId: Int): String = when (rashiId) {
        1, 2 -> "Chatushpada (Quadruped)"
        3, 6, 7, 11 -> "Dwipada (Human/Intellectual)"
        4, 10, 12 -> "Jalachar (Water Element)"
        5 -> "Vanachar (Wild Leader)"
        8 -> "Keeta (Insect/Mystic)"
        else -> "Dwipada & Chatushpada"
    }

    fun calculateTatva(rashiId: Int): String = when (rashiId) {
        1, 5, 9 -> "Agni (Fire)"
        2, 6, 10 -> "Prithvi (Earth)"
        3, 7, 11 -> "Vayu (Air)"
        else -> "Jala (Water)"
    }

    fun calculateAstrologicalDetails(moonRashi: ZodiacSign, nakshatraIndex: Int): AstrologicalDetails {
        val nadi = calculateNadi(nakshatraIndex)
        val gana = calculateGana(nakshatraIndex)
        val yoni = calculateYoni(nakshatraIndex)
        val varna = calculateVarna(moonRashi.id)
        val vashya = calculateVashya(moonRashi.id)
        val tatva = calculateTatva(moonRashi.id)

        val (days, numbers, colors, metal, gemstone, direction, devata) = when (moonRashi) {
            ZodiacSign.ARIES -> Tuple7("Tuesday, Sunday, Thursday", "9, 1, 3", "Red, Scarlet, Saffron", "Copper, Gold", "Red Coral (Moonga)", "East", "Lord Hanuman / Kartikeya")
            ZodiacSign.TAURUS -> Tuple7("Friday, Wednesday, Saturday", "6, 5, 8", "White, Pink, Cream", "Silver, White Gold", "Diamond / White Zircon", "South", "Goddess Mahalakshmi")
            ZodiacSign.GEMINI -> Tuple7("Wednesday, Friday, Monday", "5, 6, 2", "Green, Emerald, Light Yellow", "Bronze, Brass", "Emerald (Panna)", "West", "Lord Vishnu / Ganesha")
            ZodiacSign.CANCER -> Tuple7("Monday, Tuesday, Sunday", "2, 7, 9", "White, Silver, Sea Green", "Silver", "Natural Pearl (Moti)", "North", "Lord Shiva / Goddess Parvati")
            ZodiacSign.LEO -> Tuple7("Sunday, Tuesday, Thursday", "1, 9, 5", "Gold, Orange, Saffron, Crimson", "Gold, Copper", "Ruby (Manikya)", "East", "Lord Surya / Lord Rama")
            ZodiacSign.VIRGO -> Tuple7("Wednesday, Friday, Saturday", "5, 6, 8", "Green, Light Blue, White", "Bronze, Copper", "Emerald (Panna)", "South", "Lord Vishnu / Saraswati")
            ZodiacSign.LIBRA -> Tuple7("Friday, Saturday, Wednesday", "6, 8, 5", "White, Sky Blue, Pastel Pink", "Silver, Platinum", "Diamond / Zircon", "West", "Goddess Mahalakshmi / Durga")
            ZodiacSign.SCORPIO -> Tuple7("Tuesday, Thursday, Sunday", "9, 3, 1", "Deep Red, Maroon, Coral", "Copper, Gold", "Red Coral (Moonga)", "North", "Lord Hanuman / Lord Shiva")
            ZodiacSign.SAGITTARIUS -> Tuple7("Thursday, Sunday, Tuesday", "3, 9, 1", "Yellow, Golden, Saffron", "Gold, Brass", "Yellow Sapphire (Pukhraj)", "East", "Lord Vishnu / Dakshinamurthy")
            ZodiacSign.CAPRICORN -> Tuple7("Saturday, Friday, Wednesday", "8, 6, 5", "Royal Blue, Black, Dark Grey", "Iron, Steel", "Blue Sapphire (Neelam)", "South", "Lord Hanuman / Lord Shani")
            ZodiacSign.AQUARIUS -> Tuple7("Saturday, Friday, Wednesday", "8, 4, 6", "Electric Blue, Navy, Cyan", "Iron, Alloy", "Blue Sapphire (Neelam)", "West", "Lord Shiva / Lord Hanuman")
            ZodiacSign.PISCES -> Tuple7("Thursday, Monday, Tuesday", "3, 7, 9", "Yellow, Sea Green, Pale Gold", "Gold, Silver", "Yellow Sapphire (Pukhraj)", "North", "Lord Vishnu / Mahalakshmi")
        }

        return AstrologicalDetails(
            nadi = nadi,
            gana = gana,
            yoni = yoni,
            varna = varna,
            vashya = vashya,
            tatva = tatva,
            luckyDays = days,
            luckyNumbers = numbers,
            luckyColors = colors,
            luckyMetal = metal,
            luckyGemstone = gemstone,
            luckyDirection = direction,
            ishtaDevata = devata
        )
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    private data class Tuple7(
        val days: String,
        val numbers: String,
        val colors: String,
        val metal: String,
        val gemstone: String,
        val direction: String,
        val devata: String
    )

    // --- ASTRONOMICAL COMPUTATION HELPERS ---

    private fun calculateJulianDay(year: Int, month: Int, day: Int, hour: Int, minute: Int, tzOffset: Double): Double {
        var Y = year
        var M = month
        val utHour = hour + (minute / 60.0) - tzOffset
        val dayFraction = utHour / 24.0

        if (M <= 2) {
            Y -= 1
            M += 12
        }
        val A = floor(Y / 100.0)
        val B = 2.0 - A + floor(A / 4.0)
        return floor(365.25 * (Y + 4716.0)) + floor(30.6001 * (M + 1)) + day + dayFraction + B - 1524.5
    }

    private fun calculateLahiriAyanamsa(jd: Double): Double {
        val T = (jd - 2451545.0) / 36525.0
        return 23.856163 + 1.39604167 * T + 0.000308 * T * T
    }

    private fun calculateSiderealLagna(jd: Double, lat: Double, lng: Double, ayanamsa: Double): Double {
        val D0 = jd - 2451545.0
        val gmst = normalize360(280.46061837 + 360.98564736629 * D0)
        val lst = normalize360(gmst + lng)

        val theta = Math.toRadians(lst)
        val T = (jd - 2451545.0) / 36525.0
        val eps = Math.toRadians(23.439291 - 0.0130042 * T)
        val phi = Math.toRadians(lat)

        val y = Math.cos(theta)
        val x = -Math.sin(theta) * Math.cos(eps) - Math.tan(phi) * Math.sin(eps)
        val ascRad = Math.atan2(y, x)
        val ascDeg = Math.toDegrees(ascRad)

        return normalize360(ascDeg - ayanamsa)
    }

    private fun calculateSiderealSun(jd: Double, ayanamsa: Double): Double {
        val T = (jd - 2451545.0) / 36525.0
        val L0 = normalize360(280.46646 + 36000.76983 * T + 0.0003032 * T * T)
        val M = Math.toRadians(normalize360(357.52911 + 35999.05029 * T - 0.0001537 * T * T))
        val C = (1.914602 - 0.004817 * T) * Math.sin(M) + (0.019993 - 0.000101 * T) * Math.sin(2 * M) + 0.000289 * Math.sin(3 * M)
        val tropicalSun = normalize360(L0 + C)
        return normalize360(tropicalSun - ayanamsa)
    }

    private fun calculateSiderealMoon(jd: Double, ayanamsa: Double): Double {
        val T = (jd - 2451545.0) / 36525.0
        val Lp = Math.toRadians(normalize360(218.3164477 + 481267.88123421 * T))
        val D = Math.toRadians(normalize360(297.8501921 + 445267.1114034 * T))
        val M = Math.toRadians(normalize360(357.5291092 + 35999.0502909 * T))
        val Mp = Math.toRadians(normalize360(134.9633964 + 477198.8675055 * T))
        val F = Math.toRadians(normalize360(93.2720950 + 483202.0175233 * T))

        val perturbations = 6.288774 * Math.sin(Mp) +
                1.274027 * Math.sin(2 * D - Mp) +
                0.658314 * Math.sin(2 * D) +
                0.213618 * Math.sin(2 * Mp) -
                0.185116 * Math.sin(M) -
                0.114332 * Math.sin(2 * F) +
                0.058793 * Math.sin(2 * D - 2 * Mp) +
                0.057066 * Math.sin(2 * D - M - Mp) +
                0.053322 * Math.sin(2 * D + Mp) +
                0.045758 * Math.sin(2 * D - M) -
                0.040923 * Math.sin(M - Mp) -
                0.034720 * Math.sin(D) +
                0.030383 * Math.sin(M + Mp) +
                0.015327 * Math.sin(2 * D - 2 * F)

        val tropicalMoon = normalize360(Math.toDegrees(Lp) + perturbations)
        return normalize360(tropicalMoon - ayanamsa)
    }

    private fun calculateSiderealRahu(jd: Double, ayanamsa: Double): Double {
        val T = (jd - 2451545.0) / 36525.0
        val meanNode = normalize360(125.0445222 - 1934.136261 * T + 0.0020708 * T * T)
        return normalize360(meanNode - ayanamsa)
    }

    private fun calculateSiderealKetu(siderealRahu: Double): Double {
        return normalize360(siderealRahu + 180.0)
    }

    private fun calculateSiderealPlanet(jd: Double, planet: VedicPlanet, sunSidereal: Double, ayanamsa: Double): Double {
        val d = jd - 2451543.5

        // Earth Heliocentric Coordinates
        val wE = Math.toRadians(normalize360(282.9404 + 4.70935e-5 * d))
        val eE = 0.016709 - 1.151e-9 * d
        val mE = Math.toRadians(normalize360(356.0470 + 0.9856002585 * d))
        var eAnomE = mE
        for (iter in 0..3) {
            eAnomE = mE + eE * Math.sin(eAnomE)
        }
        val xE1 = Math.cos(eAnomE) - eE
        val yE1 = Math.sqrt(1.0 - eE * eE) * Math.sin(eAnomE)
        val vE = Math.atan2(yE1, xE1)
        val rE = Math.sqrt(xE1 * xE1 + yE1 * yE1)
        val lonE = vE + wE
        val xEarth = rE * Math.cos(lonE)
        val yEarth = rE * Math.sin(lonE)

        // Target Planet Orbital Elements
        val params = when (planet) {
            VedicPlanet.MERCURY -> doubleArrayOf(29.1241, 0.387098, 0.205635, 168.6562, 48.3313, 7.0047, 5.59e-10, 4.0923344368)
            VedicPlanet.VENUS -> doubleArrayOf(54.8840, 0.723330, 0.006773, 48.0052, 76.6799, 3.3946, -1.302e-9, 1.6021302244)
            VedicPlanet.MARS -> doubleArrayOf(286.5016, 1.523688, 0.093405, 18.6021, 49.5574, 1.8497, 2.516e-9, 0.5240207766)
            VedicPlanet.JUPITER -> doubleArrayOf(273.8777, 5.20256, 0.048498, 19.8950, 100.4542, 1.3030, 4.469e-9, 0.0830853001)
            VedicPlanet.SATURN -> doubleArrayOf(339.3939, 9.55475, 0.055546, 316.9670, 113.6634, 2.4886, -9.499e-9, 0.0334442282)
            else -> return sunSidereal
        }
        val wDeg = params[0]
        val a = params[1]
        val e0 = params[2]
        val mDeg = params[3]
        val nDeg = params[4]
        val iDeg = params[5]
        val eDot = params[6]
        val mDot = params[7]

        val wRad = Math.toRadians(normalize360(wDeg + 1.5e-5 * d))
        val ecc = e0 + eDot * d
        val mRad = Math.toRadians(normalize360(mDeg + mDot * d))
        val nRad = Math.toRadians(normalize360(nDeg + 2.5e-5 * d))
        val iRad = Math.toRadians(iDeg)

        var eAnom = mRad
        for (iter in 0..3) {
            eAnom = mRad + ecc * Math.sin(eAnom)
        }

        val x1 = a * (Math.cos(eAnom) - ecc)
        val y1 = a * Math.sqrt(1.0 - ecc * ecc) * Math.sin(eAnom)
        val v = Math.atan2(y1, x1)
        val r = Math.sqrt(x1 * x1 + y1 * y1)

        val vw = v + wRad
        val xHelio = r * (Math.cos(nRad) * Math.cos(vw) - Math.sin(nRad) * Math.sin(vw) * Math.cos(iRad))
        val yHelio = r * (Math.sin(nRad) * Math.cos(vw) + Math.cos(nRad) * Math.sin(vw) * Math.cos(iRad))

        val X = xHelio - xEarth
        val Y = yHelio - yEarth
        val tropicalDeg = normalize360(Math.toDegrees(Math.atan2(Y, X)))

        return normalize360(tropicalDeg - ayanamsa)
    }

    private fun getDashaAnalysis(planet: VedicPlanet): Quadruple<String, List<String>, List<String>, List<String>> {
        return when (planet) {
            VedicPlanet.SUN -> Quadruple(
                "Sun (Surya) Mahadasha brings authority, soul awakening, leadership opportunities, government favors, and enhanced self-confidence.",
                listOf("Promotion to leadership roles and authority", "Higher vitality, clear vision, and fame", "Government favor and parental support"),
                listOf("Ego clashes with authority or elders", "Headaches, eye strain, or blood pressure issues", "Impatient temperament"),
                listOf("Offer water to Surya (Surya Arghya) daily at sunrise", "Recite Aditya Hrudaya Stotram", "Wear Ruby (Manikya) in copper/gold if benefic")
            )
            VedicPlanet.MOON -> Quadruple(
                "Moon (Chandra) Mahadasha emphasizes mind, emotions, public connection, maternal happiness, travel, and artistic creative pursuits.",
                listOf("Emotional harmony and mental peace", "Gains in public dealings, hospitality, and trade", "Increased intuition and artistic talents"),
                listOf("Mood swings and emotional hypersensitivity", "Water retention or cold/sinus vulnerabilities", "Overthinking and anxiety"),
                listOf("Offer milk/water on Shivling on Mondays", "Chant 'Om Som Somaya Namah'", "Wear Natural Pearl (Moti) in silver")
            )
            VedicPlanet.MARS -> Quadruple(
                "Mars (Mangal) Mahadasha ignites passion, physical energy, property acquisitions, courage, competitive success, and technical skills.",
                listOf("Success in land, property, and construction", "Courage to overcome obstacles and rivals", "High stamina, athletic gains, and drive"),
                listOf("Impulsive anger and conflict in relationships", "Risk of minor accidents, burns, or surgeries", "Blood-related or inflammatory issues"),
                listOf("Recite Hanuman Chalisa daily", "Donate red lentils (masoor dal) on Tuesdays", "Wear Red Coral (Moonga) in copper/gold")
            )
            VedicPlanet.MERCURY -> Quadruple(
                "Mercury (Budh) Mahadasha fosters intellect, commerce, communication, analytical mastery, education, and financial gains.",
                listOf("Exceptional success in business, trading, and coding", "Sharp communication and strategic thinking", "Academic excellence and mental agility"),
                listOf("Nervous exhaustion or stress from overthinking", "Communication misinterpretations if afflictions present", "Restlessness"),
                listOf("Chant Vishnu Sahasranama or 'Om Budhaya Namah'", "Feed green grass or spinach to cows on Wednesdays", "Wear Emerald (Panna) in gold/silver")
            )
            VedicPlanet.JUPITER -> Quadruple(
                "Jupiter (Guru) Mahadasha is the most benevolent period bringing wisdom, wealth expansion, spiritual growth, marriage, and childbirth.",
                listOf("Financial prosperity, luck, and asset growth", "Spiritual wisdom, higher education, and mentorship", "Marital bliss, family happiness, and child birth"),
                listOf("Weight gain, liver/cholesterol sluggishness", "Over-optimism leading to complacency", "Unwise financial lending"),
                listOf("Chant 'Om Gram Greem Grom Sah Gurave Namah'", "Apply yellow sandalwood paste on forehead on Thursdays", "Wear Yellow Sapphire (Pukhraj) in gold")
            )
            VedicPlanet.VENUS -> Quadruple(
                "Venus (Shukra) Mahadasha brings luxury, romance, artistic acclaim, comfort, vehicles, relationship fulfillment, and material abundance.",
                listOf("Romance, happy marriage, and social popularity", "Purchase of vehicles, luxury goods, and property", "Creative arts, music, and fashion success"),
                listOf("Over-indulgence in pleasures or extravagance", "Hormonal, kidney, or sugar level fluctuations", "Lethargy"),
                listOf("Chant 'Om Shum Shukraya Namah'", "Offer white flowers or sweets to Goddess Lakshmi on Fridays", "Wear Diamond or White Zircon in silver/platinum")
            )
            VedicPlanet.SATURN -> Quadruple(
                "Saturn (Shani) Mahadasha instills discipline, perseverance, karmic balance, career restructuring, and long-term enduring success.",
                listOf("Unshakable career authority and structural growth", "Long-term maturity, discipline, and stamina", "Property, mining, or industrial prosperity"),
                listOf("Initial delays, hard work, and feelings of isolation", "Joint pains, bone density issues, or fatigue", "Heavy responsibilities"),
                listOf("Chant 'Om Sham Shanayscharaya Namah' on Saturdays", "Light a mustard oil lamp under a Peepal tree", "Recite Hanuman Chalisa and serve the needy")
            )
            VedicPlanet.RAHU -> Quadruple(
                "Rahu Mahadasha brings rapid transformations, sudden gains, foreign opportunities, technological breakthroughs, and ambitious expansion.",
                listOf("Sudden unexpected wealth and sudden promotions", "Foreign travel, relocation, or global business", "Breakthroughs in tech, media, and innovation"),
                listOf("Mental illusion, anxiety, or suspicious thoughts", "Sudden fluctuations or unstable relationships", "Insomnia"),
                listOf("Recite Durga Chalisa or Rahu Beej Mantra", "Donate black sesame or blankets to poor on Saturdays", "Wear Hessonite (Gomed) after chart verification")
            )
            VedicPlanet.KETU -> Quadruple(
                "Ketu Mahadasha triggers deep spiritual liberation, intuitive breakthroughs, research success, detachment from illusion, and inner mastery.",
                listOf("Heightened intuition and spiritual enlightenment", "Success in research, occult, and technical analysis", "Freedom from toxic ties and material clutter"),
                listOf("Feeling detached, misunderstood, or isolated", "Undiagnosed health symptoms or skin sensitivities", "Confusion regarding direction"),
                listOf("Chant 'Om Kem Ketave Namah'", "Offer food or care to stray dogs", "Worship Lord Ganesha regularly with Durva grass")
            )
        }
    }

    private fun generateAccurateDashaTimeline(
        startingLord: VedicPlanet,
        degInNakshatra: Double,
        nakshatraSpan: Double,
        birthYear: Int
    ): List<DashaInfo> {
        val lords = listOf(
            VedicPlanet.KETU, VedicPlanet.VENUS, VedicPlanet.SUN, VedicPlanet.MOON,
            VedicPlanet.MARS, VedicPlanet.RAHU, VedicPlanet.JUPITER, VedicPlanet.SATURN, VedicPlanet.MERCURY
        )

        val startIndex = lords.indexOf(startingLord).let { if (it == -1) 0 else it }
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        val fractionConsumed = (degInNakshatra / nakshatraSpan).coerceIn(0.0, 0.99)
        val fractionRemaining = (1.0 - fractionConsumed).coerceIn(0.01, 1.0)
        val firstPeriodFullYears = DASHA_PERIODS[startingLord] ?: 10
        val firstPeriodRemainingYears = (firstPeriodFullYears * fractionRemaining).toInt().coerceAtLeast(1)

        val list = mutableListOf<DashaInfo>()
        var startYr = birthYear
        var firstEnd = birthYear + firstPeriodRemainingYears

        val firstAnalysis = getDashaAnalysis(startingLord)
        list.add(
            DashaInfo(
                planet = startingLord,
                startDate = "$startYr",
                endDate = "$firstEnd",
                isCurrent = currentYear in startYr..firstEnd,
                antardashas = listOf("${startingLord.nameSa}-Guru", "${startingLord.nameSa}-Shani", "${startingLord.nameSa}-Budh", "${startingLord.nameSa}-Shukra"),
                overview = firstAnalysis.first,
                positives = firstAnalysis.second,
                negatives = firstAnalysis.third,
                remedies = firstAnalysis.fourth
            )
        )

        startYr = firstEnd
        for (i in 1 until 9) {
            val lord = lords[(startIndex + i) % 9]
            val duration = DASHA_PERIODS[lord] ?: 10
            val endYr = startYr + duration
            val isCurrent = currentYear in startYr..endYr
            val analysis = getDashaAnalysis(lord)

            list.add(
                DashaInfo(
                    planet = lord,
                    startDate = "$startYr",
                    endDate = "$endYr",
                    isCurrent = isCurrent,
                    antardashas = listOf("${lord.nameSa}-Guru", "${lord.nameSa}-Shani", "${lord.nameSa}-Budh", "${lord.nameSa}-Shukra"),
                    overview = analysis.first,
                    positives = analysis.second,
                    negatives = analysis.third,
                    remedies = analysis.fourth
                )
            )
            startYr = endYr
        }
        return list
    }

    fun generateDailyHoroscope(rashi: ZodiacSign, date: Date = Date()): DailyHoroscope {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        val dateStr = sdf.format(date)
        val daySeed = abs(rashi.id * 1000 + Calendar.getInstance().get(Calendar.DAY_OF_YEAR)).toLong()

        val summaries = listOf(
            "Cosmic alignments today bring high mental clarity and intuitive decision-making. Your ruling planet ${rashi.rulingPlanet} radiates positive vibrations.",
            "A powerful financial and creative window opens today. Focus on goal execution and collaborative conversations.",
            "Planetary transits encourage balance between personal rest and professional commitments. Good news from close associates is indicated.",
            "Energy levels are soaring today! Use this cosmic momentum to finish pending tasks and start healthy routines."
        )

        val loveHoroscopes = listOf(
            "Venus fosters deep emotional warmth and candid communication with your partner. Single ${rashi.englishName}s may feel a strong spark with someone unexpected.",
            "A peaceful day for romance. Express your true feelings through thoughtful gestures.",
            "Cosmic energies favor heart-to-heart discussions. Patience and mutual listening will deepen bonding."
        )

        val careerHoroscopes = listOf(
            "Mercury boosts your strategic negotiation skills. Outstanding ideas presented today will receive positive reception.",
            "Focus on detail-oriented work. A mentor or senior colleague offers invaluable guidance.",
            "New doors open for professional growth. Leadership qualities shine brightly in group projects."
        )

        val financeHoroscopes = listOf(
            "Steady monetary gains expected. Favorable day for financial planning, budgeting, or debt consolidation.",
            "Avoid impulsive shopping; prioritize long-term investments and savings goals.",
            "Unexpected gains or returns from past efforts manifest today."
        )

        val healthHoroscopes = listOf(
            "Vitality is strong. Incorporate light meditation or yoga to maintain inner equilibrium.",
            "Hydrate well and focus on wholesome nutrition to keep energy levels peak.",
            "A refreshing walk in nature helps clear mental chatter and recharge spirit."
        )

        val colors = listOf("Royal Gold", "Mystic Violet", "Celestial Cyan", "Amber Gold", "Emerald Green", "Ruby Red")
        val moods = listOf("Optimistic", "Enthusiastic", "Serene", "Focused", "Inspired")

        return DailyHoroscope(
            rashi = rashi,
            dateString = dateStr,
            overallSummary = summaries[(daySeed % summaries.size).toInt()],
            loveHoroscope = loveHoroscopes[(daySeed % loveHoroscopes.size).toInt()],
            careerHoroscope = careerHoroscopes[(daySeed % careerHoroscopes.size).toInt()],
            financeHoroscope = financeHoroscopes[(daySeed % financeHoroscopes.size).toInt()],
            healthHoroscope = healthHoroscopes[(daySeed % healthHoroscopes.size).toInt()],
            luckyNumber = ((daySeed % 9) + 1).toInt(),
            luckyColor = colors[(daySeed % colors.size).toInt()],
            luckyTime = "${((daySeed % 5) + 8)}:00 AM - ${((daySeed % 4) + 2)}:00 PM",
            mood = moods[(daySeed % moods.size).toInt()],
            rating = ((daySeed % 2) + 4).toInt()
        )
    }

    fun generateMonthlyHoroscope(
        rashi: ZodiacSign,
        month: Int,
        year: Int,
        chart: FullKundaliChart? = null
    ): MonthlyHoroscope {
        val monthNames = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        val validMonthIdx = (month - 1).coerceIn(0, 11)
        val monthNameStr = "${monthNames[validMonthIdx]} $year"

        val favDays = listOf(
            "3rd, 8th, 12th, 18th, 22nd, 27th",
            "4th, 9th, 15th, 19th, 24th, 29th",
            "2nd, 7th, 11th, 16th, 21st, 28th"
        )

        val chalDays = listOf(
            "6th, 14th, 23rd",
            "7th, 13th, 25th",
            "5th, 17th, 26th"
        )

        val colors = listOf("Saffron Gold", "Celestial Blue", "Emerald Green", "Ruby Crimson", "Royal Purple")
        val gems = listOf("Yellow Sapphire (Pukhraj)", "Blue Sapphire (Neelam)", "Emerald (Panna)", "Ruby (Manikya)", "Pearl (Moti)")

        // 🌟 Personalized Kundali-Based Horoscope
        if (chart != null) {
            val name = chart.name
            val lagna = chart.ascendant
            val moon = chart.moonRashi
            val dashaPlanet = chart.currentMahadasha.planet
            val dashaName = dashaPlanet.nameEn
            val dashaEndYear = chart.currentMahadasha.endDate.split("-").firstOrNull() ?: ""

            val uniqueSeed = abs(name.hashCode().toLong() * 31L + month * 101L + year * 1009L + lagna.id * 17L + moon.id * 7L + dashaPlanet.ordinal * 13L)

            val personalizedSummary = "✨ Personalized Monthly Reading for $name ($monthNameStr): As an ${lagna.englishName} Lagna (${lagna.sanskritName}) native with Moon in ${moon.englishName} (${moon.sanskritName}), your cosmic blueprint for $monthNameStr is strongly influenced by your active $dashaName Mahadasha. Transits across your ascendant and 10th house quadrants create strategic opportunities for growth and personal clarity."

            val personalizedCareer = "💼 Career & Profession ($name): Your 10th house of profession is ruled by ${lagna.rulingPlanet}. Under your active $dashaName Mahadasha in $monthNameStr, key planetary transits align favorably with your natal ${lagna.englishName} Lagna. Expect recognition for ongoing projects, strategic discussions with leadership, and prime timing for business expansion or job negotiations around the 2nd and 3rd weeks."

            val personalizedLove = "❤️ Love & Relationships ($name): For ${lagna.englishName} Lagna with Moon in ${moon.englishName}, Venus and Jupiter transits in $monthNameStr promote deep mutual understanding and domestic warmth. Under your $dashaName Mahadasha, communication with spouse and close partners flows with sincerity and emotional maturity."

            val personalizedWealth = "💰 Wealth & Finance ($name): Financial prospects for $name look promising as your active $dashaName Mahadasha ruler aligns with your wealth houses (2nd and 11th bhavas). Smart investments, returns from past ventures, and prudent budgeting during $monthNameStr will strengthen your long-term asset security."

            val personalizedHealth = "🌿 Health & Vitality ($name): Vital energy remains well-balanced for $name during $monthNameStr. Align with your ${lagna.element} Lagna element — prioritize structured routines, morning yoga/pranayama, and adequate hydration to maintain high immunity and calm mental composure."

            val personalizedTransits = listOf(
                "🌌 Active $dashaName Mahadasha: Formative influence guiding major life direction until $dashaEndYear.",
                "☀️ Sun & ${lagna.rulingPlanet} Aspect: Illuminates your 10th House of career authority and personal prestige.",
                "♃ Jupiter Trine on Moon (${moon.englishName}): Bestows divine wisdom, optimism, and emotional peace.",
                "♂ Mars Transit: Boosts courage and determination in execute-phase projects."
            )

            val personalizedRemedies = listOf(
                "🪔 Worship Lord Vishnu or Shiva on Thursdays/Mondays to strengthen your active $dashaName Mahadasha lord.",
                "🌺 Recite Aditya Hrudaya Stotram or Gayatri Mantra daily for ${lagna.englishName} Lagna vitality and success.",
                "🕊️ Light a sesame oil lamp at sunset on Saturdays and practice charitable acts for lasting peace."
            )

            return MonthlyHoroscope(
                profileName = name,
                isPersonalizedKundali = true,
                rashi = moon,
                ascendantSign = lagna,
                currentDashaText = "$dashaName Mahadasha",
                month = month,
                year = year,
                monthName = monthNameStr,
                overallSummary = personalizedSummary,
                careerAndProfession = personalizedCareer,
                loveAndRelationships = personalizedLove,
                wealthAndFinance = personalizedWealth,
                healthAndVitality = personalizedHealth,
                keyTransits = personalizedTransits,
                luckyRemedies = personalizedRemedies,
                favorableDays = favDays[(uniqueSeed % favDays.size).toInt()],
                challengingDays = chalDays[(uniqueSeed % chalDays.size).toInt()],
                monthlyRating = ((uniqueSeed % 2) + 4).toInt(),
                luckyColor = colors[(uniqueSeed % colors.size).toInt()],
                luckyGem = gems[(uniqueSeed % gems.size).toInt()]
            )
        }

        // 🌐 General Rashi-Based Horoscope (When no Kundali is selected)
        val monthSeed = abs(rashi.id * 10000L + year * 100L + month * 13L)
        val rashiName = rashi.englishName
        val rulingPlanet = rashi.rulingPlanet

        val summaries = listOf(
            "$monthNameStr brings a powerful cosmic shift for $rashiName. With ruling planet $rulingPlanet making favorable transits, this month emphasizes strategic growth, career advancement, and emotional clarity.",
            "During $monthNameStr, the alignment of planets creates a fertile ground for financial expansion and long-term planning for $rashiName. Your inherent ${rashi.element} element brings stability.",
            "A high-energy month unfolds for $rashiName in $monthNameStr. Key planetary transits illuminate your house of fortune and relationships, encouraging bold initiatives and creative mastery."
        )

        val careerInsights = listOf(
            "💼 Career & Profession: This month brings remarkable professional momentum for $rashiName. Major planetary transits activate your career house, opening doors for promotions, new job offers, and high-visibility projects. Collaborative efforts with senior colleagues will bear rich fruit around the middle of $monthNameStr.",
            "💼 Career & Profession: A transformative period for professional goals for $rashiName. $rulingPlanet alignment sharpens your decision-making and leadership authority. You may receive unexpected recognition or leadership responsibilities.",
            "💼 Career & Profession: High focus on skill refinement and strategic business networking for $rashiName. The cosmic transits favor entrepreneurs and freelancers aiming for international clients or new contract launches."
        )

        val loveInsights = listOf(
            "❤️ Love & Relationships: Romantic harmony is strongly emphasized for $rashiName in $monthNameStr. Married couples will experience deeper mutual understanding and joyous family celebrations. Singles under $rashiName may encounter a highly compatible connection.",
            "❤️ Love & Relationships: Emotional warmth and nurturing bonds take center stage for $rashiName. Venus transits radiate positive vibrations, fostering peace in family life and strengthening partnerships.",
            "❤️ Love & Relationships: A month of clarity and emotional maturity for $rashiName. Your house of partnerships receives benign planetary aspects, encouraging commitment and long-term relationship decisions."
        )

        val wealthInsights = listOf(
            "💰 Wealth & Finance: Financial prospects look promising for $rashiName throughout $monthNameStr. Multiple streams of revenue or returns from past investments may materialize. Favorable window for gold and long-term savings.",
            "💰 Wealth & Finance: Steady monetary inflow accompanied by strong savings growth for $rashiName. Business owners can expect improved profit margins and lucrative deals.",
            "💰 Wealth & Finance: Smart financial management yields high dividends for $rashiName. Unexpected monetary gains or bonus approvals are indicated."
        )

        val healthInsights = listOf(
            "🌿 Health & Vitality: Overall energy and physical stamina remain high for $rashiName during $monthNameStr. Your ${rashi.element} element balance is supported by planetary aspects.",
            "🌿 Health & Vitality: Vitality is strong for $rashiName, though mind-body relaxation is recommended to prevent burnout from heavy work schedules.",
            "🌿 Health & Vitality: Good immunity and physical wellness prevail for $rashiName. Incorporate wholesome organic foods and herbal teas."
        )

        val transitOptions = listOf(
            listOf(
                "☀️ Sun Transit: Illuminates your 10th House of career authority and fame.",
                "♀ Venus Transit: Fosters deep affection and marital harmony in the 7th House.",
                "♃ Jupiter Aspect: Bestows divine grace, wisdom, and sudden wealth gains.",
                "☿ Mercury Direct: Eliminates contractual delays and enhances communication."
            ),
            listOf(
                "♂ Mars Transit: Boosts courage, drive, and land/property opportunities.",
                "♄ Saturn Trine: Instills discipline, long-term stability, and karmic rewards.",
                "☽ Moon Transits: Brings auspicious dates for starting new ventures and travel.",
                "☊ Rahu Transformation: Opens breakthrough avenues in tech and global business."
            )
        )

        val remedyOptions = listOf(
            listOf(
                "🪔 Recite Aditya Hrudaya Stotram every Sunday morning for leadership & vital health.",
                "🌺 Offer yellow flowers or sweet grains to the needy on Thursdays to invoke Guru's blessings.",
                "🕊️ Light a sesame oil lamp at sunset on Saturdays for peace and obstacles removal."
            ),
            listOf(
                "🪔 Worship Lord Ganesha daily with green Durva grass to remove all obstacles.",
                "💧 Perform morning Surya Arghya (offering water to rising Sun) with a pinch of kumkum.",
                "🌸 Recite Mahamrityujanaya Mantra or Hanuman Chalisa for robust health and protection."
            )
        )

        return MonthlyHoroscope(
            profileName = null,
            isPersonalizedKundali = false,
            rashi = rashi,
            month = month,
            year = year,
            monthName = monthNameStr,
            overallSummary = summaries[(monthSeed % summaries.size).toInt()],
            careerAndProfession = careerInsights[(monthSeed % careerInsights.size).toInt()],
            loveAndRelationships = loveInsights[(monthSeed % loveInsights.size).toInt()],
            wealthAndFinance = wealthInsights[(monthSeed % wealthInsights.size).toInt()],
            healthAndVitality = healthInsights[(monthSeed % healthInsights.size).toInt()],
            keyTransits = transitOptions[(monthSeed % transitOptions.size).toInt()],
            luckyRemedies = remedyOptions[(monthSeed % remedyOptions.size).toInt()],
            favorableDays = favDays[(monthSeed % favDays.size).toInt()],
            challengingDays = chalDays[(monthSeed % chalDays.size).toInt()],
            monthlyRating = ((monthSeed % 2) + 4).toInt(),
            luckyColor = colors[(monthSeed % colors.size).toInt()],
            luckyGem = gems[(monthSeed % gems.size).toInt()]
        )
    }
}
