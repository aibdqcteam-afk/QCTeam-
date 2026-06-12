package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.LifeRedSoft
import com.example.ui.theme.SafeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clinical Guidelines", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tips_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Visual Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = CrimsonPrimary),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Why Donate Blood?",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "A single donation can save up to 3 lives. Red blood cells possess a shelf life of only 42 days, requiring a constant flow of voluntary donors.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 1: Blood Compatibility Grid Table (Very Professional!)
            Text(
                text = "🩸 BLOOD MATCH COMPATIBILITY CHART",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = CrimsonPrimary,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Check which patient groups you can donate whole blood to:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    CompatibilityRow("O-", "Can GIVE to:  ALL Groups (Universal Donor)\nCan RECEIVE from: O- only")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("O+", "Can GIVE to:  O+, A+, B+, AB+\nCan RECEIVE from: O-, O+")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("A-", "Can GIVE to:  A-, A+, AB-, AB+\nCan RECEIVE from: O-, A-")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("A+", "Can GIVE to:  A+, AB+\nCan RECEIVE from: O-, O+, A-, A+")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("B-", "Can GIVE to:  B-, B+, AB-, AB+\nCan RECEIVE from: O-, B-")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("B+", "Can GIVE to:  B+, AB+\nCan RECEIVE from: O-, O+, B-, B+")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("AB-", "Can GIVE to: AB-, AB+\nCan RECEIVE from: O-, A-, B-, AB-")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    CompatibilityRow("AB+", "Can GIVE to:  AB+ only\nCan RECEIVE from: ALL Groups (Universal Receiver)")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECTION 2: Dynamic Expandable Guidelines
            Text(
                text = "🔬 DONATION PREPARATION & HEALTH RULES",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = CrimsonPrimary,
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            )

            ExpandableTipCard("Before Donating Blood", listOf(
                "Drink plenty of water or juice (at least 500ml) a few hours before.",
                "Have a healthy, low-fat meal. Refrain from donating on an empty stomach.",
                "Ensure at least 7-8 hours of sound sleep the night before.",
                "Avoid alcohol consumption 24 hours prior to donation day."
            ))

            Spacer(modifier = Modifier.height(8.dp))

            ExpandableTipCard("After Donating Blood", listOf(
                "Rest on the therapeutic chair for 10-15 minutes before standing up.",
                "Keep the bandage clean on your arm for at least 4-5 hours.",
                "Drink loads of fluids to replenish blood volume quickly.",
                "Avoid heavy weightlifting or rigorous cardio exercises for the rest of the day."
            ))

            Spacer(modifier = Modifier.height(8.dp))

            ExpandableTipCard("General Eligibility Criteria", listOf(
                "Age range must be between 17 and 65 years old (with proper weight criteria).",
                "Minimum body weight must be equal to or greater than 50 kg (110 lbs).",
                "Hemoglobin count should exceed 12.5 g/dl for females and 13.0 g/dl for males.",
                "Must allow a gap of at least 56 days (8 weeks) between successive whole blood donations."
            ))

            Spacer(modifier = Modifier.height(24.dp))

            // Warm bottom health quote
            Text(
                text = "“Bring hope. Be courageous. Donate Drops of Life today.”",
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CrimsonPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CompatibilityRow(group: String, details: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CrimsonPrimary.copy(alpha = 0.1f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(group, fontWeight = FontWeight.Bold, color = CrimsonPrimary, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = details,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ExpandableTipCard(title: String, bullets: List<String>) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand Status"
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    bullets.forEach { point ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("• ", color = CrimsonPrimary, fontWeight = FontWeight.Black)
                            Text(text = point, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
