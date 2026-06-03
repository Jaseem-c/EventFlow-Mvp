package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Booking
import com.example.data.EscrowStatus
import com.example.data.Vendor
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: EventFlowViewModel,
    onNavigateToVendorOnboarding: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.user
    val bookings = uiState.bookings

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    var showReleaseAlertForBooking by remember { mutableStateOf<Booking?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "My Celebration Account",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Meta Avatar Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(WarmOrange.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WarmOrange
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name.ifEmpty { "Siddharth Nair" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = user.email.ifEmpty { "siddharth.nair@gmail.com" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Text(
                            text = "City: ${user.city} • Preferred: ${user.preferredLanguage}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepViolet
                        )
                    }
                }
            }

            // Loyalty Ledger Info
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, AccentGold)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MonetizationOn, "Gold", tint = DeepViolet, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("EventFlow Reward Tokens", fontWeight = FontWeight.Bold, color = DeepViolet, fontSize = 14.sp)
                        Text(
                            text = "You accumulated ${uiState.loyaltyPoints} loyalty tokens. Earn extra points by initiating verified showroom visits with gold and boutique partners.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Escrows held and Vendor Bookings List
            Text(
                "Secure Escrow Ledger & Bookings",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (bookings.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Text(
                        "You don't have any active bookings yet. Explore the Vendor Directory to lock in operators under escrow.",
                        modifier = Modifier.padding(24.dp),
                        textAlign = TextAlign.Center,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                bookings.forEach { booking ->
                    val isHeldInEscrow = booking.escrowStatus == EscrowStatus.HELD_IN_ESCROW
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_item_${booking.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Badge(containerColor = if (isHeldInEscrow) Color(0xFFC8E6C9) else Color(0xFFBBDEFB)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isHeldInEscrow) Icons.Default.Lock else Icons.Default.LockOpen,
                                            contentDescription = "Lock",
                                            tint = if (isHeldInEscrow) Color(0xFF1B5E20) else Color(0xFF0D47A1),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = booking.escrowStatus.displayName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isHeldInEscrow) Color(0xFF1B5E20) else Color(0xFF0D47A1)
                                        )
                                    }
                                }

                                Text(
                                    text = format.format(booking.amount),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = DeepViolet
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = booking.vendorName,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Package: ${booking.packageName} • Category: ${booking.vendorCategory}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Razorpid Transaction ID: ${booking.transactionId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.LightGray,
                                fontFamily = FontFamily.Monospace
                            )

                            if (isHeldInEscrow) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { showReleaseAlertForBooking = booking },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("release_escrow_${booking.id}"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.VerifiedUser, "Check", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Release Escrow to Vendor", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Vendor Section Bridge
            Divider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                "Are you an Event Operator?",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Join EventFlow as a KYC-Verified Vendor. Onboard your portfolio packages, set calendar milestones, and reach urban families across Bengaluru & Kochi.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onNavigateToVendorOnboarding,
                        colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                        modifier = Modifier.fillMaxWidth().testTag("launch_operator_btn")
                    ) {
                        Icon(Icons.Default.Store, "Store")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Register Outlet KYC & Packages", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Logout Action
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("logout_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f))
            ) {
                Icon(Icons.Default.ExitToApp, "Logout")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout Account Sessions", fontWeight = FontWeight.SemiBold, color = Color.Red)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Escrow Release Dialog verification
    if (showReleaseAlertForBooking != null) {
        val target = showReleaseAlertForBooking!!
        AlertDialog(
            onDismissRequest = { showReleaseAlertForBooking = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Gavel, "Auth", tint = DeepViolet)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirm Escrow Release?", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "By clicking 'Authorize Release', you confirm that '${target.vendorName}' successfully met the core performance guidelines of your celebration, and authorize EventFlow Escrow to directly disburse ${format.format(target.amount)} to their banking accounts.\n\nThis release action is completely irreversible."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.releaseEscrow(target.id)
                        showReleaseAlertForBooking = null
                    },
                    modifier = Modifier.testTag("authorize_release_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Authorize Release")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReleaseAlertForBooking = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}
