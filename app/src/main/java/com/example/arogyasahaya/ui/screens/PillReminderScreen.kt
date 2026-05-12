package com.example.arogyasahaya.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.arogyasahaya.data.local.Medicine
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PillReminderScreen(navController: NavController, viewModel: HealthViewModel = viewModel()) {
    val context = LocalContext.current
    val medicines by viewModel.allMedicines.collectAsState()
    
    // Permission launcher for Android 13+ notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var medicineName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    
    var morning by remember { mutableStateOf(false) }
    var morningTime by remember { mutableStateOf("08:00") }
    
    var afternoon by remember { mutableStateOf(false) }
    var afternoonTime by remember { mutableStateOf("13:00") }
    
    var night by remember { mutableStateOf(false) }
    var nightTime by remember { mutableStateOf("20:00") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showTimePicker(initialTime: String, onTimeSelected: (String) -> Unit) {
        val parts = initialTime.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        
        android.app.TimePickerDialog(
            context,
            { _, h, m -> onTimeSelected(String.format("%02d:%02d", h, m)) },
            hour,
            minute,
            true
        ).show()
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Pill Reminder", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium, color = Color.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(56.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(40.dp), tint = Color.Black)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                "Add New Medicine", 
                style = MaterialTheme.typography.headlineSmall, 
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = medicineName,
                onValueChange = { medicineName = it },
                label = { Text("Medicine Name", fontWeight = FontWeight.Bold, color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineSmall.copy(color = Color.Black),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color(0xFF001F3F),
                    unfocusedBorderColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage (e.g. 1 pill)", fontWeight = FontWeight.Bold, color = Color.Black) },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.headlineSmall.copy(color = Color.Black),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedBorderColor = Color(0xFF001F3F),
                    unfocusedBorderColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Select Times:", 
                style = MaterialTheme.typography.titleLarge, 
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            Column {
                ReminderTimeRow("Morning", morning, morningTime, onCheckedChange = { morning = it }, onTimeClick = { showTimePicker(morningTime) { morningTime = it } })
                ReminderTimeRow("Afternoon", afternoon, afternoonTime, onCheckedChange = { afternoon = it }, onTimeClick = { showTimePicker(afternoonTime) { afternoonTime = it } })
                ReminderTimeRow("Night", night, nightTime, onCheckedChange = { night = it }, onTimeClick = { showTimePicker(nightTime) { nightTime = it } })
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (medicineName.isNotBlank() && dosage.isNotBlank()) {
                        viewModel.addMedicine(
                            medicineName, 
                            dosage, 
                            morning, if (morning) morningTime else null,
                            afternoon, if (afternoon) afternoonTime else null,
                            night, if (night) nightTime else null
                        )
                        medicineName = ""
                        dosage = ""
                        morning = false
                        afternoon = false
                        night = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Reminder Added ✅")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF001F3F),
                    contentColor = Color.White
                )
            ) {
                Text("ADD REMINDER", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(thickness = 2.dp, color = Color.Black)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Your Medicines:", 
                fontWeight = FontWeight.Black, 
                style = MaterialTheme.typography.headlineSmall,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            if (medicines.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No reminders yet", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF444444))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(medicines) { medicine ->
                        MedicineCard(medicine, onDelete = { viewModel.deleteMedicine(medicine) })
                    }
                }
            }
        }
    }
}

@Composable
fun MedicineCard(medicine: Medicine, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = Color.Black
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black)
    ) {
        ListItem(
            headlineContent = { Text(medicine.name, fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineSmall, color = Color.Black) },
            supportingContent = {
                Column {
                    val times = mutableListOf<String>()
                    if (medicine.morning) times.add("Morning (${medicine.morningTime})")
                    if (medicine.afternoon) times.add("Afternoon (${medicine.afternoonTime})")
                    if (medicine.night) times.add("Night (${medicine.nightTime})")
                    val timeString = if (times.isEmpty()) "No time selected" else times.joinToString(", ")
                    Text("${medicine.dosage}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                    Text(timeString, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF555555))
                }
            },
            trailingContent = {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete ${medicine.name} reminder",
                        tint = Color(0xFFB00020),
                        modifier = Modifier.size(32.dp)
                    )
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
}

@Composable
fun ReminderTimeRow(label: String, checked: Boolean, time: String, onCheckedChange: (Boolean) -> Unit, onTimeClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clickable(
                    role = Role.Checkbox,
                    onClick = { onCheckedChange(!checked) }
                )
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.scale(1.2f),
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFF001F3F),
                    uncheckedColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        
        if (checked) {
            Surface(
                onClick = onTimeClick,
                shape = MaterialTheme.shapes.medium,
                color = Color(0xFF001F3F).copy(alpha = 0.1f),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = time,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF001F3F)
                )
            }
        }
    }
}

@Composable
fun ReminderCheckbox(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(
                role = Role.Checkbox,
                onClickLabel = "Toggle $label reminder",
                onClick = { onCheckedChange(!checked) }
            )
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.scale(1.5f),
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF001F3F),
                uncheckedColor = Color.Black
            )
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}
