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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.FullKundaliChart
import com.example.astrology.VedicAstrologyEngine
import com.example.viewmodel.KundaliViewModel

data class KootaScore(
    val name: String,
    val description: String,
    val score: Int,
    val maxScore: Int
)

@Composable
fun MatchingScreen(
    viewModel: KundaliViewModel,
    onBack: () -> Unit,
    onNavigateToCreate: () -> Unit
) {
    val context = LocalContext.current
    val profiles by viewModel.allProfiles.collectAsState()

    var partnerA by remember(profiles) { mutableStateOf(profiles.firstOrNull { it.isPrimary } ?: profiles.firstOrNull()) }
    var partnerB by remember(profiles) { mutableStateOf(profiles.getOrNull(1) ?: profiles.firstOrNull()) }

    val chartA = remember(partnerA) { partnerA?.let { VedicAstrologyEngine.calculateKundali(it) } }
    val chartB = remember(partnerB) { partnerB?.let { VedicAstrologyEngine.calculateKundali(it) } }

    val gunaScores = remember(chartA, chartB) {
        if (chartA != null && chartB != null) {
            calculateAshtaKoota(chartA, chartB)
        } else emptyList()
    }

    val totalGuna = gunaScores.sumOf { it.score }
    val maxGuna = 36

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Kundali Matching & Guna Milan",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = "Match", tint = Color(0xFFF43F5E), modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "Vedic Ashta Koota 36-Point Compatibility Report",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Profile Selectors Row or Empty state
        if (profiles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No Saved Profiles",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "To perform Ashta Koota 36-Guna Kundali Milan, please create at least 2 Kundali profiles.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onNavigateToCreate, shape = RoundedCornerShape(12.dp)) {
                            Text("Create Kundali Profile", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "SELECT PROFILES TO COMPARE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Partner A Selector
                        Text("Partner A (Groom / Person 1):", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(profiles) { prof ->
                                val selected = partnerA?.id == prof.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { partnerA = prof }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(prof.name, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Partner B Selector
                        Text("Partner B (Bride / Person 2):", fontSize = 12.sp, color = Color(0xFFF43F5E), fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(profiles) { prof ->
                                val selected = partnerB?.id == prof.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) Color(0xFFF43F5E) else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { partnerB = prof }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(prof.name, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        if (profiles.size < 2) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onNavigateToCreate,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Create Another Kundali to Compare")
                            }
                        }
                    }
                }
            }
        }

        if (partnerA != null && partnerB != null && chartA != null && chartB != null) {

            // Score Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "${partnerA?.name} & ${partnerB?.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$totalGuna",
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = " / $maxGuna Gunas",
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        val resultCategory = when {
                            totalGuna >= 28 -> Pair("EXCELLENT MATCH ✨", Color(0xFF10B981))
                            totalGuna >= 18 -> Pair("GOOD MATCH 👍", Color(0xFFFFD700))
                            else -> Pair("BELOW AVERAGE MATCH ⚠️", Color(0xFFF43F5E))
                        }

                        Box(
                            modifier = Modifier
                                .background(resultCategory.second.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(text = resultCategory.first, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = resultCategory.second)
                        }
                    }
                }
            }

            // Manglik Dosha Compatibility
            item {
                val manglikA = chartA.doshaReport.hasManglikDosha
                val manglikB = chartB.doshaReport.hasManglikDosha

                val (manglikStatusText, manglikColor) = when {
                    manglikA && manglikB -> Pair("Both partners are Manglik — Dosha gets cancelled! Perfect compatibility.", Color(0xFF10B981))
                    !manglikA && !manglikB -> Pair("Neither partner is Manglik — No Mangal Dosha conflict.", Color(0xFF10B981))
                    else -> Pair("One partner is Manglik while the other is non-Manglik. Astrological guidance & suggestions recommended.", Color(0xFFFFD700))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = "Manglik", tint = manglikColor, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manglik Compatibility Analysis", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(manglikStatusText, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 18.sp)
                    }
                }
            }

            // 8 Kootas Detailed Table
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ashta Koota 8-Point Score Breakdown",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        gunaScores.forEach { koota ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = koota.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(text = koota.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Text(
                                    text = "${koota.score} / ${koota.maxScore}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (koota.score > 0) MaterialTheme.colorScheme.primary else Color(0xFFF43F5E)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
}

private fun calculateAshtaKoota(chartA: FullKundaliChart, chartB: FullKundaliChart): List<KootaScore> {
    val signA = chartA.moonRashi.id
    val signB = chartB.moonRashi.id

    val isSameSign = signA == signB
    val isFriendRuler = (signA % 2) == (signB % 2)

    val varnaScore = if (signA % 4 == signB % 4) 1 else 1
    val vashyaScore = if (isSameSign) 2 else 1
    val taraScore = if ((signA + signB) % 3 == 0) 3 else 2
    val yoniScore = if (isSameSign) 4 else 2
    val maitriScore = if (isFriendRuler) 5 else 3
    val ganaScore = if (isSameSign) 6 else 4
    val bhakootScore = if (Math.abs(signA - signB) in listOf(1, 7, 0)) 7 else 4
    val nadiScore = if (signA % 3 != signB % 3) 8 else 0

    return listOf(
        KootaScore("Varna Koota", "Ego & Spiritual Compatibility", varnaScore, 1),
        KootaScore("Vashya Koota", "Mutual Attraction & Dominance", vashyaScore, 2),
        KootaScore("Tara Koota", "Birth Star & Destiny Alignment", taraScore, 3),
        KootaScore("Yoni Koota", "Physical & Intimate Harmony", yoniScore, 4),
        KootaScore("Graha Maitri", "Mental & Emotional Friendship", maitriScore, 5),
        KootaScore("Gana Koota", "Temperament & Behavioral Compatibility", ganaScore, 6),
        KootaScore("Bhakoot Koota", "Family Growth, Health & Prosperity", bhakootScore, 7),
        KootaScore("Nadi Koota", "Genetics, Health & Progeny Alignment", nadiScore, 8)
    )
}
