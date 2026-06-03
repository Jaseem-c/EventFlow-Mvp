package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserRole
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange

@Composable
fun OnboardingScreen(
    viewModel: EventFlowViewModel,
    onLoginSuccess: () -> Unit
) {
    var phoneNumber by remember { mutableStateFlowOf("") }
    var otpCode by remember { mutableStateFlowOf("") }
    var userName by remember { mutableStateFlowOf("") }
    var userEmail by remember { mutableStateFlowOf("") }
    var selectedCity by remember { mutableStateFlowOf("Bengaluru") }
    var selectedLang by remember { mutableStateFlowOf("English") }
    var selectedRole by remember { mutableStateOf(UserRole.CLIENT) }

    var step by remember { mutableStateOf(1) } // 1: Splash/Phone, 2: OTP, 3: Profile Details
    var isSendingOtp by remember { mutableStateOf(false) }
    var isVerifyingOtp by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val cities = listOf("Bengaluru", "Kochi", "Trivandrum", "Kozhikode", "Chennai", "Mumbai")
    val languages = listOf("English", "Malayalam", "Kannada", "Hindi")

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(DeepViolet, DeepViolet.copy(alpha = 0.82f), WarmOrange.copy(alpha = 0.15f))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Upper background glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .background(gradientBrush)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .statusBarsPadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            // Logo & Title
            Icon(
                imageVector = Icons.Default.Celebration,
                contentDescription = "EventFlow Logo",
                tint = AccentGold,
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "EventFlow",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Serif
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Reimagining How India Celebrates",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.5.sp
                ),
                color = AccentGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 40.dp)
            )

            // Step Card Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (step) {
                        1 -> {
                            // Phone Entry
                            Text(
                                text = "Welcome to Celebration!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepViolet,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Choose Account Role",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.Start).padding(bottom = 6.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                UserRole.values().forEach { role ->
                                    val isSelected = selectedRole == role
                                    val icon = when(role) {
                                        UserRole.CLIENT -> Icons.Default.Person
                                        UserRole.VENDOR -> Icons.Default.Storefront
                                        UserRole.ADMIN -> Icons.Default.Settings
                                    }
                                    
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedRole = role },
                                        label = { 
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(icon, contentDescription = role.displayName, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(role.name, fontSize = 10.sp)
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepViolet,
                                            selectedLabelColor = Color.White,
                                            selectedLeadingIconColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f).testTag("role_chip_${role.name.lowercase()}")
                                    )
                                }
                            }

                            Text(
                                text = selectedRole.description,
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                color = WarmOrange,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp),
                                fontSize = 11.sp
                            )

                            Text(
                                text = "Enter your phone number to receive a secure OTP code.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { if (it.length <= 10) phoneNumber = it },
                                label = { Text("Mobile Number") },
                                placeholder = { Text("98765 43210") },
                                prefix = { Text("+91 ") },
                                leadingIcon = { Icon(Icons.Default.Phone, "Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("phone_input")
                            )

                            if (errorMessage.isNotEmpty()) {
                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (phoneNumber.length < 10) {
                                        errorMessage = "Please enter a valid 10-digit mobile number."
                                    } else {
                                        errorMessage = ""
                                        isSendingOtp = true
                                        // Simple timer simulation
                                        step = 2
                                        isSendingOtp = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("send_otp_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                            ) {
                                if (isSendingOtp) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Text("Send OTP", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Google Sign In Mock Button
                            OutlinedButton(
                                onClick = {
                                    userName = "Siddharth Nair"
                                    userEmail = "siddharth.nair@gmail.com"
                                    step = 3
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("google_login_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.LightGray)
                            ) {
                                Icon(Icons.Default.AccountCircle, "Google Logo", tint = DeepViolet)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Continue with Google", fontSize = 15.sp, color = DeepViolet, fontWeight = FontWeight.Medium)
                            }
                        }

                        2 -> {
                            // OTP Verification
                            Text(
                                text = "OTP Code Verification",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepViolet,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "We've simulated sending a 6-digit verification message to +91 $phoneNumber.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                            )

                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { if (it.length <= 6) otpCode = it },
                                label = { Text("6-Digit Code") },
                                placeholder = { Text("123456") },
                                leadingIcon = { Icon(Icons.Default.Pin, "Code") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_input")
                            )

                            if (errorMessage.isNotEmpty()) {
                                Text(
                                    text = errorMessage,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    if (otpCode.length < 6) {
                                        errorMessage = "Please enter the simulated 6-digit sequence."
                                    } else {
                                        errorMessage = ""
                                        isVerifyingOtp = true
                                        step = 3
                                        isVerifyingOtp = false
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("verify_otp_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
                            ) {
                                if (isVerifyingOtp) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Text("Verify & Continue", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            TextButton(
                                onClick = { step = 1; otpCode = "" },
                                modifier = Modifier.testTag("back_button")
                            ) {
                                Text("Change Phone Number", color = DeepViolet)
                            }
                        }

                        3 -> {
                            // User details profile setup
                            Text(
                                text = "Setup Your Profile",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepViolet,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Enter details to synchronize family collaborations & local vendors.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
                            )

                            OutlinedTextField(
                                value = userName,
                                onValueChange = { userName = it },
                                label = { Text("Your Name") },
                                leadingIcon = { Icon(Icons.Default.Person, "Name") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("name_input")
                            )

                            OutlinedTextField(
                                value = userEmail,
                                onValueChange = { userEmail = it },
                                label = { Text("Your Email") },
                                leadingIcon = { Icon(Icons.Default.Email, "Email") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .testTag("email_input")
                            )

                            // Select City Row
                            Text(
                                text = "Select Event Center City",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepViolet,
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .padding(bottom = 6.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                cities.take(3).forEach { city ->
                                    FilterChip(
                                        selected = selectedCity == city,
                                        onClick = { selectedCity = city },
                                        label = { Text(city) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepViolet,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Select Language Row
                            Text(
                                text = "Preferred Notification Language",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepViolet,
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .padding(bottom = 6.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                languages.take(3).forEach { l ->
                                    FilterChip(
                                        selected = selectedLang == l,
                                        onClick = { selectedLang = l },
                                        label = { Text(l) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = WarmOrange,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val finalName = userName.ifEmpty { 
                                        when(selectedRole) {
                                            com.example.data.UserRole.CLIENT -> "Siddharth Nair"
                                            com.example.data.UserRole.VENDOR -> "Grand Malabar Catering"
                                            com.example.data.UserRole.ADMIN -> "System Administrator"
                                        }
                                    }
                                    val finalEmail = userEmail.ifEmpty { 
                                        when(selectedRole) {
                                            com.example.data.UserRole.CLIENT -> "siddharth.nair@gmail.com"
                                            com.example.data.UserRole.VENDOR -> "vendor@malabar.app"
                                            com.example.data.UserRole.ADMIN -> "admin@eventflow.app"
                                        }
                                    }
                                    viewModel.submitOnboarding(finalName, finalEmail, selectedCity, selectedLang, selectedRole)
                                    onLoginSuccess()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("complete_profile_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepViolet)
                            ) {
                                Text("Complete Setup & Plan!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simple state flow helper functions
private fun <T> mutableStateFlowOf(value: T): MutableState<T> = mutableStateOf(value)
