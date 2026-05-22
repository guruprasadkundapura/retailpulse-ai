package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodels.RetailViewModel

@Composable
fun ShelfAnalysisScreen(viewModel: RetailViewModel) {
    val isScanning by viewModel.isVisionScanning.collectAsState()
    val scanResult by viewModel.visionScanResult.collectAsState()
    val forecastInsight by viewModel.forecastInsight.collectAsState()
    val isForecastLoading by viewModel.isForecastLoading.collectAsState()

    var selectedSection by remember { mutableStateOf("Beverages") }
    val sections = listOf("Beverages", "Dairy", "Produce")

    // Laser scanning animation offset
    val infiniteTransition = rememberInfiniteTransition()
    val scannerProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Helper: generate a mock bitmap containing custom visual shelf sketches
    fun generateMockShelfBitmap(section: String): Bitmap {
        val bitmap = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply { isAntiAlias = true }

        // Background dark grid
        paint.color = 0xFF111827.toInt()
        canvas.drawRect(0f, 0f, 400f, 300f, paint)

        // Draw metal shelves
        paint.color = 0xFF4B5563.toInt()
        canvas.drawRect(20f, 80f, 380f, 90f, paint)
        canvas.drawRect(20f, 170f, 380f, 180f, paint)
        canvas.drawRect(20f, 260f, 380f, 270f, paint)

        // Draw section items based on section
        paint.color = if (section == "Beverages") 0xFF0EA5E9.toInt() else 0xFF10B981.toInt()
        if (section == "Beverages") {
            // Draw regular soda cans
            canvas.drawRect(40f, 30f, 65f, 80f, paint)
            canvas.drawRect(80f, 30f, 105f, 80f, paint)
            // Empty stockout gap at shelf 1 (leave a blank space)
            
            // Draw juice cartons
            canvas.drawRect(200f, 25f, 230f, 80f, paint)
            // Empty space
            
            // Shelf 2 items
            canvas.drawRect(40f, 120f, 65f, 170f, paint)
            // Misplaced item: draw distinct contrasting shape
            paint.color = 0xFFEF4444.toInt()
            canvas.drawRect(280f, 125f, 310f, 170f, paint) // yogurt cup in soda section
        } else {
            // Dairy drawing
            paint.color = 0xFFF3F4F6.toInt()
            canvas.drawRect(40f, 30f, 75f, 80f, paint) // milk carton
            // Gap on shelf 1
            canvas.drawRect(200f, 30f, 235f, 80f, paint) // another milk
            
            // Cheese wheels on shelf 2
            paint.color = 0xFFFBBF24.toInt()
            canvas.drawRect(50f, 140f, 90f, 170f, paint)
        }

        return bitmap
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Module Header
        Column {
            Text(
                text = "COMPUTER VISION CENTER",
                color = PulseBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Autonomous AI Shelf Analyzer",
                color = HighActive,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        }

        // Active Section Selection
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "TARGET OPERATION SHELF SECTION",
                    color = HighMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sections.forEach { section ->
                        val isSelected = selectedSection == section
                        val brush = if (isSelected) {
                            Brush.linearGradient(colors = ImmersiveGradient)
                        } else {
                            Brush.linearGradient(colors = listOf(SlateSurfaceVariant, SlateSurfaceVariant))
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(brush = brush)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) PulseBlue.copy(alpha = 0.5f) else HighBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    selectedSection = section
                                    viewModel.clearScanResult()
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = section,
                                color = if (isSelected) Color.White else HighMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Animated Screen Camera/Viewer Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HighBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF020617)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background visual drawing representation
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            // Render high-tech neon camera scanner lens layout
                            drawCircle(
                                color = Color(0x150EA5E9),
                                radius = size.minDimension / 2.5f
                            )
                            drawCircle(
                                color = Color(0x0F0EA5E9),
                                radius = size.minDimension / 1.8f
                            )
                        }
                )

                // Virtual Camera Shelf Wireframe rendering
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = if (isScanning) PulseBlue else HighMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isScanning) "AI INTENTIONAL ANALYSIS RUNNING" else "VIRTUAL DEEP SCAN: READY",
                        color = if (isScanning) PulseBlue else HighActive,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Analyzing camera node for '$selectedSection' section",
                        color = HighMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }

                // Laser Scanning overlay animation
                if (isScanning) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.02f)
                            .align(Alignment.TopCenter)
                            .offset(y = (220 * scannerProgress).dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, PulseBlue, Color.Transparent)
                                )
                            )
                    )
                }
            }
        }

        // Trigger analysis audit button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    brush = if (isScanning) {
                        Brush.linearGradient(colors = listOf(Color(0xFF1E2235), Color(0xFF161B2A)))
                    } else {
                        Brush.linearGradient(colors = ImmersiveGradient)
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isScanning) Color.Transparent else PulseBlue.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = !isScanning) {
                    val mockBitmap = generateMockShelfBitmap(selectedSection)
                    viewModel.analyzeShelf(mockBitmap, selectedSection)
                },
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isScanning) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("GEMINI VISION AUDITING...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LAUNCH INTERACTIVE AI CAMERA SCAN", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 0.5.sp)
                }
            }
        }

        // Vision Results / Smart Replenishment Task Dispatched Notification
        AnimatedVisibility(
            visible = scanResult != null,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0x3310B981), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0x2210B981)
                        ) {
                            Text(
                                text = "VISION SUCCESS",
                                color = PulseTeal,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Detected Violations & Shelf Gaps",
                            color = HighActive,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "The AI Vision analyzed $selectedSection. Key items, stock levels, and mismatches were evaluated. Restock priority queues have been automatically updated.",
                        color = HighMuted,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Bounding highlights for Beverages preset
                    if (selectedSection == "Beverages") {
                        DetectedIssueHighlight(
                            type = "Critical Stockout Gap",
                            item = "Cyber Soda Lite 330ml",
                            details = "Aisle 3, Shelf A - 0 items on shelf. Restock Task #4 created.",
                            accent = PulseRed
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetectedIssueHighlight(
                            type = "Pricing Label Mismatch Detected",
                            item = "Glastic Mineral Water 500ml",
                            details = "Warning label standard is $1.49 but paper tag reads $0.99. Action: re-print slip.",
                            accent = PulseOrange
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetectedIssueHighlight(
                            type = "Misplaced Product Warning",
                            item = "Yogurt Cup Strawberry",
                            details = "Chilled item located on warm shelf index 4. Relocate to Dairy dairy fridge.",
                            accent = PulseBlue
                        )
                    } else {
                        DetectedIssueHighlight(
                            type = "Critical Stockout Gap",
                            item = "Organic Whole Milk 1L",
                            details = "Aisle 1, Shelf B - 2 items on shelf. Restock Task #5 created.",
                            accent = PulseRed
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DetectedIssueHighlight(
                            type = "Pricing Label Mismatch Detected",
                            item = "Premium Cheddar Slices 200g",
                            details = "Warning label standard is $5.49 but paper tag reads $4.99.",
                            accent = PulseOrange
                        )
                    }
                }
            }
        }

        // Predictive Demand forecasting panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, HighBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = PulseBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PREDICTIVE DEMAND FORECASTER",
                            color = HighActive,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.triggerCategoryForecasting(selectedSection) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x330EA5E9)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp),
                        enabled = !isForecastLoading
                    ) {
                        Text("COMPUTE BI", color = PulseBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Request AI projection analytics for $selectedSection using recent transaction patterns, holiday calendars, and stocking limits.",
                    color = HighMuted,
                    fontSize = 12.sp
                )

                if (isForecastLoading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PulseBlue, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("COMPUTING MULTIVARIANT MODEL...", color = PulseBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (forecastInsight != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x1F0EA5E9), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0x330EA5E9), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = PulseBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "GEMINI BI INSIGHTS REPORT",
                                    color = PulseBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = forecastInsight!!,
                                color = HighActive,
                                fontSize = 12.sp,
                                style = androidx.compose.ui.text.TextStyle(lineHeight = 18.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetectedIssueHighlight(
    type: String,
    item: String,
    details: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x331F2937), RoundedCornerShape(8.dp))
            .border(BorderStroke(1.dp, Color(0x11FFFFFF)), RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(accent)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column {
            Text(
                text = type.uppercase(),
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp
            )
            Text(
                text = item,
                color = HighActive,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = details,
                color = HighMuted,
                fontSize = 11.sp
            )
        }
    }
}
