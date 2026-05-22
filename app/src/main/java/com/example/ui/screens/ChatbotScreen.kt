package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodels.RetailViewModel
import kotlinx.coroutines.launch

@Composable
fun ChatbotScreen(viewModel: RetailViewModel) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val isVoiceListening by viewModel.isVoiceListening.collectAsState()

    var chatInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Smooth autoscroll when new messages are registered
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    // Voice microphone scale animation
    val infiniteTransition = rememberInfiniteTransition()
    val micScale by if (isVoiceListening) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    val starterPrompts = listOf(
        "Check Stockouts" to "Summarize current high-risk stockout warnings",
        "Memorial Day Demand" to "Check Beverages forecast for Memorial Day",
        "Pricing Integrity Audit" to "List pricing discrepancies on the shelves"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Chatbot Header
        Column {
            Text(
                text = "RETAILPULSE COPILOT",
                color = PulseBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "AI Stores Assistant",
                color = HighActive,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        }

        // Chat Message Viewport
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(SlateSurface, RoundedCornerShape(12.dp))
                .border(1.dp, HighBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatHistory) { (msg, isUser) ->
                ChatBubble(message = msg, isUser = isUser)
            }

            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), color = PulseBlue, strokeWidth = 1.5.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini is analyzing operational indicators...", color = HighMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        // Prompt Assist Tags
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starterPrompts.forEach { (label, prompt) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x1306B6D4))
                        .border(1.dp, PulseBlue.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .clickable {
                            chatInput = prompt
                            viewModel.sendChatMessage(prompt)
                            chatInput = ""
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = PulseBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Voice Recording Pulse Overlay
        AnimatedVisibility(visible = isVoiceListening) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x22EF4444), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0x33EF4444), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(PulseRed)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "LISTENING TO MANAGER'S SPEECH... SAY ALERTS",
                        color = PulseRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Text Message Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Speech Button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isVoiceListening) Color(0xFF991B1B) else Color(0xFF1F2937))
                    .border(1.dp, if (isVoiceListening) PulseRed else HighBorder, CircleShape)
                    .clickable { viewModel.triggerVoiceSimulation() }
                    .scale(micScale),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Voice Speech Input",
                    tint = if (isVoiceListening) PulseRed else PulseBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Keyboard field
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_text"),
                placeholder = { Text("Ask Copilot metrics...", color = HighMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PulseBlue,
                    unfocusedBorderColor = HighBorder,
                    focusedTextColor = HighActive,
                    unfocusedTextColor = HighActive
                ),
                shape = RoundedCornerShape(24.dp),
                maxLines = 2,
                singleLine = true
            )

            // Submit Button
            IconButton(
                onClick = {
                    if (chatInput.isNotBlank()) {
                        viewModel.sendChatMessage(chatInput)
                        chatInput = ""
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .background(PulseBlue, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send Message",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ChatBubble(message: String, isUser: Boolean) {
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bg = if (isUser) Color(0x2206B6D4) else SlateSurfaceVariant
    val borderCol = if (isUser) PulseBlue.copy(alpha = 0.35f) else Color(0x1AFFFFFF)
    val shape = if (isUser) {
        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(bg, shape)
                .border(1.dp, borderCol, shape)
                .padding(12.dp)
        ) {
            Text(
                text = message,
                color = HighActive,
                fontSize = 13.sp,
                style = androidx.compose.ui.text.TextStyle(lineHeight = 18.sp)
            )
        }
    }
}
