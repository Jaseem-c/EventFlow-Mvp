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
import androidx.compose.foundation.text.KeyboardOptions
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
    var selectedCategoryTab by remember { mutableStateOf("All") }
    var showAdditionalDialog by remember { mutableStateOf(false) }

    // Custom Task State Form
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskCategory by remember { mutableStateOf("Venue") }
    var newTaskDays by remember { mutableStateOf("60") }
    var newTaskCost by remember { mutableStateOf("10000") }

    val categories = listOf("All", "Catering", "Photography", "Decor", "Venue", "Priest", "Transport", "Clothing", "Jewellery")

    val filteredTasks = remember(uiState.tasks, selectedCategoryTab) {
        if (selectedCategoryTab == "All") {
            uiState.tasks
        } else {
            uiState.tasks.filter { it.category.equals(selectedCategoryTab, ignoreCase = true) }
        }
    }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "AI Task Checklist",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    IconButton(onClick = { showAdditionalDialog = true }) {
                        Icon(Icons.Default.Add, "Add Task", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdditionalDialog = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Default.Add, "Add task icon")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Screen explanation
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DeepViolet.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, "Spark", tint = DeepViolet)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Real-time task synchronization across invited co-planners (such as spouses or wedding coordinators). Tasks marked with a spark are generated by Gemini models.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Category Tab horizontal scroll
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

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable list
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PlaylistAddCheck, "Empty checklist", tint = Color.LightGray, modifier = Modifier.size(72.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No tasks listed in '$selectedCategoryTab'",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleTaskCompleted(task.id) }
                                .testTag("task_item_${task.id}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (task.isCompleted) 1.dp else 1.5.dp,
                                color = if (task.isCompleted) MaterialTheme.colorScheme.outlineVariant else DeepViolet.copy(alpha = 0.3f)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = task.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompleted(task.id) },
                                    colors = CheckboxDefaults.colors(checkedColor = DeepViolet)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                            ),
                                            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                        )

                                        if (task.isAiGenerated) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = "AI Generated",
                                                tint = AccentGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(task.category, fontSize = 10.sp) },
                                            modifier = Modifier.height(20.dp)
                                        )

                                        Text(
                                            text = "${task.daysRemaining} days remaining",
                                            fontSize = 11.sp,
                                            color = if (task.daysRemaining <= 30 && !task.isCompleted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )

                                        if (task.costEstimate > 0) {
                                            Text(
                                                text = "• Est: ${format.format(task.costEstimate)}",
                                                fontSize = 11.sp,
                                                color = DeepViolet,
                                                fontWeight = FontWeight.Bold
                                            )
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

    // Modal dialog to add custom tasks
    if (showAdditionalDialog) {
        AlertDialog(
            onDismissRequest = { showAdditionalDialog = false },
            title = { Text("Add Custom Task", fontWeight = FontWeight.Bold, color = DeepViolet) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task Description") },
                        modifier = Modifier.fillMaxWidth().testTag("custom_task_title")
                    )

                    // Category dropdown select simulation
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
                            showAdditionalDialog = false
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
                TextButton(onClick = { showAdditionalDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}
