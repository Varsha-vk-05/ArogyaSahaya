package com.example.arogyasahaya.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.example.arogyasahaya.R
import com.example.arogyasahaya.ui.Screen
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: HealthViewModel = viewModel()) {
    val profileState by viewModel.profile.collectAsState()
    val scrollState = rememberScrollState()

    // Initialize state with profile data if it exists
    var name by remember(profileState) { mutableStateOf(profileState?.name ?: "") }
    var age by remember(profileState) { mutableStateOf(profileState?.age ?: "") }
    var gender by remember(profileState) { mutableStateOf(profileState?.gender ?: "Male") }
    var bloodGroup by remember(profileState) { mutableStateOf(profileState?.bloodGroup ?: "O+") }
    var healthProblems by remember(profileState) { mutableStateOf(profileState?.healthProblems ?: "") }
    var emergencyContact by remember(profileState) { mutableStateOf(profileState?.emergencyContact ?: "") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var healthProblemsError by remember { mutableStateOf<String?>(null) }
    var emergencyContactError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Profile?", fontWeight = FontWeight.Bold) },
            text = { Text("This will permanently remove your medical data from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteProfile()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) {
                    Text("DELETE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    fun validate(): Boolean {
        var isValid = true
        if (name.isBlank()) {
            nameError = "Please enter your name"
            isValid = false
        } else {
            nameError = null
        }

        val ageInt = age.toIntOrNull()
        if (age.isBlank()) {
            ageError = "Please enter your age"
            isValid = false
        } else if (ageInt == null || ageInt !in 1..120) {
            ageError = "Enter a valid age (1-120)"
            isValid = false
        } else {
            ageError = null
        }

        if (healthProblems.isBlank()) {
            healthProblemsError = "Please list any health conditions"
            isValid = false
        } else {
            healthProblemsError = null
        }

        if (emergencyContact.isBlank()) {
            emergencyContactError = "Emergency contact is required"
            isValid = false
        } else if (emergencyContact.length < 10) {
            emergencyContactError = "Enter a valid phone number"
            isValid = false
        } else {
            emergencyContactError = null
        }

        return isValid
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "MY MEDICAL PROFILE",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                },
                navigationIcon = {
                    if (profileState != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color(0xFF2E7D32))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF1F8E9),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arogya_sahaya_app_logo),
                    contentDescription = "Profile Photo",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Fit
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (profileState == null) "Welcome to Arogya Sahaya" else "Medical Details",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1B5E20)
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Form Fields
            ProfileInputField(
                label = "Full Name",
                value = name,
                onValueChange = { name = it; nameError = null },
                error = nameError,
                icon = Icons.Default.Person,
                placeholder = "e.g. Ramesh Kumar"
            )

            ProfileInputField(
                label = "Age",
                value = age,
                onValueChange = { if (it.length <= 3) age = it; ageError = null },
                error = ageError,
                icon = Icons.Default.Cake,
                placeholder = "Your age",
                keyboardType = KeyboardType.Number
            )

            // Gender Selection
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Text("Gender", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                        val selected = gender == g
                        FilterChip(
                            selected = selected,
                            onClick = { gender = g },
                            label = { Text(g, fontSize = 16.sp) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF2E7D32),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Blood Group Selection
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Text("Blood Group", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
                val groups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEach { bg ->
                        val selected = bloodGroup == bg
                        FilterChip(
                            selected = selected,
                            onClick = { bloodGroup = bg },
                            label = { Text(bg) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.Red,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            ProfileInputField(
                label = "Health History / Problems",
                value = healthProblems,
                onValueChange = { healthProblems = it; healthProblemsError = null },
                error = healthProblemsError,
                icon = Icons.Default.HistoryEdu,
                placeholder = "e.g. Diabetes, BP, Heart issues",
                singleLine = false
            )

            ProfileInputField(
                label = "Emergency Number (Family)",
                value = emergencyContact,
                onValueChange = { if (it.length <= 15) emergencyContact = it; emergencyContactError = null },
                error = emergencyContactError,
                icon = Icons.Default.Phone,
                placeholder = "Family member's phone",
                keyboardType = KeyboardType.Phone
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (validate()) {
                        viewModel.saveProfile(name, age, gender, bloodGroup, healthProblems, emergencyContact)
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Profile.route) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Text(
                    text = if (profileState == null) "SAVE & CONTINUE" else "UPDATE PROFILE",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (profileState != null) {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        isSyncing = true
                        viewModel.syncProfileToCloud(
                            onSuccess = {
                                isSyncing = false
                                scope.launch {
                                    snackbarHostState.showSnackbar("Profile synced to cloud successfully!")
                                }
                            },
                            onError = { error ->
                                isSyncing = false
                                scope.launch {
                                    snackbarHostState.showSnackbar("Sync failed: $error")
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1976D2), // Blue for sync
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.large,
                    enabled = !isSyncing
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Outlined.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SYNC TO CLOUD",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (name.isBlank()) {
                            scope.launch { snackbarHostState.showSnackbar("Please enter a name to restore data for.") }
                            return@Button
                        }
                        isRestoring = true
                        viewModel.restoreDataFromCloud(name) { success ->
                            isRestoring = false
                            scope.launch {
                                if (success) {
                                    snackbarHostState.showSnackbar("Data restored for $name!")
                                } else {
                                    snackbarHostState.showSnackbar("No data found for $name.")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF673AB7), // Purple for restore
                        contentColor = Color.White
                    ),
                    shape = MaterialTheme.shapes.large,
                    enabled = !isRestoring
                ) {
                    if (isRestoring) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RESTORE FROM CLOUD",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    shape = MaterialTheme.shapes.large,
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color.Red)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DELETE PROFILE",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun ProfileInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    icon: ImageVector,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B5E20),
            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
        )
        
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            leadingIcon = { Icon(icon, contentDescription = null, tint = Color(0xFF2E7D32)) },
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF2E7D32)
            ),
            supportingText = {
                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}
