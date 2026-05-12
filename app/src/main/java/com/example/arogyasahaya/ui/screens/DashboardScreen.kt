package com.example.arogyasahaya.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.example.arogyasahaya.R
import com.example.arogyasahaya.ui.Screen
import com.example.arogyasahaya.ui.viewmodel.HealthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: HealthViewModel = viewModel()) {
    val profile by viewModel.profile.collectAsState()
    
    Scaffold(
        containerColor = Color(0xFFF1F8E9),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Arogya Sahaya",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF2E7D32)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        val dashboardItems = listOf(
            DashboardItem("Pill Reminder", Icons.Default.MedicalServices, Screen.PillReminder.route),
            DashboardItem("Health Camps", Icons.Default.CalendarMonth, Screen.Asha.route),
            DashboardItem("Vital Log", Icons.Default.Favorite, Screen.Vitals.route),
            DashboardItem("Emergency", Icons.Default.Emergency, Screen.Emergency.route),
            DashboardItem("AI Scan", Icons.Default.DocumentScanner, Screen.ScanPrescription.route),
            DashboardItem("Profile", Icons.Default.Person, Screen.Profile.route)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.arogya_sahaya_app_logo),
                                contentDescription = "App Logo",
                                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (profile != null) "Namaste, ${profile?.name}" else "Namaste",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B5E20)
                                )
                                profile?.let {
                                    Text(
                                        text = "${it.age} yrs | ${it.gender} | ${it.bloodGroup}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.DarkGray
                                    )
                                    if (it.healthProblems.isNotEmpty()) {
                                        Text(
                                            text = "Note: ${it.healthProblems}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray,
                                            maxLines = 1
                                        )
                                    }
                                } ?: Text(
                                    text = "Complete your profile",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Red,
                                    modifier = Modifier.clickable { navController.navigate(Screen.Profile.route) }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Main Menu",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.align(Alignment.Start).padding(start = 8.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            itemsIndexed(dashboardItems) { index, item ->
                val smoothGradients = listOf(
                    listOf(Color(0xFFB2DFDB), Color(0xFF80CBC4)), // Smooth Mint Aqua
                    listOf(Color(0xFFFFF9C4), Color(0xFFFFF176)), // Smooth Sunny Amber
                    listOf(Color(0xFFFFCCBC), Color(0xFFFFAB91)), // Smooth Coral Blush
                    listOf(Color(0xFFE1F5FE), Color(0xFF81D4FA)), // Smooth Azure Mist
                    listOf(Color(0xFFF1F8E9), Color(0xFFC5E1A5)), // Smooth Spring Lime
                    listOf(Color(0xFFF3E5F5), Color(0xFFCE93D8))  // Smooth Orchid Petal
                )
                val gradient = smoothGradients[index % smoothGradients.size]
                DashboardCard(item, gradient) {
                    navController.navigate(item.route)
                }
            }
        }
    }
}

@Composable
fun DashboardCard(item: DashboardItem, gradientColors: List<Color>, onClick: () -> Unit) {
    // 3D Animation state
    val infiniteTransition = rememberInfiniteTransition(label = "3d_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f) // Slightly taller for better text fitting
            .graphicsLayer {
                rotationX = rotation
                rotationY = rotation / 2
                cameraDistance = 12f * density
            }
            .semantics { role = Role.Button }
            .clickable(
                onClickLabel = "Open ${item.title}",
                onClick = onClick
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    modifier = Modifier.size(56.dp),
                    tint = Color(0xFF1B5E20)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = Color.Black,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

data class DashboardItem(val title: String, val icon: ImageVector, val route: String)
