package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToTips: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }
    val isDark by viewModel.isDarkMode.collectAsState()

    var showRequestDialog by remember { mutableStateOf(false) }

    val notifications by viewModel.notificationMessage.collectAsState()
    val context = LocalContext.current

    // Trigger toast simulation
    LaunchedEffect(notifications) {
        notifications?.let {
            // Logically show system notification or toast
            viewModel.clearNotification()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "LifeDrop",
                            fontWeight = FontWeight.Black,
                            color = CrimsonPrimary,
                            fontSize = 20.sp
                        )
                        Text(
                            text = currentUser?.fullName ?: "Guest User",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                actions = {
                    // Multi-language tips shortcuts
                    IconButton(onClick = onNavigateToTips) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Tips Guide",
                            tint = CrimsonPrimary
                        )
                    }
                    // Theme toggles
                    IconButton(onClick = { viewModel.toggleDarkMode() }) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                    // Log out
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Log out",
                            tint = CrimsonPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search Donors") },
                    label = { Text("Donors", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Box {
                            Icon(Icons.Default.Campaign, contentDescription = "Emergencies")
                            // Small red warning dot for active emergency requests count
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonPrimary)
                            )
                        }
                    },
                    label = { Text("Urgent", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Clinics") },
                    label = { Text("Clinics", fontSize = 11.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "My Profile") },
                    label = { Text("Profile", fontSize = 11.sp) }
                )
                if (currentUser?.isAdmin == true) {
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Area", tint = CrimsonPrimary) },
                        label = { Text("Admin", fontSize = 11.sp, color = CrimsonPrimary, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        },
        floatingActionButton = {
            // Show request FAB in home and emergency tabs
            if (selectedTab == 0 || selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = { showRequestDialog = true },
                    icon = { Icon(Icons.Default.Add, "Add request") },
                    text = { Text("Request Blood") },
                    containerColor = CrimsonPrimary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("request_blood_fab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DonorsSearchTab(viewModel, onNavigateToChat)
                1 -> EmergenciesTab(viewModel)
                2 -> ClinicsTab(viewModel)
                3 -> ProfileTab(viewModel)
                4 -> AdminPanelTab(viewModel)
            }

            // Create Emergency Request Overlay Sheet/Dialog
            if (showRequestDialog) {
                EmergencyRequestCreationDialog(
                    viewModel = viewModel,
                    onDismiss = { showRequestDialog = false }
                )
            }
        }
    }
}

// ==========================================
// TABS IMPLEMENTATIONS
// ==========================================

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DonorsSearchTab(
    viewModel: MainViewModel,
    onNavigateToChat: () -> Unit
) {
    val filteredDonors by viewModel.filteredDonors.collectAsState()
    val citySearch by viewModel.searchCity.collectAsState()
    val groupSearch by viewModel.searchBloodGroup.collectAsState()
    val availableOnlyState by viewModel.searchAvailableOnly.collectAsState()

    val bloodGroups = listOf("All", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    var dropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Quick statistics banner
        Card(
            colors = CardDefaults.cardColors(containerColor = LifeRedSoft),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.HealthAndSafety,
                    contentDescription = "Clinics icon",
                    tint = CrimsonPrimary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Universal Donors Nearby",
                        fontWeight = FontWeight.Bold,
                        color = CrimsonPrimary,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "You are currently viewing active compatible whole blood and plasma donors in Boston region.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Search Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Blood filterDropdown
                    Box(modifier = Modifier.weight(1.1f)) {
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = groupSearch,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Group Filter") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                bloodGroups.forEach { bg ->
                                    DropdownMenuItem(
                                        text = { Text(bg, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            viewModel.updateSearchFilters(citySearch, bg, availableOnlyState)
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // City search input
                    OutlinedTextField(
                        value = citySearch,
                        onValueChange = { viewModel.updateSearchFilters(it, groupSearch, availableOnlyState) },
                        label = { Text("Search City") },
                        leadingIcon = { Icon(Icons.Default.LocationCity, "City", modifier = Modifier.size(16.dp)) },
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("search_city_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Available Switch Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.updateSearchFilters(citySearch, groupSearch, !availableOnlyState) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.RadioButtonChecked,
                            contentDescription = "Status dot",
                            tint = SafeGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Show Available Donors Only", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Switch(
                        checked = availableOnlyState,
                        onCheckedChange = { viewModel.updateSearchFilters(citySearch, groupSearch, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = SafeGreen)
                    )
                }
            }
        }

        // Live Donors list
        Text(
            text = "MATCHING DONORS (${filteredDonors.size})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (filteredDonors.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inventory,
                        contentDescription = "Empty",
                        tint = CrimsonPrimary.copy(alpha = 0.5f),
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No matching donors found in system.",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Try clearing the search query or changing filters.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredDonors, key = { it.id }) { donor ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("donor_card_${donor.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Blood Group badge on left
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CrimsonPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .size(52.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = donor.bloodGroup,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 18.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = donor.fullName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (donor.isVerified) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = "Verified Donor",
                                            tint = CrimsonPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "City: ${donor.locationCity} • ${donor.distanceKm} km away",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                // Status pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background((if (donor.isAvailable) SafeGreen else PassiveGray).copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (donor.isAvailable) "AVAILABLE NOW" else "BUSY (Rest Period)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (donor.isAvailable) SafeGreen else PassiveGray
                                    )
                                }
                            }

                            // Interactive Calls and Chat buttons
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${donor.phoneNumber}")
                                }
                                context.startActivity(intent)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Call Donor",
                                    tint = SafeGreen
                                )
                            }

                            IconButton(onClick = {
                                viewModel.startChatWithDonor(donor)
                                onNavigateToChat()
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = "Chat with Donor",
                                    tint = CrimsonPrimary,
                                    modifier = Modifier.testTag("chat_button_${donor.id}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- EMERG TAB ---
@Composable
fun EmergenciesTab(viewModel: MainViewModel) {
    val activeRequests by viewModel.activeRequests.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Broadcast Alerts",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = CrimsonPrimary
                )
                Text(
                    text = "Seconds count in medical crisis.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CrimsonPrimary.copy(alpha = 0.1f))
            ) {
                Text(
                    text = "${activeRequests.size} Active",
                    color = CrimsonPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (activeRequests.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Clean",
                        tint = SafeGreen.copy(alpha = 0.5f),
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Excellent! No pending active blood emergencies.",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(activeRequests, key = { it.id }) { req ->
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("emergency_request_${req.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = if (req.urgencyStatus == "CRITICAL") {
                            androidx.compose.foundation.BorderStroke(2.dp, CrimsonPrimary)
                        } else null
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Row with Patient name, blood group and emergency banner
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(CrimsonPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = req.requiredBloodGroup,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Urgent: " + req.patientName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = CrimsonPrimary
                                        )
                                        Text(
                                            text = "Broadcasted by: ${req.requesterName}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Warning",
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = req.urgencyStatus,
                                        color = CrimsonPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Hospital details
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Apartment, "Hospital", modifier = Modifier.size(16.dp), tint = CrimsonPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${req.hospitalName} (${req.hospitalLocation})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (req.messageText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(LifeRedSoft)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = req.messageText,
                                        fontSize = 12.sp,
                                        color = CrimsonPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Actions
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Expiry hours
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Timer, "Time", modifier = Modifier.size(14.dp), tint = PassiveGray)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Expires in ${req.expiryHours} hr", fontSize = 11.sp, color = PassiveGray, fontWeight = FontWeight.Bold)
                                }

                                Row {
                                    // Contact button
                                    OutlinedButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:${req.contactNumber}")
                                            }
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SafeGreen),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Phone, "Call", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call Nurse", fontSize = 11.sp)
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    // Share button
                                    Button(
                                        onClick = {
                                            val shareText = """
                                                🚨 LIVEDROP EMERGENCY RED ALERT 🚨
                                                Patient: ${req.patientName}
                                                Required Blood Group: ${req.requiredBloodGroup}
                                                Hospital: ${req.hospitalName}
                                                Location: ${req.hospitalLocation}
                                                Remarks: ${req.messageText}
                                                Contact immediately: ${req.contactNumber}
                                                Share this to save a life!
                                            """.trimIndent()
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Red Alert"))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.Share, "Share", modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Share", fontSize = 11.sp, color = Color.White)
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

// --- CLINICS TAB ---
@Composable
fun ClinicsTab(viewModel: MainViewModel) {
    val hospitals by viewModel.hospitals.collectAsState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Hospitals & Blood Banks",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = CrimsonPrimary
            )
            Text(
                text = "Search certified inventory depots & nearby Red Cross centers.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(hospitals) { hosp ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("hospital_card_${hosp.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = hosp.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(LifeRedSoft)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${hosp.distanceKm} km",
                                    color = CrimsonPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hosp.address + ", " + hosp.city,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Active Inventory
                        Text(
                            text = "💡 Group Inventories:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = hosp.availableStocks,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${hosp.contactNumber}")
                                }
                                context.startActivity(intent)
                            }) {
                                Icon(Icons.Default.Phone, "Call", tint = SafeGreen)
                            }

                            // Google Maps locator
                            IconButton(onClick = {
                                val gmmIntentUri = Uri.parse("geo:${hosp.latitude},${hosp.longitude}?q=${Uri.encode(hosp.name)}")
                                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                context.startActivity(mapIntent)
                            }) {
                                Icon(Icons.Default.Map, "Navigate with Maps", tint = CrimsonPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- PROFILE TAB ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTab(viewModel: MainViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val userHist by viewModel.myDonationHistory.collectAsState()

    var editName by remember { mutableStateOf("") }
    var editBlood by remember { mutableStateOf("") }
    var editAge by remember { mutableStateOf("") }
    var editGender by remember { mutableStateOf("") }
    var editCity by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editLastDonation by remember { mutableStateOf("") }

    // Log past donation states
    var logHospitalName by remember { mutableStateOf("") }
    var logDate by remember { mutableStateOf("") }
    var logPints by remember { mutableStateOf("1.0") }
    var logRemarks by remember { mutableStateOf("") }

    var expandedBloodDropdown by remember { mutableStateOf(false) }
    var expandedGenderDropdown by remember { mutableStateOf(false) }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    val genders = listOf("Male", "Female", "Other")

    var isEditing by remember { mutableStateOf(false) }
    var showAddDonationHistoryDialog by remember { mutableStateOf(false)}

    val scrollState = rememberScrollState()

    LaunchedEffect(currentUser, isEditing) {
        currentUser?.let {
            editName = it.fullName
            editBlood = it.bloodGroup
            editAge = it.age.toString()
            editGender = it.gender
            editCity = it.locationCity
            editPhone = it.phoneNumber
            editLastDonation = it.lastDonationDate
        }
    }

    val user = currentUser ?: return

    // Gamified badges computation:
    // Bronze = 1 donation, Silver = 2 donations, Gold = 3 donations, Platinum = 4+ donations
    val count = userHist.size
    val currentBadge = when {
        count >= 4 -> Triple("Platinum Savior Logo", PlatinumMedalColor, "Platinum")
        count == 3 -> Triple("Gold Warrior Badge", GoldMedalColor, "Gold")
        count == 2 -> Triple("Silver Champion Star", SilverMedalColor, "Silver")
        count == 1 -> Triple("Bronze Philanthropist", BronzeMedalColor, "Bronze")
        else -> Triple("Junior Supporter Pill", Color.Gray, "None")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Donor Dashboard",
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = CrimsonPrimary
        )
        Text(
            text = "Keep your healthcare information current to align with matching recipient calls.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Availability Toggle Banner
        Card(
            colors = CardDefaults.cardColors(
                containerColor = (if (user.isAvailable) SafeGreen else PassiveGray).copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (user.isAvailable) SafeGreen else PassiveGray)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (user.isAvailable) "Status: Available to Donate" else "Status: Busy / Rest Period",
                            fontWeight = FontWeight.Bold,
                            color = if (user.isAvailable) SafeGreen else PassiveGray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (user.isAvailable) "You appear in nearby emergency donor searches!" else "Hidden temporarily from immediate donor searches.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Switch(
                    checked = user.isAvailable,
                    onCheckedChange = { viewModel.toggleAvailability() },
                    colors = SwitchDefaults.colors(checkedThumbColor = SafeGreen)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Badge / Achievement panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🏆 Donor Achievement Level",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = CrimsonPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Badge",
                        tint = currentBadge.second,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${currentBadge.third} Medal Donor",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = currentBadge.second
                        )
                        Text(
                            text = "Credits Earned: $count verified donations logged recursively.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Profile Cards Info
        Card(
            modifier = Modifier.fillMaxWidth().testTag("profile_details_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👤 Profile Information",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CrimsonPrimary
                    )

                    Button(
                        onClick = {
                            if (isEditing) {
                                viewModel.updateProfile(
                                    fullName = editName,
                                    bloodGroup = editBlood,
                                    ageStr = editAge,
                                    gender = editGender,
                                    locationCity = editCity,
                                    phoneNumber = editPhone,
                                    lastDonation = editLastDonation
                                ) {
                                    isEditing = false
                                }
                            } else {
                                isEditing = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isEditing) SafeGreen else CrimsonPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(if (isEditing) "SAVE" else "EDIT")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isEditing) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        Box(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expandedBloodDropdown,
                                onExpandedChange = { expandedBloodDropdown = !expandedBloodDropdown }
                            ) {
                                OutlinedTextField(
                                    value = editBlood,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Blood Group") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBloodDropdown) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedBloodDropdown,
                                    onDismissRequest = { expandedBloodDropdown = false }
                                ) {
                                    bloodGroups.forEach { bg ->
                                        DropdownMenuItem(
                                            text = { Text(bg) },
                                            onClick = {
                                                editBlood = bg
                                                expandedBloodDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = editAge,
                            onValueChange = { editAge = it },
                            label = { Text("Age") },
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        Box(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                            ExposedDropdownMenuBox(
                                expanded = expandedGenderDropdown,
                                onExpandedChange = { expandedGenderDropdown = !expandedGenderDropdown }
                            ) {
                                OutlinedTextField(
                                    value = editGender,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Gender") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGenderDropdown) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedGenderDropdown,
                                    onDismissRequest = { expandedGenderDropdown = false }
                                ) {
                                    genders.forEach { g ->
                                        DropdownMenuItem(
                                            text = { Text(g) },
                                            onClick = {
                                                editGender = g
                                                expandedGenderDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = editCity,
                            onValueChange = { editCity = it },
                            label = { Text("Location City") },
                            modifier = Modifier.weight(1f).padding(start = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = editLastDonation,
                        onValueChange = { editLastDonation = it },
                        label = { Text("Last Donation Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                } else {
                    ProfileItemRow("Name", user.fullName)
                    ProfileItemRow("Blood Group", user.bloodGroup)
                    ProfileItemRow("Age & Gender", "${user.age} yrs • ${user.gender}")
                    ProfileItemRow("City Base", user.locationCity)
                    ProfileItemRow("Phone Number", user.phoneNumber)
                    ProfileItemRow("Last Donation Date", user.lastDonationDate.ifBlank { "Never Logged Yet" })
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Donation history timeline Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📁 Past Donation History",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = CrimsonPrimary
            )

            OutlinedButton(
                onClick = { showAddDonationHistoryDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("log_donation_button")
            ) {
                Text("+ LOG RECORD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (userHist.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No previous donation records logged. Tap '+ LOG RECORD' above to log your accomplishments!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PassiveGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            userHist.forEach { record ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = record.hospitalName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = record.donationDate,
                                color = CrimsonPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Amount: ${record.pintsDonated} Pint(s) whole blood.",
                            fontSize = 11.sp,
                            color = PassiveGray
                        )
                        if (record.remarks.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Note: \"${record.remarks}\"",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Donation Log Dialog Box Overlay
    if (showAddDonationHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddDonationHistoryDialog = false },
            title = { Text("Log Donation", fontWeight = FontWeight.Bold, color = CrimsonPrimary, fontSize = 18.sp) },
            text = {
                Column {
                    Text("Manually enter a historical donation to claim your medals:", fontSize = 12.sp, color = PassiveGray)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = logHospitalName,
                        onValueChange = { logHospitalName = it },
                        label = { Text("Hospital/Center Name") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = logDate,
                        onValueChange = { logDate = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = logPints,
                        onValueChange = { logPints = it },
                        label = { Text("Volume (Pints)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = logRemarks,
                        onValueChange = { logRemarks = it },
                        label = { Text("Remarks (e.g., Plasma donation)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pintsVal = logPints.toDoubleOrNull() ?: 1.0
                        viewModel.logNewDonation(
                            dateStr = if (logDate.isBlank()) SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) else logDate,
                            hospitalName = logHospitalName,
                            pints = pintsVal,
                            notes = logRemarks
                        )
                        showAddDonationHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text("Log Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDonationHistoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProfileItemRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontWeight = FontWeight.Medium, color = PassiveGray, fontSize = 13.sp)
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

// --- ADMIN CONTROL CODE ---
@Composable
fun AdminPanelTab(viewModel: MainViewModel) {
    val allUsers by viewModel.allUsers.collectAsState()
    val activeRequests by viewModel.activeRequests.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "🛡️ Admin Operations Control",
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            color = CrimsonPrimary
        )
        Text(
            text = "Evaluate complaints, verify authentic files, clear active campaigns.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // System statistics summary badges
        Row(modifier = Modifier.fillMaxWidth()) {
            Card(
                modifier = Modifier.weight(1f).padding(end = 4.dp),
                colors = CardDefaults.cardColors(containerColor = LifeRedSoft)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Total Members", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                    Text("${allUsers.size}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = CrimsonPrimary)
                }
            }

            Card(
                modifier = Modifier.weight(1f).padding(start = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Emergency Requests", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("${activeRequests.size}", fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "MANAGE USERS (${allUsers.size})",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = PassiveGray
        )

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allUsers) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    if (user.isAdmin) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(AmberWarning.copy(alpha = 0.15f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("Admin", color = AmberWarning, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(user.email, fontSize = 11.sp, color = PassiveGray)
                            }

                            Row {
                                // Toggle Verification Button
                                IconButton(onClick = { viewModel.adminToggleVerification(user.id) }) {
                                    Icon(
                                        imageVector = if (user.isVerified) Icons.Default.Verified else Icons.Default.GppBad,
                                        contentDescription = "Verify",
                                        tint = if (user.isVerified) SafeGreen else PassiveGray
                                    )
                                }

                                // Delete user security button
                                if (!user.isAdmin) {
                                    IconButton(onClick = { viewModel.adminDeleteAccount(user.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteForever,
                                            contentDescription = "Delete",
                                            tint = CrimsonPrimary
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

// --- EMERGENCY REQUEST BOTTOM SHEET / CREATOR OVERLAY ---
@Composable
fun EmergencyRequestCreationDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var selectedBlood by remember { mutableStateOf("O-") }
    var hospitalName by remember { mutableStateOf("") }
    var hospitalLocation by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var descriptionMsg by remember { mutableStateOf("") }
    var expiryHours by remember { mutableStateOf("24") }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    var dropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🚨 Broadcast Emergency Request", fontWeight = FontWeight.Bold, color = CrimsonPrimary, fontSize = 18.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("req_patient_name")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedBlood,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Required Blood Group") },
                        trailingIcon = {
                            IconButton(onClick = { dropdownExpanded = !dropdownExpanded }) {
                                Icon(Icons.Default.ArrowDropDown, "Open")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        bloodGroups.forEach { bg ->
                            DropdownMenuItem(
                                text = { Text(bg) },
                                onClick = {
                                    selectedBlood = bg
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    label = { Text("Hospital Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("req_hospital_name")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = hospitalLocation,
                    onValueChange = { hospitalLocation = it },
                    label = { Text("Hospital City/Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text("Emergency Contact Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = expiryHours,
                    onValueChange = { expiryHours = it },
                    label = { Text("Active Duration (Hours)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = descriptionMsg,
                    onValueChange = { descriptionMsg = it },
                    label = { Text("Short details/Urgency notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.createEmergencyRequest(
                        patientName = patientName,
                        bloodGroup = selectedBlood,
                        hospitalName = hospitalName,
                        hospitalLocation = hospitalLocation,
                        contactNumber = contactNumber,
                        expiryHoursText = expiryHours,
                        messageText = descriptionMsg
                    ) { success ->
                        if (success) onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("submit_emergency_button")
            ) {
                Text("Broadcast Urgent")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
