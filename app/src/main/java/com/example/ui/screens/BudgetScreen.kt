package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.data.Expense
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
    var logTitle by remember { mutableStateOf("") }
    var logCategory by remember { mutableStateOf("Catering") }
    var logAmount by remember { mutableStateOf("") }
    var selectedVendorName by remember { mutableStateOf("") }
    var customVendorName by remember { mutableStateOf("") }
    var isCustomVendor by remember { mutableStateOf(false) }
    var logDate by remember { mutableStateOf("2026-06-03") }
    var validationError by remember { mutableStateOf("") }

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

            Spacer(modifier = Modifier.height(8.dp))

            // RETAIN SECTION: Visual Budget Tracker with client logged expenses
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recorded Vendor Expenses",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Button(
                    onClick = {
                        logTitle = ""
                        logAmount = ""
                        logCategory = "Catering"
                        selectedVendorName = ""
                        customVendorName = ""
                        isCustomVendor = false
                        validationError = ""
                        showExpenseLogger = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("log_expense_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Log Expense", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Expense", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            val expenses = uiState.expenses
            val expensesByVendor = remember(expenses) {
                expenses.groupBy { it.vendorName }
            }

            if (expenses.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "No Expenses",
                            tint = Color.LightGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No custom vendor expenses logged yet.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap the 'Log Expense' button above to record payments made directly to your creative vendors.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Visual Chart of Expenses by Vendor
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Expenses Distribution by Vendor",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepViolet
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val maxVendorTotal = remember(expensesByVendor) {
                            expensesByVendor.values.maxOfOrNull { group -> group.sumOf { it.amount } } ?: 1.0
                        }

                        expensesByVendor.forEach { (vendorName, vendorExpenses) ->
                            val vendorTotal = vendorExpenses.sumOf { it.amount }
                            val relativeProgress = if (maxVendorTotal == 0.0) 0f else (vendorTotal / maxVendorTotal).toFloat()

                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = vendorName,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = format.format(vendorTotal),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = WarmOrange
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { relativeProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = DeepViolet,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                }

                // Listing individual logged expenditures
                expenses.forEach { exp ->
                    val categoryIcon = when (exp.category.lowercase()) {
                        "venue" -> Icons.Default.Home
                        "catering" -> Icons.Default.Restaurant
                        "photography" -> Icons.Default.PhotoCamera
                        "decor" -> Icons.Default.Palette
                        "makeup" -> Icons.Default.Spa
                        "priest" -> Icons.Default.SelfImprovement
                        "transport" -> Icons.Default.DirectionsCar
                        else -> Icons.Default.Payments
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expense_card_${exp.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DeepViolet.copy(alpha = 0.1f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = categoryIcon,
                                        contentDescription = exp.category,
                                        tint = DeepViolet,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exp.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = exp.vendorName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = Color.Gray,
                                        maxLines = 1
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(DeepViolet.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(exp.category, fontSize = 9.sp, color = DeepViolet, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = format.format(exp.amount),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DeepViolet
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = exp.date,
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            IconButton(
                                onClick = { viewModel.deleteExpense(exp.id) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("delete_expense_${exp.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Expense",
                                    tint = Color.Red.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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

    // Log Manual Expense Dialog
    if (showExpenseLogger) {
        val candidateVendors = remember(logCategory) {
            com.example.data.VendorRepository.vendors.filter {
                it.category.equals(logCategory, ignoreCase = true)
            }
        }

        AlertDialog(
            onDismissRequest = { showExpenseLogger = false },
            title = {
                Text(
                    text = "Record Vendor Payment",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = DeepViolet
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Title Input
                    OutlinedTextField(
                        value = logTitle,
                        onValueChange = { logTitle = it },
                        label = { Text("Expense Details / Description") },
                        placeholder = { Text("e.g. Booking token advance") },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_expense_title_input"),
                        singleLine = true
                    )

                    // Amount Input
                    OutlinedTextField(
                        value = logAmount,
                        onValueChange = { logAmount = it },
                        label = { Text("Amount Paid (₹)") },
                        placeholder = { Text("e.g. 50000") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("add_expense_amount_input"),
                        singleLine = true,
                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold) }
                    )

                    // Category Selection Chips
                    Text(
                        text = "Expense Category",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.DarkGray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(categories) { cat ->
                                    val isSelected = logCategory.equals(cat, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { 
                                            logCategory = cat 
                                            // Reset vendor selection on category change
                                            selectedVendorName = ""
                                            isCustomVendor = false
                                        },
                                        label = { Text(cat, fontSize = 11.sp) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepViolet,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("cat_chip_$cat")
                                    )
                                }
                            }
                        }
                    }

                    // Selecting Vendor section
                    Text(
                        text = "Creative Vendor",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.DarkGray
                    )

                    // Vendor choice chips
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        candidateVendors.forEach { vendor ->
                            val isChosen = selectedVendorName == vendor.name && !isCustomVendor
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedVendorName = vendor.name
                                        isCustomVendor = false
                                    }
                                    .testTag("select_vendor_${vendor.id}"),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isChosen) DeepViolet else Color.LightGray.copy(alpha = 0.5f)
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isChosen) DeepViolet.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isChosen,
                                        onClick = {
                                            selectedVendorName = vendor.name
                                            isCustomVendor = false
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = DeepViolet)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(vendor.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("${vendor.city} • Starting ₹${String.format("%,.0f", vendor.startingPrice)}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }

                        // Option for Custom Vendor
                        val isChosenCustom = isCustomVendor
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isCustomVendor = true
                                    selectedVendorName = ""
                                }
                                .testTag("select_custom_vendor"),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isChosenCustom) DeepViolet else Color.LightGray.copy(alpha = 0.5f)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChosenCustom) DeepViolet.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isChosenCustom,
                                    onClick = {
                                        isCustomVendor = true
                                        selectedVendorName = ""
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = DeepViolet)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Other / Custom Vendor Name", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (isCustomVendor) {
                            OutlinedTextField(
                                value = customVendorName,
                                onValueChange = { customVendorName = it },
                                label = { Text("Vendor Business Name") },
                                placeholder = { Text("e.g. Wedding Bells Catering") },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("custom_vendor_name_field"),
                                singleLine = true
                            )
                        }
                    }

                    // Error presentation
                    if (validationError.isNotEmpty()) {
                        Text(
                            text = validationError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amountVal = logAmount.toDoubleOrNull()
                        val vendorNameFinal = if (isCustomVendor) customVendorName.trim() else selectedVendorName.trim()
                        
                        if (logTitle.trim().isEmpty()) {
                            validationError = "Please specify a description for this expense."
                        } else if (amountVal == null || amountVal <= 0) {
                            validationError = "Please enter a valid numeric payment amount."
                        } else if (vendorNameFinal.isEmpty()) {
                            validationError = "Please select or type a vendor identifier."
                        } else {
                            viewModel.addExpense(
                                title = logTitle.trim(),
                                category = logCategory,
                                vendorName = vendorNameFinal,
                                amount = amountVal,
                                date = logDate
                            )
                            showExpenseLogger = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet),
                    modifier = Modifier.testTag("save_expense_confirm_btn")
                ) {
                    Text("Record Expense")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExpenseLogger = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
