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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorWorkspaceScreen(
    viewModel: EventFlowViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Dashboard, 1: Listings & Boost, 2: Reviews
    val tabs = listOf("Dashboard", "My Listings & Boost", "Reviews (4.8★)")

    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.user

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Vendor Workspace",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Business: ${user.name}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("vendor_logout_btn")) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = DeepViolet)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Horizontal navigation tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = DeepViolet
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("vendor_workspace_tab_$index")
                    )
                }
            }

            when (selectedTab) {
                0 -> VendorDashboardView(viewModel)
                1 -> VendorCatalogView(viewModel)
                2 -> VendorReviewsView(viewModel)
            }
        }
    }
}

@Composable
fun VendorDashboardView(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    // 1. Live Leads State (with AI Scorer analysis)
    var leadsList by remember {
        mutableStateOf(
            listOf(
                MockLead("l_1", "Raghav Wedding Sadhya Buffet", "Catering", "Kochi", "₹2,70,000", "320 Guests", "Requires 4 dessert payasams", leadScore = 96, scoreReason = "Highly matching portfolio, active budget allocated in escrow"),
                MockLead("l_2", "Siddharth Muhurtham Canopy Setup", "Decor", "Bengaluru", "₹1,15,000", "150 Guests", "Traditional marigold & temple bells theme", leadScore = 84, scoreReason = "Within your operational radius, moderate calendar overlap")
            )
        )
    }

    var totalRevenue by remember { mutableStateOf(485000.0) }
    var upcomingCount by remember { mutableStateOf(4) }

    // 2. Event Tracker Live state (Status flow and Deliverables tracker)
    var trackerEvents by remember {
        mutableStateOf(
            listOf(
                SlaEventTracker(
                    "t_ev_1",
                    "Aman & Priya's Sangeet Buffet",
                    "June 15, 2026",
                    "Preparation",
                    "Staff Chef Anoop • Support: Prasad",
                    listOf("Confirm traditional spices menu" to true, "Arrange fresh banana leaves" to false, "Secure serving table uniforms" to false)
                ),
                SlaEventTracker(
                    "t_ev_2",
                    "Grand Royal Marigold Reception",
                    "July 02, 2026",
                    "New Inquiry",
                    "Staff Leader: Unassigned",
                    listOf("Review floorplan layouts" to false, "Check stage lighting inventory" to false)
                )
            )
        )
    }

    // 3. Availability Calendar State
    val calendarDays = remember {
        listOf("June 03 (Today)", "June 04", "June 05", "June 06", "June 07", "June 08", "June 09")
    }
    var selectedCalendarDay by remember { mutableStateOf("June 03 (Today)") }
    var blockedDatesList by remember { mutableStateOf(setOf("June 05")) } // Seed one blocked date

    // 4. Dynamic plate pricing AI suggestions slider/selector simulator
    var aiSimulatorPlates by remember { mutableStateOf("250") }
    var aiSimulatorBaseCost by remember { mutableStateOf("350") }
    val recommendedPriceResult = remember(aiSimulatorPlates, aiSimulatorBaseCost) {
        val platesVal = aiSimulatorPlates.toIntOrNull() ?: 100
        val baseVal = aiSimulatorBaseCost.toDoubleOrNull() ?: 300.0
        // Simple intelligent formula: More plates reduces cost slightly, high demand season adds premium
        val rawRec = baseVal * (if (platesVal > 300) 0.9 else 1.0) * 1.15
        Math.round(rawRec)
    }

    // 5. AI Growth Assistant Coach Dialog
    var showAiAssistanceResponse by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stats Summary cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1.5f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Verified Revenue", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("₹${String.format("%,.0f", totalRevenue)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹1,20,000 secured safe in Escrow", fontSize = 9.sp, color = Color.DarkGray)
                }
            }

            Card(
                modifier = Modifier.weight(1.2f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Upcoming Deliveries", fontSize = 11.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text("$upcomingCount Jobs", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmOrange)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Next check: June 15", fontSize = 9.sp, color = Color.DarkGray)
                }
            }
        }

        // SECTION: AI VENDOR ASSIST GROWTH SUITE
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, "Spark", tint = DeepViolet, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Vendor Smart Assist Suite", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepViolet)
                }

                Divider(color = Color.LightGray.copy(alpha = 0.3f))

                // Smart pricing demand analyzer simulator
                Text("Demand Pricing Suggester Tool", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = aiSimulatorPlates,
                        onValueChange = { aiSimulatorPlates = it },
                        label = { Text("Plate Count", fontSize = 10.sp) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = aiSimulatorBaseCost,
                        onValueChange = { aiSimulatorBaseCost = it },
                        label = { Text("Raw Base Plate Rate", fontSize = 10.sp) },
                        modifier = Modifier.weight(1.2f).height(50.dp),
                        singleLine = true
                    )
                }

                // AI Suggested pricing layout output
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recommended Plate Tag Rate:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("₹$recommendedPriceResult / Plate (15% High Demand Season markup applied)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            showAiAssistanceResponse = "AI Business Analysis: Your rating is highly ranked (4.8★) in ${uiState.user.city}. Bookings peak during Nov-Dec wedding blocks. I recommend setting base prices at ₹430 for weddings but ₹390 for corporate lanes during weekdays to capture optimal volume."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepViolet),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Get Marketing AI Coach Tips", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            showAiAssistanceResponse = "AI Automatic Reply Template Generated:\n\"Hi, thank you for checking our premium solutions! Yes, the ₹2.7L package includes traditional brass cooking assemblies, full service cutlery, and is 100% compliant with FSSAI hygiene rules. We can easily customized to include 4 payasams!\""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Generate AI Lead Reply", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ACTIVE CLIENT LEADS SECTION (with Score)
        Text(
            text = "Active Client Leads",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DeepViolet
        )

        if (leadsList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.DoneAll, "No leads", tint = Color.Gray, modifier = Modifier.size(36.dp))
                    Text("All leads responded to!", fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
                }
            }
        } else {
            leadsList.forEach { lead ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("lead_card_${lead.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(lead.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepViolet)
                            Badge(containerColor = WarmOrange, contentColor = Color.White) {
                                Text(lead.category, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                            }
                        }

                        // AI Lead Score Indicator
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, "Intent Sparkler", tint = AccentGold, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Gemini Lead Score: ", fontSize = 10.sp, color = Color.Gray)
                            Text("${lead.leadScore}% Match", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (lead.leadScore > 90) Color(0xFF2E7D32) else WarmOrange)
                        }
                        Text("AI Reason: ${lead.scoreReason}", fontSize = 9.sp, color = Color.DarkGray, modifier = Modifier.padding(start = 16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, "City", modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Text(lead.city, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 2.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Group, "Guests", modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Text(lead.guests, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 2.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Payments, "Value", modifier = Modifier.size(12.dp), tint = Color.Gray)
                                Text(lead.value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepViolet, modifier = Modifier.padding(start = 2.dp))
                            }
                        }

                        Text(
                            text = lead.notes,
                            fontSize = 11.sp,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(4.dp)).padding(6.dp).fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    leadsList = leadsList.filter { it.id != lead.id }
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).testTag("decline_lead_${lead.id}"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.6f))
                            ) {
                                Text("Decline", fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    leadsList = leadsList.filter { it.id != lead.id }
                                    totalRevenue += 100000.0 // Add simulated money
                                    upcomingCount += 1
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.2f).testTag("accept_lead_${lead.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Text("Accept & Quote", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // SECTION: EVENT TRACKER (STATUS LOG & DELIVERY CHECKLIST)
        Text(
            text = "Operational Event Deliveries Tracker",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DeepViolet
        )

        trackerEvents.forEach { ev ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(ev.eventName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Delivery Scheduled Date: ${ev.eventDate}", fontSize = 10.sp, color = Color.Gray)
                        }

                        // Cycle status dropdown simulation tag click
                        val badgeColor = when (ev.status) {
                            "Completed" -> Color(0xFFE8F5E9)
                            "Preparation" -> Color(0xFFE8EAF6)
                            else -> Color(0xFFFFECE0)
                        }
                        val textCol = when (ev.status) {
                            "Completed" -> Color(0xFF2E7D32)
                            "Preparation" -> Color(0xFF3F51B5)
                            else -> Color(0xFFE65100)
                        }

                        Card(
                            onClick = {
                                val nextStatus = when (ev.status) {
                                    "New Inquiry" -> "Proposal Sent"
                                    "Proposal Sent" -> "Negotiation"
                                    "Negotiation" -> "Confirmed"
                                    "Confirmed" -> "Preparation"
                                    "Preparation" -> "In Progress"
                                    "In Progress" -> "Completed"
                                    else -> "New Inquiry"
                                }
                                trackerEvents = trackerEvents.map { if (it.id == ev.id) it.copy(status = nextStatus) else it }
                            },
                            colors = CardDefaults.cardColors(containerColor = badgeColor)
                        ) {
                            Text(
                                text = "${ev.status} ⚡ (Change)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = textCol,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Assigned Staff crew tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Group, "Workers", tint = DeepViolet, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Assigned Crew: ", fontSize = 10.sp, color = Color.Gray)
                            Text(ev.assignedStaff, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                        }

                        Button(
                            onClick = {
                                val staffNext = when (ev.assignedStaff) {
                                    "Staff Leader: Unassigned" -> "Staff Leader: Anoop Kumar"
                                    "Staff Leader: Anoop Kumar" -> "Staff Cook: Devendra Nair • Helper: Prasad"
                                    else -> "Staff Leader: Unassigned"
                                }
                                trackerEvents = trackerEvents.map { if (it.id == ev.id) it.copy(assignedStaff = staffNext) else it }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outlineVariant),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.height(20.dp),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("Allocate Crew", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                        }
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Deliverables Checklist loop
                    Text("Deliverables Checklist Progress:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                    ev.checklist.forEachIndexed { index, pair ->
                        val isChecked = Pair(pair.first, pair.second)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                val updatedChecklist = ev.checklist.mapIndexed { idx, item ->
                                    if (idx == index) Pair(item.first, !item.second) else item
                                }
                                trackerEvents = trackerEvents.map { if (it.id == ev.id) it.copy(checklist = updatedChecklist) else it }
                            }
                        ) {
                            Icon(
                                imageVector = if (pair.second) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Check state",
                                tint = if (pair.second) Color(0xFF2E7D32) else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pair.first,
                                fontSize = 11.sp,
                                textDecoration = if (pair.second) TextDecoration.LineThrough else null,
                                color = if (pair.second) Color.Gray else Color.DarkGray
                            )
                        }
                    }
                }
            }
        }

        // SECTION: INTERACTIVE AVAILABILITY CALENDAR & BLOCKER
        Text(
            text = "Availability Calendar",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DeepViolet
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tap on a Date below to check or toggle operational availability slot status:", fontSize = 11.sp, color = Color.Gray)

                // Calendar Horizontal row selection
                HorizontalRowDays(
                    days = calendarDays,
                    selectedDay = selectedCalendarDay,
                    onSelect = { selectedCalendarDay = it },
                    blockedDays = blockedDatesList
                )

                // Selected date operations
                val isCurrentlyBlocked = blockedDatesList.contains(selectedCalendarDay)
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.LightGray.copy(alpha = 0.15f), RoundedCornerShape(8.dp)).padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Slot Status for $selectedCalendarDay:", fontSize = 9.sp, color = Color.Gray)
                        Text(
                            text = if (isCurrentlyBlocked) "🔴 BLOCKED / FULLY RESERVED" else "🟢 AVAILABLE FOR NEW BOOKINGS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrentlyBlocked) Color.Red else Color(0xFF2E7D32)
                        )
                    }

                    Button(
                        onClick = {
                            blockedDatesList = if (isCurrentlyBlocked) {
                                blockedDatesList - selectedCalendarDay
                            } else {
                                blockedDatesList + selectedCalendarDay
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isCurrentlyBlocked) Color(0xFF2E7D32) else Color.Red),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(if (isCurrentlyBlocked) "Set Available Slot" else "Block Date Slot", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Custom Analytics Bar Chart
        Text(
            text = "Business Enquiries Metric (6 Months)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DeepViolet
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Monthly Lead Requests", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))
                
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
                    val counts = listOf(22f, 38f, 54f, 48f, 65f, 50f)
                    val maxVal = 80f
                    
                    val barWidth = 32.dp.toPx()
                    val spacing = (size.width - (barWidth * months.size)) / (months.size + 1)
                    
                    // Draw base grid lines
                    for (i in 0..3) {
                        val y = size.height - (size.height * (i / 4f))
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    counts.forEachIndexed { idx, count ->
                        val x = spacing + idx * (barWidth + spacing)
                        val barHeight = (count / maxVal) * size.height
                        val y = size.height - barHeight
                        
                        drawRect(
                            color = if (idx == 4) WarmOrange else DeepViolet,
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun").forEach { month ->
                        Text(month, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }

    // Modal dialog to present AI assist guidelines template
    showAiAssistanceResponse?.let { msg ->
        AlertDialog(
            onDismissRequest = { showAiAssistanceResponse = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, "Spark", tint = AccentGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Vendor Smart Assistant Output", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepViolet)
                }
            },
            text = {
                Text(msg, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
            },
            confirmButton = {
                Button(
                    onClick = { showAiAssistanceResponse = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                ) {
                    Text("Got It")
                }
            }
        )
    }
}

@Composable
fun HorizontalRowDays(
    days: List<String>,
    selectedDay: String,
    onSelect: (String) -> Unit,
    blockedDays: Set<String>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        days.take(4).forEach { day ->
            val isSelected = selectedDay == day
            val isBlocked = blockedDays.contains(day)
            
            val contCol = when {
                isSelected -> DeepViolet
                isBlocked -> Color(0xFFFFEBEE)
                else -> Color.Transparent
            }
            val textCol = when {
                isSelected -> Color.White
                isBlocked -> Color.Red
                else -> Color.DarkGray
            }
            val borderSt = if (isSelected) null else BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.6f))

            Card(
                onClick = { onSelect(day) },
                border = borderSt,
                colors = CardDefaults.cardColors(containerColor = contCol),
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(day.replace(" (Today)", ""), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textCol)
                    if (isBlocked) {
                        Text("BLOCKED", fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.ExtraBold)
                    } else {
                        Text("AVAIL", fontSize = 8.sp, color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color(0xFF2E7D32))
                    }
                }
            }
        }
    }
}

// Vendor operational tracking models
data class SlaEventTracker(
    val id: String,
    val eventName: String,
    val eventDate: String,
    val status: String, // New Inquiry, Proposal Sent, Negotiation, Confirmed, Preparation, In Progress, Completed
    val assignedStaff: String,
    val checklist: List<Pair<String, Boolean>>
)


@Composable
fun VendorCatalogView(viewModel: EventFlowViewModel) {
    var packageRate by remember { mutableStateOf("₹450 / Plate") }
    var promoTag by remember { mutableStateOf(true) }
    var listingsBoostEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Active Package Pricing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepViolet)

        OutlinedTextField(
            value = packageRate,
            onValueChange = { packageRate = it },
            label = { Text("Standard Pricing Catalog Tag") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Sell, "Price") }
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Standard Package Inclusions", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepViolet)
                Spacer(modifier = Modifier.height(8.dp))
                listOf(
                    "🍛 Multivariant traditional Sadhya (24 main items)",
                    "🥛 Unlimited payasam refill support during service",
                    "🤵 Professional serving staff in traditional uniforms",
                    "🧹 Post-event hygienic cleaning crew"
                ).forEach { inc ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, "Inclusion", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(inc, fontSize = 12.sp)
                    }
                }
            }
        }

        // Marketing Boost Suite
        Text("Marketing Boost Suite", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepViolet)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DeepViolet.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DeepViolet.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, "Boost", tint = DeepViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Promote to Header Carousel", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Gain 4x more direct client bookings", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    Switch(
                        checked = listingsBoostEnabled,
                        onCheckedChange = { listingsBoostEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = WarmOrange, checkedTrackColor = DeepViolet)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, "Discount", tint = DeepViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Offer Booking Referral Coupon", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("10% savings coupon offered on profile landing", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    Switch(
                        checked = promoTag,
                        onCheckedChange = { promoTag = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = WarmOrange, checkedTrackColor = DeepViolet)
                    )
                }
            }
        }
    }
}

@Composable
fun VendorReviewsView(viewModel: EventFlowViewModel) {
    val reviews = listOf(
        MockReview("Ramesh Krishnan", "Excellent traditional catering! The Sadhya they prepared was rich, aromatic, and genuinely traditional, especially the Paal Payasam.", 5f, "May 24, 2026"),
        MockReview("Anagha N.", "Clean hygiene and very disciplined servers! Siddharth Traditional traditional Muhurtham banquet was served wonderfully.", 5f, "April 18, 2026"),
        MockReview("Vipin George_user", "Subtle spices, delicious food! Portions were highly professional.", 4.5f, "March 30, 2026")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Client Reviews Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepViolet)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("4.8", fontSize = 42.sp, fontWeight = FontWeight.ExtraBold, color = DeepViolet)
                Text("Out of 5.0", fontSize = 11.sp, color = Color.Gray)
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    "5 Stars" to 0.85f,
                    "4 Stars" to 0.12f,
                    "3 Stars" to 0.03f
                ).forEach { (label, pct) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, fontSize = 10.sp, modifier = Modifier.width(48.dp))
                        LinearProgressIndicator(
                            progress = pct,
                            color = AccentGold,
                            trackColor = Color.LightGray.copy(alpha = 0.3f),
                            modifier = Modifier.height(6.dp).width(120.dp).clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }

        reviews.forEach { r ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(r.author, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepViolet)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, "Star", tint = AccentGold, modifier = Modifier.size(12.dp))
                            Text(r.rating.toString(), fontSize = 11.sp, modifier = Modifier.padding(start = 2.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(r.text, fontSize = 11.sp, modifier = Modifier.padding(vertical = 6.dp), color = Color.DarkGray)
                    Text(r.date, fontSize = 9.sp, color = Color.Gray)
                }
            }
        }
    }
}

data class MockLead(
    val id: String,
    val title: String,
    val category: String,
    val city: String,
    val value: String,
    val guests: String,
    val notes: String,
    val leadScore: Int = 80,
    val scoreReason: String = "Balanced match"
)

data class MockReview(
    val author: String,
    val text: String,
    val rating: Float,
    val date: String
)
