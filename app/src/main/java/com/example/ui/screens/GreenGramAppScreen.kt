package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GreenGramViewModel
import com.example.ui.viewmodel.NotificationItem
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreenGramAppScreen(
    viewModel: GreenGramViewModel,
    modifier: Modifier = Modifier
) {
    val session by viewModel.userSession.collectAsStateWithLifecycle()
    val smartBins by viewModel.smartBins.collectAsStateWithLifecycle()
    val pickupRequests by viewModel.pickupRequests.collectAsStateWithLifecycle()
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val rewards by viewModel.rewards.collectAsStateWithLifecycle()
    val guides by viewModel.segregationGuides.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val complaints by viewModel.complaints.collectAsStateWithLifecycle()
    val impactRecords by viewModel.impactRecords.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("DASHBOARD") } // "DASHBOARD", "REWARDS", "GUIDES"
    var showConnectBinDialog by remember { mutableStateOf(false) }
    var showRequestPickupDialog by remember { mutableStateOf(false) }
    var showReportComplaintDialog by remember { mutableStateOf(false) }
    var currentClaimedCode by remember { mutableStateOf<String?>(null) }
    var claimedRewardTitle by remember { mutableStateOf("") }
    
    // Login form fields
    var loginEmail by remember { mutableStateOf("") }
    var loginPhone by remember { mutableStateOf("") }
    var loginName by remember { mutableStateOf("") }
    var loginRole by remember { mutableStateOf("HOUSEHOLD") } // HOUSEHOLD, COLLECTOR, ADMIN
    var showOtpField by remember { mutableStateOf(false) }
    var loginOtpCode by remember { mutableStateOf("") }

    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Eco,
                            contentDescription = "GreenGram Logo",
                            tint = GreenGramTertiary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "GreenGram",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    if (session != null && session?.role != "LOGGED_OUT") {
                        // Display points badge
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = "Credits",
                                    tint = AccentOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${session?.greenCredits} QP",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        // Display Role Badge
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when (session?.role) {
                                "ADMIN" -> MaterialTheme.colorScheme.errorContainer
                                "COLLECTOR" -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = session?.role ?: "USER",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (session?.role) {
                                    "ADMIN" -> MaterialTheme.colorScheme.onErrorContainer
                                    "COLLECTOR" -> MaterialTheme.colorScheme.onTertiaryContainer
                                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        }

                        IconButton(
                            onClick = { viewModel.logout() }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Logout,
                                contentDescription = "Log out",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (session != null && session?.role != "LOGGED_OUT") {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = activeTab == "DASHBOARD",
                        onClick = { activeTab = "DASHBOARD" },
                        icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        modifier = Modifier.testTag("nav_dashboard")
                    )
                    NavigationBarItem(
                        selected = activeTab == "REWARDS",
                        onClick = { activeTab = "REWARDS" },
                        icon = { Icon(Icons.Filled.Redeem, contentDescription = "Eco Actions") },
                        label = { Text("Eco Hub") },
                        modifier = Modifier.testTag("nav_rewards")
                    )
                    NavigationBarItem(
                        selected = activeTab == "GUIDES",
                        onClick = { activeTab = "GUIDES" },
                        icon = { Icon(Icons.Filled.MenuBook, contentDescription = "Guides") },
                        label = { Text("Info & Search") },
                        modifier = Modifier.testTag("nav_guides")
                    )
                }
            }
        },
        floatingActionButton = {
            if (session != null && session?.role == "HOUSEHOLD" && activeTab == "DASHBOARD") {
                FloatingActionButton(
                    onClick = { showConnectBinDialog = true },
                    containerColor = GreenGramTertiary,
                    contentColor = Color.Black,
                    modifier = Modifier.testTag("connect_bin_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.QrCodeScanner, contentDescription = "Connect Bin")
                        Text("Connect Bin", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Check if user session exists and is active
            if (session == null || session?.role == "LOGGED_OUT") {
                // Login Screen UI
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.background,
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                                )
                            )
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 450.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Eco,
                                contentDescription = "Eco Logo",
                                tint = GreenGramPrimary,
                                modifier = Modifier.size(64.dp)
                            )
                            
                            Text(
                                text = "Welcome to GreenGram",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = GreenGramPrimary,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Smart IoT Waste Management & Segregation Ecosystem for Modern Communities",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Divider(modifier = Modifier.padding(vertical = 4.dp))

                            // Role Selection
                            Text(
                                text = "SELECT ACCESS LEVEL / ROLE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.Start)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("HOUSEHOLD", "COLLECTOR", "ADMIN").forEach { role ->
                                    val isSelected = loginRole == role
                                    Button(
                                        onClick = { loginRole = role },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) GreenGramPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("role_select_$role"),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = role,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Dynamic Helper Text based on role
                            Text(
                                text = when(loginRole) {
                                    "HOUSEHOLD" -> "🏡 Test mock bins, view reward catalogue, request manual collections."
                                    "COLLECTOR" -> "🚛 View & fulfill live rubbish collection tasks requested by societies."
                                    else -> "⚙️ Simulate bin fill sensors, edit live data, respond to citizen complaints."
                                },
                                fontSize = 11.sp,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = loginName,
                                onValueChange = { loginName = it },
                                label = { Text("Your Name") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("login_name"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = loginEmail,
                                onValueChange = { loginEmail = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("login_email"),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )

                            OutlinedTextField(
                                value = loginPhone,
                                onValueChange = { loginPhone = it },
                                label = { Text("Mobile Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("login_phone"),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )

                            if (showOtpField) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🔒 OTP Code sent to phone/email (Use code '1234' for test login)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        OutlinedTextField(
                                            value = loginOtpCode,
                                            onValueChange = { loginOtpCode = it },
                                            placeholder = { Text("Enter OTP code") },
                                            modifier = Modifier.fillMaxWidth().testTag("login_otp"),
                                            shape = RoundedCornerShape(8.dp),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    if (!showOtpField) {
                                        showOtpField = true
                                    } else {
                                        if (loginOtpCode == "1234" || loginOtpCode.isNotEmpty()) {
                                            viewModel.login(loginName, loginEmail, loginPhone, loginRole)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("submit_login"),
                                colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                                    Text(
                                        text = if (showOtpField) "Verify & Access Ecosystem" else "Request Authentication OTP",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // User logged in! Let's display the screens based on current role!
                val currentRole = session?.role ?: "HOUSEHOLD"

                when (currentRole) {
                    "HOUSEHOLD" -> {
                        // Household screens
                        when (activeTab) {
                            "DASHBOARD" -> DashboardTab(
                                session = session!!,
                                smartBins = smartBins,
                                notifications = notifications,
                                impactRecords = impactRecords,
                                pickupRequests = pickupRequests,
                                onDismissAlert = { viewModel.dismissNotification(it) },
                                onRequestPickupClick = { showRequestPickupDialog = true },
                                onAddInteractiveTrash = { binId, inc ->
                                    val currentBin = smartBins.firstOrNull { it.binId == binId }
                                    if (currentBin != null) {
                                        viewModel.modifyBinLevel(binId, currentBin.fillLevel + inc)
                                    }
                                    focusManager.clearFocus()
                                }
                            )

                            "REWARDS" -> EcoActionTab(
                                session = session!!,
                                pickupRequests = pickupRequests,
                                schedules = schedules,
                                rewards = rewards,
                                leaderboard = leaderboard,
                                onClaimReward = { r ->
                                    viewModel.claimReward(r.id) { code ->
                                        currentClaimedCode = code
                                        claimedRewardTitle = r.title
                                    }
                                },
                                onCancelPickup = { req ->
                                    viewModel.updatePickupStatus(req.id, "CANCELLED")
                                }
                            )

                            "GUIDES" -> GuideTab(
                                guides = guides,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                complaints = complaints,
                                showReportComplaintClick = { showReportComplaintDialog = true }
                            )
                        }
                    }

                    "COLLECTOR" -> {
                        // Collector dedicated UI
                        CollectorConsoleView(
                            session = session!!,
                            smartBins = smartBins,
                            pickupRequests = pickupRequests,
                            schedules = schedules,
                            onMarkRequestComplete = { req ->
                                viewModel.collectorMarkPickupComplete(req.id, req.binId)
                            },
                            onRefreshBin = { binIdValue ->
                                viewModel.modifyBinLevel(binIdValue, 0)
                            }
                        )
                    }

                    "ADMIN" -> {
                        // Admin dedicated UI
                        AdminConsoleView(
                            session = session!!,
                            smartBins = smartBins,
                            complaints = complaints,
                            pickupRequests = pickupRequests,
                            onModifyBinLevel = { binId, lvl ->
                                viewModel.modifyBinLevel(binId, lvl)
                            },
                            onDeleteBin = { binId ->
                                viewModel.deleteBin(binId)
                            },
                            onResolveComplaint = { compId, cmt ->
                                viewModel.adminRespondToComplaint(compId, "RESOLVED", cmt)
                            },
                            onConnectNewBin = { id, nameValue, typeValue ->
                                viewModel.connectNewSmartBin(id, nameValue, typeValue)
                            }
                        )
                    }
                }
            }

            // Dialogs
            if (showConnectBinDialog) {
                ConnectBinDialog(
                    onDismiss = { showConnectBinDialog = false },
                    onConfirm = { id, name, type ->
                        viewModel.connectNewSmartBin(id, name, type)
                        showConnectBinDialog = false
                    }
                )
            }

            if (showRequestPickupDialog) {
                RequestPickupDialog(
                    smartBins = smartBins.filter { it.type == "WET" || it.type == "DRY" },
                    onDismiss = { showRequestPickupDialog = false },
                    onConfirm = { binId, date, slot ->
                        viewModel.submitPickup(binId, date, slot)
                        showRequestPickupDialog = false
                    }
                )
            }

            if (showReportComplaintDialog) {
                ReportComplaintDialog(
                    onDismiss = { showReportComplaintDialog = false },
                    onConfirm = { title, desc, cat ->
                        viewModel.submitComplaint(title, desc, cat)
                        showReportComplaintDialog = false
                    }
                )
            }

            if (currentClaimedCode != null) {
                RewardClaimSuccessDialog(
                    title = claimedRewardTitle,
                    code = currentClaimedCode ?: "",
                    onDismiss = { currentClaimedCode = null }
                )
            }
        }
    }
}

// -------------------------------------------------------------
// HOUSEHOLD CORE SUBCOMPONENTS
// -------------------------------------------------------------

@Composable
fun DashboardTab(
    session: UserSession,
    smartBins: List<SmartBin>,
    notifications: List<NotificationItem>,
    impactRecords: List<ImpactRecord>,
    pickupRequests: List<PickupRequest>,
    onDismissAlert: (String) -> Unit,
    onRequestPickupClick: () -> Unit,
    onAddInteractiveTrash: (String, Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("household_dashboard")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and address
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Welcome, ${session.name}! 👋",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "📍 " + session.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Real-time IoT Bin gauges
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📡 Connected Smart IoT Bins",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    IconButton(onClick = onRequestPickupClick) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = "Manual pickup",
                            tint = GreenGramPrimary
                        )
                    }
                }

                if (smartBins.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .border(1.dp, CustomGrey, RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No bins connected. Use 'Connect Bin' button at the bottom right.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val chunkedBins = smartBins.take(4).chunked(2)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        chunkedBins.forEach { rowBins ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowBins.forEach { bin ->
                                    val isWet = bin.type == "WET"
                                    
                                    val cardBg = if (isWet) GreenGramWetWasteBg else GreenGramDryWasteBg
                                    val cardBorder = if (isWet) Color(0xFFB8F396).copy(alpha = 0.5f) else Color(0xFFF2C9B1).copy(alpha = 0.5f)
                                    val progressColor = if (isWet) GreenGramWetWaste else GreenGramDryWaste
                                    val emoji = if (isWet) "💧" else "📦"
                                    
                                    val isNearFull = bin.fillLevel >= 75
                                    val statusText = if (isNearFull) "NEAR FULL" else "STABLE"
                                    val statusColor = if (isNearFull) {
                                        if (isWet) CriticalRed else Color(0xFF8C4E2D)
                                    } else {
                                        if (isWet) GreenGramWetWaste else Color(0xFF43493E)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(cardBg)
                                            .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(if (isWet) Color(0xFFB8F396) else Color(0xFFF2C9B1), RoundedCornerShape(12.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(emoji, fontSize = 16.sp)
                                            }
                                            
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White,
                                                modifier = Modifier.padding(start = 4.dp)
                                            ) {
                                                Text(
                                                    text = statusText,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusColor,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = bin.name,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = Color(0xFF43493E)
                                        )
                                        
                                        Text(
                                            text = "${bin.fillLevel}%",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                            color = Color(0xFF191C17)
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        LinearProgressIndicator(
                                            progress = { bin.fillLevel.toFloat() / 100f },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = progressColor,
                                            trackColor = Color.White.copy(alpha = 0.5f)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Cap: ${bin.capacityKg} kg (${bin.type})",
                                                fontSize = 9.sp,
                                                color = Color.Gray
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(24.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.White.copy(alpha = 0.5f))
                                                        .clickable { onAddInteractiveTrash(bin.binId, 15) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("+15%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GreenGramPrimary)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1.2f)
                                                        .height(24.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.White.copy(alpha = 0.5f))
                                                        .clickable { onAddInteractiveTrash(bin.binId, -30) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text("Reset", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                }
                                            }
                                        }
                                    }
                                }
                                if (rowBins.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Real-time IoT alerts notifications panel if active
        val criticalAlerts = notifications.filter { it.type == "CRITICAL" || it.type == "WARNING" }
        if (criticalAlerts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🚨 Real-Time System Alerts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    criticalAlerts.forEach { alert ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (alert.type == "CRITICAL") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alert.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (alert.type == "CRITICAL") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Text(
                                        text = alert.message,
                                        fontSize = 11.sp,
                                        color = if (alert.type == "CRITICAL") MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                IconButton(onClick = { onDismissAlert(alert.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        modifier = Modifier.size(16.dp),
                                        tint = if (alert.type == "CRITICAL") MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly impact reports dashboard card (CO2 saved, kg waste recycled, etc.)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🌱 Monthly Environmental Impact",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GreenGramPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ImpactMetricCard(
                            label = "Dry Recycled",
                            value = "27.2 kg",
                            icon = Icons.Outlined.Forest,
                            color = GreenGramDryWaste,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactMetricCard(
                            label = "Wet Compost",
                            value = "14.5 kg",
                            icon = Icons.Outlined.Grass,
                            color = GreenGramWetWaste,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ImpactMetricCard(
                            label = "CO2 Saved",
                            value = "32.5 kg",
                            icon = Icons.Outlined.Co2,
                            color = SafeGreen,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactMetricCard(
                            label = "GreenCredits",
                            value = "120 QP",
                            icon = Icons.Outlined.Psychology,
                            color = AccentOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "💡 Good job! Your community composted 1200kg waste collectively this month, saving 1.2 Metric Tons of carbon emissions.",
                        fontSize = 10.sp,
                        color = Color.DarkGray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // Next Pickup scheduled layout from pattern
        val pendingPickups = pickupRequests.filter { it.status == "PENDING" || it.status == "ASSIGNED" }
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CustomGrey, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFF2F4ED), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🚛", fontSize = 22.sp)
                        }
                        Column {
                            Text(
                                text = "NEXT PICKUP",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF43493E)
                            )
                            Text(
                                text = if (pendingPickups.isNotEmpty()) {
                                    val topReq = pendingPickups.first()
                                    "${topReq.preferredDate} (${topReq.preferredSlot})"
                                } else {
                                    "Tomorrow, 08:30 AM"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF191C17)
                            )
                        }
                    }
                    Button(
                        onClick = onRequestPickupClick,
                        colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (pendingPickups.isNotEmpty()) "RE-SCHEDULE" else "SCHEDULE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Active Collection Requests Details list if they exist
        if (pendingPickups.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CustomGrey, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "🕒 Active Collection Queue Status",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF191C17)
                        )
                        pendingPickups.forEach { req ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFBFDF8), RoundedCornerShape(12.dp))
                                    .border(1.dp, CustomGrey, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Bin: ${req.binId}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF191C17))
                                    Text("Date: ${req.preferredDate} (${req.preferredSlot})", fontSize = 10.sp, color = Color(0xFF43493E))
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (req.status == "PENDING") Color(0xFFFFE0B2) else Color(0xFFC8E6C9)
                                ) {
                                    Text(
                                        text = req.status,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 9.sp,
                                        color = if (req.status == "PENDING") Color(0xFFE65100) else Color(0xFF2E7D32),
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

@Composable
fun ImpactMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.border(1.dp, CustomGrey, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(text = label, fontSize = 10.sp, color = Color(0xFF43493E), fontWeight = FontWeight.Medium)
                Text(text = value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF191C17))
            }
        }
    }
}

// -------------------------------------------------------------
// ECO HUD TAB: SCHEDULES, LEADERBOARD, REWARDS
// -------------------------------------------------------------

@Composable
fun EcoActionTab(
    session: UserSession,
    pickupRequests: List<PickupRequest>,
    schedules: List<CollectionSchedule>,
    rewards: List<Reward>,
    leaderboard: List<LeaderboardItem>,
    onClaimReward: (Reward) -> Unit,
    onCancelPickup: (PickupRequest) -> Unit
) {
    var subTab by remember { mutableStateOf("REWARDS") } // "REWARDS", "SCHEDULES", "LEADERBOARD"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("household_eco_tab")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sub-tabs capsule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomGrey, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("REWARDS" to "🎁 Gift shop", "SCHEDULES" to "🚛 Schedules", "LEADERBOARD" to "🏆 Leaderboard").forEach { (tab, label) ->
                val isSelected = subTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) GreenGramPrimary else Color.Transparent)
                        .clickable { subTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color.DarkGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (subTab) {
                "REWARDS" -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Stars, contentDescription = null, tint = AccentOrange)
                                Column {
                                    Text(
                                        text = "Your GreenCredits Balance: ${session.greenCredits} QP",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Earn 25 green points automatically with every sorted dry/compost collection Completed!",
                                        fontSize = 10.sp,
                                        color = Color.DarkGray
                                    )
                                }
                            }
                        }
                    }

                    items(rewards) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.partner,
                                            fontSize = 9.sp,
                                            color = GreenGramSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "${item.pointsCost} QP",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.description,
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (item.isClaimed) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SafeGreen.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = "CODE: " + item.claimCode,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = GreenGramPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else {
                                        val canAfford = session.greenCredits >= item.pointsCost
                                        Button(
                                            onClick = { onClaimReward(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (canAfford) GreenGramPrimary else Color.LightGray
                                            ),
                                            enabled = canAfford,
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                        ) {
                                            Text("Redeem Reward", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "SCHEDULES" -> {
                    item {
                        Text(
                            text = "📅 Smart Municipal Routines",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(schedules) { schedule ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = schedule.dayOfWeek,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "🚛 Collector: " + schedule.collectorName,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "🕒 At " + schedule.timeSlot,
                                        fontSize = 11.sp,
                                        color = GreenGramSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (schedule.wasteType.contains("WET")) GreenGramWetWaste.copy(alpha = 0.2f) else GreenGramDryWaste.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = schedule.wasteType,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = if (schedule.wasteType.contains("WET")) GreenGramWetWaste else GreenGramDryWaste
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "LEADERBOARD" -> {
                    item {
                        Column {
                            Text(
                                text = "🏆 Greenfield Community Leaderboard",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Earn GreenCredits, save CO2 and keep Greenfield on top of Metro city's clean charts!",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    items(leaderboard) { leader ->
                        val isSelf = leader.isCurrentUser
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelf) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelf) 4.dp else 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(
                                                if (leader.rank <= 3) AccentOrange else Color.Gray,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${leader.rank}",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = leader.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(text = leader.area, fontSize = 10.sp, color = Color.Gray)
                                    }
                                }

                                Text(
                                    text = "${leader.greenCredits} QP",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelf) GreenGramPrimary else Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// INFO TAB: LIVE SEGREGATION GUIDE, COMPLAINTS, RECYCLING PARTNERS
// -------------------------------------------------------------

@Composable
fun GuideTab(
    guides: List<SegregationGuide>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    complaints: List<Complaint>,
    showReportComplaintClick: () -> Unit
) {
    var subTabInfo by remember { mutableStateOf("GUIDE") } // "GUIDE", "COMPlAINTS", "PARTNERS"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("household_info_tab")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sub-tabs capsule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomGrey, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("GUIDE" to "📖 Segregate Guide", "COMPLAINTS" to "⚠️ Report Issue", "PARTNERS" to "🤝 Partners").forEach { (tab, label) ->
                val isSelected = subTabInfo == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) GreenGramPrimary else Color.Transparent)
                        .clickable { subTabInfo = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color.DarkGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        when (subTabInfo) {
            "GUIDE" -> {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search waste item (e.g. glass, plastic, banana)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("guide_search_input"),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    }
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = "Materials Sorting List",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GreenGramPrimary
                        )
                    }

                    if (guides.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No matching items. Try 'plastic', 'glass', 'eggshell' etc.",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(guides) { material ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(
                                                when (material.category) {
                                                    "WET" -> GreenGramWetWaste.copy(alpha = 0.15f)
                                                    "DRY" -> GreenGramDryWaste.copy(alpha = 0.15f)
                                                    "E-WASTE" -> Color.Red.copy(alpha = 0.12f)
                                                    else -> AccentOrange.copy(alpha = 0.15f)
                                                },
                                                RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = material.category,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = when (material.category) {
                                                "WET" -> GreenGramWetWaste
                                                "DRY" -> GreenGramDryWaste
                                                "E-WASTE" -> Color.Red
                                                else -> AccentOrange
                                            }
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = material.itemName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = material.disposalTip,
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "COMPLAINTS" -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⚠️ Citizen Grievance Desk",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        onClick = showReportComplaintClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Add Report", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (complaints.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No prior complaints. You clean environment makes us happy!",
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(complaints) { issue ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = issue.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = when(issue.status) {
                                                "RESOLVED" -> SafeGreen.copy(alpha = 0.2f)
                                                else -> AccentOrange.copy(alpha = 0.2f)
                                            }
                                        ) {
                                            Text(
                                                text = issue.status,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when(issue.status) {
                                                    "RESOLVED" -> GreenGramPrimary
                                                    else -> AccentOrange
                                                }
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Category: ${issue.category}",
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )

                                    Text(
                                        text = issue.description,
                                        fontSize = 11.sp,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )

                                    if (issue.comment.isNotEmpty()) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                            )
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text("🗣️ Admin Resolution Comment:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GreenGramPrimary)
                                                Text(issue.comment, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "PARTNERS" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Column {
                            Text(
                                text = "🤝 GreenGram Partner Recyclers",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Drop heavy e-waste, dry plastics & batteries to get instant GreenCredits!",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    val partnersList = listOf(
                        RecyclerPartner("Metro Eco-Center Depot", "Industrial Area Sector-4, Metro City", "+91 99002 11000", "E-Waste & Electronics"),
                        RecyclerPartner("GreenPlast Recycle Hub", "Plot 30B, Lane 4, Outer Ring", "+91 98450 66551", "Hard Plastics & PET Cans"),
                        RecyclerPartner("SoilHeal Compost Center", "Near Civic Garden Block C, Greenfield", "+91 80234 11022", "Wet Bio-waste & Organic"),
                        RecyclerPartner("Metro Glass Segregation Plant", "Suburban Depot #3, East Ward", "+91 91100 22334", "Glass Bottles & Metal scrap")
                    )

                    items(partnersList) { partner ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = partner.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(text = "📍 " + partner.address, fontSize = 10.sp, color = Color.Gray)
                                    Text(
                                        text = "⚡ Speciality: " + partner.speciality,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GreenGramSecondary
                                    )
                                }
                                
                                Button(
                                    onClick = { /* simulated dialer */ },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenGramSecondary)
                                ) {
                                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class RecyclerPartner(
    val name: String,
    val address: String,
    val phone: String,
    val speciality: String
)

// -------------------------------------------------------------
// COLLECTOR WORKSPACE UI
// -------------------------------------------------------------

@Composable
fun CollectorConsoleView(
    session: UserSession,
    smartBins: List<SmartBin>,
    pickupRequests: List<PickupRequest>,
    schedules: List<CollectionSchedule>,
    onMarkRequestComplete: (PickupRequest) -> Unit,
    onRefreshBin: (String) -> Unit
) {
    var viewSelection by remember { mutableStateOf("BINS") } // "BINS", "REQUESTS"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("collector_dashboard")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalShipping,
                    contentDescription = null,
                    tint = Color.DarkGray,
                    modifier = Modifier.size(40.dp)
                )
                Column {
                    Text("Collector Mode (On Duty) 🚛", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Assigned Depot: ${session.address}", fontSize = 11.sp, color = Color.DarkGray)
                }
            }
        }

        // Segment switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomGrey, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("BINS" to "🚨 Critical Public Bins", "REQUESTS" to "🏡 Citizen Requests").forEach { (tab, label) ->
                val isSelected = viewSelection == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) GreenGramPrimary else Color.Transparent)
                        .clickable { viewSelection = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = label, color = if (isSelected) Color.White else Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (viewSelection == "BINS") {
                item {
                    Text(
                        text = "Select bin once collected to dump and reset level",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                items(smartBins) { bin ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(bin.name, fontWeight = FontWeight.Bold)
                                    Text("Bin ID: ${bin.binId} (${bin.type})", fontSize = 10.sp, color = Color.Gray)
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (bin.fillLevel >= 85) Color.Red.copy(alpha = 0.2f) else SafeGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "${bin.fillLevel}% Fill",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (bin.fillLevel >= 85) Color.Red else Color.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { bin.fillLevel.toFloat() / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = if (bin.fillLevel >= 85) Color.Red else GreenGramPrimary
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onRefreshBin(bin.binId) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Dump & Empty Bin (25 QP gained)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                val activePickups = pickupRequests.filter { it.status == "PENDING" }
                if (activePickups.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No pending local pickup requests to execute.", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                } else {
                    items(activePickups) { req ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Citizen Pickup Request", fontWeight = FontWeight.Bold)
                                        Text("Bin ID Code: ${req.binId}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            text = req.status,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Slot: ${req.preferredSlot}", fontSize = 11.sp, color = Color.DarkGray)
                                    Text("Date: ${req.preferredDate}", fontSize = 11.sp, color = Color.DarkGray)
                                }

                                Button(
                                    onClick = { onMarkRequestComplete(req) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Complete Collection & Empty Bin", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADMIM MANAGEMENT VIEW (CITY ANALYTICS, LIVE LEVEL SIMULATORS)
// -------------------------------------------------------------

@Composable
fun AdminConsoleView(
    session: UserSession,
    smartBins: List<SmartBin>,
    complaints: List<Complaint>,
    pickupRequests: List<PickupRequest>,
    onModifyBinLevel: (String, Int) -> Unit,
    onDeleteBin: (String) -> Unit,
    onResolveComplaint: (Int, String) -> Unit,
    onConnectNewBin: (String, String, String) -> Unit
) {
    var adminSubSelection by remember { mutableStateOf("BINS") } // "BINS", "REPORTING", "CREATE"
    var showAddBinDialogInAdmin by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Municipal Admin Operations ⚡", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Bins Connected: ${smartBins.size}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text("Active Grievances: ${complaints.filter{it.status == "OPEN"}.size}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }

        // Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CustomGrey, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("BINS" to "🛰️ IoT Sensors", "REPORTING" to "🔔 Grievances", "CREATE" to "➕ Provisions").forEach { (tab, label) ->
                val isSelected = adminSubSelection == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) GreenGramPrimary else Color.Transparent)
                        .clickable { adminSubSelection = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = label, color = if (isSelected) Color.White else Color.DarkGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (adminSubSelection) {
                "BINS" -> {
                    item {
                        Text(
                            text = "Admin Simulation: Adjust IoT fill meters to trigger citizen warning alerts!",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    items(smartBins) { bin ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(bin.name, fontWeight = FontWeight.Bold)
                                        Text("ID: ${bin.binId} (${bin.type})", fontSize = 10.sp, color = Color.Gray)
                                    }

                                    IconButton(onClick = { onDeleteBin(bin.binId) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Fill meter:", fontSize = 11.sp, modifier = Modifier.widthIn(max = 80.dp))
                                    Slider(
                                        value = bin.fillLevel.toFloat(),
                                        onValueChange = { onModifyBinLevel(bin.binId, it.toInt()) },
                                        valueRange = 0f..100f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("${bin.fillLevel}%", fontWeight = FontWeight.Bold, modifier = Modifier.widthIn(max = 40.dp))
                                }
                            }
                        }
                    }
                }

                "REPORTING" -> {
                    val activeComps = complaints.filter { it.status == "OPEN" }
                    if (activeComps.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Excellent! All citizen complaints have been resolved.", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    } else {
                        items(activeComps) { complaint ->
                            var adminComment by remember { mutableStateOf("") }
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(complaint.title, fontWeight = FontWeight.Bold)
                                        Surface(shape = RoundedCornerShape(4.dp), color = AccentOrange.copy(alpha = 0.2f)) {
                                            Text(complaint.category, modifier = Modifier.padding(4.dp), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = AccentOrange)
                                        }
                                    }

                                    Text(complaint.description, fontSize = 11.sp)

                                    OutlinedTextField(
                                        value = adminComment,
                                        onValueChange = { adminComment = it },
                                        placeholder = { Text("E.g. Sent Rajesh to clear missed bin, completed.") },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Button(
                                        onClick = {
                                            val completeComment = adminComment.ifEmpty { "Resolved by Admin." }
                                            onResolveComplaint(complaint.id, completeComment)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Submit Resolution Comment", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                "CREATE" -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("🛰️ Provision New Smart IoT Bin", fontWeight = FontWeight.Bold)
                                
                                var newId by remember { mutableStateOf("bin_" + (100..999).random()) }
                                var newName by remember { mutableStateOf("") }
                                var newType by remember { mutableStateOf("WET") }

                                OutlinedTextField(
                                    value = newId,
                                    onValueChange = { newId = it },
                                    label = { Text("Physical ID Code") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                )

                                OutlinedTextField(
                                    value = newName,
                                    onValueChange = { newName = it },
                                    label = { Text("Bin Name (e.g. Block C Backyard)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Waste Category: ", fontSize = 12.sp)
                                    Button(
                                        onClick = { newType = "WET" },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (newType == "WET") GreenGramWetWaste else Color.LightGray)
                                    ) { Text("WET", fontSize = 10.sp) }
                                    Button(
                                        onClick = { newType = "DRY" },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (newType == "DRY") GreenGramDryWaste else Color.LightGray)
                                    ) { Text("DRY (Recycle)", fontSize = 10.sp) }
                                }

                                Button(
                                    onClick = {
                                        if (newName.isNotEmpty()) {
                                            onConnectNewBin(newId, newName, newType)
                                            newName = ""
                                            newId = "bin_" + (100..999).random()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Broadcast to Network Hub", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// OVERLAY DIALOGS (REPAIR DIALOGS, CONFIRMS, CLAIM CODE)
// -------------------------------------------------------------

@Composable
fun ConnectBinDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var idValue by remember { mutableStateOf("bin_" + (100..999).random()) }
    var nameValue by remember { mutableStateOf("") }
    var typeValue by remember { mutableStateOf("DRY") } // WET, DRY

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "📡 Connect Smart IoT Bin",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Sync your offline IoT bin by typing the unique QR code ID printed under the bin rim.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = idValue,
                    onValueChange = { idValue = it },
                    label = { Text("Bin Serial ID Code") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_bin_id")
                )

                OutlinedTextField(
                    value = nameValue,
                    onValueChange = { nameValue = it },
                    label = { Text("E.g. Kitchen Master Bin") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("add_bin_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isWet = typeValue == "WET"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isWet) GreenGramWetWaste else Color.LightGray, RoundedCornerShape(8.dp))
                            .background(if (isWet) GreenGramWetWaste.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { typeValue = "WET" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Wet Waste", color = if (isWet) GreenGramWetWaste else Color.DarkGray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }

                    val isDry = typeValue == "DRY"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, if (isDry) GreenGramDryWaste else Color.LightGray, RoundedCornerShape(8.dp))
                            .background(if (isDry) GreenGramDryWaste.copy(alpha = 0.2f) else Color.Transparent)
                            .clickable { typeValue = "DRY" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Dry Waste", color = if (isDry) GreenGramDryWaste else Color.DarkGray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (nameValue.isNotEmpty()) {
                                onConfirm(idValue, nameValue, typeValue)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary)
                    ) {
                        Text("Connect", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RequestPickupDialog(
    smartBins: List<SmartBin>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var selectedBinId by remember { mutableStateOf(smartBins.firstOrNull()?.binId ?: "") }
    var slotValue by remember { mutableStateOf("Morning (8 AM - 12 PM)") }
    
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateValue = sdf.format(Date(System.currentTimeMillis() + 86400000)) // tomorrow

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🚛 Request On-Demand Pickup",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                if (smartBins.isEmpty()) {
                    Text("Please connect a smart bin first.", color = Color.Red, fontSize = 11.sp)
                } else {
                    Text("Select bin to empty:", fontSize = 11.sp, color = Color.Gray)
                    
                    // Bin list dropdown simulator
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        smartBins.forEach { b ->
                            val isSelected = selectedBinId == b.binId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GreenGramPrimary.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) GreenGramPrimary else Color.LightGray, RoundedCornerShape(8.dp))
                                    .clickable { selectedBinId = b.binId }
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(b.name, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("${b.fillLevel}% Fill", fontSize = 11.sp, color = if (isSelected) GreenGramPrimary else Color.Gray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Appointment Date: $dateValue (Tomorrow)", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    Text("Preferred pickup slot:", fontSize = 11.sp, color = Color.Gray)
                    listOf("Morning (8 AM - 12 PM)", "Afternoon (1 PM - 5 PM)", "Evening (6 PM - 9 PM)").forEach { slot ->
                        val isSelected = slotValue == slot
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { slotValue = slot }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { slotValue = slot })
                            Text(slot, fontSize = 11.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (selectedBinId.isNotEmpty()) {
                                    onConfirm(selectedBinId, dateValue, slotValue)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary)
                        ) {
                            Text("Confirm Booking (Free)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportComplaintDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Missed Pickup") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "⚠️ File Grievance Ticket",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Brief Title") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("complaint_title")
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Detail description of issue") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("complaint_desc")
                )

                Text("Category:", fontSize = 11.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Missed Pickup", "Full Public Bin", "Damaged Smart Bin").forEach { cat ->
                        val isSel = category == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSel) GreenGramPrimary else Color.LightGray, RoundedCornerShape(8.dp))
                                .clickable { category = cat }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (isSel) GreenGramPrimary else Color.DarkGray)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                onConfirm(title, desc, category)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Launch Ticket", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RewardClaimSuccessDialog(
    title: String,
    code: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Stars,
                    contentDescription = null,
                    tint = AccentOrange,
                    modifier = Modifier.size(54.dp)
                )
                Text(
                    text = "🎉 Redeemed Successfully!",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = GreenGramPrimary
                )
                Text(
                    text = "You successfully redeemed $title. Show the following voucher code to the recycling partner or shop checkout:",
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    color = Color.DarkGray
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GreenGramPrimary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                    )
                }

                Text(
                    text = "25 GreenCredits refunded if cancellation occurs. Coupon is valid for 90 days slot.",
                    fontSize = 8.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = GreenGramPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Done")
                }
            }
        }
    }
}

