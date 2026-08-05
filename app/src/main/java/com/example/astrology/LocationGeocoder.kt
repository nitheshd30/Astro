package com.example.astrology

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object LocationGeocoder {

    suspend fun searchLocationsOnline(query: String): List<CityInfo> = withContext(Dispatchers.IO) {
        val q = query.trim()
        if (q.length < 2) return@withContext emptyList()

        try {
            val encoded = URLEncoder.encode(q, "UTF-8")
            val urlString = "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=10&addressdetails=1"
            val url = URL(urlString)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 3000
                readTimeout = 3000
                setRequestProperty("User-Agent", "AstroKundaliAIApp/1.0 (Android Astrology App)")
            }

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(responseText)
                val results = mutableListOf<CityInfo>()

                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)
                    val displayName = item.optString("display_name", "")
                    val lat = item.optDouble("lat", 0.0)
                    val lon = item.optDouble("lon", 0.0)
                    val address = item.optJSONObject("address")

                    val village = address?.optString("village") ?: ""
                    val town = address?.optString("town") ?: ""
                    val city = address?.optString("city") ?: ""
                    val suburb = address?.optString("suburb") ?: ""
                    val district = address?.optString("state_district") ?: address?.optString("county") ?: ""
                    val state = address?.optString("state") ?: ""
                    val country = address?.optString("country") ?: ""

                    val placeName = listOf(village, town, city, suburb).firstOrNull { it.isNotBlank() }
                        ?: displayName.split(",").firstOrNull() ?: q

                    val subDetails = listOf(district, state, country).filter { it.isNotBlank() }.take(2).joinToString(", ")

                    val isIndia = country.equals("India", ignoreCase = true) || displayName.contains("India", ignoreCase = true)
                    val tzOffset = if (isIndia) 5.5 else 5.5

                    if (lat != 0.0 || lon != 0.0) {
                        results.add(
                            CityInfo(
                                name = placeName,
                                stateCountry = if (subDetails.isNotBlank()) subDetails else country,
                                lat = lat,
                                lng = lon,
                                timezoneOffset = tzOffset
                            )
                        )
                    }
                }
                results
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
