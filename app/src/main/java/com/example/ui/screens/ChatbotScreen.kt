package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.viewmodel.GoogleAccountUser
import com.example.viewmodel.KundaliViewModel
import com.example.viewmodel.UserPlan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    viewModel: KundaliViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val allProfiles by viewModel.allProfiles.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val activeChart by viewModel.activeChart.collectAsState()
    val partnerProfile by viewModel.partnerProfile.collectAsState()
    val partnerChart by viewModel.partnerChart.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    val useOfflineCpuMode by viewModel.useOfflineCpuMode.collectAsState()

    val userAccount by viewModel.userAccount.collectAsState()
    val cloudQueriesUsed by viewModel.cloudQueriesUsed.collectAsState()
    var showAccountPlanDialog by remember { mutableStateOf(false) }

    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickQuestions = if (partnerProfile != null) {
        listOf(
            "How compatible are ${activeChart?.name ?: "we"} and ${partnerChart?.name} for marriage?",
            "Give me our detailed dual Kundali Ashtakoot Gun Milan score!",
            "When is our best combined marriage and life timeline?",
            "Are there any Manglik or 7th house dosha cancellations between us?",
            "How do our 7th house Lords (${activeChart?.name} & ${partnerChart?.name}) interact?"
        )
    } else {
        listOf(
            "Give me my detailed timeline forecast (2026–2031)",
            "When will my career take a big leap?",
            "What does my Kundali say about marriage timing?",
            "Are there any wealth Yogas in my birth chart?",
            "How is my current Mahadasha period?",
            "Any remedies for my Manglik or Sade Sati?"
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val authStatusMessage by viewModel.authStatusMessage.collectAsState()

    if (showAccountPlanDialog) {
        GoogleAccountPlanDialog(
            userAccount = userAccount,
            cloudQueriesUsed = cloudQueriesUsed,
            maxCloudQueries = viewModel.maxFreeCloudQueries,
            statusMessage = authStatusMessage,
            onSignInWithCredentialManager = {
                viewModel.signInWithCredentialManager(context)
            },
            onSignInCustom = { name, email ->
                viewModel.signInWithGoogle(name, email)
            },
            onSignOut = { viewModel.signOutGoogle() },
            onUpgradeToPro = { viewModel.upgradeToProPlan() },
            onDowngradeToFree = { viewModel.downgradeToFreePlan() },
            onDismiss = {
                viewModel.clearAuthStatusMessage()
                showAccountPlanDialog = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0C)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Astrology Life Forecast",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = GoldPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Kundali Profile: ${activeChart?.name ?: "General Guidance"}",
                            fontSize = 12.sp,
                            color = GoldPrimary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Google User Account Chip / Login Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF1E1E24))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .clickable { showAccountPlanDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Account",
                                tint = if (userAccount?.isSignedIn == true) GoldPrimary else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (userAccount?.isSignedIn == true) "Free Suite 🔓" else "Free Suite 🔓",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (userAccount?.plan == UserPlan.PRO) GoldPrimary else Color.White
                            )
                        }
                    }

                    IconButton(onClick = {
                        val shareText = if (messages.isNotEmpty()) {
                            messages.joinToString("\n\n") { "${it.first.uppercase()}: ${it.second}" }
                        } else {
                            "Astrology Life Forecast for ${activeChart?.name ?: "Seeker"}"
                        }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Astrology Report"))
                    }) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }

                    IconButton(onClick = { viewModel.clearChat() }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear", tint = Color(0xFFA1A1AA))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Primary Kundali Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "Primary:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                    items(allProfiles) { prof ->
                        val isSelected = activeProfile?.id == prof.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) GoldPrimary else Color(0xFF1F1F26))
                                .clickable { viewModel.setActiveProfile(prof) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = prof.name,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.Black else Color.White
                            )
                        }
                    }
                }

                // Partner Kundali Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "Partner Kundali 💑:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                    }
                    item {
                        val isNone = partnerProfile == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isNone) Color(0xFF2B2B36) else Color(0xFF1F1F26))
                                .border(width = if (isNone) 1.dp else 0.dp, color = GoldPrimary, shape = RoundedCornerShape(12.dp))
                                .clickable { viewModel.setPartnerProfile(null) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "None (Single)",
                                fontSize = 11.sp,
                                fontWeight = if (isNone) FontWeight.Bold else FontWeight.Normal,
                                color = if (isNone) GoldPrimary else Color.Gray
                            )
                        }
                    }
                    items(allProfiles.filter { it.id != activeProfile?.id }) { prof ->
                        val isSelected = partnerProfile?.id == prof.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFFEC4899) else Color(0xFF1F1F26))
                                .clickable { viewModel.setPartnerProfile(prof) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "❤️ ${prof.name}",
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else Color.LightGray
                            )
                        }
                    }
                }

                if (partnerProfile != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2C1320))
                            .border(1.dp, Color(0xFFF472B6), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "💑 Dual Kundali Mode Active:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF472B6)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${activeProfile?.name} ❤️ ${partnerProfile?.name}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = { viewModel.setPartnerProfile(null) },
                                modifier = Modifier.size(18.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove Partner",
                                    tint = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // AI Engine Mode Selector (Cloud vs On-Device CPU) with Color Indicator Dots
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141418))
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Cloud Mode Option (🟢 Green Dot)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (!useOfflineCpuMode) GoldPrimary else Color(0xFF1F1F26))
                                .border(
                                    width = if (!useOfflineCpuMode) 2.dp else 0.dp,
                                    color = if (!useOfflineCpuMode) Color(0xFF22C55E) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.toggleOfflineCpuMode(false) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(modifier = Modifier.size(10.dp)) {
                                    drawCircle(color = Color(0xFF22C55E)) // Green Indicator Dot
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "☁️ Gemini Cloud AI",
                                    fontSize = 12.sp,
                                    fontWeight = if (!useOfflineCpuMode) FontWeight.Bold else FontWeight.Medium,
                                    color = if (!useOfflineCpuMode) Color.Black else Color.White
                                )
                            }
                        }

                        // On-Device CPU Option (🔴 Red Dot)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (useOfflineCpuMode) GoldPrimary else Color(0xFF1F1F26))
                                .border(
                                    width = if (useOfflineCpuMode) 2.dp else 0.dp,
                                    color = if (useOfflineCpuMode) Color(0xFFEF4444) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.toggleOfflineCpuMode(true) }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(modifier = Modifier.size(10.dp)) {
                                    drawCircle(color = Color(0xFFEF4444)) // Red Indicator Dot
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "⚡ Gemma 4 On-Device",
                                    fontSize = 12.sp,
                                    fontWeight = if (useOfflineCpuMode) FontWeight.Bold else FontWeight.Medium,
                                    color = if (useOfflineCpuMode) Color.Black else Color.White
                                )
                            }
                        }
                    }

                    // Prominent Active Mode Indicator Banner
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (!useOfflineCpuMode) Color(0xFF16231A) else Color(0xFF2A1719)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(modifier = Modifier.size(12.dp)) {
                                    drawCircle(color = if (!useOfflineCpuMode) Color(0xFF22C55E) else Color(0xFFEF4444))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (!useOfflineCpuMode) "🟢 Gemini Cloud AI Active" else "🔴 Gemma 4 On-Device AI Active",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!useOfflineCpuMode) Color(0xFF4ADE80) else Color(0xFFF87171)
                                    )
                                    Text(
                                        text = if (!useOfflineCpuMode) {
                                            if (userAccount?.plan == UserPlan.PRO) "Pro Plan • Unlimited Cloud AI Queries"
                                            else "Free Plan • $cloudQueriesUsed/${viewModel.maxFreeCloudQueries} Daily Cloud Queries Used"
                                        } else "100% Offline • Gemma 4 Lightweight (4-bit CPU/NPU SLM)",
                                        fontSize = 11.sp,
                                        color = Color(0xFFA1A1AA)
                                    )
                                }
                            }

                            if (!useOfflineCpuMode && userAccount?.plan == UserPlan.FREE) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GoldPrimary)
                                        .clickable { showAccountPlanDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Upgrade Pro",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

        // Chat Message Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF141418))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Namaste! 🙏 I am your AI Vedic Astrologer.",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "I am reading the planetary configurations for ${activeChart?.name ?: "you"}: ${activeChart?.ascendant?.englishName ?: ""} Lagna, ${activeChart?.moonRashi?.englishName ?: ""} Moon Rashi, and ${activeChart?.currentMahadasha?.planet?.nameSa ?: ""} Dasha.",
                                fontSize = 13.sp,
                                color = Color(0xFFA1A1AA),
                                lineHeight = 18.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldPrimary.copy(alpha = 0.15f))
                                    .clickable { viewModel.sendChatMessage("Give me my detailed timeline forecast (2026–2031)") }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "✨ Tap here for your Detailed Multi-Year Timeline Forecast (2026–2031)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldPrimary
                                )
                            }
                        }
                    }
                }
            }

            items(messages) { msg ->
                val isUser = msg.first == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (isUser) 0.8f else 1.0f)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                )
                            )
                            .background(
                                if (isUser) GoldPrimary else Color(0xFF141418)
                            )
                            .padding(14.dp)
                    ) {
                        if (isUser) {
                            Text(
                                text = msg.second,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black,
                                lineHeight = 19.sp
                            )
                        } else {
                            FormattedAstrologyMessage(text = msg.second)
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = GoldPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Calculating planetary transits & timeline alignment...", fontSize = 12.sp, color = Color(0xFFA1A1AA))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Suggestion Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(quickQuestions) { q ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1F1F26))
                        .clickable { viewModel.sendChatMessage(q) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = q, fontSize = 12.sp, color = GoldPrimary)
                }
            }
        }

        // Input Field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask about life events, career, marriage...", fontSize = 13.sp, color = Color(0xFF71717A)) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF141418),
                    unfocusedContainerColor = Color(0xFF141418),
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = Color(0xFF27272A),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendChatMessage(inputText)
                        inputText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(GoldPrimary, CircleShape)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.Black)
            }
        }
    }
}
}

@Composable
fun FormattedAstrologyMessage(text: String) {
    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.isBlank() -> {
                    Spacer(modifier = Modifier.height(4.dp))
                }
                trimmed.startsWith("📅") -> {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = buildAstrologyAnnotatedString(trimmed),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        lineHeight = 22.sp
                    )
                }
                trimmed.startsWith("Theme:") || trimmed.startsWith("**Theme**:") -> {
                    Text(
                        text = buildAstrologyAnnotatedString(trimmed),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = GoldLight,
                        lineHeight = 18.sp
                    )
                }
                trimmed.startsWith(">") || trimmed.startsWith("|") -> {
                    val quoteText = trimmed.removePrefix(">").removePrefix("|").trim()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(Color(0xFF1C1C22), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(24.dp)
                                    .background(GoldPrimary)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = buildAstrologyAnnotatedString(quoteText),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                trimmed.startsWith("•") || trimmed.startsWith("-") -> {
                    Row(
                        modifier = Modifier.padding(start = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("• ", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = buildAstrologyAnnotatedString(trimmed.removePrefix("•").removePrefix("-").trim()),
                            fontSize = 13.sp,
                            color = Color(0xFFF4F4F5),
                            lineHeight = 19.sp
                        )
                    }
                }
                else -> {
                    Text(
                        text = buildAstrologyAnnotatedString(trimmed),
                        fontSize = 13.sp,
                        color = Color(0xFFF4F4F5),
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

private fun buildAstrologyAnnotatedString(text: String): AnnotatedString {
    return buildAnnotatedString {
        val parts = text.split("**")
        var isBold = false
        for (part in parts) {
            if (isBold) {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Color.White)) {
                    append(part)
                }
            } else {
                withStyle(style = SpanStyle(color = Color(0xFFE4E4E7))) {
                    append(part)
                }
            }
            isBold = !isBold
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAccountPlanDialog(
    userAccount: GoogleAccountUser?,
    cloudQueriesUsed: Int,
    maxCloudQueries: Int,
    statusMessage: String?,
    onSignInWithCredentialManager: () -> Unit,
    onSignInCustom: (String, String) -> Unit,
    onSignOut: () -> Unit,
    onUpgradeToPro: () -> Unit,
    onDowngradeToFree: () -> Unit,
    onDismiss: () -> Unit
) {
    var showCustomAccountInput by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf(userAccount?.name ?: "Astro Seeker") }
    var customEmail by remember { mutableStateOf(userAccount?.email ?: "seeker@gmail.com") }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF141418),
            tonalElevation = 12.dp,
            modifier = Modifier.widthIn(max = 480.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "Subscription",
                            tint = GoldPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Google AI Account & Plans",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2A2A34))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = statusMessage,
                            fontSize = 11.sp,
                            color = GoldLight,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Account Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F26))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (userAccount?.isSignedIn == true) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(GoldPrimary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = userAccount.name.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = Color.Black
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = userAccount.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Verified",
                                                tint = Color(0xFF22C55E),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = userAccount.email,
                                            fontSize = 12.sp,
                                            color = Color(0xFFA1A1AA)
                                        )
                                        Text(
                                            text = "Gemini Cloud AI Auth Verified",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF2A2A34))
                                        .clickable { onSignOut() }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Sign Out", fontSize = 11.sp, color = Color.LightGray)
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Sign in with Google to enable Gemini Cloud AI consultation & sync history across devices.",
                                    fontSize = 12.sp,
                                    color = Color.LightGray
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                // Google Credential Manager One-Tap Sign In Button
                                Button(
                                    onClick = onSignInWithCredentialManager,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = "Google Sign In",
                                            tint = Color(0xFF4285F4),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Sign in with Google",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (showCustomAccountInput) "▲ Hide Manual Login" else "▼ Custom Google Account Sign-In (Demo/Test)",
                                    fontSize = 11.sp,
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { showCustomAccountInput = !showCustomAccountInput }
                                        .padding(vertical = 4.dp)
                                )

                                if (showCustomAccountInput) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = customName,
                                        onValueChange = { customName = it },
                                        label = { Text("Account Name", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = Color.Gray
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = customEmail,
                                        onValueChange = { customEmail = it },
                                        label = { Text("Google Email", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedBorderColor = GoldPrimary,
                                            unfocusedBorderColor = Color.Gray
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            onSignInCustom(customName, customEmail)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Confirm Account Sign In", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "App Edition & AI Access",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Free & Open Source Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 2.dp,
                            color = GoldPrimary,
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E1A10)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Open-Source Free Edition", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = GoldPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .background(GoldPrimary, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("100% FREE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                                }
                            }
                            Text("$0 / Forever", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = GoldLight)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• 🟢 Gemini Cloud Chat: Unlimited Access ($cloudQueriesUsed queries answered)", fontSize = 12.sp, color = Color.White)
                        Text("• 🔴 Gemma 4 On-Device Tool Engine: 100% Unlimited Local & Offline Calculation", fontSize = 12.sp, color = Color.White)
                        Text("• 🔓 Open Source: All Features Unlocked Without Paywalls or Subscription Limits", fontSize = 12.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = Color.Black)
                ) {
                    Text("Done", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}
