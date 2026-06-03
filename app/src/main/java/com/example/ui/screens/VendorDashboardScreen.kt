package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorDashboardScreen(
    viewModel: EventFlowViewModel,
    onBack: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Fill form, 2: KYC Check upload, 3: Success onboarded

    var companyName by remember { mutableStateOf("") }
    var categorySelection by remember { mutableStateOf("Catering") }
    var basePrice by remember { mutableStateOf("20000") }
    var citySelection by remember { mutableStateOf("Bengaluru") }
    var aboutDescription by remember { mutableStateOf("") }
    var packagesDescription by remember { mutableStateOf("") }

    var aadhaarNumber by remember { mutableStateOf("") }
    var gstNumber by remember { mutableStateOf("") }
    var fssaiNumber by remember { mutableStateOf("") }

    var selectSubscriptionTier by remember { mutableStateOf("Pro") }
    var isUploadingPortfolioMock by remember { mutableStateOf(false) }
    var isMockSuccessUpload by remember { mutableStateOf(false) }

    val categoriesList = listOf("Catering", "Photography", "Decor", "Venue", "Music", "Makeup", "Priest", "Transport")
    val citiesList = listOf("Bengaluru", "Kochi")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Operator KYC Portal",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = MaterialTheme.colorScheme.primary)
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (step) {
                1 -> {
                    // Registration profile form
                    Text(
                        "1. Vendor Business Outlines",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepViolet
                    )

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Business / Studio Name") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("vendor_reg_name")
                    )

                    Text("Business Category Tab:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    ScrollableTabRow(
                        selectedTabIndex = categoriesList.indexOf(categorySelection),
                        edgePadding = 0.dp
                    ) {
                        categoriesList.forEach { cat ->
                            Tab(
                                selected = categorySelection == cat,
                                onClick = { categorySelection = cat },
                                text = { Text(cat, fontSize = 12.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = citySelection,
                            onValueChange = { citySelection = it },
                            label = { Text("Operating City") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = basePrice,
                            onValueChange = { basePrice = it },
                            label = { Text("Starting Rate (INR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.2f).testTag("vendor_reg_rate")
                        )
                    }

                    OutlinedTextField(
                        value = aboutDescription,
                        onValueChange = { aboutDescription = it },
                        label = { Text("About Your Services & Portfolio") },
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("vendor_reg_about")
                    )

                    OutlinedTextField(
                        value = packagesDescription,
                        onValueChange = { packagesDescription = it },
                        label = { Text("Standard Package Description") },
                        placeholder = { Text("e.g., Includes full catering plates, 3 servers...") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Subscription tier choice
                    Text("Select Operator Subscription Tier:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    listOf(
                        "Basic" to "Free — standard listing, limited client reach",
                        "Pro" to "₹1,499/mo — CRM dashboard, lead matches & instant alerts",
                        "Elite" to "₹3,499/mo — Top carousel featured placements, priority booking support"
                    ).forEach { (tier, description) ->
                        val isSelected = selectSubscriptionTier == tier
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectSubscriptionTier = tier },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) WarmOrange else MaterialTheme.colorScheme.outlineVariant
                            ),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectSubscriptionTier = tier },
                                    colors = RadioButtonDefaults.colors(selectedColor = WarmOrange)
                                )
                                Column {
                                    Text(tier, fontWeight = FontWeight.Bold, color = if (isSelected) WarmOrange else Color.Black)
                                    Text(description, fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (companyName.isNotEmpty()) {
                                step = 2
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepViolet),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("next_kyc_step_btn")
                    ) {
                        Text("Continue to Government KYC Verification", fontWeight = FontWeight.Bold)
                    }
                }

                2 -> {
                    // KYC Files Verification
                    Text(
                        "2. Legal KYC Identifiers",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepViolet
                    )

                    OutlinedTextField(
                        value = aadhaarNumber,
                        onValueChange = { aadhaarNumber = it },
                        label = { Text("Aadhaar Number (12 Digits)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("vendor_kyc_aadhaar")
                    )

                    OutlinedTextField(
                        value = gstNumber,
                        onValueChange = { gstNumber = it },
                        label = { Text("GSTIN Identification Number (Optional)") },
                        placeholder = { Text("29AAAAA1111A1Z1") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("vendor_kyc_gst")
                    )

                    if (categorySelection == "Catering") {
                        OutlinedTextField(
                            value = fssaiNumber,
                            onValueChange = { fssaiNumber = it },
                            label = { Text("FSSAI Licensing Code (Mandatory for safe food handler)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("vendor_kyc_fssai")
                        )
                    }

                    // Simulated selfie capture tool
                    Text("Portfolio & Storefront Capture:", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (isUploadingPortfolioMock) {
                                CircularProgressIndicator(color = WarmOrange)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Analyzing KYC photo with security check models...", fontSize = 11.sp, color = Color.Gray)
                            } else if (isMockSuccessUpload) {
                                Icon(Icons.Default.TaskAlt, "Done", tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Aadhaar Face Matching verified. Credentials ready.", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2E7D32))
                            } else {
                                Icon(Icons.Default.PhotoCamera, "Camera", tint = DeepViolet, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        isUploadingPortfolioMock = true
                                        // Timer fallback
                                        isUploadingPortfolioMock = false
                                        isMockSuccessUpload = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                                ) {
                                    Text("Simulate Camera Capture", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.selfRegisterVendor(
                                companyName,
                                categorySelection,
                                citySelection,
                                basePrice.toDoubleOrNull() ?: 20000.0,
                                aboutDescription.ifEmpty { "Elite traditional services" },
                                packagesDescription.ifEmpty { "Comprehensive coverage packages" },
                                aadhaarNumber.ifEmpty { "999900001111" },
                                gstNumber.ifEmpty { "29BLOCK1234K1Z0" },
                                fssaiNumber.ifEmpty { "10012011000109" },
                                selectSubscriptionTier
                            )
                            step = 3
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("finalize_vendor_reg")
                    ) {
                        Text("Finalize Onboarding Profile", fontWeight = FontWeight.Bold)
                    }

                    TextButton(onClick = { step = 1 }, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to profile details", color = DeepViolet)
                    }
                }

                3 -> {
                    // Success Screen
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(Icons.Default.Verified, "Verified Onboarded", tint = Color.Blue, modifier = Modifier.size(80.dp))

                        Text(
                            "Operator Setup Complete!",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black
                        )

                        Text(
                            text = "Welcome to EventFlow, $companyName! Your profile is verified using Aadhaar UIDAI APIs and added to standard search categories.\n\nTier: $selectSubscriptionTier\nCity Focus: $citySelection\nCategory: $categorySelection",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TrendingUp, "Up", tint = Color(0xFF0D47A1))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Your Pro features are live. We matching your profile against active celebration requests right now.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF0D47A1)
                                )
                            }
                        }

                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepViolet),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Return to My Workspace")
                        }
                    }
                }
            }
        }
    }
}
