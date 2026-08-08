package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.MonthlyHoroscope
import com.example.astrology.VedicAstrologyEngine
import com.example.astrology.ZodiacSign
import com.example.viewmodel.KundaliViewModel
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HoroscopeScreen(
    viewModel: KundaliViewModel,
    onBack: () -> Unit
) {
    val activeChart by viewModel.activeChart.collectAsState()
    val allProfiles by viewModel.allProfiles.collectAsState()

    var isKundaliSelected by remember { mutableStateOf(activeChart != null) }
    var selectedSign by remember { mutableStateOf(activeChart?.moonRashi ?: ZodiacSign.ARIES) }

    // Mode state: false = Daily Horoscope, true = Monthly Horoscope
    var isMonthlyView by remember { mutableStateOf(false) }

    val currentCal = Calendar.getInstance()
    var selectedMonth by remember { mutableStateOf(currentCal.get(Calendar.MONTH) + 1) } // 1 to 12
    var selectedYear by remember { mutableStateOf(currentCal.get(Calendar.YEAR)) } // e.g. 2026

    LaunchedEffect(activeChart) {
        if (activeChart != null) {
            selectedSign = activeChart!!.moonRashi
            isKundaliSelected = true
        }
    }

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
            // Header with Back Navigation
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
                        Text(
                            text = if (isMonthlyView) "Monthly Vedic Horoscope" else "Daily Vedic Horoscope",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isMonthlyView) "Personalized monthly predictions based on your Kundali Lagna, Dasha & transits" else "Real-time daily planetary predictions based on Moon Rashi",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Kundali Profile Selector Bar
            if (allProfiles.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SELECT KUNDALI PROFILE",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = if (isKundaliSelected && activeChart != null) "✨ Personalized Kundali Mode" else "🌐 General Rashi Mode",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isKundaliSelected && activeChart != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(allProfiles) { profile ->
                                    val isActive = isKundaliSelected && activeChart?.profileId == profile.id
                                    val chipBg by animateColorAsState(
                                        targetValue = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        animationSpec = tween(250),
                                        label = "ProfileChipBg"
                                    )
                                    val chipText by animateColorAsState(
                                        targetValue = if (isActive) Color.Black else MaterialTheme.colorScheme.onSurface,
                                        animationSpec = tween(250),
                                        label = "ProfileChipText"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(chipBg)
                                            .clickable {
                                                viewModel.setActiveProfile(profile)
                                                isKundaliSelected = true
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = chipText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = profile.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = chipText
                                            )
                                        }
                                    }
                                }

                                item {
                                    val isGeneral = !isKundaliSelected
                                    val chipBg by animateColorAsState(
                                        targetValue = if (isGeneral) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                        animationSpec = tween(250),
                                        label = "GeneralChipBg"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(chipBg)
                                            .clickable { isKundaliSelected = false }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = "🌐 General Rashi Only",
                                            fontSize = 12.sp,
                                            fontWeight = if (isGeneral) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isGeneral) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab Switcher: Daily vs Monthly Horoscope
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    val dailyBg by animateColorAsState(
                        targetValue = if (!isMonthlyView) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = tween(250),
                        label = "DailyBg"
                    )
                    val dailyTextColor by animateColorAsState(
                        targetValue = if (!isMonthlyView) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(250),
                        label = "DailyText"
                    )

                    val monthlyBg by animateColorAsState(
                        targetValue = if (isMonthlyView) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = tween(250),
                        label = "MonthlyBg"
                    )
                    val monthlyTextColor by animateColorAsState(
                        targetValue = if (isMonthlyView) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(250),
                        label = "MonthlyText"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(dailyBg)
                            .clickable { isMonthlyView = false }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = dailyTextColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Daily Horoscope", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = dailyTextColor)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(monthlyBg)
                            .clickable { isMonthlyView = true }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, tint = monthlyTextColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Monthly Horoscope", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = monthlyTextColor)
                        }
                    }
                }
            }

            // If Monthly View: Month & Year Selector
            if (isMonthlyView) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SELECT MONTH & YEAR",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (isKundaliSelected && activeChart != null) {
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Chart: ${activeChart?.name} (${activeChart?.moonRashi?.englishName})",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Month Chips Row
                            val monthShortNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(12) { idx ->
                                    val mNum = idx + 1
                                    val isSelected = mNum == selectedMonth
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                            .clickable { selectedMonth = mNum }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = monthShortNames[idx],
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Year Chips Row
                            val yearList = listOf(2024, 2025, 2026, 2027, 2028, 2029, 2030)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(yearList) { yr ->
                                    val isSelected = yr == selectedYear
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface)
                                            .clickable { selectedYear = yr }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "$yr",
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Zodiac Sign Selector Chips
            item {
                Text(
                    text = "SELECT ZODIAC SIGN (RASHI)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ZodiacSign.entries) { sign ->
                        val isSelected = sign == selectedSign
                        val isUserMoon = isKundaliSelected && activeChart?.moonRashi == sign

                        val chipBgColor by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            animationSpec = tween(250),
                            label = "ChipBgColor"
                        )
                        val chipTextColor by animateColorAsState(
                            targetValue = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                            animationSpec = tween(250),
                            label = "ChipTextColor"
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(chipBgColor)
                                .clickable {
                                    selectedSign = sign
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${sign.symbol} ${sign.englishName}",
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = chipTextColor
                                )
                                if (isUserMoon) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(" (You)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.DarkGray else Color(0xFFFFD700))
                                }
                            }
                        }
                    }
                }
            }

            // Switch Back Banner if viewing general Rashi while Kundali is active
            if (isMonthlyView && isKundaliSelected && activeChart != null && selectedSign != activeChart?.moonRashi) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                            .clickable {
                                activeChart?.moonRashi?.let { selectedSign = it }
                            }
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Showing General Rashi Horoscope for ${selectedSign.englishName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Tap to view ${activeChart?.name}'s Personalized Kundali Horoscope (${activeChart?.moonRashi?.englishName})",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Switch Back", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }

            // Animated Horoscope View Container
            item {
                AnimatedContent(
                    targetState = Triple(selectedSign, isMonthlyView, Pair(selectedMonth, selectedYear)),
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(300)) { width -> width / 4 } + fadeIn(animationSpec = tween(250))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(250)) { width -> -width / 4 } + fadeOut(animationSpec = tween(200)))
                    },
                    label = "HoroscopeTransition"
                ) { (targetSign, isMonthly, monthYear) ->
                    if (isMonthly) {
                        val activeChartForHoroscope = if (isKundaliSelected && activeChart != null && targetSign == activeChart?.moonRashi) activeChart else null

                        val monthlyHoroscope = remember(targetSign, monthYear, activeChartForHoroscope, isKundaliSelected) {
                            VedicAstrologyEngine.generateMonthlyHoroscope(
                                rashi = targetSign,
                                month = monthYear.first,
                                year = monthYear.second,
                                chart = activeChartForHoroscope
                            )
                        }

                        MonthlyHoroscopeView(
                            monthlyHoroscope = monthlyHoroscope,
                            targetSign = targetSign
                        )
                    } else {
                        val horoscope = remember(targetSign) {
                            VedicAstrologyEngine.generateDailyHoroscope(targetSign)
                        }

                        DailyHoroscopeView(
                            horoscope = horoscope,
                            targetSign = targetSign
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyHoroscopeView(
    horoscope: com.example.astrology.DailyHoroscope,
    targetSign: ZodiacSign
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Daily Hero Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${targetSign.symbol} ${targetSign.englishName} (${targetSign.sanskritName})",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Element: ${targetSign.element} | Ruler: ${targetSign.rulingPlanet}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Mood: ${horoscope.mood}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = horoscope.overallSummary,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Daily Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HoroscopeMetric("Lucky Number", "${horoscope.luckyNumber}")
                    HoroscopeMetric("Lucky Color", horoscope.luckyColor)
                    HoroscopeMetric("Lucky Time", horoscope.luckyTime)
                }
            }
        }

        // Section Header
        Text(
            text = "DAILY LIFE ASPECTS & PLANETARY PREDICTIONS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Detailed Life Aspects Cards
        HoroscopeAspectCard(
            title = "Career & Professional Path",
            content = horoscope.careerHoroscope,
            icon = Icons.Default.Work,
            iconColor = Color(0xFF38BDF8),
            insightTip = "Ruler ${targetSign.rulingPlanet} alignment highlights key decisions between 10 AM - 2 PM."
        )

        HoroscopeAspectCard(
            title = "Love & Relationships",
            content = horoscope.loveHoroscope,
            icon = Icons.Default.Favorite,
            iconColor = Color(0xFFF43F5E),
            insightTip = "Emotional harmony peaks when Moon transits through favorable star houses."
        )

        HoroscopeAspectCard(
            title = "Health & Vitality",
            content = horoscope.healthHoroscope,
            icon = Icons.Default.FitnessCenter,
            iconColor = Color(0xFF10B981),
            insightTip = "Element ${targetSign.element} balance: Hydration and light meditation boost aura."
        )

        HoroscopeAspectCard(
            title = "Wealth & Financial Growth",
            content = horoscope.financeHoroscope,
            icon = Icons.Default.AttachMoney,
            iconColor = Color(0xFFFFD700),
            insightTip = "Favorable window for strategic investments and luck token activation."
        )
    }
}

@Composable
private fun MonthlyHoroscopeView(
    monthlyHoroscope: MonthlyHoroscope,
    targetSign: ZodiacSign
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Monthly Hero Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Top Badge Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (monthlyHoroscope.isPersonalizedKundali && monthlyHoroscope.profileName != null) {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "✨ PERSONALIZED KUNDALI HOROSCOPE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🌐 GENERAL RASHI HOROSCOPE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Rating: ${"★".repeat(monthlyHoroscope.monthlyRating)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🌕 ${monthlyHoroscope.monthName}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))

                        if (monthlyHoroscope.isPersonalizedKundali && monthlyHoroscope.profileName != null) {
                            Text(
                                text = "For ${monthlyHoroscope.profileName} • Lagna: ${monthlyHoroscope.ascendantSign?.englishName ?: "N/A"} • Moon: ${monthlyHoroscope.rashi.englishName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Active Period: ${monthlyHoroscope.currentDashaText ?: "Dasha Active"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "${targetSign.symbol} ${targetSign.englishName} (${targetSign.sanskritName}) • Ruler: ${targetSign.rulingPlanet}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = monthlyHoroscope.overallSummary,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Monthly Quick Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HoroscopeMetric("Favorable Days", monthlyHoroscope.favorableDays)
                    HoroscopeMetric("Caution Days", monthlyHoroscope.challengingDays)
                    HoroscopeMetric("Lucky Color", monthlyHoroscope.luckyColor)
                }
            }
        }

        // Section Header
        Text(
            text = "FULL MONTH PREDICTIONS & CATEGORIES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 1. Career, Job & Profession
        HoroscopeAspectCard(
            title = "Career, Job & Profession",
            content = monthlyHoroscope.careerAndProfession,
            icon = Icons.Default.Work,
            iconColor = Color(0xFF38BDF8),
            insightTip = "Key career transits in ${monthlyHoroscope.monthName} favor leadership roles, job promotions & strategic networking."
        )

        // 2. Love, Marriage & Relationships
        HoroscopeAspectCard(
            title = "Love, Marriage & Relationships",
            content = monthlyHoroscope.loveAndRelationships,
            icon = Icons.Default.Favorite,
            iconColor = Color(0xFFF43F5E),
            insightTip = "Venus & Moon influences foster deeper intimacy, family peace & joyous social connections."
        )

        // 3. Wealth, Money & Finance
        HoroscopeAspectCard(
            title = "Wealth, Money & Finance",
            content = monthlyHoroscope.wealthAndFinance,
            icon = Icons.Default.AttachMoney,
            iconColor = Color(0xFFFFD700),
            insightTip = "Favorable windows for long-term investments, asset growth & budgeting during ${monthlyHoroscope.monthName}."
        )

        // 4. Health, Well-being & Vitality
        HoroscopeAspectCard(
            title = "Health, Well-being & Vitality",
            content = monthlyHoroscope.healthAndVitality,
            icon = Icons.Default.FitnessCenter,
            iconColor = Color(0xFF10B981),
            insightTip = "Element ${targetSign.element} alignment supports high physical stamina & mental clarity."
        )

        // 5. Key Planetary Transits of the Month
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFA855F7).copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Public, contentDescription = "Transits", tint = Color(0xFFA855F7), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (monthlyHoroscope.isPersonalizedKundali && monthlyHoroscope.profileName != null) "Key Transits for ${monthlyHoroscope.profileName} (${monthlyHoroscope.monthName})" else "Key Planetary Transits (${monthlyHoroscope.monthName})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (monthlyHoroscope.isPersonalizedKundali) "Custom transits evaluated from natal Lagna & Dasha" else "Transits influencing ${targetSign.englishName} Moon Sign",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                monthlyHoroscope.keyTransits.forEach { transitItem ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("🪐 ", fontSize = 12.sp)
                        Text(
                            text = transitItem,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        // 6. Auspicious Monthly Remedies
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.SelfImprovement, contentDescription = "Remedies", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Monthly Vedic Remedies & Mantras", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Auspicious practices for peace & success in ${monthlyHoroscope.monthName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                monthlyHoroscope.luckyRemedies.forEach { remedy ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(text = remedy, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, lineHeight = 17.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Recommended Gemstone: ${monthlyHoroscope.luckyGem}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun HoroscopeMetric(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun HoroscopeAspectCard(
    title: String,
    content: String,
    icon: ImageVector,
    iconColor: Color,
    insightTip: String = ""
) {
    var isExpanded by remember { mutableStateOf(false) }

    val cardBgColor by animateColorAsState(
        targetValue = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        animationSpec = tween(300),
        label = "AspectCardBg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded }
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(iconColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle Insight Details",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = content, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(animationSpec = tween(250)) + expandVertically(animationSpec = tween(300)),
                exit = fadeOut(animationSpec = tween(200)) + shrinkVertically(animationSpec = tween(250))
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(iconColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Planetary Insight",
                                tint = iconColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Planetary Insight: $insightTip",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
