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
    
    // Simulate active Leads in memory to demonstrate high interaction.
    var leadsList by remember {
        mutableStateOf(
            listOf(
                MockLead("l_1", "Raghav Wedding Sadhya", "Catering", "Kochi", "₹2,70,000", "320 Guests", "Requires 4 dessert payasams"),
                MockLead("l_2", "Siddharth Muhurtham Canopy", "Decor", "Bengaluru", "₹1,15,000", "150 Guests", "Traditional marigold & temple bells theme")
            )
        )
    }

    var totalRevenue by remember { mutableStateOf(485000.0) }
    var upcomingCount by remember { mutableStateOf(4) }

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
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Revenue", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("₹${String.format("%,.0f", totalRevenue)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹1,20,000 held in Escrow", fontSize = 9.sp, color = Color.DarkGray)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Upcoming Jobs", fontSize = 11.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Text("$upcomingCount Active", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = WarmOrange)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Next scheduled: June 15", fontSize = 9.sp, color = Color.DarkGray)
                }
            }
        }

        // Active Leads / Business Enquiries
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
                            Text(lead.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepViolet)
                            Badge(containerColor = WarmOrange, contentColor = Color.White) {
                                Text(lead.category, fontSize = 9.sp, modifier = Modifier.padding(4.dp))
                            }
                        }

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
}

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
    val notes: String
)

data class MockReview(
    val author: String,
    val text: String,
    val rating: Float,
    val date: String
)
