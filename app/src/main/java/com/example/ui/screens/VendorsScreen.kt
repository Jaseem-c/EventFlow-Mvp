package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.Vendor
import com.example.data.VendorPackage
import com.example.data.VendorRepository
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorsScreen(viewModel: EventFlowViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val userCity = uiState.user.city.ifEmpty { "Bengaluru" }

    var selectedCityTab by remember { mutableStateOf("All") }
    var selectedCategoryTab by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedVendorForDetail by remember { mutableStateOf<Vendor?>(null) }
    var showPaymentSimulatorForPackage by remember { mutableStateOf<Pair<Vendor, VendorPackage>?>(null) }
    var showReferralSuccessCode by remember { mutableStateOf<Pair<Vendor, String>?>(null) }

    val categories = listOf("All", "Venue", "Catering", "Photography", "Decor", "Music", "Makeup", "Priest", "Transport", "Clothing", "Jewellery")
    val cities = listOf("All", "Bengaluru", "Kochi")

    // Retrieve combined list of system vendors and self-registered vendors
    val allVendors = remember(uiState.selfVendors) {
        VendorRepository.vendors + uiState.selfVendors
    }

    val filteredVendors = remember(allVendors, selectedCityTab, selectedCategoryTab, searchQuery) {
        allVendors.filter { vendor ->
            val cityMatch = (selectedCityTab == "All" || vendor.city.equals(selectedCityTab, ignoreCase = true))
            val categoryMatch = (selectedCategoryTab == "All" || vendor.category.equals(selectedCategoryTab, ignoreCase = true))
            val searchMatch = searchQuery.isEmpty() || vendor.name.contains(searchQuery, ignoreCase = true) || vendor.about.contains(searchQuery, ignoreCase = true)
            cityMatch && categoryMatch && searchMatch
        }
    }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Vendor Directory",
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
        ) {
            // Search Input Row
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search caterers, venues, priests, bridal wear...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("vendor_search_box"),
                singleLine = true
            )

            // Cities selectors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("City Focus:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                cities.forEach { c ->
                    FilterChip(
                        selected = selectedCityTab == c,
                        onClick = { selectedCityTab = c },
                        label = { Text(c) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepViolet,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Categories horizontal slider
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedCategoryTab),
                edgePadding = 16.dp,
                containerColor = Color.Transparent,
                contentColor = DeepViolet,
                indicator = { tabPositions ->
                    if (tabPositions.isNotEmpty()) {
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
                        text = { Text(cat, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main List
            if (filteredVendors.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SentimentDissatisfied, "Sad face", tint = Color.LightGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No vendors match your search. Make sure you select active cities like 'Bengaluru' or 'Kochi'!",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredVendors, key = { it.id }) { vendor ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedVendorForDetail = vendor }
                                .testTag("vendor_item_${vendor.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .background(Color.LightGray)
                                ) {
                                    AsyncImage(
                                        model = vendor.imageResUrl,
                                        contentDescription = vendor.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    if (vendor.kycVerified) {
                                        Row(
                                            modifier = Modifier
                                                .padding(12.dp)
                                                .background(Color.White, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                .align(Alignment.TopEnd),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Verified, "Verified Icon", tint = Color.Blue, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                "KYC VERIFIED",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                color = Color.Black,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = vendor.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${vendor.category} • ${vendor.city}",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFFE8F5E9))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Star, "Rating", tint = AccentGold, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                "${vendor.rating}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF2E7D32)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = vendor.about,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = if (vendor.isBookable) "STARTING PACKAGE" else "RETAIL BASE OUTLET",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = if (vendor.startingPrice < 1000) "₹${vendor.startingPrice.toInt()} per plate" else format.format(vendor.startingPrice),
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = DeepViolet
                                            )
                                        }

                                        Button(
                                            onClick = { selectedVendorForDetail = vendor },
                                            colors = ButtonDefaults.buttonColors(containerColor = if (vendor.isBookable) DeepViolet else WarmOrange),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(if (vendor.isBookable) "View Packages" else "Connect Now", fontWeight = FontWeight.Bold)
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

    // Modal Vendor Detail Sheet
    if (selectedVendorForDetail != null) {
        val vendor = selectedVendorForDetail!!
        AlertDialog(
            onDismissRequest = { selectedVendorForDetail = null },
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(vendor.category, color = DeepViolet, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { selectedVendorForDetail = null }) {
                        Icon(Icons.Default.Close, "Close")
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        AsyncImage(
                            model = vendor.imageResUrl,
                            contentDescription = vendor.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Text(
                        vendor.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Place, "City", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(vendor.city, fontSize = 13.sp)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, "KYC verified symbol", tint = Color.Blue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("KYC Verified", fontSize = 13.sp, color = Color.Blue)
                        }
                    }

                    Text(
                        vendor.about,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Divider()

                    if (vendor.isBookable) {
                        Text(
                            "Select Escrow Booking Package:",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepViolet
                        )

                        vendor.packages.forEach { pkg ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(pkg.name, fontWeight = FontWeight.Bold, color = Color.Black)
                                        Text(format.format(pkg.price), fontWeight = FontWeight.ExtraBold, color = DeepViolet)
                                    }

                                    Text(
                                        pkg.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )

                                    Column(modifier = Modifier.padding(top = 4.dp)) {
                                        pkg.inclusions.forEach { inc ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(vertical = 1.dp)
                                            ) {
                                                Icon(Icons.Default.Check, "Inc", tint = Color(0xFF2E7D32), modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(inc, fontSize = 11.sp)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            showPaymentSimulatorForPackage = Pair(vendor, pkg)
                                            selectedVendorForDetail = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                                        modifier = Modifier.fillMaxWidth().testTag("book_package_${pkg.name.hashCode()}"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Payment, "Pay")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Book Now (Hold Escrow)")
                                    }
                                }
                            }
                        }
                    } else {
                        // Non-bookable referral flow
                        Text(
                            "Loyalty Referral Invitation",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = WarmOrange
                        )

                        Text(
                            vendor.referralBonus ?: "TAP 'Generate Referral Passes' below to unlock amazing family discounts.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val generatedCode = "EF_VIP_${vendor.city.uppercase().take(3)}_${System.currentTimeMillis().toString().takeLast(4)}"
                                viewModel.claimReferralPoint(vendor.name, vendor.category, if (vendor.category == "Jewellery") 500 else 250)
                                showReferralSuccessCode = Pair(vendor, generatedCode)
                                selectedVendorForDetail = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                            modifier = Modifier.fillMaxWidth().testTag("connect_referral_btn")
                        ) {
                            Icon(Icons.Default.Loyalty, "Referral")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate VIP Referral Code")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {}
        )
    }

    // Simulated Razorpay Escrow Overlay Sheet
    if (showPaymentSimulatorForPackage != null) {
        val (vendor, pkg) = showPaymentSimulatorForPackage!!
        AlertDialog(
            onDismissRequest = { showPaymentSimulatorForPackage = null },
            modifier = Modifier.padding(16.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, "Escrow Shield", tint = Color(0xFF2E7D32))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Razorpay Escrow Secure Portal", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "You are locking in '${vendor.name}'",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Package: ${pkg.name}\nTotal Due: ${format.format(pkg.price)}",
                        fontSize = 13.sp,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        border = BorderStroke(1.dp, Color(0xFF81C784))
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.VerifiedUser, "Check", tint = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "EST ESCROW SAFETY MANDATE: Payment remains secure in the EventFlow Escrow and will only be released to the vendor AFTER the successful completion of your celebration in 2026. This fully protects your family if the vendor cancels.",
                                fontSize = 10.sp,
                                color = Color(0xFF1B5E20),
                                lineHeight = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Select Simulated Channel:", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                    Button(
                        onClick = {
                            viewModel.bookVendorPackage(vendor, pkg)
                            showPaymentSimulatorForPackage = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("upi_checkout_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                    ) {
                        Text("Simulate Google Pay / PhonePe UPI")
                    }

                    Button(
                        onClick = {
                            viewModel.bookVendorPackage(vendor, pkg)
                            showPaymentSimulatorForPackage = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("card_checkout_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
                    ) {
                        Text("Simulate Cards / Netbanking")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPaymentSimulatorForPackage = null }) {
                    Text("Cancel Transaction", color = Color.Gray)
                }
            }
        )
    }

    // Referral Success Pass overlay
    if (showReferralSuccessCode != null) {
        val (vendor, code) = showReferralSuccessCode!!
        AlertDialog(
            onDismissRequest = { showReferralSuccessCode = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Celebration, "Spark", tint = AccentGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Referral Code Activated!", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "VIP Pass generated for physically visiting '${vendor.name}' store:",
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFFF9C4), RoundedCornerShape(8.dp))
                            .border(BorderStroke(2.dp, AccentGold), RoundedCornerShape(8.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = code,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Monospace,
                            color = DeepViolet
                        )
                    }

                    Text(
                        text = "Show this at checkout on your store visit to instantly redeem exclusive perks. Loyalty points have been credited to your EventFlow portfolio!",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showReferralSuccessCode = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                ) {
                    Text("Super, thanks!")
                }
            }
        )
    }
}
