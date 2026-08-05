package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.FullKundaliChart
import com.example.astrology.PlanetPosition
import com.example.astrology.VedicPlanet
import com.example.astrology.ZodiacSign

@Composable
fun KundaliCanvasChart(
    chart: FullKundaliChart,
    modifier: Modifier = Modifier
) {
    var selectedChartType by remember { mutableIntStateOf(0) } // 0: Lagna D1, 1: Moon Chart, 2: Navamsha D9
    val textMeasurer = rememberTextMeasurer()

    val houseSignMap = when (selectedChartType) {
        1 -> {
            // Moon Chart: House 1 is Moon Rashi
            val moonSignId = chart.moonRashi.id
            (1..12).associateWith { h -> ZodiacSign.fromId((moonSignId - 1 + h - 1) % 12 + 1) }
        }
        2 -> chart.navamshaHouseSignMap
        else -> chart.houseSignMap
    }

    val housePlanetsMap = when (selectedChartType) {
        1 -> {
            val moonSignId = chart.moonRashi.id
            val ascSignId = chart.ascendant.id
            val shift = (moonSignId - ascSignId + 12) % 12
            chart.planetPositions.groupBy { p -> ((p.houseNumber - 1 - shift + 12) % 12) + 1 }
        }
        2 -> {
            chart.navamshaPlanetsMap.mapValues { entry ->
                entry.value.map { planet ->
                    PlanetPosition(
                        planet = planet,
                        houseNumber = entry.key,
                        rashi = chart.navamshaHouseSignMap[entry.key] ?: ZodiacSign.ARIES,
                        degree = 15.0,
                        nakshatra = "",
                        nakshatraPada = 1
                    )
                }
            }
        }
        else -> chart.housePlanetsMap
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Chart Type Selector
            TabRow(
                selectedTabIndex = selectedChartType,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedChartType]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                Tab(
                    selected = selectedChartType == 0,
                    onClick = { selectedChartType = 0 },
                    text = { Text("Lagna (D1)", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedChartType == 1,
                    onClick = { selectedChartType = 1 },
                    text = { Text("Moon Chart", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedChartType == 2,
                    onClick = { selectedChartType = 2 },
                    text = { Text("Navamsha (D9)", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // North Indian Diamond Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFF0D102A), shape = RoundedCornerShape(16.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.8f), shape = RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height

                    val goldColor = Color(0xFFFFD700)
                    val lineStroke = Stroke(width = 4f)

                    // Outer Box
                    drawRect(color = goldColor, style = lineStroke)

                    // Inner Diamond
                    val pathDiamond = Path().apply {
                        moveTo(w / 2f, 0f)
                        lineTo(w, h / 2f)
                        lineTo(w / 2f, h)
                        lineTo(0f, h / 2f)
                        close()
                    }
                    drawPath(pathDiamond, color = goldColor, style = lineStroke)

                    // Cross Diagonals
                    drawLine(goldColor, start = Offset(0f, 0f), end = Offset(w, h), strokeWidth = 3f)
                    drawLine(goldColor, start = Offset(w, 0f), end = Offset(0f, h), strokeWidth = 3f)

                    // Center Gold Star Accent
                    drawCircle(goldColor.copy(alpha = 0.15f), radius = 24f, center = Offset(w / 2f, h / 2f))

                    // Centers of 12 Houses in North Indian Chart Layout
                    val houseCoords = listOf(
                        Offset(w * 0.5f, h * 0.22f),  // House 1 (Top Center Triangle)
                        Offset(w * 0.25f, h * 0.12f), // House 2 (Top Left)
                        Offset(w * 0.12f, h * 0.25f), // House 3 (Left Top)
                        Offset(w * 0.22f, h * 0.5f),  // House 4 (Left Diamond)
                        Offset(w * 0.12f, h * 0.75f), // House 5 (Left Bottom)
                        Offset(w * 0.25f, h * 0.88f), // House 6 (Bottom Left)
                        Offset(w * 0.5f, h * 0.78f),  // House 7 (Bottom Center)
                        Offset(w * 0.75f, h * 0.88f), // House 8 (Bottom Right)
                        Offset(w * 0.88f, h * 0.75f), // House 9 (Right Bottom)
                        Offset(w * 0.78f, h * 0.5f),  // House 10 (Right Diamond)
                        Offset(w * 0.88f, h * 0.25f), // House 11 (Right Top)
                        Offset(w * 0.75f, h * 0.12f)  // House 12 (Top Right)
                    )

                    // Draw House Signs & Planets
                    for (i in 0 until 12) {
                        val houseNum = i + 1
                        val pos = houseCoords[i]
                        val rashi = houseSignMap[houseNum] ?: ZodiacSign.ARIES
                        val planets = housePlanetsMap[houseNum] ?: emptyList()

                        // House Rashi Index string (e.g. "1" for Mesha, "2" for Vrishabha)
                        val rashiStr = "${rashi.id}"
                        val rashiMeasured = textMeasurer.measure(
                            text = rashiStr,
                            style = TextStyle(
                                color = Color(0xFFA855F7),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        drawText(
                            textLayoutResult = rashiMeasured,
                            topLeft = Offset(pos.x - rashiMeasured.size.width / 2f, pos.y - 28f)
                        )

                        // Planets list string (e.g. "Su, Mo")
                        val planetStr = if (planets.isNotEmpty()) {
                            planets.joinToString("\n") { it.planet.code }
                        } else ""

                        if (planetStr.isNotBlank()) {
                            val pMeasured = textMeasurer.measure(
                                text = planetStr,
                                style = TextStyle(
                                    color = Color(0xFFFFEA00),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            drawText(
                                textLayoutResult = pMeasured,
                                topLeft = Offset(pos.x - pMeasured.size.width / 2f, pos.y - 6f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Chart Summary Chip Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChartChip("Ascendant", chart.ascendant.englishName)
                ChartChip("Moon Rashi", chart.moonRashi.englishName)
                ChartChip("Nakshatra", "${chart.nakshatra} (P${chart.nakshatraPada})")
            }
        }
    }
}

@Composable
private fun ChartChip(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}
