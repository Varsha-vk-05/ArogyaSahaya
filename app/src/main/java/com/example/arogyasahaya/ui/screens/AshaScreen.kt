package com.example.arogyasahaya.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AshaScreen(navController: NavController) {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    
    val allCamps = listOf(
        // 2024 - Seasonal Coverage
        HealthCamp("Eye Checkup Camp", 9, 12, 2024, "Panchayat Hall", "10:00 AM"),
        HealthCamp("Diabetes Awareness", 9, 20, 2024, "Primary School", "09:00 AM"),
        HealthCamp("TB Awareness Program", 10, 5, 2024, "Community Center", "11:00 AM"),
        HealthCamp("Maternal Health Camp", 10, 18, 2024, "PHC Center", "10:30 AM"),
        HealthCamp("Winter Flu Vaccination", 11, 10, 2024, "Govt Dispensary", "09:00 AM"),
        HealthCamp("Senior Citizen Wellness", 11, 28, 2024, "Village Library", "10:00 AM"),
        HealthCamp("General Health Checkup", 11, 15, 2024, "Panchayat Hall", "10:00 AM"),

        // 2025 - Comprehensive Year Simulation
        HealthCamp("Pulse Polio Drive", 0, 5, 2025, "Anganwadi Center", "08:00 AM"),
        HealthCamp("Blood Donation Drive", 0, 15, 2025, "District Hospital", "10:00 AM"),
        HealthCamp("Cataract Surgery Camp", 1, 10, 2025, "Civil Hospital", "09:00 AM"),
        HealthCamp("Heart Health Seminar", 1, 22, 2025, "Town Hall", "04:00 PM"),
        HealthCamp("Dental Checkup", 1, 28, 2025, "Primary School", "10:00 AM"),
        HealthCamp("Polio Drops Phase 2", 2, 2, 2025, "PHC Center", "09:00 AM"),
        HealthCamp("First Aid Workshop", 2, 12, 2025, "High School", "11:00 AM"),
        HealthCamp("Nutrition for Kids", 2, 25, 2025, "Anganwadi Center", "10:30 AM"),
        HealthCamp("World Health Day Camp", 3, 7, 2025, "Community Hall", "09:00 AM"),
        HealthCamp("Sanitation Drive", 3, 15, 2025, "Village Square", "08:00 AM"),
        HealthCamp("Malaria Awareness", 3, 28, 2025, "Panchayat Hall", "05:00 PM"),
        HealthCamp("Maternal Care Camp", 4, 12, 2025, "PHC Center", "10:30 AM"),
        HealthCamp("Vaccination Update", 4, 22, 2025, "Govt Hospital", "09:00 AM"),
        HealthCamp("Heat Stroke Prevention", 5, 5, 2025, "Bus Stand", "12:00 PM"),
        HealthCamp("International Yoga Day", 5, 21, 2025, "Public Park", "06:00 AM"),
        HealthCamp("Monsoon Safety Camp", 6, 10, 2025, "Panchayat Hall", "11:00 AM"),
        HealthCamp("Clean Water Drive", 6, 25, 2025, "Village Well Area", "10:00 AM"),
        HealthCamp("TB Screening Camp", 7, 5, 2025, "Community Center", "09:00 AM"),
        HealthCamp("Childhood Obesity Awareness", 7, 18, 2025, "School Ground", "11:00 AM"),
        HealthCamp("Anemia Screening", 8, 12, 2025, "Girls School", "10:00 AM"),
        HealthCamp("Independence Day Health Run", 8, 15, 2025, "Main Road", "07:00 AM"),
        HealthCamp("Dengue Control Program", 8, 28, 2025, "All Wards", "08:00 AM"),
        HealthCamp("Mental Health Workshop", 9, 10, 2025, "Town Hall", "11:00 AM"),
        HealthCamp("Nutrition Month Expo", 9, 22, 2025, "Anganwadi Center", "10:00 AM"),
        HealthCamp("Cancer Screening Camp", 10, 7, 2025, "District Hospital", "09:00 AM"),
        HealthCamp("Eye Checkup Phase 2", 10, 20, 2025, "Panchayat Hall", "10:00 AM"),
        HealthCamp("Diabetes Screening Camp", 11, 14, 2025, "Govt Dispensary", "09:00 AM"),
        HealthCamp("Elders Wellness Meet", 11, 25, 2025, "Village Library", "11:00 AM"),
        HealthCamp("HIV/AIDS Awareness Day", 11, 1, 2025, "Community Center", "10:00 AM"),

        // 2026 - Future Health Initiatives
        HealthCamp("New Year Pulse Polio 2026", 0, 18, 2026, "Anganwadi Center", "08:00 AM"),
        HealthCamp("Heart Health Week 2026", 1, 14, 2026, "District Hospital", "10:00 AM"),
        HealthCamp("Annual Eye Camp 2026", 3, 5, 2026, "Panchayat Hall", "10:00 AM"),
        HealthCamp("World Health Day Expo", 3, 7, 2026, "Community Hall", "09:00 AM"),
        HealthCamp("Maternal Care Workshop", 4, 10, 2026, "PHC Center", "11:00 AM"),
        HealthCamp("Yoga for Life 2026", 5, 21, 2026, "Village Ground", "06:00 AM"),
        HealthCamp("Monsoon Preparedness Drive", 6, 15, 2026, "Panchayat Hall", "10:30 AM"),
        HealthCamp("Nutrition Awareness Month", 8, 5, 2026, "Primary School", "09:00 AM"),
        HealthCamp("Mental Health Day Seminar", 9, 10, 2026, "Town Hall", "11:00 AM"),
        HealthCamp("Diabetes Screening 2026", 10, 14, 2026, "Govt Dispensary", "09:00 AM"),
        HealthCamp("Winter Blanket & Health Kit", 11, 15, 2026, "Community Center", "10:00 AM"),
        HealthCamp("Pulse Polio Drive", 0, 5, 2026, "Anganwadi Center", "08:00 AM"),
        HealthCamp("Blood Donation Drive", 0, 15, 2026, "District Hospital", "10:00 AM"),
        HealthCamp("Cataract Surgery Camp", 1, 10, 2026, "Civil Hospital", "09:00 AM"),
        HealthCamp("Heart Health Seminar", 1, 22, 2026, "Town Hall", "04:00 PM"),
        HealthCamp("Dental Checkup", 1, 28, 2026, "Primary School", "10:00 AM"),
        HealthCamp("Polio Drops Phase 2", 2, 2, 2026, "PHC Center", "09:00 AM"),
        HealthCamp("First Aid Workshop", 2, 12, 2026, "High School", "11:00 AM"),
        HealthCamp("Nutrition for Kids", 2, 25, 2026, "Anganwadi Center", "10:30 AM"),
        HealthCamp("World Health Day Camp", 3, 7, 2026, "Community Hall", "09:00 AM"),
        HealthCamp("Sanitation Drive", 3, 15, 2026, "Village Square", "08:00 AM"),
        HealthCamp("Malaria Awareness", 3, 28, 2026, "Panchayat Hall", "05:00 PM"),
        HealthCamp("Maternal Care Camp", 4, 12, 2026, "PHC Center", "10:30 AM"),
        HealthCamp("Vaccination Update", 4, 22, 2026, "Govt Hospital", "09:00 AM"),
        HealthCamp("Heat Stroke Prevention", 5, 5, 2026, "Bus Stand", "12:00 PM"),
        HealthCamp("International Yoga Day", 5, 21, 2026, "Public Park", "06:00 AM"),
        HealthCamp("Monsoon Safety Camp", 6, 10, 2026, "Panchayat Hall", "11:00 AM"),
        HealthCamp("Clean Water Drive", 6, 25, 2026, "Village Well Area", "10:00 AM"),
        HealthCamp("TB Screening Camp", 7, 5, 2026, "Community Center", "09:00 AM"),
        HealthCamp("Childhood Obesity Awareness", 7, 18, 2026, "School Ground", "11:00 AM"),
        HealthCamp("Anemia Screening", 8, 12, 2026, "Girls School", "10:00 AM"),
        HealthCamp("Independence Day Health Run", 8, 15, 2026, "Main Road", "07:00 AM"),
        HealthCamp("Dengue Control Program", 8, 28, 2026, "All Wards", "08:00 AM"),
        HealthCamp("Mental Health Workshop", 9, 10, 2026, "Town Hall", "11:00 AM"),
        HealthCamp("Nutrition Month Expo", 9, 22, 2026, "Anganwadi Center", "10:00 AM"),
        HealthCamp("Cancer Screening Camp", 10, 7, 2026, "District Hospital", "09:00 AM"),
        HealthCamp("Eye Checkup Phase 2", 10, 20, 2026, "Panchayat Hall", "10:00 AM"),
        HealthCamp("Diabetes Screening Camp", 11, 14, 2026, "Govt Dispensary", "09:00 AM"),
        HealthCamp("Elders Wellness Meet", 11, 25, 2026, "Village Library", "11:00 AM"),
        HealthCamp("HIV/AIDS Awareness Day", 11, 1, 2026, "Community Center", "10:00 AM"),

    )

    val currentMonthCamps = remember(calendar) {
        allCamps.filter { 
            it.month == calendar.get(Calendar.MONTH) && it.year == calendar.get(Calendar.YEAR)
        }.sortedBy { it.day }
    }

    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("ASHA Health Connect", fontWeight = FontWeight.Black, style = MaterialTheme.typography.headlineMedium, color = Color.Black) },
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
            // High-visibility Month/Year Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newCal = calendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, -1)
                            calendar = newCal
                        },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Previous Month",
                            modifier = Modifier.size(40.dp),
                            tint = Color.Black
                        )
                    }
                    
                    Text(
                        text = monthName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    
                    IconButton(
                        onClick = {
                            val newCal = calendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, 1)
                            calendar = newCal
                        },
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward, 
                            contentDescription = "Next Month",
                            modifier = Modifier.size(40.dp),
                            tint = Color.Black
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            CalendarGrid(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH),
                highlightedDays = currentMonthCamps.map { it.day }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = if (currentMonthCamps.isEmpty()) "No Camps This Month" else "Scheduled Camps",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(currentMonthCamps) { index, camp ->
                    val gradients = listOf(
                        listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2)), // Very Light Orange
                        listOf(Color(0xFFE1F5FE), Color(0xFFB3E5FC)), // Light Blue
                        listOf(Color(0xFFF1F8E9), Color(0xFFDCEDC8)), // Light Green
                        listOf(Color(0xFFF3E5F5), Color(0xFFE1BEE7))  // Light Purple
                    )
                    val gradient = gradients[index % gradients.size]
                    CampCard(camp, gradient)
                }
            }
        }
    }
}

data class HealthCamp(
    val title: String, 
    val month: Int, 
    val day: Int, 
    val year: Int, 
    val location: String, 
    val time: String
)

@Composable
fun CalendarGrid(year: Int, month: Int, highlightedDays: List<Int>) {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    
    val startOffset = calendar.get(Calendar.DAY_OF_WEEK) - 1 // 0 for Sunday
    val totalDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(8.dp)
    ) {
        val daysOfWeek = listOf("S", "M", "T", "W", "T", "F", "S")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            daysOfWeek.forEach { day ->
                Text(
                    text = day, 
                    fontWeight = FontWeight.Black, 
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        val rows = (totalDays + startOffset + 6) / 7
        
        for (i in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (j in 0 until 7) {
                    val currentDay = i * 7 + j - startOffset + 1
                    if (currentDay in 1..totalDays) {
                        val isHighlighted = highlightedDays.contains(currentDay)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (isHighlighted) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentDay.toString(),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isHighlighted) FontWeight.Black else FontWeight.Normal,
                                color = if (isHighlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CampCard(camp: HealthCamp, gradientColors: List<Color>) {
    val monthName = SimpleDateFormat("MMM", Locale.getDefault()).format(
        Calendar.getInstance().apply { set(Calendar.MONTH, camp.month) }.time
    )

    // 3D Animation state
    val infiniteTransition = rememberInfiniteTransition(label = "3d_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotation"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .semantics(mergeDescendants = true) { },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Box(
            modifier = Modifier
                .background(Brush.linearGradient(gradientColors))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    camp.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "$monthName ${camp.day}, ${camp.year} | ${camp.time}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    "📍 ${camp.location}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }
    }
}
