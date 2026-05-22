package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.AuditLog
import com.example.data.models.ProductInventory
import com.example.data.models.StoreNotification
import com.example.ui.theme.*
import com.example.ui.viewmodels.RetailViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: RetailViewModel,
    currentUserRole: String,
    onNavigateToVision: () -> Unit,
    onNavigateToTasks: () -> Unit
) {
    val products by viewModel.products.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showRestockDialogForProduct by remember { mutableStateOf<ProductInventory?>(null) }
    var restockQuantity by remember { mutableStateOf("25") }

    val categories = listOf("All", "Beverages", "Dairy", "Produce", "Snacks")

    // Filter products
    val filteredProducts = products.filter {
        (selectedCategoryFilter == "All" || it.category == selectedCategoryFilter) &&
        (it.name.contains(searchQuery, ignoreCase = true) || it.sku.contains(searchQuery, ignoreCase = true))
    }

    // Calculations for KPIs
    val totalStockouts = products.count { it.stockLevel == 0 }
    val highRiskCount = products.count { it.stockoutRiskProbability >= 0.8 && it.stockLevel > 0 }
    val shelfCompliance = viewModel.getPricingAccuracyPercent()
    val activeTasksCount = tasks.count { it.status != "COMPLETED" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBg)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming & Access Level Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "OPERATIONS CENTRE",
                        color = PulseBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "RetailPulse Command",
                        color = HighActive,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (currentUserRole) {
                        "Manager" -> Color(0x220EA5E9)
                        "Stocker" -> Color(0x2210B981)
                        else -> Color(0x22F59E0B)
                    },
                    border = BorderStroke(
                        1.dp,
                        when (currentUserRole) {
                            "Manager" -> PulseBlue
                            "Stocker" -> PulseTeal
                            else -> PulseOrange
                        }
                    )
                ) {
                    Text(
                        text = currentUserRole.uppercase(),
                        color = when (currentUserRole) {
                            "Manager" -> PulseBlue
                            "Stocker" -> PulseTeal
                            else -> PulseOrange
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Live AI Notifications Panel (Critical Alerts)
        val activeAlerts = notifications.filter { !it.isRead }
        if (activeAlerts.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0x33EF4444), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0x15EF4444)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = PulseRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ACTIVE OPERATIONS SYSTEM ALERTS (${activeAlerts.size})",
                                color = PulseRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        activeAlerts.take(2).forEach { alert ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alert.title,
                                        color = HighActive,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = alert.message,
                                        color = HighMuted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.dismissNotification(alert.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Acknowledge",
                                        tint = PulseTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Futuristic Grid for KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KPICard(
                        title = "CRITICAL STOCKOUTS",
                        value = "$totalStockouts",
                        subtitle = "Shelves empty",
                        icon = Icons.Default.Warning,
                        accentColor = PulseRed,
                        modifier = Modifier.weight(1f)
                    )
                    KPICard(
                        title = "PREDICTIVE RISK",
                        value = "$highRiskCount",
                        subtitle = "Stockout flags",
                        icon = Icons.Default.Info,
                        accentColor = PulseOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KPICard(
                        title = "PRICING ACCURACY",
                        value = "$shelfCompliance%",
                        subtitle = "Vision certified",
                        icon = Icons.Default.CheckCircle,
                        accentColor = PulseTeal,
                        modifier = Modifier.weight(1f)
                    )
                    KPICard(
                        title = "ACTIVE ASSIGNMENTS",
                        value = "$activeTasksCount",
                        subtitle = "Stocker queue",
                        icon = Icons.Default.Settings,
                        accentColor = PulseBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Predictive stockout graph (SaaS styled canvas drawing)
        item {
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
                        Column {
                            Text(
                                text = "PREDICTIVE VELOCITY MODEL",
                                color = HighMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Avg Shelf Deficit probability (7-Day Projection)",
                                color = HighActive,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = PulseBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Canvas chart line drawing
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .drawBehind {
                                // Draw horizontal gridlines
                                val gridColor = Color(0x1F9CA3AF)
                                val steps = 4
                                for (i in 0..steps) {
                                    val y = (size.height / steps) * i
                                    drawLine(
                                        color = gridColor,
                                        start = androidx.compose.ui.geometry.Offset(0f, y),
                                        end = androidx.compose.ui.geometry.Offset(size.width, y),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                // Plot mock stockout probability values across 7 points
                                val dataPoints = listOf(90f, 75f, 85f, 45f, 65f, 92f, 25f) // high values = risk
                                val path = Path()
                                val stepX = size.width / (dataPoints.size - 1)

                                dataPoints.forEachIndexed { index, value ->
                                    // Scale value: 100% risk is at top, so height multiplier is inverted
                                    val normalizedY = size.height - (value / 100f) * size.height
                                    val currentX = index * stepX

                                    if (index == 0) {
                                        path.moveTo(currentX, normalizedY)
                                    } else {
                                        path.lineTo(currentX, normalizedY)
                                    }
                                }

                                drawPath(
                                    path = path,
                                    color = PulseBlue,
                                    style = Stroke(width = 3.dp.toPx())
                                )

                                // Add fading area gradient under path
                                val fillPath = Path().apply {
                                    addPath(path)
                                    lineTo(size.width, size.height)
                                    lineTo(0f, size.height)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0x220EA5E9), Color.Transparent)
                                    )
                                )

                                // Draw bullet points
                                dataPoints.forEachIndexed { index, value ->
                                    val normalizedY = size.height - (value / 100f) * size.height
                                    val currentX = index * stepX
                                    drawCircle(
                                        color = if (value > 80f) PulseRed else PulseTeal,
                                        radius = 4.dp.toPx(),
                                        center = androidx.compose.ui.geometry.Offset(currentX, normalizedY)
                                    )
                                }
                            }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                            Text(text = day, color = HighMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Stock Records & Search Aisle Catalog Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "AISLE INVENTORY TRACKER",
                    color = HighActive,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by name or SKU...", color = HighMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = HighMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PulseBlue,
                        unfocusedBorderColor = HighBorder,
                        focusedTextColor = HighActive,
                        unfocusedTextColor = HighActive
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                // Category Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategoryFilter == cat
                        val colorBrush = if (isSelected) {
                            Brush.linearGradient(colors = ImmersiveGradient)
                        } else {
                            Brush.linearGradient(colors = listOf(SlateSurfaceVariant, SlateSurfaceVariant))
                        }
                        val textCol = if (isSelected) Color.White else HighMuted
                        val borderMod = if (isSelected) {
                            Modifier.border(1.dp, PulseBlue.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        } else {
                            Modifier.border(1.dp, HighBorder, RoundedCornerShape(10.dp))
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(brush = colorBrush)
                                .then(borderMod)
                                .clickable { selectedCategoryFilter = cat }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(text = cat, color = textCol, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live Inventory Row item
        if (filteredProducts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching products found in database.",
                        color = HighMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(filteredProducts) { item ->
                ProductInventoryRow(
                    product = item,
                    currentUserRole = currentUserRole,
                    onTriggerRestock = { showRestockDialogForProduct = item }
                )
            }
        }

        // Operator Audit Logging Stream
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, HighBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "REAL-TIME OPERATIONAL COMPLIANCE LOGS",
                        color = HighMuted,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    auditLogs.take(4).forEach { log ->
                        AuditLogRow(log = log)
                        Divider(color = Color(0x1F9CA3AF), modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }
        }
    }

    // Modal Sheet Restock Dispatch Dialog
    if (showRestockDialogForProduct != null) {
        val prod = showRestockDialogForProduct!!
        AlertDialog(
            onDismissRequest = { showRestockDialogForProduct = null },
            title = {
                Text(
                    text = "Dispatch Replenishment Task",
                    color = HighActive,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = "Product: ${prod.name}",
                        color = HighActive,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Current Stock Level: ${prod.stockLevel} / ${prod.maxCapacity} units",
                        color = HighMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = restockQuantity,
                        onValueChange = { restockQuantity = it },
                        label = { Text("Replenishment Volume") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PulseBlue,
                            unfocusedBorderColor = HighBorder,
                            focusedTextColor = HighActive,
                            unfocusedTextColor = HighActive
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = restockQuantity.toIntOrNull() ?: 25
                        viewModel.triggerRestockRequest(prod.id, qty, currentUserRole)
                        showRestockDialogForProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PulseTeal)
                ) {
                    Text("DISPATCH TASK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestockDialogForProduct = null }) {
                    Text("CANCEL", color = HighMuted)
                }
            },
            containerColor = SlateSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun KPICard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, Color(0x1F9CA3AF), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = HighMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                color = HighActive,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp
            )
            Text(
                text = subtitle,
                color = HighMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun ProductInventoryRow(
    product: ProductInventory,
    currentUserRole: String,
    onTriggerRestock: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = product.name,
                        color = HighActive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (!product.pricingMatch) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0x22EF4444))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(text = "MISMATCH", color = PulseRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "SKU: ${product.sku}",
                        color = HighMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Aisle: ${product.location}",
                        color = HighMuted,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Stock progress indicator
                val ratio = product.stockLevel.toFloat() / product.maxCapacity
                val barColor = when {
                    ratio <= 0.20f -> PulseRed
                    ratio <= 0.50f -> PulseOrange
                    else -> PulseTeal
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = ratio,
                        color = barColor,
                        trackColor = Color(0x339CA3AF),
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = "${product.stockLevel}/${product.maxCapacity}",
                        color = HighActive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Operational Action Column
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Predictive stockout likelihood tag
                val riskColor = when {
                    product.stockoutRiskProbability >= 0.8 -> PulseRed
                    product.stockoutRiskProbability >= 0.4 -> PulseOrange
                    else -> PulseTeal
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when {
                                product.stockoutRiskProbability >= 0.8 -> Color(0x22EF4444)
                                product.stockoutRiskProbability >= 0.4 -> Color(0x22F43F5E)
                                else -> Color(0x2210B981)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "RISK: ${(product.stockoutRiskProbability * 100).toInt()}%",
                        color = riskColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                // Restock Trigger
                if (product.stockLevel.toFloat() / product.maxCapacity <= 0.5f && currentUserRole != "Auditor") {
                    IconButton(
                        onClick = onTriggerRestock,
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0x1F0EA5E9), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Replenish",
                            tint = PulseBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuditLogRow(log: AuditLog) {
    val formatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val timeStr = formatter.format(Date(log.timestamp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when (log.type) {
                                "AI_ENGINE" -> Color(0x220EA5E9)
                                "SYSTEM" -> Color(0x11FFFFFF)
                                else -> Color(0x2210B981)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = log.type,
                        color = when (log.type) {
                            "AI_ENGINE" -> PulseBlue
                            "SYSTEM" -> HighMuted
                            else -> PulseTeal
                        },
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = log.operatorRole,
                    color = HighActive,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = log.action,
                color = HighMuted,
                fontSize = 11.sp
            )
        }
        Text(
            text = timeStr,
            color = HighMuted,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
    }
}
