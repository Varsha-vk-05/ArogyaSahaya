package com.example.arogyasahaya.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(navController: NavController, viewModel: HealthViewModel = viewModel()) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    
    val permissions = arrayOf(
        Manifest.permission.CALL_PHONE,
        Manifest.permission.SEND_SMS
    )

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        val allGranted = permissionsMap.values.all { it }
        if (allGranted) {
            // Permissions granted, the user can press SOS again to trigger
        }
    }

    fun triggerEmergency() {
        val contact = profile?.emergencyContact
        if (contact.isNullOrBlank()) {
            return
        }

        val hasCallPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        val hasSmsPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

        if (hasCallPermission && hasSmsPermission) {
            // Send SMS
            try {
                val smsManager: SmsManager? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getDefault()
                }
                
                val message = "🚨 EMERGENCY ALERT: I need help! My name is ${profile?.name ?: "User"}. This is an automated message from ArogyaSahaya."
                smsManager?.sendTextMessage(contact, null, message, null, null)
                Toast.makeText(context, "Emergency SMS Sent to $contact", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to send SMS: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }

            // Make Call
            try {
                val intent = Intent(Intent.ACTION_CALL).apply {
                    data = Uri.parse("tel:$contact")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to place call", Toast.LENGTH_SHORT).show()
            }
        } else {
            launcher.launch(permissions)
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Emergency SOS", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium) },
            text = { 
                val contactText = if (profile?.emergencyContact.isNullOrBlank()) 
                    "No emergency contact set in profile!" 
                else 
                    "This will call ${profile?.emergencyContact} and send an emergency SMS immediately."
                Text(contactText, style = MaterialTheme.typography.titleLarge) 
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showDialog = false
                        triggerEmergency()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    enabled = !profile?.emergencyContact.isNullOrBlank()
                ) {
                    Text("YES, SEND HELP", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDialog = false }) {
                    Text("CANCEL", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleLarge)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Emergency 🚨", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(56.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(40.dp), tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Red,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // BIG RED SOS BUTTON
            Surface(
                onClick = { showDialog = true },
                modifier = Modifier
                    .size(280.dp)
                    .semantics { role = Role.Button },
                shape = CircleShape,
                color = Color.Red,
                shadowElevation = 12.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "SOS",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Press in emergency",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.error
            )
            
            if (profile?.emergencyContact.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Please set emergency contact in Profile",
                    color = Color.Red,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
