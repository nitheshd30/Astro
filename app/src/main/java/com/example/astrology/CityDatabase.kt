package com.example.astrology

data class CityInfo(
    val name: String,
    val stateCountry: String,
    val lat: Double,
    val lng: Double,
    val timezoneOffset: Double = 5.5
) {
    val fullDisplayName: String get() = "$name, $stateCountry"
}

object CityDatabase {

    val CITIES = listOf(
        // Metros & Union Territories
        CityInfo("New Delhi", "Delhi, India", 28.6139, 77.2090, 5.5),
        CityInfo("Delhi", "Delhi, India", 28.7041, 77.1025, 5.5),
        CityInfo("Mumbai", "Maharashtra, India", 19.0760, 72.8777, 5.5),
        CityInfo("Bengaluru", "Karnataka, India", 12.9716, 77.5946, 5.5),
        CityInfo("Kolkata", "West Bengal, India", 22.5726, 88.3639, 5.5),
        CityInfo("Chennai", "Tamil Nadu, India", 13.0827, 80.2707, 5.5),
        CityInfo("Hyderabad", "Telangana, India", 17.3850, 78.4867, 5.5),
        CityInfo("Ahmedabad", "Gujarat, India", 23.0225, 72.5714, 5.5),
        CityInfo("Pune", "Maharashtra, India", 18.5204, 73.8567, 5.5),

        // Karnataka
        CityInfo("Mysore", "Karnataka, India", 12.2958, 76.6394, 5.5),
        CityInfo("Mangaluru", "Karnataka, India", 12.9141, 74.8560, 5.5),
        CityInfo("Udupi", "Karnataka, India", 13.3409, 74.7421, 5.5),
        CityInfo("Puttur", "Karnataka, India", 12.7711, 75.2045, 5.5),
        CityInfo("Sullia", "Karnataka, India", 12.5574, 75.3887, 5.5),
        CityInfo("Kundapur", "Karnataka, India", 13.6268, 74.6912, 5.5),
        CityInfo("Bhatkal", "Karnataka, India", 13.9829, 74.5670, 5.5),
        CityInfo("Hubballi", "Karnataka, India", 15.3647, 75.1240, 5.5),
        CityInfo("Dharwad", "Karnataka, India", 15.4589, 75.0078, 5.5),
        CityInfo("Belagavi", "Karnataka, India", 15.8497, 74.4977, 5.5),
        CityInfo("Shivamogga", "Karnataka, India", 13.9299, 75.5681, 5.5),
        CityInfo("Hassan", "Karnataka, India", 13.0072, 76.0963, 5.5),
        CityInfo("Ballari", "Karnataka, India", 15.1394, 76.9214, 5.5),
        CityInfo("Tumakuru", "Karnataka, India", 13.3392, 77.1017, 5.5),
        CityInfo("Kalaburagi", "Karnataka, India", 17.3297, 76.8343, 5.5),
        CityInfo("Vijayapura", "Karnataka, India", 16.8302, 75.7100, 5.5),
        CityInfo("Raichur", "Karnataka, India", 16.2076, 77.3463, 5.5),
        CityInfo("Davangere", "Karnataka, India", 14.4644, 75.9218, 5.5),
        CityInfo("Bidar", "Karnataka, India", 17.9104, 77.5199, 5.5),
        CityInfo("Bagalkot", "Karnataka, India", 16.1852, 75.6961, 5.5),
        CityInfo("Chikkamagaluru", "Karnataka, India", 13.3161, 75.7720, 5.5),
        CityInfo("Kolar", "Karnataka, India", 13.1367, 78.1292, 5.5),
        CityInfo("Karwar", "Karnataka, India", 14.8185, 74.1352, 5.5),
        CityInfo("Koppal", "Karnataka, India", 15.3524, 76.1554, 5.5),
        CityInfo("Mandya", "Karnataka, India", 12.5218, 76.8951, 5.5),
        CityInfo("Chitradurga", "Karnataka, India", 14.2251, 76.3980, 5.5),

        // Maharashtra
        CityInfo("Surat", "Gujarat, India", 21.1702, 72.8311, 5.5),
        CityInfo("Thane", "Maharashtra, India", 19.2183, 72.9781, 5.5),
        CityInfo("Nashik", "Maharashtra, India", 20.0059, 73.7898, 5.5),
        CityInfo("Nagpur", "Maharashtra, India", 21.1458, 79.0882, 5.5),
        CityInfo("Aurangabad (Chhatrapati Sambhajinagar)", "Maharashtra, India", 19.8762, 75.3433, 5.5),
        CityInfo("Solapur", "Maharashtra, India", 17.6599, 75.9064, 5.5),
        CityInfo("Kolhapur", "Maharashtra, India", 16.7050, 74.2433, 5.5),
        CityInfo("Amravati", "Maharashtra, India", 20.9374, 77.7796, 5.5),
        CityInfo("Nanded", "Maharashtra, India", 19.1383, 77.3210, 5.5),
        CityInfo("Sangli", "Maharashtra, India", 16.8524, 74.5815, 5.5),
        CityInfo("Jalgaon", "Maharashtra, India", 21.0077, 75.5626, 5.5),
        CityInfo("Akola", "Maharashtra, India", 20.7002, 77.0082, 5.5),
        CityInfo("Latur", "Maharashtra, India", 18.4088, 76.5604, 5.5),

        // Uttar Pradesh
        CityInfo("Lucknow", "Uttar Pradesh, India", 26.8467, 80.9462, 5.5),
        CityInfo("Kanpur", "Uttar Pradesh, India", 26.4499, 80.3319, 5.5),
        CityInfo("Varanasi", "Uttar Pradesh, India", 25.3176, 82.9739, 5.5),
        CityInfo("Agra", "Uttar Pradesh, India", 27.1767, 78.0081, 5.5),
        CityInfo("Prayagraj (Allahabad)", "Uttar Pradesh, India", 25.4358, 81.8463, 5.5),
        CityInfo("Meerut", "Uttar Pradesh, India", 28.9845, 77.7064, 5.5),
        CityInfo("Ghaziabad", "Uttar Pradesh, India", 28.6692, 77.4538, 5.5),
        CityInfo("Noida", "Uttar Pradesh, India", 28.5355, 77.3910, 5.5),
        CityInfo("Mathura", "Uttar Pradesh, India", 27.4924, 77.6737, 5.5),
        CityInfo("Ayodhya", "Uttar Pradesh, India", 26.7922, 82.1998, 5.5),
        CityInfo("Gorakhpur", "Uttar Pradesh, India", 26.7606, 83.3732, 5.5),
        CityInfo("Bareilly", "Uttar Pradesh, India", 28.3670, 79.4304, 5.5),
        CityInfo("Aligarh", "Uttar Pradesh, India", 27.8974, 78.0880, 5.5),
        CityInfo("Jhansi", "Uttar Pradesh, India", 25.4484, 78.5685, 5.5),
        CityInfo("Saharanpur", "Uttar Pradesh, India", 29.9640, 77.5460, 5.5),
        CityInfo("Moradabad", "Uttar Pradesh, India", 28.8386, 78.7733, 5.5),
        CityInfo("Muzaffarnagar", "Uttar Pradesh, India", 29.4727, 77.7085, 5.5),

        // Bihar
        CityInfo("Patna", "Bihar, India", 25.5941, 85.1376, 5.5),
        CityInfo("Gaya", "Bihar, India", 24.7914, 85.0002, 5.5),
        CityInfo("Muzaffarpur", "Bihar, India", 26.1209, 85.3647, 5.5),
        CityInfo("Bhagalpur", "Bihar, India", 25.2425, 86.9842, 5.5),
        CityInfo("Purnia", "Bihar, India", 25.7771, 87.4753, 5.5),
        CityInfo("Darbhanga", "Bihar, India", 26.1542, 85.8918, 5.5),
        CityInfo("Begusarai", "Bihar, India", 25.4182, 86.1272, 5.5),
        CityInfo("Sitamarhi", "Bihar, India", 26.5938, 85.4880, 5.5),
        CityInfo("Munger", "Bihar, India", 25.3748, 86.4735, 5.5),
        CityInfo("Arrah", "Bihar, India", 25.5560, 84.6603, 5.5),

        // Rajasthan
        CityInfo("Jaipur", "Rajasthan, India", 26.9124, 75.7873, 5.5),
        CityInfo("Jodhpur", "Rajasthan, India", 26.2389, 73.0243, 5.5),
        CityInfo("Udaipur", "Rajasthan, India", 24.5854, 73.7125, 5.5),
        CityInfo("Kota", "Rajasthan, India", 25.2138, 75.8648, 5.5),
        CityInfo("Bikaner", "Rajasthan, India", 28.0229, 73.3119, 5.5),
        CityInfo("Ajmer", "Rajasthan, India", 26.4499, 74.6399, 5.5),
        CityInfo("Bhilwara", "Rajasthan, India", 25.3407, 74.6313, 5.5),
        CityInfo("Alwar", "Rajasthan, India", 27.5530, 76.6346, 5.5),

        // Tamil Nadu & Kerala
        CityInfo("Coimbatore", "Tamil Nadu, India", 11.0168, 76.9558, 5.5),
        CityInfo("Madurai", "Tamil Nadu, India", 9.9252, 78.1198, 5.5),
        CityInfo("Tiruchirappalli", "Tamil Nadu, India", 10.7905, 78.7047, 5.5),
        CityInfo("Salem", "Tamil Nadu, India", 11.6643, 78.1460, 5.5),
        CityInfo("Tirunelveli", "Tamil Nadu, India", 8.7139, 77.7567, 5.5),
        CityInfo("Thiruvananthapuram", "Kerala, India", 8.5241, 76.9366, 5.5),
        CityInfo("Kochi", "Kerala, India", 9.9312, 76.2673, 5.5),
        CityInfo("Kozhikode", "Kerala, India", 11.2588, 75.7804, 5.5),
        CityInfo("Thrissur", "Kerala, India", 10.5276, 76.2144, 5.5),
        CityInfo("Kollam", "Kerala, India", 8.8932, 76.6141, 5.5),
        CityInfo("Kannur", "Kerala, India", 11.8745, 75.3704, 5.5),

        // Andhra Pradesh & Telangana
        CityInfo("Visakhapatnam", "Andhra Pradesh, India", 17.6868, 83.2185, 5.5),
        CityInfo("Vijayawada", "Andhra Pradesh, India", 16.5062, 80.6480, 5.5),
        CityInfo("Guntur", "Andhra Pradesh, India", 16.3067, 80.4365, 5.5),
        CityInfo("Tirupati", "Andhra Pradesh, India", 13.6288, 79.4192, 5.5),
        CityInfo("Kakinada", "Andhra Pradesh, India", 16.9891, 82.2475, 5.5),
        CityInfo("Warangal", "Telangana, India", 17.9689, 79.5941, 5.5),
        CityInfo("Nizamabad", "Telangana, India", 18.6725, 78.0941, 5.5),
        CityInfo("Karimnagar", "Telangana, India", 18.4386, 79.1288, 5.5),

        // Gujarat & MP & Punjab & Others
        CityInfo("Vadodara", "Gujarat, India", 22.3072, 73.1812, 5.5),
        CityInfo("Rajkot", "Gujarat, India", 22.3039, 70.8022, 5.5),
        CityInfo("Indore", "Madhya Pradesh, India", 22.7196, 75.8577, 5.5),
        CityInfo("Bhopal", "Madhya Pradesh, India", 23.2599, 77.4126, 5.5),
        CityInfo("Gwalior", "Madhya Pradesh, India", 26.2183, 78.1828, 5.5),
        CityInfo("Ujjain", "Madhya Pradesh, India", 23.1765, 75.7885, 5.5),
        CityInfo("Jabalpur", "Madhya Pradesh, India", 23.1815, 79.9864, 5.5),
        CityInfo("Amritsar", "Punjab, India", 31.6340, 74.8723, 5.5),
        CityInfo("Ludhiana", "Punjab, India", 30.9010, 75.8573, 5.5),
        CityInfo("Jalandhar", "Punjab, India", 31.3260, 75.5762, 5.5),
        CityInfo("Chandigarh", "Punjab/Haryana, India", 30.7333, 76.7794, 5.5),
        CityInfo("Ranchi", "Jharkhand, India", 23.3441, 85.3096, 5.5),
        CityInfo("Jamshedpur", "Jharkhand, India", 22.8046, 86.2029, 5.5),
        CityInfo("Dhanbad", "Jharkhand, India", 23.7957, 86.4304, 5.5),
        CityInfo("Bhubaneswar", "Odisha, India", 20.2961, 85.8245, 5.5),
        CityInfo("Cuttack", "Odisha, India", 20.4625, 85.8828, 5.5),
        CityInfo("Guwahati", "Assam, India", 26.1445, 91.7362, 5.5),
        CityInfo("Dehradun", "Uttarakhand, India", 30.3165, 78.0322, 5.5),
        CityInfo("Haridwar", "Uttarakhand, India", 29.9457, 78.1642, 5.5),
        CityInfo("Rishikesh", "Uttarakhand, India", 30.0869, 78.2676, 5.5),
        CityInfo("Shimla", "Himachal Pradesh, India", 31.1048, 77.1734, 5.5),
        CityInfo("Srinagar", "Jammu and Kashmir, India", 34.0837, 74.7973, 5.5),
        CityInfo("Jammu", "Jammu and Kashmir, India", 32.7266, 74.8570, 5.5),

        // International
        CityInfo("Kathmandu", "Nepal", 27.7172, 85.3240, 5.75),
        CityInfo("Colombo", "Sri Lanka", 6.9271, 79.8612, 5.5),
        CityInfo("Dhaka", "Bangladesh", 23.8103, 90.4125, 6.0),
        CityInfo("Dubai", "United Arab Emirates", 25.2048, 55.2708, 4.0),
        CityInfo("Singapore", "Singapore", 1.3521, 103.8198, 8.0),
        CityInfo("London", "United Kingdom", 51.5074, -0.1278, 0.0),
        CityInfo("New York", "NY, United States", 40.7128, -74.0060, -5.0),
        CityInfo("San Francisco", "CA, United States", 37.7749, -122.4194, -8.0)
    )

    fun searchCities(query: String, limit: Int = 10): List<CityInfo> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()

        return CITIES.filter { city ->
            city.name.lowercase().contains(q) ||
            city.stateCountry.lowercase().contains(q) ||
            city.fullDisplayName.lowercase().contains(q)
        }.sortedWith(
            compareBy<CityInfo> {
                when {
                    it.name.lowercase().startsWith(q) -> 0
                    it.fullDisplayName.lowercase().startsWith(q) -> 1
                    else -> 2
                }
            }.thenBy { it.name }
        ).take(limit)
    }

    fun findExactOrBestMatch(query: String): CityInfo {
        val matches = searchCities(query, limit = 1)
        if (matches.isNotEmpty()) return matches.first()

        // Fallback default (New Delhi / India standard IST)
        return CityInfo(query.ifBlank { "New Delhi" }, "India", 28.6139, 77.2090, 5.5)
    }
}
