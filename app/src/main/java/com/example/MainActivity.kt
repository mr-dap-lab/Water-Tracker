package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.WaterLog
import com.example.data.WaterReminder
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                WaterTrackerApp()
            }
        }
    }
}

data class ServingSize(val label: String, val amountMl: Int, val iconEmoji: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterTrackerApp() {
    val context = LocalContext.current
    val viewModel: WaterViewModel = viewModel()

    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val dailyGoalMl by viewModel.dailyGoalMl.collectAsStateWithLifecycle()
    val logs by viewModel.selectedDateLogs.collectAsStateWithLifecycle()
    val totalMl by viewModel.selectedDateTotalMl.collectAsStateWithLifecycle()
    val reminders by viewModel.allReminders.collectAsStateWithLifecycle()
    val historySummaries by viewModel.past7DaysLogs.collectAsStateWithLifecycle()

    var showEditGoalDialog by remember { mutableStateOf(false) }
    var showAddReminderDialog by remember { mutableStateOf(false) }

    // Navigation and status bar paddings
    val surfaceColor = MaterialTheme.colorScheme.surface
    val progressRatio = if (dailyGoalMl > 0) totalMl.toFloat() / dailyGoalMl else 0f

    // Check for notifications permission under API 33+
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "Notifications enabled! Reminders loaded.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permission denied. Alarms won't show popups.", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AquaBalance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = if (selectedDate == viewModel.todayDateString) "Today" else {
                                val inputSdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                val outputSdf = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
                                try {
                                    val dateObj = inputSdf.parse(selectedDate)
                                    dateObj?.let { outputSdf.format(it) } ?: selectedDate
                                } catch (e: Exception) {
                                    selectedDate
                                }
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // 1. STATS HERO PANEL
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        WaterGlassAnimation(
                            percent = progressRatio,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$totalMl",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = " / $dailyGoalMl ml",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        Text(
                            text = if (progressRatio >= 1f) "Splendid! Daily goal achieved! 🎉" else "Stay hydrated throughout the day!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (progressRatio >= 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { showEditGoalDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("edit_goal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goal",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Set Custom Goal", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // 2. QUICK ADD LIQUIDS ROW
            item {
                Column {
                    Text(
                        text = "Quick Drink",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                    )

                    val servings = listOf(
                        ServingSize("Cup", 150, "🍵"),
                        ServingSize("Glass", 250, "🥛"),
                        ServingSize("Bottle", 330, "💧"),
                        ServingSize("Flask", 500, "🧊")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        servings.forEach { serving ->
                            Card(
                                onClick = {
                                    viewModel.addWaterLog(serving.amountMl)
                                    Toast.makeText(context, "Added ${serving.amountMl}ml!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_water_${serving.amountMl}_button")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                ) {
                                    Text(serving.iconEmoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = serving.label,
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                    Text(
                                        text = "+${serving.amountMl}ml",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. LOGS CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Drink Records",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        if (logs.isEmpty()) {
                            Text(
                                text = "No drinks recorded for this day yet. Fill your glass!",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            logs.take(5).forEach { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("💧", fontSize = 18.sp, modifier = Modifier.padding(end = 8.dp))
                                        Column {
                                            Text(
                                                text = "${log.amountMl} ml",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                            )
                                            val hourSdf = SimpleDateFormat("h:mm a", Locale.getDefault())
                                            Text(
                                                text = hourSdf.format(Date(log.timestamp)),
                                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteWaterLog(log.id) },
                                        modifier = Modifier.testTag("delete_log_${log.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Record",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                            if (logs.size > 5) {
                                Text(
                                    text = "and ${logs.size - 5} more entries today",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Light
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. REMINDERS & NOTIFICATIONS ALARMS CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hydration Reminders ⏰",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            IconButton(
                                onClick = { showAddReminderDialog = true },
                                modifier = Modifier.testTag("add_reminder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Reminder",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Informative Permission status notice
                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                                onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Warning",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Alarms disabled! Tap to grant notification permission.",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (reminders.isEmpty()) {
                            Text(
                                text = "No active reminders. Add one to get alerted to drink water!",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            reminders.forEach { reminder ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Reminder Alert",
                                            tint = if (reminder.isEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        val displayHour = if (reminder.hour == 0 || reminder.hour == 12) 12 else reminder.hour % 12
                                        val amPm = if (reminder.hour < 12) "AM" else "PM"
                                        Text(
                                            text = String.format("%02d:%02d %s", displayHour, reminder.minute, amPm),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (reminder.isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = reminder.isEnabled,
                                            onCheckedChange = { viewModel.toggleReminder(reminder) },
                                            modifier = Modifier
                                                .testTag("reminder_switch_${reminder.id}")
                                                .scale(0.85f)
                                        )
                                        IconButton(
                                            onClick = { viewModel.deleteReminder(reminder) },
                                            modifier = Modifier.testTag("delete_reminder_${reminder.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Reminder",
                                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. HISTORIC WEEK GRAPH CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Last 7 Days (Tap to view details)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            historySummaries.forEach { summary ->
                                val isSelected = summary.dateString == selectedDate
                                val heightPct = if (dailyGoalMl > 0) {
                                    (summary.totalMl.toFloat() / dailyGoalMl).coerceIn(0f, 1f)
                                } else 0f

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { viewModel.selectDate(summary.dateString) }
                                        .testTag("history_bar_${summary.dateString}")
                                ) {
                                    // Numeric label above the bar
                                    Text(
                                        text = if (summary.totalMl > 0) "${summary.totalMl}" else "-",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )

                                    // Bar container
                                    Box(
                                        modifier = Modifier
                                            .width(22.dp)
                                            .weight(1f)
                                            .background(
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                            ),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        // Colored Progress fill
                                        if (heightPct > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(heightPct)
                                                    .background(
                                                        brush = Brush.verticalGradient(
                                                            colors = if (isSelected) {
                                                                listOf(
                                                                    MaterialTheme.colorScheme.secondary,
                                                                    MaterialTheme.colorScheme.primary
                                                                )
                                                            } else {
                                                                listOf(
                                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                                                    MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                        ),
                                                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                                    )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Day Name text label
                                    Text(
                                        text = summary.dayName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Goal customizer Dialog element
    if (showEditGoalDialog) {
        EditGoalDialog(
            currentGoal = dailyGoalMl,
            onDismiss = { showEditGoalDialog = false },
            onSave = { newGoal ->
                viewModel.updateDailyGoal(newGoal)
                Toast.makeText(context, "Goal updated to ${newGoal}ml!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Add reminder modal Dialog element
    if (showAddReminderDialog) {
        AddReminderDialog(
            onDismiss = { showAddReminderDialog = false },
            onSave = { h, m ->
                viewModel.addReminder(h, m)
                Toast.makeText(context, "Reminder added!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun WaterGlassAnimation(
    percent: Float,
    modifier: Modifier = Modifier
) {
    val animatedPercent by animateFloatAsState(
        targetValue = percent.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "WaterLevelAnim"
    )

    Box(
        modifier = modifier
            .size(170.dp, 210.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Outline Path of the geometric cup container
            val glassOutlinePath = Path().apply {
                moveTo(width * 0.18f, height * 0.05f)
                lineTo(width * 0.24f, height * 0.90f)
                quadraticTo(width * 0.26f, height * 0.97f, width * 0.36f, height * 0.97f)
                lineTo(width * 0.64f, height * 0.97f)
                quadraticTo(width * 0.74f, height * 0.97f, width * 0.76f, height * 0.90f)
                lineTo(width * 0.82f, height * 0.05f)
            }

            // Draw the glassy outer border shadow rim
            drawPath(
                path = glassOutlinePath,
                color = Color(0xFFB0BEC5).copy(alpha = 0.5f),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )

            // Dynamic water masking
            clipPath(glassOutlinePath) {
                // Glass clear interior gradient
                drawPath(
                    path = glassOutlinePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x050288D1),
                            Color(0x1A0288D1)
                        )
                    )
                )

                val fillHeight = (height * 0.90f) * animatedPercent
                val waterLevelY = (height * 0.92f) - fillHeight

                // Draw water body with soft linear gradient
                if (animatedPercent > 0.01f) {
                    val waterPath = Path().apply {
                        moveTo(0f, height)
                        lineTo(width, height)
                        lineTo(width, waterLevelY)
                        // A neat slight curve/tilt representing natural liquid surface
                        quadraticTo(width * 0.5f, waterLevelY - 4.dp.toPx(), 0f, waterLevelY)
                        close()
                    }

                    drawPath(
                        path = waterPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF00E5FF).copy(alpha = 0.80f), // glowing neon blue-teal top
                                Color(0xFF0288D1).copy(alpha = 0.95f)  // solid deep ocean core
                            )
                        )
                    )

                    // Draw clean bubble reflections inside the water
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = 4.dp.toPx(),
                        center = Offset(width * 0.38f, waterLevelY + 16.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.3f),
                        radius = 6.dp.toPx(),
                        center = Offset(width * 0.65f, waterLevelY + 30.dp.toPx())
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f),
                        radius = 3.dp.toPx(),
                        center = Offset(width * 0.50f, waterLevelY + 54.dp.toPx())
                    )
                }
            }

            // Draw top glossy glass rim
            drawOval(
                color = Color(0xFFCFD8DC).copy(alpha = 0.8f),
                topLeft = Offset(width * 0.18f, height * 0.02f),
                size = Size(width * 0.64f, 12.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Animated overlay glass percentage reading text
        Text(
            text = "${(percent * 100).toInt()}%",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                fontSize = 32.sp
            ),
            color = if (percent > 0.45f) Color.White else MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun EditGoalDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var goalStr by remember { mutableStateOf(currentGoal.toString()) }
    var isValid by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Customize Daily Goal 🎯",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(
                    "Set your daily hydration goal (in ml):",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = goalStr,
                    onValueChange = { newValue ->
                        goalStr = newValue.filter { it.isDigit() }
                        isValid = (goalStr.toIntOrNull() ?: 0) in 250..10000
                    },
                    label = { Text("Daily Goal (ml)") },
                    placeholder = { Text("e.g. 2000") },
                    isError = !isValid,
                    supportingText = {
                        if (!isValid) {
                            Text("Please enter a valid amount between 250ml and 10,000ml.", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val goal = goalStr.toIntOrNull()
                    if (goal != null && isValid) {
                        onSave(goal)
                        onDismiss()
                    }
                },
                enabled = isValid
            ) {
                Text("Save", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.bodyLarge)
            }
        }
    )
}

@Composable
fun AddReminderDialog(
    onDismiss: () -> Unit,
    onSave: (hour: Int, minute: Int) -> Unit
) {
    var hour by remember { mutableStateOf(8) }
    var minute by remember { mutableStateOf(0) }
    var isPm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Set Reminder Time ⏰",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Hour picker Column
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { hour = if (hour == 12) 1 else hour + 1 }) {
                            Text("▲", style = MaterialTheme.typography.titleMedium)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = String.format("%02d", hour),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(onClick = { hour = if (hour == 1) 12 else hour - 1 }) {
                            Text("▼", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Text(
                        ":",
                        style = MaterialTheme.typography.displayMedium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Minute picker Column
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(onClick = { minute = (minute + 5) % 60 }) {
                            Text("▲", style = MaterialTheme.typography.titleMedium)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = String.format("%02d", minute),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        IconButton(onClick = { minute = if (minute == 0) 55 else (minute - 5) % 60 }) {
                            Text("▼", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // AM/PM selector
                    Column {
                        Button(
                            onClick = { isPm = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isPm) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!isPm) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Text("AM", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { isPm = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPm) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isPm) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("PM", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val finalHour = when {
                        isPm && hour < 12 -> hour + 12
                        !isPm && hour == 12 -> 0
                        else -> hour
                    }
                    onSave(finalHour, minute)
                    onDismiss()
                }
            ) {
                Text("Save", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.bodyLarge)
            }
        }
    )
}
