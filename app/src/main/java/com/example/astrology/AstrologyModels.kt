package com.example.astrology

enum class ZodiacSign(
    val id: Int, // 1 to 12
    val englishName: String,
    val sanskritName: String,
    val symbol: String,
    val element: String,
    val rulingPlanet: String,
    val traits: String
) {
    ARIES(1, "Aries", "Mesha", "♈", "Fire", "Mars", "Bold, Energetic, Courageous"),
    TAURUS(2, "Taurus", "Vrishabha", "♉", "Earth", "Venus", "Grounded, Patient, Resourceful"),
    GEMINI(3, "Gemini", "Mithuna", "♊", "Air", "Mercury", "Intellectual, Adaptable, Expressive"),
    CANCER(4, "Cancer", "Karka", "♋", "Water", "Moon", "Intuitive, Emotional, Nurturing"),
    LEO(5, "Leo", "Simha", "♌", "Fire", "Sun", "Charismatic, Noble, Leader"),
    VIRGO(6, "Virgo", "Kanya", "♍", "Earth", "Mercury", "Analytical, Methodical, Helpful"),
    LIBRA(7, "Libra", "Tula", "♎", "Air", "Venus", "Harmonious, Diplomatic, Artistic"),
    SCORPIO(8, "Scorpio", "Vrishchika", "♏", "Water", "Mars", "Intense, Mysterious, Transformation"),
    SAGITTARIUS(9, "Sagittarius", "Dhanu", "♐", "Fire", "Jupiter", "Philosophical, Optimistic, Explorer"),
    CAPRICORN(10, "Capricorn", "Makara", "♑", "Earth", "Saturn", "Disciplined, Ambitious, Strategic"),
    AQUARIUS(11, "Aquarius", "Kumbha", "♒", "Air", "Saturn", "Visionary, Humanitarian, Innovative"),
    PISCES(12, "Pisces", "Meena", "♓", "Water", "Jupiter", "Compassionate, Spiritual, Creative");

    companion object {
        private fun posMod(n: Int, m: Int): Int {
            val mod = n % m
            return if (mod < 0) mod + m else mod
        }

        fun fromId(id: Int): ZodiacSign {
            val safeId = posMod(id - 1, 12) + 1
            return entries.firstOrNull { it.id == safeId } ?: ARIES
        }

        fun fromName(name: String): ZodiacSign = entries.firstOrNull { 
            it.englishName.equals(name, ignoreCase = true) || it.sanskritName.equals(name, ignoreCase = true) 
        } ?: ARIES
    }
}

enum class VedicPlanet(
    val code: String,
    val nameEn: String,
    val nameSa: String,
    val symbol: String,
    val gemstone: String
) {
    SUN("Su", "Sun", "Surya", "☉", "Ruby"),
    MOON("Mo", "Moon", "Chandra", "☽", "Pearl"),
    MARS("Ma", "Mars", "Mangal", "♂", "Red Coral"),
    MERCURY("Me", "Mercury", "Budh", "☿", "Emerald"),
    JUPITER("Ju", "Jupiter", "Guru", "♃", "Yellow Sapphire"),
    VENUS("Ve", "Venus", "Shukra", "♀", "Diamond"),
    SATURN("Sa", "Saturn", "Shani", "♄", "Blue Sapphire"),
    RAHU("Ra", "Rahu", "North Node", "☊", "Hessonite"),
    KETU("Ke", "Ketu", "South Node", "☋", "Cat's Eye")
}

data class PlanetPosition(
    val planet: VedicPlanet,
    val houseNumber: Int, // 1 to 12
    val rashi: ZodiacSign,
    val degree: Double,
    val isRetrograde: Boolean = false,
    val nakshatra: String,
    val nakshatraPada: Int
)

data class HouseDetails(
    val houseNumber: Int, // 1 to 12
    val rashi: ZodiacSign,
    val sanskritName: String,
    val significance: String,
    val planets: List<VedicPlanet>
)

data class DashaInfo(
    val planet: VedicPlanet,
    val startDate: String,
    val endDate: String,
    val isCurrent: Boolean,
    val antardashas: List<String>,
    val overview: String = "",
    val positives: List<String> = emptyList(),
    val negatives: List<String> = emptyList(),
    val remedies: List<String> = emptyList()
)

data class DoshaReport(
    val hasManglikDosha: Boolean,
    val manglikSeverity: String, // Low, Moderate, High, None
    val manglikDetails: String,
    val manglikAnalysis: String = "", // Detailed house & planet cancellation/curing analysis
    val hasKaalSarpDosha: Boolean,
    val kaalSarpType: String,
    val kaalSarpDetails: String,
    val sadeSatiPhase: String, // None, Rising Phase, Peak Phase, Setting Phase
    val sadeSatiDetails: String,
    val doshaCompletionTime: String = "", // Exact age / year when doshas neutralize or complete
    val remedies: List<String>
)

data class PlanetaryTransit(
    val planet: VedicPlanet,
    val currentRashi: ZodiacSign,
    val houseFromMoon: Int, // 1 to 12
    val impactType: String, // Highly Favorable, Favorable, Neutral, Challenging
    val prediction: String
)

data class DailyHoroscope(
    val rashi: ZodiacSign,
    val dateString: String,
    val overallSummary: String,
    val loveHoroscope: String,
    val careerHoroscope: String,
    val financeHoroscope: String,
    val healthHoroscope: String,
    val luckyNumber: Int,
    val luckyColor: String,
    val luckyTime: String,
    val mood: String,
    val rating: Int // 1 to 5 stars
)

data class MonthlyHoroscope(
    val profileName: String? = null,
    val isPersonalizedKundali: Boolean = false,
    val rashi: ZodiacSign,
    val ascendantSign: ZodiacSign? = null,
    val currentDashaText: String? = null,
    val month: Int, // 1 to 12
    val year: Int,
    val monthName: String,
    val overallSummary: String,
    val careerAndProfession: String,
    val loveAndRelationships: String,
    val wealthAndFinance: String,
    val healthAndVitality: String,
    val keyTransits: List<String>,
    val luckyRemedies: List<String>,
    val favorableDays: String,
    val challengingDays: String,
    val monthlyRating: Int, // 1 to 5 stars
    val luckyColor: String,
    val luckyGem: String
)

data class AstrologicalDetails(
    val nadi: String,              // Adi / Madhya / Antya
    val gana: String,              // Deva / Manushya / Rakshasa
    val yoni: String,              // Animal Symbol (e.g. Ashwa, Gaja, Mesh)
    val varna: String,             // Brahmin / Kshatriya / Vaishya / Shudra
    val vashya: String,            // Chatushpada / Dwipada / Jalachar
    val tatva: String,             // Fire / Earth / Air / Water
    val luckyDays: String,         // e.g. Tuesday, Sunday, Thursday
    val luckyNumbers: String,      // e.g. 9, 1, 3
    val luckyColors: String,       // e.g. Red, Saffron, Crimson
    val luckyMetal: String,        // e.g. Copper, Gold
    val luckyGemstone: String,     // e.g. Red Coral (Moonga)
    val luckyDirection: String,    // e.g. East
    val ishtaDevata: String        // e.g. Lord Hanuman
)

data class FullKundaliChart(
    val profileId: Long,
    val name: String,
    val birthDetailsFormatted: String,
    val ascendant: ZodiacSign,
    val moonRashi: ZodiacSign,
    val sunSign: ZodiacSign,
    val nakshatra: String,
    val nakshatraPada: Int,
    val nakshatraLord: VedicPlanet,
    val houseSignMap: Map<Int, ZodiacSign>, // House Number -> Rashi
    val planetPositions: List<PlanetPosition>,
    val housePlanetsMap: Map<Int, List<PlanetPosition>>,
    val navamshaHouseSignMap: Map<Int, ZodiacSign>, // D9 Chart
    val navamshaPlanetsMap: Map<Int, List<VedicPlanet>>,
    val currentMahadasha: DashaInfo,
    val currentAntardasha: String,
    val dashaTimeline: List<DashaInfo>,
    val doshaReport: DoshaReport,
    val transits: List<PlanetaryTransit>,
    val personalityOverview: String,
    val careerOutlook: String,
    val loveMarriageOutlook: String,
    val wealthOutlook: String,
    val details: AstrologicalDetails
)
