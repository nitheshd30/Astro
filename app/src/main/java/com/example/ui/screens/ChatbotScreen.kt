package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.LocalClipboardManager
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    viewModel: KundaliViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val allProfiles by viewModel.allProfiles.collectAsState()
    val activeProfile by viewModel.activeProfile.collectAsState()
    val activeChart by viewModel.activeChart.collectAsState()
    val partnerProfile by viewModel.partnerProfile.collectAsState()
    val partnerChart by viewModel.partnerChart.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()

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
            "What suggestions do you have for my Manglik or Sade Sati?"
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
            onDismiss = {
                viewModel.clearAuthStatusMessage()
                showAccountPlanDialog = false
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF09090B)), // Sleek ChatGPT dark canvas
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // ChatGPT Style Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Vedic AI Astrologer",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF27272A))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "VEDANGA AI",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldPrimary
                                )
                            }
                        }
                        Text(
                            text = "Chart: ${activeChart?.name ?: "Seeker"} (${activeChart?.ascendant?.englishName ?: "Aries"} Lagna)",
                            fontSize = 11.sp,
                            color = Color(0xFFA1A1AA)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // New Chat / Clear Action
                    IconButton(onClick = { viewModel.clearChat() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New Chat",
                            tint = Color(0xFFA1A1AA)
                        )
                    }

                    IconButton(onClick = {
                        val shareText = if (messages.isNotEmpty()) {
                            messages.joinToString("\n\n") { "${it.first.uppercase()}: ${it.second}" }
                        } else {
                            "Vedic AI Astrology Forecast for ${activeChart?.name ?: "Seeker"}"
                        }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Astrology Conversation"))
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White
                        )
                    }
                }
            }

            // Profile Selectors Bar (Primary & Partner Dual Mode)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Primary Kundali Selector Row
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
                                .background(if (isSelected) GoldPrimary else Color(0xFF18181B))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) GoldPrimary else Color(0xFF27272A),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setActiveProfile(prof) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = prof.name,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.Black else Color.White
                            )
                        }
                    }
                }

                // Partner Kundali Dual Consultation Selector
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "Partner 💑:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF472B6)
                        )
                    }
                    item {
                        val isNone = partnerProfile == null
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isNone) Color(0xFF27272A) else Color(0xFF18181B))
                                .clickable { viewModel.setPartnerProfile(null) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Single",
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
                                .background(if (isSelected) Color(0xFFEC4899) else Color(0xFF18181B))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color(0xFFF472B6) else Color(0xFF27272A),
                                    shape = RoundedCornerShape(12.dp)
                                )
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
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "💑 Dual Kundali Consultation Mode Active (${activeProfile?.name} & ${partnerProfile?.name})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF472B6)
                            )
                            IconButton(
                                onClick = { viewModel.setPartnerProfile(null) },
                                modifier = Modifier.size(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Partner",
                                    tint = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Chat Stream / Empty State
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp, bottom = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Centered Avatar Badge
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.dp, GoldPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Astro",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    color = Color(0xFFC026D3)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Vedic AI Astrologer\nAI Astrology & Horoscope",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                lineHeight = 27.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "By vedic-ai.com",
                                    fontSize = 12.sp,
                                    color = Color(0xFFA1A1AA)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF27272A))
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Web",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "POWERFUL Vedic AI Astrologer. 🌼 Deep Sidereal Jyotish calculations & personalized horoscope consultation.",
                                fontSize = 13.sp,
                                color = Color(0xFFD4D4D8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp),
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Active Birth Chart: ${activeChart?.name ?: "Seeker"} (${activeChart?.ascendant?.englishName ?: "Aries"} Lagna • ${activeChart?.moonRashi?.englishName ?: "Taurus"} Rashi)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GoldPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Prompt Cards Grid (ChatGPT Custom GPT Starter Cards)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                quickQuestions.chunked(2).forEach { rowQuestions ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowQuestions.forEach { q ->
                                            Card(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { viewModel.sendChatMessage(q) },
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = Color(0xFF18181B)
                                                ),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    Color(0xFF27272A)
                                                )
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Icon(
                                                        imageVector = Icons.Default.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = GoldPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = q,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color(0xFFE4E4E7),
                                                        lineHeight = 16.sp
                                                    )
                                                }
                                            }
                                        }
                                        if (rowQuestions.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages) { msg ->
                    val isUser = msg.first == "user"
                    if (isUser) {
                        // User Bubble (Right Aligned)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = 18.dp,
                                            bottomEnd = 4.dp
                                        )
                                    )
                                    .background(Color(0xFF27272A))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = msg.second,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    } else {
                        // Assistant Message (Full Width with Top Avatar Header & Bottom Toolbar)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Assistant Avatar Header
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(1.dp, GoldPrimary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Astro",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.sp,
                                        color = Color(0xFFC026D3)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Vedic AI Astrologer",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(GoldPrimary.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Vedanga AI",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldPrimary
                                    )
                                }
                            }

                            // Content Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF141418))
                                    .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                FormattedAstrologyMessage(text = msg.second)
                            }

                            // Bottom Toolbar Actions (Copy & Share)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, start = 4.dp, end = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Precision Sidereal Calculation",
                                    fontSize = 10.sp,
                                    color = Color(0xFF71717A)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    // Copy Action Button
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF18181B))
                                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                                            .clickable {
                                                clipboardManager.setText(AnnotatedString(msg.second))
                                                Toast.makeText(context, "Consultation answer copied to clipboard!", Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy",
                                                tint = Color.LightGray,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Copy", fontSize = 11.sp, color = Color.LightGray)
                                        }
                                    }

                                    // Share Action Button
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF18181B))
                                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                                            .clickable {
                                                val sendIntent = Intent().apply {
                                                    action = Intent.ACTION_SEND
                                                    putExtra(Intent.EXTRA_TEXT, msg.second)
                                                    type = "text/plain"
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "Share Astrology Consultation"))
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Share",
                                                tint = GoldPrimary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Share", fontSize = 11.sp, color = GoldPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF141418))
                                .padding(14.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = GoldPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Vedic AI is analyzing planetary transits, dasha periods & house lords...",
                                fontSize = 12.sp,
                                color = Color(0xFFA1A1AA)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Prompt Chips Bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                items(quickQuestions) { q ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF18181B))
                            .border(1.dp, Color(0xFF27272A), RoundedCornerShape(16.dp))
                            .clickable { viewModel.sendChatMessage(q) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = q, fontSize = 11.sp, color = GoldPrimary)
                    }
                }
            }

            // Input Bar (ChatGPT Style Pill Bar)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF18181B))
                    .border(1.dp, Color(0xFF3F3F46), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Plus (+) Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF27272A))
                            .clickable {
                                if (inputText.isEmpty()) {
                                    inputText = "Analyze my Kundali for "
                                } else {
                                    inputText = ""
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Ask Vedic AI Astrologer...",
                                fontSize = 14.sp,
                                color = Color(0xFFA1A1AA)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Voice Mic Button
                    IconButton(
                        onClick = {
                            if (inputText.isBlank()) {
                                inputText = "When will I get my next career promotion?"
                            }
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Input",
                            tint = Color(0xFFD4D4D8),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Audio Wave / Send Button (ChatGPT Blue / Gold Pill)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (inputText.isNotBlank()) GoldPrimary else Color(0xFF3B82F6))
                            .clickable {
                                if (inputText.isNotBlank()) {
                                    viewModel.sendChatMessage(inputText)
                                    inputText = ""
                                } else {
                                    viewModel.sendChatMessage("Give me a detailed Jyotish & Dasha analysis for my chart")
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (inputText.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.GraphicEq,
                            contentDescription = "Send",
                            tint = if (inputText.isNotBlank()) Color.Black else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FormattedAstrologyMessage(text: String) {
    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        lines.forEach { line ->
            val trimmed = line.trim()
            val isHeading = trimmed.startsWith("🪐") ||
                    trimmed.startsWith("📅") ||
                    trimmed.startsWith("💡") ||
                    trimmed.startsWith("✨") ||
                    trimmed.startsWith("🤝") ||
                    trimmed.startsWith("🎓") ||
                    trimmed.startsWith("✈️") ||
                    trimmed.startsWith("🏡") ||
                    trimmed.startsWith("💎") ||
                    trimmed.startsWith("🛡️") ||
                    trimmed.startsWith("💑") ||
                    trimmed.startsWith("🏠") ||
                    trimmed.startsWith("⏳") ||
                    trimmed.startsWith("🧮") ||
                    trimmed.startsWith("📊") ||
                    trimmed.startsWith("💖") ||
                    trimmed.startsWith("🔢") ||
                    trimmed.startsWith("###") ||
                    trimmed.startsWith("##") ||
                    trimmed.startsWith("#") ||
                    (trimmed.length > 3 && trimmed.substring(0, 3).matches(Regex("""\d\.\s""")))

            when {
                trimmed.isBlank() -> {
                    Spacer(modifier = Modifier.height(2.dp))
                }
                isHeading -> {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E1E26))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = buildAstrologyAnnotatedString(trimmed.removePrefix("#").removePrefix("#").removePrefix("#").trim()),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 20.sp
                        )
                    }
                }
                trimmed.startsWith("Theme:") || trimmed.startsWith("**Theme**:") -> {
                    Text(
                        text = buildAstrologyAnnotatedString(trimmed),
                        fontSize = 13.sp,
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
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                trimmed.startsWith("•") || trimmed.startsWith("-") || trimmed.startsWith("*") -> {
                    Row(
                        modifier = Modifier.padding(start = 2.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("• ", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = buildAstrologyAnnotatedString(trimmed.removePrefix("•").removePrefix("-").removePrefix("*").trim()),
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
    userAccount: GoogleAccountUser? = null,
    cloudQueriesUsed: Int = 0,
    maxCloudQueries: Int = 100,
    statusMessage: String? = null,
    onSignInWithCredentialManager: () -> Unit = {},
    onSignInCustom: (String, String) -> Unit = { _, _ -> },
    onSignOut: () -> Unit = {},
    onUpgradeToPro: () -> Unit = {},
    onDowngradeToFree: () -> Unit = {},
    onDismiss: () -> Unit
) {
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
                            text = "Google AI Access & Features",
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
                        Text("• 🟢 Gemini Cloud Chat: AI Astrologer Consultation ($cloudQueriesUsed queries answered)", fontSize = 12.sp, color = Color.White)
                        Text("• 🌟 Precision Engine: High-Precision Vedic Calculations & Predictions", fontSize = 12.sp, color = Color.White)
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
