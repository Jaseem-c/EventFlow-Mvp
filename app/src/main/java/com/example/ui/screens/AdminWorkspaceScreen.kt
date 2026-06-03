package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
fun AdminWorkspaceScreen(
    viewModel: EventFlowViewModel,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: KYC Requests, 1: Platform Ledger, 2: Escrow Controls
    val tabs = listOf("KYC Moderation", "Platform Ledger", "Safe Escrow")

    val uiState by viewModel.uiState.collectAsState()
    val kycRequests = uiState.kycRequests

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Admin Governance Portal",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Role: Platform Administrator Status",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_btn")) {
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
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = DeepViolet
            ) {
                tabs.forEachIndexed { index, title ->
                    val badgeCount = if (index == 0) kycRequests.count { it.status == "Pending" } else 0
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                if (badgeCount > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Badge(containerColor = WarmOrange) {
                                        Text(badgeCount.toString(), fontSize = 8.sp, color = Color.White)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("admin_workspace_tab_$index")
                    )
                }
            }

            when (selectedTab) {
                0 -> KycModerationView(viewModel)
                1 -> PlatformLedgerView(viewModel)
                2 -> SafeEscrowView(viewModel)
            }
        }
    }
}

@Composable
fun KycModerationView(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val requests = uiState.kycRequests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Vendor Verifications Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepViolet
            )
            Badge(containerColor = DeepViolet, contentColor = Color.White) {
                Text("${requests.count { it.status == "Pending" }} Pending", modifier = Modifier.padding(4.dp), fontSize = 10.sp)
            }
        }

        if (requests.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.VerifiedUser, "Complete", tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
                    Text("All requests processed", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                }
            }
        } else {
            requests.forEach { req ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("kyc_req_card_${req.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = when(req.status) {
                            "Approved" -> Color(0xFFE8F5E9)
                            "Rejected" -> Color(0xFFFFEBEE)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(req.vendorName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepViolet)
                                Text("${req.category} • ${req.city}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Badge(
                                containerColor = when (req.status) {
                                    "Approved" -> Color(0xFF2E7D32)
                                    "Rejected" -> Color(0xFFC62828)
                                    else -> WarmOrange
                                },
                                contentColor = Color.White
                            ) {
                                Text(req.status, fontSize = 9.sp, modifier = Modifier.padding(4.dp))
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)

                        Text("Legal Identifiers & Documents Supplied:", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aadhaar ID", fontSize = 10.sp, color = Color.Gray)
                                Text(req.aadhaar, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                            if (req.gst.isNotEmpty()) {
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text("GSTIN Number", fontSize = 10.sp, color = Color.Gray)
                                    Text(req.gst, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            }
                            if (req.fssai.isNotEmpty()) {
                                Column(modifier = Modifier.weight(1.2f)) {
                                    Text("FSSAI License", fontSize = 10.sp, color = Color.Gray)
                                    Text(req.fssai, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Stated Base Price: ₹${String.format("%,.0f", req.basePrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepViolet)

                        if (req.status == "Pending") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.rejectKycRequest(req.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f).testTag("decline_kyc_${req.id}"),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                                ) {
                                    Text("Decline Request")
                                }

                                Button(
                                    onClick = { viewModel.approveKycRequest(req.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.2f).testTag("approve_kyc_${req.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                ) {
                                    Text("Approve & Live List")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlatformLedgerView(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Real-Time Platform Ledger", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepViolet)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Liquid Escrow Total", fontSize = 11.sp, color = Color.Gray)
                    Text("₹4,20,000", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = WarmOrange)
                    Text("100% Client-Funded", fontSize = 9.sp, color = Color.DarkGray)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Corporate Lane B2B", fontSize = 11.sp, color = Color.Gray)
                    Text("₹15.8 Lakhs", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                    Text("Tech Park Commissions", fontSize = 9.sp, color = Color.DarkGray)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Global Stat Metrics", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DeepViolet)
                Spacer(modifier = Modifier.height(12.dp))
                
                listOf(
                    Triple("Active Consumer Clients", "2,840 profiles", Icons.Default.People),
                    Triple("Verified B2B Service Vendors", "312 registered", Icons.Default.Store),
                    Triple("Average Escrow Clearance Rate", "98.4% safe clearance", Icons.Default.Shield),
                    Triple("Administrative SLA Time", "< 4 Hours manual", Icons.Default.DateRange)
                ).forEach { (m, value, icon) ->
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeepViolet.copy(alpha = 0.1f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(icon, contentDescription = m, modifier = Modifier.padding(6.dp), tint = DeepViolet)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(m, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(value, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SafeEscrowView(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val bookings = uiState.bookings

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Manual Escrow Safeguard Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepViolet)

        Text(
            text = "As platform admin, you can manually trigger escrow payout releases, safe B2B refunds, or settle booking trade disputes below. This overrides standard client verification schedules.",
            fontSize = 11.sp,
            color = Color.Gray
        )

        bookings.forEach { booking ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(booking.vendorName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Category: ${booking.vendorCategory}", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text("₹${String.format("%,.0f", booking.amount)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DeepViolet)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Escrow Status:", fontSize = 12.sp, color = Color.Gray)
                        Badge(containerColor = DeepViolet, contentColor = Color.White) {
                            Text(booking.escrowStatus.name.replace("_", " "), fontSize = 9.sp, modifier = Modifier.padding(4.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.releaseEscrow(booking.id)
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("payout_escrow_${booking.id}"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2E7D32)),
                            border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.5f)),
                            enabled = booking.escrowStatus == com.example.data.EscrowStatus.HELD_IN_ESCROW
                        ) {
                            Text("Force Payout Payout", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                // Simulate manual refund
                                viewModel.releaseEscrow(booking.id)
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)),
                            enabled = booking.escrowStatus == com.example.data.EscrowStatus.HELD_IN_ESCROW
                        ) {
                            Text("Force Safe Refund", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
