package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.RestockTask
import com.example.ui.theme.*
import com.example.ui.viewmodels.RetailViewModel

@Composable
fun TasksScreen(
    viewModel: RetailViewModel,
    currentUserRole: String
) {
    val tasks by viewModel.tasks.collectAsState()
    var selectedTab by remember { mutableStateOf("Pending") }

    val pendingTasks = tasks.filter { it.status == "PENDING" || it.status == "IN_PROGRESS" }
    val completedTasks = tasks.filter { it.status == "COMPLETED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // View Header
        Column {
            Text(
                text = "TASK DISPATCH MANAGEMENT",
                color = PulseBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Operational Restocking Queue",
                color = HighActive,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
        }

        // Segmented Status Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurfaceVariant, RoundedCornerShape(10.dp))
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = if (selectedTab == "Pending") {
                            Brush.linearGradient(colors = ImmersiveGradient)
                        } else {
                            Brush.linearGradient(colors = listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .clickable { selectedTab = "Pending" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PENDING LOCKS (${pendingTasks.size})",
                    color = if (selectedTab == "Pending") Color.White else HighMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = if (selectedTab == "Completed") {
                            Brush.linearGradient(colors = listOf(PulseTeal, Color(0xFF047857)))
                        } else {
                            Brush.linearGradient(colors = listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .clickable { selectedTab = "Completed" }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "COMPLETED (${completedTasks.size})",
                    color = if (selectedTab == "Completed") Color.White else HighMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // Tasks list view
        val activeList = if (selectedTab == "Pending") pendingTasks else completedTasks

        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = PulseTeal,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "RESTOCK QUEUE IS CLEAR",
                        color = HighActive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "All shelf units are presently stocked above deficit.",
                        color = HighMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(activeList, key = { it.id }) { task ->
                    RestockTaskCard(
                        task = task,
                        currentUserRole = currentUserRole,
                        onAction = { nextStatus ->
                            viewModel.advanceTaskStatus(task.id, nextStatus)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RestockTaskCard(
    task: RestockTask,
    currentUserRole: String,
    onAction: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Priority Tag and ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val priorityColor = when (task.priority) {
                        "CRITICAL" -> PulseRed
                        "HIGH" -> PulseOrange
                        else -> PulseBlue
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                when (task.priority) {
                                    "CRITICAL" -> Color(0x22EF4444)
                                    "HIGH" -> Color(0x22F97316)
                                    else -> Color(0x220EA5E9)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.priority,
                            color = priorityColor,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ID: #${task.id}",
                        color = HighMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "Status: ${task.status}",
                    color = when (task.status) {
                        "PENDING" -> PulseOrange
                        "IN_PROGRESS" -> PulseBlue
                        else -> PulseTeal
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Product Title
            Text(
                text = task.productName,
                color = HighActive,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Operational information tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = HighMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = task.location,
                        color = HighMuted,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                }

                Text(
                    text = "Replenish: ${task.quantityNeeded} Qty",
                    color = HighActive,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Assigned Stocker: ${task.assignedStocker}",
                color = HighMuted,
                fontSize = 12.sp
            )

            // Dynamic Action button (Available unless worker is Auditor)
            if (task.status != "COMPLETED" && currentUserRole != "Auditor") {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (task.status == "PENDING") {
                            onAction("IN_PROGRESS")
                        } else if (task.status == "IN_PROGRESS") {
                            onAction("COMPLETED")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (task.status == "PENDING") PulseBlue else PulseTeal
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    val label = if (task.status == "PENDING") "START DISPATCH" else "MARK COMPLETED"
                    val icon = if (task.status == "PENDING") Icons.Default.PlayArrow else Icons.Default.CheckCircle

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = label, fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
