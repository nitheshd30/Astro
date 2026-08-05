package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.CityDatabase
import com.example.astrology.CityInfo
import com.example.astrology.VedicAstrologyEngine
import com.example.data.KundaliProfile
import com.example.viewmodel.KundaliViewModel

@Composable
fun CreateKundaliScreen(
    viewModel: KundaliViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var dayText by remember { mutableStateOf("15") }
    var monthText by remember { mutableStateOf("8") }
    var yearText by remember { mutableStateOf("1996") }
    var hourText by remember { mutableStateOf("07") }
    var minuteText by remember { mutableStateOf("30") }
    var birthPlace by remember { mutableStateOf("New Delhi, India") }
    var isPrimary by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    var selectedLat by remember { mutableDoubleStateOf(28.6139) }
    var selectedLng by remember { mutableDoubleStateOf(77.2090) }
    var selectedTz by remember { mutableDoubleStateOf(5.5) }

    var showPlaceSuggestions by remember { mutableStateOf(false) }
    var onlineSuggestions by remember { mutableStateOf<List<CityInfo>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(birthPlace, showPlaceSuggestions) {
        if (birthPlace.trim().length >= 2 && showPlaceSuggestions) {
            isSearchingOnline = true
            kotlinx.coroutines.delay(300)
            val online = com.example.astrology.LocationGeocoder.searchLocationsOnline(birthPlace)
            onlineSuggestions = online
            isSearchingOnline = false
        } else {
            onlineSuggestions = emptyList()
            isSearchingOnline = false
        }
    }

    val citySuggestions = remember(birthPlace, onlineSuggestions, showPlaceSuggestions) {
        if (birthPlace.trim().length >= 2 && showPlaceSuggestions) {
            val local = CityDatabase.searchCities(birthPlace)
            (local + onlineSuggestions).distinctBy { "${it.name.lowercase()}_${it.stateCountry.lowercase()}" }.take(10)
        } else emptyList()
    }

    val popularCities = listOf(
        CityInfo("New Delhi", "India", 28.6139, 77.2090, 5.5),
        CityInfo("Mumbai", "India", 19.0760, 72.8777, 5.5),
        CityInfo("Bengaluru", "India", 12.9716, 77.5946, 5.5),
        CityInfo("Kolkata", "India", 22.5726, 88.3639, 5.5),
        CityInfo("Chennai", "India", 13.0827, 80.2707, 5.5),
        CityInfo("Hyderabad", "India", 17.3850, 78.4867, 5.5),
        CityInfo("London", "UK", 51.5074, -0.1278, 0.0),
        CityInfo("New York", "USA", 40.7128, -74.0060, -5.0),
        CityInfo("Dubai", "UAE", 25.2048, 55.2708, 4.0)
    )

    // Live preview chart calculation
    val day = dayText.toIntOrNull() ?: 15
    val month = monthText.toIntOrNull() ?: 8
    val year = yearText.toIntOrNull() ?: 1996
    val hour = hourText.toIntOrNull() ?: 7
    val min = minuteText.toIntOrNull() ?: 30

    val previewProfile = remember(name, gender, day, month, year, hour, min, birthPlace, selectedLat, selectedLng, selectedTz) {
        KundaliProfile(
            name = name.ifBlank { "Sample" },
            gender = gender,
            dobDay = day,
            dobMonth = month,
            dobYear = year,
            timeHour = hour,
            timeMinute = min,
            birthPlace = birthPlace,
            latitude = selectedLat,
            longitude = selectedLng,
            timezoneOffsetHours = selectedTz
        )
    }

    val previewChart = remember(previewProfile) {
        VedicAstrologyEngine.calculateKundali(previewProfile)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Generate Accurate Kundali",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Vedic Sidereal (Lahiri Ayanamsa) Chart Calculations",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Full Name Input
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            placeholder = { Text("e.g. Aarav Sharma") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Gender Selector
        Text("Gender", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Male", "Female", "Other").forEach { g ->
                FilterChip(
                    selected = gender == g,
                    onClick = { gender = g },
                    label = { Text(g) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Date of Birth Inputs
        Text("Date of Birth (DD / MM / YYYY)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = dayText,
                onValueChange = { if (it.length <= 2) dayText = it },
                label = { Text("Day") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = monthText,
                onValueChange = { if (it.length <= 2) monthText = it },
                label = { Text("Month") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = yearText,
                onValueChange = { if (it.length <= 4) yearText = it },
                label = { Text("Year") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.2f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Time of Birth Inputs (24hr format)
        Text("Time of Birth (24-Hour Format)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = hourText,
                onValueChange = { if (it.length <= 2) hourText = it },
                label = { Text("Hour (0-23)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = minuteText,
                onValueChange = { if (it.length <= 2) minuteText = it },
                label = { Text("Minute (0-59)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Birth Place Input with Auto-complete Suggestions
        Text("Place of Birth", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Column {
                OutlinedTextField(
                    value = birthPlace,
                    onValueChange = {
                        birthPlace = it
                        showPlaceSuggestions = true
                        // Auto lookup exact or closest match if typed
                        val best = CityDatabase.findExactOrBestMatch(it)
                        selectedLat = best.lat
                        selectedLng = best.lng
                        selectedTz = best.timezoneOffset
                    },
                    label = { Text("Search City / Place Name") },
                    placeholder = { Text("Type e.g. Jaipur, Patna, Delhi...") },
                    trailingIcon = {
                        Icon(imageVector = Icons.Default.Place, contentDescription = "Location", tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Selected Location Coordinates Info Badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = "GPS", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lat: ${String.format("%.2f", selectedLat)}°, Lng: ${String.format("%.2f", selectedLng)}° (UTC+${selectedTz}h)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (isSearchingOnline) {
                        Text(
                            text = "Searching Indian places...",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Autocomplete Dropdown suggestions list
                if (citySuggestions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            citySuggestions.forEach { city ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            birthPlace = city.fullDisplayName
                                            selectedLat = city.lat
                                            selectedLng = city.lng
                                            selectedTz = city.timezoneOffset
                                            showPlaceSuggestions = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = "City", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(city.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(city.stateCountry, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        "${String.format("%.1f", city.lat)}°, ${String.format("%.1f", city.lng)}°",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Popular City Chips
        Text("Popular City Quick-Select:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(popularCities) { city ->
                FilterChip(
                    selected = birthPlace.startsWith(city.name),
                    onClick = {
                        birthPlace = city.fullDisplayName
                        selectedLat = city.lat
                        selectedLng = city.lng
                        selectedTz = city.timezoneOffset
                        showPlaceSuggestions = false
                    },
                    label = { Text(city.name, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Primary Self Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Set as Primary Profile (Self)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text("Shows on app launch for quick daily horoscope checks", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = isPrimary,
                onCheckedChange = { isPrimary = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Instant Live Calculation Preview Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Preview", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calculated Vedic Chart Preview", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Lagna (Ascendant):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${previewChart.ascendant.englishName} (${previewChart.ascendant.sanskritName})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column {
                        Text("Moon Rashi:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${previewChart.moonRashi.englishName} (${previewChart.moonRashi.sanskritName})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column {
                        Text("Nakshatra:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${previewChart.nakshatra} (P${previewChart.nakshatraPada})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Save Button
        Button(
            onClick = {
                viewModel.saveKundaliProfile(
                    name = name,
                    gender = gender,
                    dobDay = day,
                    dobMonth = month,
                    dobYear = year,
                    timeHour = hour,
                    timeMinute = min,
                    birthPlace = birthPlace,
                    latitude = selectedLat,
                    longitude = selectedLng,
                    timezoneOffsetHours = selectedTz,
                    setAsPrimary = isPrimary,
                    notes = notes
                )
                onSaved()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(imageVector = Icons.Default.Check, contentDescription = "Save")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate & Save Kundali", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
}
