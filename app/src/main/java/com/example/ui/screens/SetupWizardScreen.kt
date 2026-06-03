package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import com.example.data.EventType
import com.example.ui.EventFlowViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.WarmOrange
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupWizardScreen(
    viewModel: EventFlowViewModel,
    onPlanGenerated: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var selectedType by remember { mutableStateOf(EventType.WEDDING) }
    var eventDate by remember { mutableStateOf("2026-11-20") }
    var guestCount by remember { mutableStateOf(200f) }
    var budgetAmount by remember { mutableStateOf(800000f) } // Default 8 Lakhs
    var selectedCity by remember { mutableStateOf(uiState.user.city.ifEmpty { "Bengaluru" }) }
    var coPlannersCount by remember { mutableStateOf(2) }

    val formattedBudget = remember(budgetAmount) {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        format.maximumFractionDigits = 0
        format.format(budgetAmount.toDouble())
    }

    if (uiState.isLoadingAiPlan) {
        // Glowing futuristic Gemini AI Planning Screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepViolet),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Gemini Spark",
                    tint = AccentGold,
                    modifier = Modifier.size(100.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "EventFlow AI Engine",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    color = AccentGold,
                    trackColor = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Synthesizing custom checklist for traditional ${selectedType.displayName}...\nFormulating budget ledgers dynamically using Gemini 3.5...\nSearching verified regional Priests and Caterers around $selectedCity...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }
        }

        // Auto trigger navigate when load is complete
        LaunchedEffect(uiState.isLoadingAiPlan) {
            // Once load becomes false after being true, we are done!
            if (!uiState.isLoadingAiPlan && uiState.events.size > 1) {
                onPlanGenerated()
            }
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Event Setup Wizard",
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
                    .padding(24.dp)
            ) {
                // Header description
                Text(
                    text = "Design a Traditional Celebration",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = DeepViolet
                )
                Text(
                    text = "Input celebration variables. Our custom AI planner compiles itemized vendor allocations instantly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                // 1. Selector Event Type
                Text(
                    text = "1. Event Type",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                EventType.values().forEach { type ->
                    val isSelected = selectedType == type
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { selectedType = type }
                            .testTag("event_type_${type.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) DeepViolet.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) DeepViolet else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = type.emoji,
                                fontSize = 24.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = type.displayName,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) DeepViolet else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when (type) {
                                        EventType.WEDDING -> "Pre-wedding Sangeet, Muhurtham rituals, and luxury catering"
                                        EventType.HOUSEWARMING -> "Vedic milk boiling pooja and plantain leaf lunch"
                                        EventType.BIRTHDAY -> "Fun themed party, balloons, custom cakes, and photographers"
                                        EventType.BABY_SHOWER -> "Chamber instrumental music, traditional dresses, and sweets"
                                        EventType.CORPORATE -> "Special team annual meets, conferences, GST invoice generation"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, "Selected", tint = DeepViolet)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 2. Select Date & City
                Text(
                    text = "2. Date & Destination City",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = eventDate,
                        onValueChange = { eventDate = it },
                        label = { Text("Event Date (YYYY-MM-DD)") },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, "Date") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("event_date_input")
                    )

                    OutlinedTextField(
                        value = selectedCity,
                        onValueChange = { selectedCity = it },
                        label = { Text("City") },
                        leadingIcon = { Icon(Icons.Default.Place, "City") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("event_city_input")
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Guest size slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3. Expected Guests",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Badge(containerColor = WarmOrange, contentColor = Color.White) {
                        Text("${guestCount.toInt()} Guests", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Slider(
                    value = guestCount,
                    onValueChange = { guestCount = it },
                    valueRange = 20f..1000f,
                    steps = 98,
                    colors = SliderDefaults.colors(
                        thumbColor = WarmOrange,
                        activeTrackColor = WarmOrange
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guest_slider")
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Budget Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "4. Celebration Budget Limit",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Badge(containerColor = DeepViolet, contentColor = Color.White) {
                        Text(formattedBudget, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Slider(
                    value = budgetAmount,
                    onValueChange = { budgetAmount = it },
                    valueRange = 50000f..5000000f,
                    steps = 99,
                    colors = SliderDefaults.colors(
                        thumbColor = DeepViolet,
                        activeTrackColor = DeepViolet
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("₹50 K", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹15 Lakhs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹50 Lakhs+", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 5. Co-planners count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "5. Collaboration Group",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Sync items with family members in real-time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { if (coPlannersCount > 0) coPlannersCount-- },
                            modifier = Modifier.background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Remove, "Less")
                        }
                        Text(
                            "$coPlannersCount",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(20.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = { coPlannersCount++ },
                            modifier = Modifier.background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Add, "More")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                // Submit Trigger
                Button(
                    onClick = {
                        viewModel.createNewEvent(
                            selectedType,
                            eventDate,
                            guestCount.toInt(),
                            budgetAmount.toDouble(),
                            selectedCity
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_plan_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
                ) {
                    Icon(Icons.Default.AutoAwesome, "AI icon", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Plan with Gemini AI", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
