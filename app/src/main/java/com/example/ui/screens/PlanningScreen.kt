package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Task
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var currentSubTab by remember { mutableStateOf(0) } // 0: AI Tasks, 1: Guests & Seating, 2: Contracts, 3: AI Co-Pilot
    val subTabs = listOf("AI Checklist", "Guests & Seating", "Contracts & SLA", "AI Co-Pilot")

    // Task Checklist Local States
    var selectedCategoryTab by remember { mutableStateOf("All") }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskCategory by remember { mutableStateOf("Venue") }
    var newTaskDays by remember { mutableStateOf("60") }
    var newTaskCost by remember { mutableStateOf("10000") }

    val categories = listOf("All", "Catering", "Photography", "Decor", "Venue", "Priest", "Transport", "Clothing")

    val filteredTasks = remember(uiState.tasks, selectedCategoryTab) {
        if (selectedCategoryTab == "All") {
            uiState.tasks
        } else {
            uiState.tasks.filter { it.category.equals(selectedCategoryTab, ignoreCase = true) }
        }
    }

    // Guest List Local States (seeded with authentic, premium default mock entries)
    var guestsList by remember {
        mutableStateOf(
            listOf(
                AppGuest("g_1", "Siddharth's Grandfather", "Attending", isVip = true, inviteSent = true, table = "Lotus Hall - VIP T1"),
                AppGuest("g_2", "Srinivasan Menon (Anjali's Father)", "Attending", isVip = true, inviteSent = true, table = "Lotus Hall - VIP T1"),
                AppGuest("g_3", "Dr. Shalini S. (Prof. HOD)", "Attending", isVip = true, inviteSent = true, table = "Lotus Hall - VIP T1"),
                AppGuest("g_4", "Ragesh Nair (Spouse Cousin)", "Pending", isVip = false, inviteSent = true, table = "Unassigned"),
                AppGuest("g_5", "Mohit Chandran (Colleague)", "Pending", isVip = false, inviteSent = false, table = "Unassigned"),
                AppGuest("g_6", "Capt. Vikram Varma", "Declined", isVip = false, inviteSent = true, table = "Unassigned")
            )
        )
    }

    var showAddGuestDialog by remember { mutableStateOf(false) }
    var guestNameInput by remember { mutableStateOf("") }
    var guestVipInput by remember { mutableStateOf(false) }
    var guestRsvpInput by remember { mutableStateOf("Attending") }
    var guestTableInput by remember { mutableStateOf("Unassigned") }

    // Digital Contracts Local States
    var contractsList by remember {
        mutableStateOf(
            listOf(
                DigitalContract(
                    "CON-PAL-2026",
                    "The Grand Palace Ballroom & Gardens",
                    "Venue",
                    "E-Signed",
                    "Full ballroom rental, luxury lights package, dynamic catering kitchen access.",
                    250000.0,
                    "Full refund if cancelled 60+ days before event. 50% refund between 30-60 days.",
                    "Siddharth Nair • Signed on May 24, 2026"
                ),
                DigitalContract(
                    "CON-VAR-9483",
                    "Varnam Decorators",
                    "Decor",
                    "Awaiting Signature",
                    "Grand traditional mandap entrance setup with fresh yellow marigold & jasmine cascades.",
                    200000.0,
                    "Non-refundable booking token. Date change supported subject to availability.",
                    ""
                )
            )
        )
    }

    var activeContractToSign by remember { mutableStateOf<DigitalContract?>(null) }
    var eSignScribbleText by remember { mutableStateOf("") }

    // AI Copilot Local States
    var copilotQuery by remember { mutableStateOf("") }
    var copilotChatHistory by remember {
        mutableStateOf(
            listOf(
                ChatMsg("bot", "Hello! I am your AI Event Copilot. I can answer logistics, timeline management questions, help analyze vendor costs, or suggest customized items you might have missed!")
            )
        )
    }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Event Operations Center",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            "Active Hub: ${uiState.currentEvent?.title ?: "No active celebration"}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            if (currentSubTab == 0) {
                FloatingActionButton(
                    onClick = { showAddTaskDialog = true },
                    containerColor = WarmOrange,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_task_fab")
                ) {
                    Icon(Icons.Default.Add, "Add custom task")
                }
            } else if (currentSubTab == 1) {
                FloatingActionButton(
                    onClick = { showAddGuestDialog = true },
                    containerColor = DeepViolet,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_guest_fab")
                ) {
                    Icon(Icons.Default.GroupAdd, "Add custom guest")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // High-fidelity operational sub tab row switcher
            TabRow(
                selectedTabIndex = currentSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = DeepViolet
            ) {
                subTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = currentSubTab == idx,
                        onClick = { currentSubTab = idx },
                        text = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("planning_subtab_$idx")
                    )
                }
            }

            when (currentSubTab) {
                0 -> {
                    // TAB 0: AI CHECKLIST
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Operational info tip banner
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepViolet.copy(alpha = 0.05f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AutoAwesome, "Spark", tint = DeepViolet, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tasks marked with a star are generated by Gemini models based on your allocated ${format.format(uiState.currentEvent?.budget ?: 0.0)} budget.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Category Tab horizontal scroll
                        ScrollableTabRow(
                            selectedTabIndex = categories.indexOf(selectedCategoryTab),
                            edgePadding = 14.dp,
                            containerColor = Color.Transparent,
                            contentColor = DeepViolet,
                            indicator = { tabPositions ->
                                if (tabPositions.isNotEmpty() && categories.indexOf(selectedCategoryTab) in tabPositions.indices) {
                                    TabRowDefaults.SecondaryIndicator(
                                        color = DeepViolet,
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[categories.indexOf(selectedCategoryTab)])
                                    )
                                }
                            }
                        ) {
                            categories.forEach { cat ->
                                Tab(
                                    selected = selectedCategoryTab == cat,
                                    onClick = { selectedCategoryTab = cat },
                                    text = { Text(cat, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        if (filteredTasks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.PlaylistAddCheck, "Empty checklist", tint = Color.LightGray, modifier = Modifier.size(54.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("No tasks listed in '$selectedCategoryTab'", fontSize = 14.sp, color = Color.Gray)
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredTasks, key = { it.id }) { task ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.toggleTaskCompleted(task.id) }
                                            .testTag("task_item_${task.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = task.isCompleted,
                                                onCheckedChange = { viewModel.toggleTaskCompleted(task.id) },
                                                colors = CheckboxDefaults.colors(checkedColor = DeepViolet)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = task.title,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                                        ),
                                                        color = if (task.isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (task.isAiGenerated) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(Icons.Default.AutoAwesome, "AI icon", tint = AccentGold, modifier = Modifier.size(12.dp))
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Box(modifier = Modifier.background(DeepViolet.copy(alpha = 0.08f), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                                                        Text(task.category, fontSize = 8.sp, color = DeepViolet, fontWeight = FontWeight.Bold)
                                                    }
                                                    Text("${task.daysRemaining} days left", fontSize = 10.sp, color = Color.Gray)
                                                    if (task.costEstimate > 0.0) {
                                                        Text("• Est: ${format.format(task.costEstimate)}", fontSize = 10.sp, color = WarmOrange, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: GUESTS & SEATING
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Visual Stats Board
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("RSVP Attendance Overview", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = DeepViolet)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Total invited", fontSize = 10.sp, color = Color.Gray)
                                        Text("${guestsList.size}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.DarkGray)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Attending", fontSize = 10.sp, color = Color.Gray)
                                        Text("${guestsList.count { it.rsvpStatus == "Attending" }}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Declined", fontSize = 10.sp, color = Color.Gray)
                                        Text("${guestsList.count { it.rsvpStatus == "Declined" }}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.Red)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Pending", fontSize = 10.sp, color = Color.Gray)
                                        Text("${guestsList.count { it.rsvpStatus == "Pending" }}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = WarmOrange)
                                    }
                                }
                            }
                        }

                        // Seating Live Map Visualization
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DeepViolet.copy(alpha = 0.03f)),
                            border = BorderStroke(1.dp, DeepViolet.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AirlineSeatReclineNormal, "Seating", tint = DeepViolet, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ballroom Seating Layout Map", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepViolet)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Table 1 Card
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Table 1", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = WarmOrange)
                                            Text("Lotus Hall (VIP)", fontSize = 8.sp, color = Color.Gray)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("${guestsList.count { it.table.contains("T1") }} Occupants", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    // Table 2 Card
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Table 2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                                            Text("HOD Faculty", fontSize = 8.sp, color = Color.Gray)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("${guestsList.count { it.table.contains("T2") }} Occupants", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    // Table 3 Card
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Table 3", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                            Text("Colleagues", fontSize = 8.sp, color = Color.Gray)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("${guestsList.count { it.table.contains("T3") }} Occupants", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Guest List Header
                        Text("Interactive Guest Planner", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepViolet)

                        // Guest Rows Loop
                        guestsList.forEach { guest ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (guest.isVip) Icons.Default.Stars else Icons.Default.Person,
                                                contentDescription = "Guest Type",
                                                tint = if (guest.isVip) AccentGold else Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Column {
                                                Text(guest.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("Assigned Table: ${guest.table}", fontSize = 10.sp, color = DeepViolet, fontWeight = FontWeight.SemiBold)
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            // RSVP Cycler Chip
                                            val badgeColor = when (guest.rsvpStatus) {
                                                "Attending" -> Color(0xFFE8F5E9)
                                                "Declined" -> Color(0xFFFFEBEE)
                                                else -> Color(0xFFFFF3E0)
                                            }
                                            val badgeTextCol = when (guest.rsvpStatus) {
                                                "Attending" -> Color(0xFF2E7D32)
                                                "Declined" -> Color(0xFFC62828)
                                                else -> Color(0xFFEF6C00)
                                            }

                                            Card(
                                                onClick = {
                                                    val nextState = when (guest.rsvpStatus) {
                                                        "Attending" -> "Declined"
                                                        "Declined" -> "Pending"
                                                        else -> "Attending"
                                                    }
                                                    guestsList = guestsList.map { if (it.id == guest.id) it.copy(rsvpStatus = nextState) else it }
                                                },
                                                colors = CardDefaults.cardColors(containerColor = badgeColor),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.testTag("rsvp_chip_${guest.id}")
                                            ) {
                                                Text(guest.rsvpStatus, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = badgeTextCol, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Guest controls (digital invitations, VIP indicator, Seating Assignment cycles)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            // VIP Toggle trigger
                                            AssistChip(
                                                onClick = {
                                                    guestsList = guestsList.map { if (it.id == guest.id) it.copy(isVip = !it.isVip) else it }
                                                },
                                                label = { Text("VIP Priority", fontSize = 9.sp) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = if (guest.isVip) AccentGold.copy(alpha = 0.2f) else Color.Transparent
                                                ),
                                                modifier = Modifier.height(20.dp)
                                            )

                                            // Invite Sender
                                            AssistChip(
                                                onClick = {
                                                    guestsList = guestsList.map { if (it.id == guest.id) it.copy(inviteSent = true) else it }
                                                },
                                                label = { Text(if (guest.inviteSent) "Invite Sent" else "Send Invite", fontSize = 9.sp) },
                                                leadingIcon = {
                                                    if (guest.inviteSent) {
                                                        Icon(Icons.Default.Check, "Sent", modifier = Modifier.size(10.dp))
                                                    }
                                                },
                                                modifier = Modifier.height(20.dp)
                                            )
                                        }

                                        // Seating Assigner Button
                                        Button(
                                            onClick = {
                                                val nextTable = when (guest.table) {
                                                    "Unassigned" -> "Lotus Hall - VIP T1"
                                                    "Lotus Hall - VIP T1" -> "Rose Court - VIP T2"
                                                    "Rose Court - VIP T2" -> "Jasmine Court - T3"
                                                    else -> "Unassigned"
                                                }
                                                guestsList = guestsList.map { if (it.id == guest.id) it.copy(table = nextTable) else it }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outlineVariant),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(4.dp),
                                            modifier = Modifier.height(22.dp)
                                        ) {
                                            Text("Assign Seating Table", fontSize = 9.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: CONTRACTS & DIGITAL SLA
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = DeepViolet.copy(alpha = 0.05f)),
                            border = BorderStroke(1.dp, DeepViolet.copy(alpha = 0.1f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, "Secured", tint = DeepViolet, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Smart Contracts Protection", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepViolet)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "When you lock in an agreement, the milestone advance payments are held in safe escrow and only released with your explicit confirmation.",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        Text("Digital Service SLA Agreements", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DeepViolet)

                        contractsList.forEach { contract ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(contract.vendorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Category: ${contract.serviceCategory} • SLA Contract Reference # ${contract.id}", fontSize = 9.sp, color = Color.Gray)
                                        }

                                        val badgeCol = if (contract.signStatus == "E-Signed") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                                        val textCol = if (contract.signStatus == "E-Signed") Color(0xFF2E7D32) else Color(0xFFEF6C00)
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = badgeCol),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(contract.signStatus, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = textCol, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "Scope Inclusions: ${contract.details}",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth().background(Color.LightGray.copy(alpha = 0.15f), RoundedCornerShape(6.dp)).padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Cancellation Policy", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                            Text(contract.cancelPolicy, fontSize = 9.sp, color = Color.DarkGray)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Base SLA Value", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                            Text(format.format(contract.baseValue), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                                        }
                                    }

                                    if (contract.signedDetails.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.VerifiedUser, "Signed Icon", tint = Color(0xFF2E7D32), modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("E-Signed Secured: ${contract.signedDetails}", fontSize = 9.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    if (contract.signStatus == "Awaiting Signature") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { activeContractToSign = contract },
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepViolet),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("sign_contract_${contract.id}")
                                        ) {
                                            Icon(Icons.Default.BorderColor, "Sign icon", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Review & Digital E-Sign SLA", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // TAB 3: AI COPILOT INTERACTIVE DISCUSSION WORKSPACE
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.2f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, "Spark", tint = DeepViolet, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Gemini Pro Planning Co-Pilot", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepViolet)
                                    Text("Ask me about smart pricing reductions, missing vendors checklists, budget overflows, or traditional rituals.", fontSize = 10.sp, color = Color.DarkGray)
                                }
                            }
                        }

                        // Chat messages loop
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            items(copilotChatHistory) { chatMsg ->
                                val flowRight = chatMsg.sender == "client"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (flowRight) Arrangement.End else Arrangement.Start
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (flowRight) 12.dp else 0.dp,
                                            bottomEnd = if (flowRight) 0.dp else 12.dp
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (flowRight) DeepViolet else Color.White
                                        ),
                                        border = if (flowRight) null else BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth(0.82f)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (flowRight) Icons.Default.Person else Icons.Default.AutoAwesome,
                                                    contentDescription = "Sender Type",
                                                    tint = if (flowRight) Color.White else DeepViolet,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (flowRight) "You" else "EventFlow AI Copilot",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (flowRight) Color.White.copy(alpha = 0.7f) else Color.Gray
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = chatMsg.text,
                                                fontSize = 12.sp,
                                                color = if (flowRight) Color.White else Color.DarkGray
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom input controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = copilotQuery,
                                onValueChange = { copilotQuery = it },
                                placeholder = { Text("Ask about seating, catering, budgeting...") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("copilot_input_field"),
                                singleLine = true
                            )

                            IconButton(
                                onClick = {
                                    if (copilotQuery.trim().isNotEmpty()) {
                                        val text = copilotQuery.trim()
                                        copilotChatHistory = copilotChatHistory + ChatMsg("client", text)
                                        copilotQuery = ""

                                        // Simulate customized AI Planner response
                                        val reply = when {
                                            text.contains("priest", ignoreCase = true) -> {
                                                "For Keralite Muhurtham in Bengaluru, I suggest booking priests from priest-directories at least 90 days earlier. Priests often can help arrange specific items for Homam / Puja like fresh coconut flowers, darbha grass."
                                            }
                                            text.contains("budget", ignoreCase = true) || text.contains("cost", ignoreCase = true) -> {
                                                "Based on your 12 Lakhs budget distribution, we suggest reduction by opting for buffet styled catering, printing recyclable e-invites instead of paper cards, and bundle venue & decor where typical discounts range from 12%-18%."
                                            }
                                            text.contains("guest", ignoreCase = true) || text.contains("seat", ignoreCase = true) -> {
                                                "In traditional events, secure Table 1 with immediate family and elder seniors. I recommend sending digital confirmation links 30 days prior so your seating counts remain absolutely precise."
                                            }
                                            else -> {
                                                "That is an excellent planning question! Utilizing our verified suppliers directory in ${uiState.user.city} and standard SLA rules, you can lock this in and achieve approximately 10% lower costoverruns."
                                            }
                                        }
                                        copilotChatHistory = copilotChatHistory + ChatMsg("bot", reply)
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(DeepViolet, CircleShape)
                                    .testTag("copilot_send_btn")
                            ) {
                                Icon(Icons.Default.Send, "Send prompt", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to add custom tasks
    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Add Custom Task", fontWeight = FontWeight.Bold, color = DeepViolet) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task Description") },
                        modifier = Modifier.fillMaxWidth().testTag("custom_task_title")
                    )

                    Text("Select Department Category:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    ScrollableTabRow(
                        selectedTabIndex = categories.drop(1).indexOf(newTaskCategory),
                        edgePadding = 0.dp
                    ) {
                        categories.drop(1).forEach { cat ->
                            Tab(
                                selected = newTaskCategory == cat,
                                onClick = { newTaskCategory = cat },
                                text = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = newTaskDays,
                            onValueChange = { newTaskDays = it },
                            label = { Text("Days Limit") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("custom_task_days")
                        )

                        OutlinedTextField(
                            value = newTaskCost,
                            onValueChange = { newTaskCost = it },
                            label = { Text("Estimate Cost (INR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.2f).testTag("custom_task_cost")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskTitle.isNotEmpty()) {
                            viewModel.addCustomTask(
                                newTaskTitle,
                                newTaskCategory,
                                newTaskDays.toIntOrNull() ?: 60,
                                newTaskCost.toDoubleOrNull() ?: 0.0
                            )
                            showAddTaskDialog = false
                            newTaskTitle = ""
                        }
                    },
                    modifier = Modifier.testTag("submit_custom_task"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    // Modal dialog to add custom guest
    if (showAddGuestDialog) {
        AlertDialog(
            onDismissRequest = { showAddGuestDialog = false },
            title = { Text("Invite Custom Guest", fontWeight = FontWeight.Bold, color = DeepViolet) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = guestNameInput,
                        onValueChange = { guestNameInput = it },
                        label = { Text("Guest Full Name") },
                        placeholder = { Text("e.g. uncle Prasad") },
                        modifier = Modifier.fillMaxWidth().testTag("custom_guest_name_input"),
                        singleLine = true
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("VIP Priority Tag", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Switch(
                            checked = guestVipInput,
                            onCheckedChange = { guestVipInput = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AccentGold)
                        )
                    }

                    // RSVP Select
                    Text("RSVP Status:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Attending", "Pending", "Declined").forEach { stat ->
                            val isSelected = guestRsvpInput == stat
                            FilterChip(
                                selected = isSelected,
                                onClick = { guestRsvpInput = stat },
                                label = { Text(stat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepViolet,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    // Seating Table select cycler
                    Text("Seating Hall Category:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Unassigned", "Lotus VIP", "Rose VIP", "Jasmine").forEach { tbl ->
                            val isSelected = guestTableInput.contains(tbl) || (tbl == "Unassigned" && guestTableInput == "Unassigned")
                            FilterChip(
                                selected = isSelected,
                                onClick = { guestTableInput = if (tbl == "Unassigned") "Unassigned" else "$tbl" },
                                label = { Text(tbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmOrange,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (guestNameInput.isNotEmpty()) {
                            val newG = AppGuest(
                                id = "g_${System.currentTimeMillis()}",
                                name = guestNameInput.trim(),
                                rsvpStatus = guestRsvpInput,
                                isVip = guestVipInput,
                                inviteSent = false,
                                table = if (guestTableInput == "Unassigned") "Unassigned" else "$guestTableInput Table"
                            )
                            guestsList = guestsList + newG
                            showAddGuestDialog = false
                            guestNameInput = ""
                            guestVipInput = false
                        }
                    },
                    modifier = Modifier.testTag("submit_custom_guest"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                ) {
                    Text("Add Guest & Sync")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddGuestDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    // SLA Contract signing pad dialog simulation
    activeContractToSign?.let { contract ->
        AlertDialog(
            onDismissRequest = { activeContractToSign = null },
            title = {
                Text(
                    text = "Verify & Digitally Sign SLA",
                    fontWeight = FontWeight.Bold,
                    color = DeepViolet,
                    fontFamily = FontFamily.Serif
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Contract Reference: ${contract.id}", fontSize = 10.sp, color = Color.Gray)
                    Text("Supplier Party Name: ${contract.vendorName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    Text(
                        text = "I hereby confirm digital verification of the inclusions, starting charges of ${format.format(contract.baseValue)}, cancellation guidelines, and commit to releasing standard advance payments to the secure Escrow Vault of EventFlow platform.",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = eSignScribbleText,
                        onValueChange = { eSignScribbleText = it },
                        label = { Text("Type Your Legal Name to Sign") },
                        placeholder = { Text("e.g. Siddharth Nair") },
                        modifier = Modifier.fillMaxWidth().testTag("esign_input"),
                        singleLine = true
                    )

                    // Scribble board preview
                    Text("Digital Signature Scribble Box:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (eSignScribbleText.isEmpty()) {
                            Text("Your handwritten digital signature preview shows here", fontSize = 10.sp, color = Color.Gray)
                        } else {
                            Text(
                                text = eSignScribbleText,
                                fontSize = 24.sp,
                                fontFamily = FontFamily.Cursive,
                                fontWeight = FontWeight.Bold,
                                color = DeepViolet
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (eSignScribbleText.isNotEmpty()) {
                            contractsList = contractsList.map {
                                if (it.id == contract.id) it.copy(
                                    signStatus = "E-Signed",
                                    signedDetails = "$eSignScribbleText • Signed on June 3, 2026"
                                ) else it
                            }
                            activeContractToSign = null
                            eSignScribbleText = ""
                        }
                    },
                    modifier = Modifier.testTag("esign_submit_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Approve & E-Sign SLA")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeContractToSign = null }) {
                    Text("Close", color = Color.Gray)
                }
            }
        )
    }
}

// Support models for clean guest & contract layout
data class AppGuest(
    val id: String,
    val name: String,
    val rsvpStatus: String,
    val isVip: Boolean,
    val inviteSent: Boolean,
    val table: String
)

data class DigitalContract(
    val id: String,
    val vendorName: String,
    val serviceCategory: String,
    val signStatus: String,
    val details: String,
    val baseValue: Double,
    val cancelPolicy: String,
    val signedDetails: String
)

data class ChatMsg(
    val sender: String, // "bot" or "client"
    val text: String
)

