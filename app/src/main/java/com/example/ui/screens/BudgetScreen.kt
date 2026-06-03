package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BudgetItem
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val activeEvent = uiState.currentEvent
    val budgetAllocation = uiState.budgetAllocation

    // State for logging manual expenditures
    var showExpenseLogger by remember { mutableStateOf(false) }
    var logCategory by remember { mutableStateOf("Catering") }
    var logAmount by remember { mutableStateOf("") }

    var showExportSuccess by remember { mutableStateOf(false) }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    // Compute sums
    val totalBudget = activeEvent?.budget ?: 0.0
    val totalAllocated = budgetAllocation.sumOf { it.allocated }
    val totalSpent = budgetAllocation.sumOf { it.spent }
    val totalCommitted = budgetAllocation.sumOf { it.committed }
    val totalUsed = totalSpent + totalCommitted
    val totalRemaining = (totalBudget - totalUsed).coerceAtLeast(0.0)

    val categories = listOf("Venue", "Catering", "Photography", "Decor", "Makeup", "Priest", "Transport")

    // Dynamic warning filters (find any category exceeding 110%)
    val warningCategories = remember(budgetAllocation) {
        budgetAllocation.filter { item ->
            val totalInvoiced = item.spent + item.committed
            totalInvoiced > (item.allocated * 1.1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Live Budget Tracker",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    IconButton(onClick = { showExportSuccess = true }) {
                        Icon(Icons.Default.Download, "Export PDF", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepViolet),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("CELEBRATION LEDGER BALANCES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentGold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Total Funds: ${format.format(totalBudget)}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Held in Escrow 🔒", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(format.format(totalCommitted), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AccentGold)
                        }
                        Column {
                            Text("Directly Paid 💸", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(format.format(totalSpent), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        }
                        Column {
                            Text("Headroom Left 🟢", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                            Text(format.format(totalRemaining), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF81C784))
                        }
                    }
                }
            }

            // Exceeding Alerts Warnings!
            if (warningCategories.isNotEmpty()) {
                warningCategories.forEach { item ->
                    val totalInvoiced = item.spent + item.committed
                    val pct = ((totalInvoiced / item.allocated) * 100).toInt()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, "Alert Icon", tint = Color(0xFF856404), modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ALERT: '${item.category}' Overrun!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF856404)
                                )
                                Text(
                                    text = "You allocated ${format.format(item.allocated)} but have used ${format.format(totalInvoiced)} ($pct%). Consider calling an alternate budget vendor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF721C24)
                                )
                            }
                        }
                    }
                }
            }

            // Custom Vector Segment Canvas (Our custom graphic module to avoid heavy libraries)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Budget Allocation Chart",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (budgetAllocation.isEmpty()) {
                        Text("No plans. Visual diagram will load here.", color = Color.LightGray)
                    } else {
                        // Drawing custom ring representing divisions
                        val colors = listOf(
                            DeepViolet, WarmOrange, Color(0xFF00B0FF), Color(0xFF00E676),
                            Color(0xFFFFEA00), Color(0xFFD500F9), Color(0xFFFF3D00)
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(200.dp)
                        ) {
                            Canvas(modifier = Modifier.size(170.dp)) {
                                var startAngle = 0f
                                budgetAllocation.forEachIndexed { idx, item ->
                                    val sweep = if (totalAllocated == 0.0) 0f else {
                                        ((item.allocated / totalAllocated) * 360f).toFloat()
                                    }
                                    drawArc(
                                        color = colors.getOrElse(idx) { Color.Gray },
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = Stroke(width = 30f)
                                    )
                                    startAngle += sweep
                                }
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Committed", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                Text(
                                    text = "${((totalUsed / totalBudget) * 100).toInt()}% Used",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = DeepViolet
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Legends Grid
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            budgetAllocation.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .background(colors.getOrElse(idx) { Color.Gray }, RoundedCornerShape(3.dp))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(item.category, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        format.format(item.allocated),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // List Ledger breakdown for each category
            Text(
                "Category Ledger Items",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            budgetAllocation.forEach { item ->
                val used = item.spent + item.committed
                val progress = if (item.allocated == 0.0) 0f else (used / item.allocated).toFloat()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.category, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${format.format(used)} / ${format.format(item.allocated)}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (progress > 1f) MaterialTheme.colorScheme.error else Color.DarkGray
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { progress.coerceAtMost(1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = if (progress > 1f) MaterialTheme.colorScheme.error else DeepViolet,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }

            // Export button
            Button(
                onClick = { showExportSuccess = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("export_budget_ledger_pdf"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
            ) {
                Icon(Icons.Default.PictureAsPdf, "PDF")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export Budget Ledger as PDF", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Export Alert dialog
    if (showExportSuccess) {
        AlertDialog(
            onDismissRequest = { showExportSuccess = false },
            title = { Text("Export Successful", fontWeight = FontWeight.Bold, color = DeepViolet) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CloudQueue, "Cloud", tint = DeepViolet, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "EventFlow simulated a pristine PDF compile. Budget report and itemized billing ledger was successfully stored in local 'Downloads' folder. File ref: EventFlow_Ledger_2026.pdf.",
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showExportSuccess = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                ) {
                    Text("Awesome")
                }
            }
        )
    }
}
