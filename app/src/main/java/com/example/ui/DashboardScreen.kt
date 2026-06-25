package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Booking
import com.example.data.Customer
import com.example.data.Payment
import com.example.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: TransportViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()

    // Dialog control states
    val showBookingDialog by viewModel.isShowingBookingDialog.collectAsState()
    val showCustomerDialog by viewModel.isShowingCustomerDialog.collectAsState()

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 720

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SlateDark,
        bottomBar = {
            if (isLoggedIn && currentScreen != TransportScreen.Login && !isWideScreen) {
                MulokoziBottomNavigation(
                    currentScreen = currentScreen,
                    onNavigate = { viewModel.navigateTo(it) }
                )
            }
        },
        floatingActionButton = {
            if (isLoggedIn && currentScreen != TransportScreen.Login && currentScreen != TransportScreen.CustomerIntelligence && currentScreen != TransportScreen.CloudSync) {
                ExtendedFloatingActionButton(
                    text = { Text("Kata Tiketi", fontWeight = FontWeight.Bold, color = SlateDark) },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Booking", tint = SlateDark) },
                    onClick = {
                        // Reseed form for safe defaults
                        viewModel.onServiceTypeChanged("Bus")
                        viewModel.isShowingBookingDialog.value = true
                    },
                    containerColor = AccentGold,
                    modifier = Modifier.testTag("add_booking_fab")
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isLoggedIn && currentScreen != TransportScreen.Login && isWideScreen) {
                MulokoziNavigationRail(
                    currentScreen = currentScreen,
                    onNavigate = { viewModel.navigateTo(it) }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Screen router
                AnimatedContent(
                    targetState = if (!isLoggedIn) TransportScreen.Login else currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(200))
                    },
                    label = "ScreenNavigator"
                ) { targetScreen ->
                    when (targetScreen) {
                        TransportScreen.Login -> LoginView(viewModel = viewModel)
                        TransportScreen.Dashboard -> ConsoleDashboardView(viewModel = viewModel)
                        TransportScreen.Bookings -> BookingsConsoleView(viewModel = viewModel)
                        TransportScreen.Wateja -> CustomersConsoleView(viewModel = viewModel)
                        TransportScreen.Ripoti -> AnalyticsReportsView(viewModel = viewModel)
                        TransportScreen.Malipo -> PaymentsConsoleView(viewModel = viewModel)
                        TransportScreen.CustomerIntelligence -> CustomerIntelligenceView(viewModel = viewModel)
                        TransportScreen.CloudSync -> CloudSyncConsoleView(viewModel = viewModel)
                    }
                }
            }
        }

        // Dialogs
        if (showBookingDialog) {
            Dialog(
                onDismissRequest = { viewModel.isShowingBookingDialog.value = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                BookingFormDialog(viewModel = viewModel)
            }
        }

        if (showCustomerDialog) {
            Dialog(
                onDismissRequest = { viewModel.isShowingCustomerDialog.value = false }
            ) {
                CustomerFormDialog(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MulokoziBottomNavigation(
    currentScreen: TransportScreen,
    onNavigate: (TransportScreen) -> Unit
) {
    NavigationBar(
        containerColor = SlateCard,
        tonalElevation = 8.dp,
        modifier = Modifier.border(width = 1.dp, color = SlateBorder, shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        NavigationBarItem(
            selected = currentScreen == TransportScreen.Dashboard,
            onClick = { onNavigate(TransportScreen.Dashboard) },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
            label = { Text("Mwanzo", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        NavigationBarItem(
            selected = currentScreen == TransportScreen.Bookings,
            onClick = { onNavigate(TransportScreen.Bookings) },
            icon = { Icon(Icons.Default.Assignment, contentDescription = "Bookings") },
            label = { Text("Tiketi", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        NavigationBarItem(
            selected = currentScreen == TransportScreen.Wateja,
            onClick = { onNavigate(TransportScreen.Wateja) },
            icon = { Icon(Icons.Default.People, contentDescription = "Wateja") },
            label = { Text("Wateja", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        NavigationBarItem(
            selected = currentScreen == TransportScreen.Malipo,
            onClick = { onNavigate(TransportScreen.Malipo) },
            icon = { Icon(Icons.Default.Payments, contentDescription = "Malipo") },
            label = { Text("Mapato", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        NavigationBarItem(
            selected = currentScreen == TransportScreen.Ripoti,
            onClick = { onNavigate(TransportScreen.Ripoti) },
            icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
            label = { Text("Ripoti", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
    }
}

@Composable
fun MulokoziNavigationRail(
    currentScreen: TransportScreen,
    onNavigate: (TransportScreen) -> Unit
) {
    NavigationRail(
        containerColor = SlateCard,
        modifier = Modifier
            .fillMaxHeight()
            .border(width = 1.dp, color = SlateBorder)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "MULOKOZI",
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = AccentBlue,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            text = "TRANSPORT",
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = AccentGold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        NavigationRailItem(
            selected = currentScreen == TransportScreen.Dashboard,
            onClick = { onNavigate(TransportScreen.Dashboard) },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
            label = { Text("Mwanzo", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentScreen == TransportScreen.Bookings,
            onClick = { onNavigate(TransportScreen.Bookings) },
            icon = { Icon(Icons.Default.Assignment, contentDescription = "Bookings") },
            label = { Text("Tiketi", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentScreen == TransportScreen.Wateja,
            onClick = { onNavigate(TransportScreen.Wateja) },
            icon = { Icon(Icons.Default.People, contentDescription = "Wateja") },
            label = { Text("Wateja", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentScreen == TransportScreen.Malipo,
            onClick = { onNavigate(TransportScreen.Malipo) },
            icon = { Icon(Icons.Default.Payments, contentDescription = "Malipo") },
            label = { Text("Mapato", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentScreen == TransportScreen.Ripoti,
            onClick = { onNavigate(TransportScreen.Ripoti) },
            icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
            label = { Text("Ripoti", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        NavigationRailItem(
            selected = currentScreen == TransportScreen.CloudSync,
            onClick = { onNavigate(TransportScreen.CloudSync) },
            icon = { Icon(Icons.Default.CloudSync, contentDescription = "Cloud Sync") },
            label = { Text("Wingu", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = AccentBlue,
                selectedTextColor = AccentBlue,
                indicatorColor = Color(0xFFEADDFF),
                unselectedIconColor = SoftGrayText,
                unselectedTextColor = SoftGrayText
            )
        )
    }
}

// ---------------- LOGIN SCREEN ----------------
@Composable
fun LoginView(viewModel: TransportViewModel) {
    var user by remember { mutableStateOf("admin") }
    var pass by remember { mutableStateOf("") }
    val loginError by viewModel.loginError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Real Professional Image Company Logo
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .size(110.dp)
                .border(2.dp, AccentBlue, RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_company_logo),
                contentDescription = "Mulokozi Transportation Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "MULOKOZI",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp,
            color = AccentLightText
        )
        Text(
            text = "TRANSPORTATION LTD",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = AccentGold,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Mfumo wa Usimamizi wa Safari, Tiketi na Ankara",
            fontSize = 13.sp,
            color = SoftGrayText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "STAFF PORTAL LOGIN",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentLightText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = user,
                    onValueChange = { user = it },
                    label = { Text("Jina la Mtumiaji (Staff)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = AccentBlue,
                        unfocusedLabelColor = SoftGrayText,
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("Nenosiri PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = AccentBlue,
                        unfocusedLabelColor = SoftGrayText,
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = loginError ?: "",
                        color = AccentCoral,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.login(user, pass) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Fungua Mfumo",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = SlateDark
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))

        // App Info / Company Portal Details with Brand Logo
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            colors = CardDefaults.cardColors(containerColor = SlateCard.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(50.dp),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_company_logo),
                            contentDescription = "Mulokozi Logo Small",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Taarifa za Programu na Ofisi",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Mulokozi Transport System v2.1",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentLightText
                        )
                    }
                }

                HorizontalDivider(
                    color = SlateBorder,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Simu",
                            tint = AccentBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Simu: +255 759 114 593",
                            fontSize = 11.sp,
                            color = SoftGrayText,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Barua Pepe",
                            tint = AccentBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Barua pepe: mulokozitrasportation@gmail.com",
                            fontSize = 10.sp,
                            color = SoftGrayText,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "S.L.P",
                            tint = AccentBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "S.L.P 21582, Dar es Salaam, Tanzania",
                            fontSize = 11.sp,
                            color = SoftGrayText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "© 2026 Mulokozi Transportation. Haki zote zimehifadhiwa.",
            color = SoftGrayText.copy(alpha = 0.5f),
            fontSize = 11.sp
        )
    }
}

// ---------------- CONSOLE DASHBOARD ----------------
@Composable
fun ConsoleDashboardView(viewModel: TransportViewModel) {
    val bookings by viewModel.allBookings.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val revenue by viewModel.totalRevenue.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isAppAdmin = userRole == UserRole.ADMIN
    
    // Auto-calculate service shares
    val flightCount = bookings.count { it.serviceType == "Flight" }
    val busCount = bookings.count { it.serviceType == "Bus" }
    val ferryCount = bookings.count { it.serviceType == "Ferry" }
    val cargoCount = bookings.count { it.serviceType == "Cargo" }
    val totalBookings = bookings.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // App bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isAppAdmin) "MULOKOZI ADMIN" else "MULOKOZI STAFF",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = AccentBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "DASHBOARD",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp,
                        color = AccentLightText
                    )
                    Text(
                        text = ".",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentBlue
                    )
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { viewModel.navigateTo(TransportScreen.CloudSync) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = "Cloud Sync", tint = AccentGold)
                }
                
                // Avatar representation "AM" (for Admin) or "SF" (for Staff)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isAppAdmin) Color(0xFFEADDFF) else Color(0xFFFFD8E4))
                        .border(1.dp, SlateBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAppAdmin) "AD" else "ST",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAppAdmin) Color(0xFF21005D) else Color(0xFF31111D)
                    )
                }
                
                IconButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SlateCard)
                        .border(1.dp, SlateBorder, CircleShape)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = AccentCoral, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Corporate Brand Header with Logo
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Image Logo
                Card(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(64.dp),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_company_logo),
                        contentDescription = "Mulokozi Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MULOKOZI TRANSPORTATION",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentBlue,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Safari Yako, Kipaumbele Chetu",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCoral
                    )
                    Text(
                        text = "Mfumo wa Usimamizi na Huduma",
                        fontSize = 10.sp,
                        color = SoftGrayText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Grid of KPI Metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KPICard(
                title = "Mapato (Earnings)",
                value = "TSh ${String.format(Locale.getDefault(), "%,.0f", revenue)}",
                subtitle = "Malipo Yote",
                icon = Icons.Default.MonetizationOn,
                colorAccent = AccentEmerald,
                modifier = Modifier.weight(1f)
            )
            KPICard(
                title = "Wateja waliopo",
                value = "${customers.size}",
                subtitle = "Wateja waliosajiliwa",
                icon = Icons.Default.Face,
                colorAccent = AccentGold,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KPICard(
                title = "Tiketi Smart",
                value = "${bookings.size}",
                subtitle = "Safari zilizohifadhiwa",
                icon = Icons.Default.Assignment,
                colorAccent = AccentBlue,
                modifier = Modifier.weight(1f)
            )
            KPICard(
                title = "Mapato Lengwa",
                value = "94%",
                subtitle = "Target ya mwezi wiki",
                icon = Icons.Default.TrendingUp,
                colorAccent = AccentTeal,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AGENT COMMISSION MANAGEMENT SECTION
        val agentCommissionRate by viewModel.agentCommissionRate.collectAsState()
        val totalAgentCommission by viewModel.totalAgentCommission.collectAsState()

        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, AccentGold.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Stars, contentDescription = "Agent", tint = AccentGold, modifier = Modifier.size(24.dp))
                        Column {
                            Text(
                                text = "Kamisheni za Mawakala (Agent Commission)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = AccentLightText
                            )
                            Text(
                                text = "Kima cha asilimia ya malipo ya mawakala wa tiketi",
                                fontSize = 11.sp,
                                color = SoftGrayText
                            )
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isAppAdmin) AccentEmerald.copy(alpha = 0.15f) else SlateBorder),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isAppAdmin) "Marekebisho Wazi" else "Imefungwa",
                            fontSize = 10.sp,
                            color = if (isAppAdmin) AccentEmerald else SoftGrayText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Asilimia ya Sasa",
                            fontSize = 11.sp,
                            color = SoftGrayText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${agentCommissionRate.toInt()}% kwa kila Tiketi",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentGold
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Jumla ya Kamisheni Zote",
                            fontSize = 11.sp,
                            color = SoftGrayText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "TSh ${String.format(Locale.getDefault(), "%,.0f", totalAgentCommission)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isAppAdmin) {
                    Text(
                        text = "Badilisha Kima cha Kamisheni (Admin Config):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentLightText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(5.0, 10.0, 12.0, 15.0, 20.0).forEach { rate ->
                            val isSelected = agentCommissionRate == rate
                            ElevatedButton(
                                onClick = { viewModel.updateAgentCommissionRate(rate) },
                                colors = ButtonDefaults.elevatedButtonColors(
                                    containerColor = if (isSelected) AccentGold else SlateDark,
                                    contentColor = if (isSelected) SlateDark else AccentLightText
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${rate.toInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateDark),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = AccentCoral, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Hauwezi kubadilisha Kamisheni. Tafadhali wasiliana na IT au Admin mkuu wa Mulokozi.",
                                fontSize = 10.sp,
                                color = SoftGrayText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Service types overview segment bar
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Aina za Huduma (Service Division)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText
                )
                Text(
                    text = "Gawio la mauzo na kiutendaji ya Bus, Flight, Ferry na Cargo.",
                    fontSize = 11.sp,
                    color = SoftGrayText,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // High fidelity segmental visual bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SlateBorder)
                ) {
                    if (flightCount > 0) Box(modifier = Modifier.weight(flightCount.toFloat()).fillMaxHeight().background(AccentBlue))
                    if (busCount > 0) Box(modifier = Modifier.weight(busCount.toFloat()).fillMaxHeight().background(AccentGold))
                    if (ferryCount > 0) Box(modifier = Modifier.weight(ferryCount.toFloat()).fillMaxHeight().background(AccentTeal))
                    if (cargoCount > 0) Box(modifier = Modifier.weight(cargoCount.toFloat()).fillMaxHeight().background(AccentCoral))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Key indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ServiceItemLabel("Flight", flightCount, totalBookings, AccentBlue)
                    ServiceItemLabel("Bus", busCount, totalBookings, AccentGold)
                    ServiceItemLabel("Ferry", ferryCount, totalBookings, AccentTeal)
                    ServiceItemLabel("Cargo", cargoCount, totalBookings, AccentCoral)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // AI Advice quick module
        AIEarnerConsultantWidget(viewModel = viewModel)

        Spacer(modifier = Modifier.height(24.dp))

        if (isAppAdmin) {
            // Fleet Manager & Dynamic Chombo Adder Section (Basi, Ndege, Treni, Meli, Boti)
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.DirectionsTransit, contentDescription = "Fleet Manager", tint = AccentBlue, modifier = Modifier.size(22.dp))
                        Text(
                            text = "Ongeza Chombo na Aina Mpya ya Safari",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentLightText
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Sajili chombo kipya au huduma ya usafirishaji hapa (k.m., Treni ya Standard Gauge, Ndege ya Bombardier, Basi la Moro Express n.k.). Chombo ulichongeza kitaunganishwa papo hapo kwenye fomu yetu ya kukata tiketi.",
                        fontSize = 11.sp,
                        color = SoftGrayText,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    var sName by remember { mutableStateOf("") }
                    var sPrice by remember { mutableStateOf("") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = sName,
                            onValueChange = { sName = it },
                            label = { Text("Mfano: Basi la Moro, Ndege ya Jet n.k.", fontSize = 11.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AccentLightText,
                                unfocusedTextColor = AccentLightText,
                                focusedLabelColor = AccentBlue,
                                unfocusedLabelColor = SoftGrayText,
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = SlateBorder
                            ),
                            modifier = Modifier.weight(1.3f)
                        )

                        OutlinedTextField(
                            value = sPrice,
                            onValueChange = { sPrice = it },
                            label = { Text("Nauli (TSh)", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AccentLightText,
                                unfocusedTextColor = AccentLightText,
                                focusedLabelColor = AccentBlue,
                                unfocusedLabelColor = SoftGrayText,
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = SlateBorder
                            ),
                            modifier = Modifier.weight(0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val parsedPrice = sPrice.toDoubleOrNull() ?: 15000.0
                            if (sName.trim().isNotEmpty()) {
                                viewModel.addNewServiceType(sName.trim(), parsedPrice)
                                sName = ""
                                sPrice = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(10.dp),
                        enabled = sName.trim().isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Icon(Icons.Default.AddCircleOutline, contentDescription = "Ongeza", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hifadhi Aina Mpya ya Chombo Kipya", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Quick Active Bookings Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Safari za Karibuni",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AccentLightText
            )
            Text(
                text = "Ona zote",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGold,
                modifier = Modifier.clickable { viewModel.navigateTo(TransportScreen.Bookings) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (bookings.isEmpty()) {
            Text(
                text = "Hakuna safari zilizorekodiwa bado. Bofya '+' chini kuongeza.",
                fontSize = 13.sp,
                color = SoftGrayText,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            bookings.take(3).forEach { booking ->
                BookingRow(
                    booking = booking,
                    onClick = {
                        viewModel.selectBooking(booking)
                        viewModel.navigateTo(TransportScreen.Bookings)
                    },
                    showDelete = isAppAdmin
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun KPICard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    colorAccent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title.uppercase(), fontSize = 10.sp, color = SoftGrayText, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Icon(imageVector = icon, contentDescription = title, tint = colorAccent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = AccentLightText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 10.sp, color = colorAccent, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ServiceItemLabel(
    name: String,
    count: Int,
    total: Int,
    color: Color
) {
    val pct = if (total > 0) (count * 100 / total) else 0
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = "$name ($pct%)", fontSize = 10.sp, color = AccentLightText, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AIEarnerConsultantWidget(viewModel: TransportViewModel) {
    var promptQuery by remember { mutableStateOf("") }
    val consultantOutput by viewModel.consultantOutput.collectAsState()
    val isConsultantLoading by viewModel.isConsultantLoading.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Wizard", tint = AccentBlue)
                Text(
                    text = "Mshauri wa Mulokozi AI (Logistics)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText
                )
            }
            
            Text(
                text = "Omba ujanja wa kibiashara au mbinu za kupunguza hasara na kuboresha routes hapa.",
                fontSize = 11.sp,
                color = SoftGrayText,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            OutlinedTextField(
                value = promptQuery,
                onValueChange = { promptQuery = it },
                placeholder = { Text("Mf: Ninaongezaje abiria wa Ferry na Flight msimu wa mvua?", fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedContainerColor = SlateDark.copy(alpha = 0.5f),
                    unfocusedContainerColor = SlateDark.copy(alpha = 0.5f),
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { 
                        viewModel.askMshauriAI(promptQuery)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(12.dp),
                    enabled = promptQuery.isNotEmpty() && !isConsultantLoading,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isConsultantLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = SlateDark, strokeWidth = 2.dp)
                    } else {
                        Text("Changanua kwa AI", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                if (consultantOutput.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { 
                            promptQuery = ""
                            viewModel.clearConsultant() 
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCoral),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AccentCoral)
                    ) {
                        Text("Futa", fontSize = 12.sp)
                    }
                }
            }

            if (consultantOutput.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateDark),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("USHAURI WA KIJASUSI:", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AccentBlue)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = consultantOutput,
                            fontSize = 12.sp,
                            color = AccentLightText,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// ---------------- BOOKINGS CONSOLE ----------------
@Composable
fun BookingsConsoleView(viewModel: TransportViewModel) {
    val bookings by viewModel.allBookings.collectAsState()
    var searchVal by remember { mutableStateOf("") }
    val selectedBooking by viewModel.selectedBooking.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isAppAdmin = userRole == UserRole.ADMIN

    if (selectedBooking != null) {
        AutoReceiptInvoiceView(booking = selectedBooking!!, viewModel = viewModel, onBack = { viewModel.selectBooking(null) })
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateDark)
                .padding(16.dp)
        ) {
            Text(
                text = "TIKETI NA SAFARI SMART",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = AccentLightText
            )
            Text(
                text = "Tafuta au dhibiti safari zote za mabasi, ndege na meli.",
                fontSize = 12.sp,
                color = SoftGrayText,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = searchVal,
                onValueChange = { 
                    searchVal = it
                    viewModel.bookingSearchQuery.value = it
                },
                placeholder = { Text("Tafuta kwa Jina au Namba ya Tiketi...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (bookings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.DirectionsTransit, contentDescription = "Empty", tint = SoftGrayText, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Safari unayotafuta haipo au hakuna nambari hiyo.", color = SoftGrayText, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(bookings, key = { it.id }) { booking ->
                        BookingRow(
                            booking = booking,
                            onClick = { viewModel.selectBooking(booking) },
                            onDelete = { viewModel.deleteBooking(booking) },
                            showDelete = isAppAdmin
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingRow(booking: Booking, onClick: () -> Unit, onDelete: () -> Unit = {}, showDelete: Boolean = true) {
    val statusColor = if (booking.paymentStatus == "Paid") AccentEmerald else AccentCoral
    val serviceIcon = when (booking.serviceType) {
        "Bus" -> Icons.Default.DirectionsBus
        "Flight" -> Icons.Default.FlightTakeoff
        "Ferry" -> Icons.Default.DirectionsBoat
        "Cargo" -> Icons.Default.LocalShipping
        "Coastal" -> Icons.Default.AirportShuttle
        "Treni" -> Icons.Default.DirectionsTransit
        "Boti" -> Icons.Default.DirectionsBoat
        else -> Icons.Default.ConfirmationNumber
    }
    val iconColor = when (booking.serviceType) {
        "Bus" -> AccentGold
        "Flight" -> AccentBlue
        "Ferry" -> AccentTeal
        "Cargo" -> AccentCoral
        "Coastal" -> AccentGold
        "Treni" -> AccentBlue
        "Boti" -> AccentTeal
        else -> AccentLightText
    }

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(45.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = serviceIcon, contentDescription = booking.serviceType, tint = iconColor, modifier = Modifier.size(24.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.customerName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText
                )
                
                val subtitle = when (booking.serviceType) {
                    "Cargo" -> "Cargo (${booking.cargoTransportType})"
                    "Coastal" -> "Coastal (${booking.coastalHireDays} Siku)"
                    else -> booking.serviceType
                }
                Text(
                    text = "$subtitle  •  ${booking.route}",
                    fontSize = 11.sp,
                    color = SoftGrayText
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Tarehe: ${booking.travelDate} (${booking.travelTime})",
                        fontSize = 11.sp,
                        color = SoftGrayText
                    )
                    
                    if (booking.serviceType == "Cargo" && booking.cargoStatus.isNotEmpty()) {
                        val cargoBadgeColor = if (booking.cargoStatus == "Umefika") AccentEmerald else AccentCoral
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(cargoBadgeColor.copy(alpha = 0.12f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = booking.cargoStatus.uppercase(),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = cargoBadgeColor
                            )
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "TSh ${String.format(Locale.getDefault(), "%,.0f", booking.price)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentLightText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(statusColor.copy(alpha = 0.15f))
                        .border(1.dp, statusColor, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (booking.paymentStatus == "Paid") "IMELIPWA" else "INASUBIRI",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            if (showDelete) {
                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Futa",
                        tint = AccentCoral.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ---------------- AUTO RECEIPT & INVOICE VIEW ----------------
@Composable
fun AutoReceiptInvoiceView(booking: Booking, viewModel: TransportViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var isPrintedSimulated by remember { mutableStateOf(false) }
    var showPdfPreview by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back", tint = AccentLightText)
            }
            Text(
                text = "STAKABADHI YA TIKETI",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AccentLightText
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // High fidelity printable styling card representing exact Invoice / receipt format
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, AccentGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ticket company logo
                Card(
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .size(68.dp)
                        .padding(bottom = 10.dp),
                    border = BorderStroke(1.5.dp, AccentGold.copy(alpha = 0.8f)),
                    colors = CardDefaults.cardColors(containerColor = SlateDark)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_company_logo),
                        contentDescription = "Mulokozi Logo Ticket",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Header of transport receipt
                Text(
                    text = "MULOKOZI TRANSPORTATION LTD",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentGold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "S.L.P 21582, DAR ES SALAAM, TANZANIA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGrayText
                )
                Text(
                    text = "SIMU: +255 759 114 593 | BARUA PEPE: mulokozitrasportation@gmail.com",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGrayText
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Line separator
                Divider(color = SlateBorder)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ANKARA YA MALIPO (TAX INVOICE / RECEIPT)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Visual row pairs
                ReceiptFieldRow(label = "Nambari ya Tiketi", value = booking.ticketNumber, highlight = true)
                ReceiptFieldRow(label = "Jina la Abiria", value = booking.customerName)
                ReceiptFieldRow(label = "Aina ya Huduma", value = booking.serviceType)
                ReceiptFieldRow(label = "Njia / Njia Kuu", value = booking.route)
                ReceiptFieldRow(label = "Tarehe ya Safari", value = booking.travelDate)
                ReceiptFieldRow(label = "Muda wa Kuondoka", value = booking.travelTime)
                
                if (booking.serviceType == "Cargo") {
                    ReceiptFieldRow(label = "Uzito wa Shehena", value = "${booking.cargoWeightKg} Kilo (Kg)")
                    if (booking.cargoTransportType.isNotEmpty()) {
                        ReceiptFieldRow(label = "Aina ya Usafiri uliopakiwa", value = booking.cargoTransportType)
                    }
                    ReceiptFieldRow(label = "Hali ya Mzigo", value = booking.cargoStatus, highlight = true)
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Kuripoti/Sasisha Hali ya Mzigo:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.updateCargoStatus(booking, "Upo Safarini") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (booking.cargoStatus == "Upo Safarini") AccentCoral else SlateDark
                            ),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text("Upo Safarini", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (booking.cargoStatus == "Upo Safarini") SlateDark else AccentLightText)
                        }
                        
                        Button(
                            onClick = { viewModel.updateCargoStatus(booking, "Umefika") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (booking.cargoStatus == "Umefika") AccentEmerald else SlateDark
                            ),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text("Umefika", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (booking.cargoStatus == "Umefika") SlateDark else AccentLightText)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else if (booking.serviceType == "Coastal") {
                    ReceiptFieldRow(label = "Muda wa Kukodi", value = "${booking.coastalHireDays} Siku (Days)")
                    ReceiptFieldRow(label = "Kukodi na Dereva", value = if (booking.coastalWithDriver) "Ndiyo (Yes)" else "Hapana (No)")
                    if (booking.coastalWithDriver && booking.coastalDriverName.isNotEmpty()) {
                        ReceiptFieldRow(label = "Jina la Dereva", value = booking.coastalDriverName)
                    }
                    if (booking.coastalPurpose.isNotEmpty()) {
                        ReceiptFieldRow(label = "Dhumuni la Kukodi", value = booking.coastalPurpose)
                    }
                } else if (booking.seatNumber.isNotEmpty()) {
                    ReceiptFieldRow(label = "Nambari ya Kiti/Zamu", value = booking.seatNumber)
                }

                // Agent Commission calculation
                val commissionRate by viewModel.agentCommissionRate.collectAsState()
                val currentTicketCommission = if (booking.bookingCommission >= 0.0) booking.bookingCommission else booking.price * (commissionRate / 100.0)
                ReceiptFieldRow(
                    label = if (booking.bookingCommission >= 0.0) "Kamisheni ya Wakala (Kipengele Maalum)" else "Kamisheni ya Wakala (${commissionRate.toInt()}%)",
                    value = "TSh ${String.format(Locale.getDefault(), "%,.0f", currentTicketCommission)}",
                    isSuccess = true
                )

                ReceiptFieldRow(label = "Hali ya Ankara", value = if (booking.paymentStatus == "Paid") "IMELIPWA KIKAMILIFU" else "BADO HAJALIPA", isSuccess = booking.paymentStatus == "Paid")

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = SlateBorder)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "KIWANGO CHOTE (TOTAL PRICE)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
                    Text(
                        text = "TSh ${String.format(Locale.getDefault(), "%,.0f", booking.price)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentGold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // QR Code component
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.White, RoundedCornerShape(10.dp))
                                .padding(8.dp)
                        ) {
                            val rows = 8
                            val cols = 8
                            val sizeX = size.width / cols
                            val sizeY = size.height / rows
                            for (i in 0 until rows) {
                                for (j in 0 until cols) {
                                    if ((i + j) % 2 == 0 || (i == 0 && j == 0) || (i == rows - 1 && j == cols - 1) || (i < 3 && j < 3)) {
                                        drawRect(
                                            color = SlateDark,
                                            topLeft = Offset(j * sizeX, i * sizeY),
                                            size = Size(sizeX, sizeY)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SKANA QR KUTHIBITISHA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGrayText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tiketi hii imethibitishwa kwa kutumia nambari maalum ya usalama na mifumo ya Mulokozi AI.",
                    fontSize = 9.sp,
                    color = SoftGrayText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Action Buttons for receipt printing & sharing
        Button(
            onClick = {
                showPdfPreview = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Print, contentDescription = "Print", tint = SlateDark)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Chapa Receipt & Preview PDF", fontWeight = FontWeight.Black, color = SlateDark)
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isPrintedSimulated) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AccentEmerald.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentEmerald, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = AccentEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Stakabadhi imetumwa kwenye printa ya Bluetooth/Simu ipasavyo! (Kikagua-Printa)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentLightText
                    )
                }
            }
        }
    }

    // PDF PREVIEW DIALOG FOR RECEIPT
    if (showPdfPreview) {
        Dialog(
            onDismissRequest = { showPdfPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var downloadProgress by remember { mutableStateOf<Float?>(null) }
            var showDownloadSuccess by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            Scaffold(
                containerColor = SlateDark,
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCard)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = { showPdfPreview = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = AccentLightText)
                            }
                            Column {
                                Text("Hakiki Print ya PDF (PDF Preview)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentLightText)
                                Text("Ukurasa 1 wa 1 • Mulokozi Document Core", fontSize = 11.sp, color = SoftGrayText)
                            }
                        }
                        
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.15f)),
                            border = BorderStroke(0.5.dp, AccentGold),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "PDF tayari",
                                fontSize = 10.sp,
                                color = AccentGold,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // White simulation of an A4 print sheet
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Watermark "MULOKOZI LTD" rotated across sheet
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "MULOKOZI LTD\nAPPROVED PRINT",
                                    fontSize = 32.sp,
                                    color = Color(0xFFF5F5F5),
                                    fontWeight = FontWeight.Black,
                                    lineHeight = 36.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.graphicsLayer(rotationZ = -30f)
                                )
                            }

                            // Document contents
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // PDF Letterhead Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Small Logo on PDF
                                    Card(
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.size(45.dp),
                                        border = BorderStroke(1.dp, Color.Gray)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_company_logo),
                                            contentDescription = "PDF Logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    Column {
                                        Text(
                                            "MULOKOZI TRANSPORTATION LTD",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black
                                        )
                                        Text(
                                            "Barua Pepe: mulokozitrasportation@gmail.com | Simu: +255 759 114 593",
                                            fontSize = 8.sp,
                                            color = Color.DarkGray
                                        )
                                        Text(
                                            "S.L.P 21582, Dar es Salaam, Tanzania",
                                            fontSize = 8.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = Color.DarkGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(12.dp))

                                // PDF Document Title
                                Text(
                                    "STAKABADHI RASMI YA MALIPO NA SAFARI",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black,
                                    letterSpacing = 0.5.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Grid values for A4 layout
                                PdfFieldItem(label = "Nambari ya Tiketi", value = booking.ticketNumber)
                                PdfFieldItem(label = "Jina la Abiria", value = booking.customerName)
                                PdfFieldItem(label = "Aina ya Chombo", value = booking.serviceType)
                                PdfFieldItem(label = "Njia (Route)", value = booking.route)
                                PdfFieldItem(label = "Tarehe na Saa", value = "${booking.travelDate} saa ${booking.travelTime}")
                                if (booking.serviceType == "Cargo") {
                                    PdfFieldItem(label = "Uzito wa Shehena", value = "${booking.cargoWeightKg} Kilo (Kg)")
                                    if (booking.cargoTransportType.isNotEmpty()) {
                                        PdfFieldItem(label = "Usafiri uliopakiwa", value = booking.cargoTransportType)
                                    }
                                    PdfFieldItem(label = "Hali ya Mzigo", value = booking.cargoStatus)
                                } else if (booking.serviceType == "Coastal") {
                                    PdfFieldItem(label = "Muda wa Kukodi", value = "${booking.coastalHireDays} Siku (Days)")
                                    PdfFieldItem(label = "Kukodi na Dereva", value = if (booking.coastalWithDriver) "Ndiyo (Yes)" else "Hapana (No)")
                                    if (booking.coastalWithDriver && booking.coastalDriverName.isNotEmpty()) {
                                        PdfFieldItem(label = "Jina la Dereva", value = booking.coastalDriverName)
                                    }
                                    if (booking.coastalPurpose.isNotEmpty()) {
                                        PdfFieldItem(label = "Dhumuni la Kukodi", value = booking.coastalPurpose)
                                    }
                                } else if (booking.seatNumber.isNotEmpty()) {
                                    PdfFieldItem(label = "Seat No", value = booking.seatNumber)
                                }
                                PdfFieldItem(label = "Hali ya Malipo", value = "IMELIPWA KIKAMILIFU (TSh ${String.format(Locale.getDefault(), "%,.0f", booking.price)})")
                                
                                val commissionRate by viewModel.agentCommissionRate.collectAsState()
                                val currentTicketCommission = if (booking.bookingCommission >= 0.0) booking.bookingCommission else booking.price * (commissionRate / 100.0)
                                PdfFieldItem(
                                    label = if (booking.bookingCommission >= 0.0) "Kamisheni ya Wakala (Kipengele Maalum)" else "Kamisheni ya Wakala (${commissionRate.toInt()}%)",
                                    value = "TSh ${String.format(Locale.getDefault(), "%,.0f", currentTicketCommission)}",
                                    boldValue = true,
                                    valueColor = Color(0xFF2E7D32)
                                )

                                Spacer(modifier = Modifier.height(20.dp))
                                
                                // Clean barcode mock
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("KUMBUKUMBU MKATABA", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        Text("M-Ref: MST-${booking.id}-${booking.ticketNumber}", fontSize = 7.sp, color = Color.DarkGray)
                                    }
                                    
                                    // Barcode mockup
                                    Row(
                                        modifier = Modifier
                                            .height(20.dp)
                                            .width(70.dp)
                                            .background(Color.White)
                                    ) {
                                        val bars = listOf(2f, 1f, 3f, 1f, 2f, 4f, 1f, 2f, 3f, 1f, 2f)
                                        bars.forEachIndexed { i, widthMultiplier ->
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .width(widthMultiplier.dp)
                                                    .background(if (i % 2 == 0) Color.Black else Color.White)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                // Stamp / Signature
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(".............................................", color = Color.DarkGray, fontSize = 10.sp)
                                        Text("Saini ya Mteja / Abiria", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .border(2.dp, Color(0xFF1565C0), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "APPROVED\nMULOKOZI",
                                                fontSize = 7.sp,
                                                color = Color(0xFF1565C0),
                                                fontWeight = FontWeight.ExtraBold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Saini ya Mhasibu", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (downloadProgress != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Inapakia PDF ya Stakabadhi... ${(downloadProgress!! * 100).toInt()}%", fontSize = 11.sp, color = AccentLightText)
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = downloadProgress!!,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = AccentGold,
                                trackColor = SlateBorder
                            )
                        }
                    } else if (showDownloadSuccess) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AccentEmerald.copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, AccentEmerald),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "OK", tint = AccentEmerald)
                                Text("PDF imefanikiwa kuhifadhiwa kwenye folders za Downloads!", fontSize = 11.sp, color = AccentLightText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (downloadProgress == null) {
                                    scope.launch {
                                        downloadProgress = 0.1f
                                        kotlinx.coroutines.delay(150)
                                        downloadProgress = 0.4f
                                        kotlinx.coroutines.delay(150)
                                        downloadProgress = 0.75f
                                        kotlinx.coroutines.delay(150)
                                        downloadProgress = 1.0f
                                        kotlinx.coroutines.delay(100)
                                        downloadProgress = null
                                        showDownloadSuccess = true
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Print", tint = SlateDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pakua PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        }

                        Button(
                            onClick = {
                                showPdfPreview = false
                                isPrintedSimulated = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Send", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chapa Sasa", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PdfFieldItem(label: String, value: String, boldValue: Boolean = false, valueColor: Color = Color.Black) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "$label:", fontSize = 9.sp, color = Color.DarkGray, fontWeight = FontWeight.Normal)
        Text(
            text = value,
            fontSize = 9.sp,
            color = valueColor,
            fontWeight = if (boldValue) FontWeight.ExtraBold else FontWeight.Bold
        )
    }
}

@Composable
fun ReceiptFieldRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    isSuccess: Boolean? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "$label:", fontSize = 11.sp, color = SoftGrayText)
        Text(
            text = value,
            fontSize = if (highlight) 13.sp else 12.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (isSuccess == true) AccentEmerald else if (isSuccess == false) AccentCoral else if (highlight) AccentGold else AccentLightText
        )
    }
}

// ---------------- CUSTOMERS CONSOLE ----------------
@Composable
fun CustomersConsoleView(viewModel: TransportViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    var searchVal by remember { mutableStateOf("") }
    val userRole by viewModel.userRole.collectAsState()
    val isAppAdmin = userRole == UserRole.ADMIN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "USALAMA WA WATEJA (CRM)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentLightText
                )
                Text(
                    text = "Dhibiti wateja wako na chambua utendaji wao na AI.",
                    fontSize = 12.sp,
                    color = SoftGrayText
                )
            }

            IconButton(
                onClick = { viewModel.isShowingCustomerDialog.value = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AccentBlue)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Customer", tint = SlateDark)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchVal,
            onValueChange = { 
                searchVal = it
                viewModel.customerSearchQuery.value = it
            },
            placeholder = { Text("Tafuta wateja kwa namba au jina...") },
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AccentLightText,
                unfocusedTextColor = AccentLightText,
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = SlateBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (customers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Hakuna wateja waliosajiliwa. Bofya '+' juu kulia kuongeza.", color = SoftGrayText, fontSize = 13.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(customers) { customer ->
                    CustomerCard(
                        customer = customer,
                        onClickAI = { viewModel.runCustomerIntelligence(customer) },
                        onDelete = { viewModel.deleteCustomer(customer) },
                        showDelete = isAppAdmin
                    )
                }
            }
        }
    }
}

@Composable
fun CustomerCard(customer: Customer, onClickAI: () -> Unit, onDelete: () -> Unit, showDelete: Boolean = true) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SlateBorder, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentGold.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Customer Icon", tint = AccentGold, modifier = Modifier.size(20.dp))
                }

                if (showDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Futa Mteja",
                            tint = AccentCoral.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = customer.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = AccentLightText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Simu: ${customer.phone}",
                fontSize = 11.sp,
                color = SoftGrayText
            )
            Text(
                text = "Barua mpe: ${customer.email}",
                fontSize = 10.sp,
                color = SoftGrayText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = SlateBorder)
            Spacer(modifier = Modifier.height(10.dp))

            // AI Intelligence button
            Button(
                onClick = onClickAI,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue.copy(alpha = 0.9f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                shape = RoundedCornerShape(4.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Intel", tint = SlateDark, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("AI Intelligence", fontSize = 10.sp, color = SlateDark, fontWeight = FontWeight.Black)
            }
        }
    }
}

// ---------------- ANALYTICS REPORTS (CHARTS) ----------------
@Composable
fun AnalyticsReportsView(viewModel: TransportViewModel) {
    val bookings by viewModel.allBookings.collectAsState()
    val revenue by viewModel.totalRevenue.collectAsState()
    val agentCommissionRate by viewModel.agentCommissionRate.collectAsState()
    val totalAgentCommission by viewModel.totalAgentCommission.collectAsState()

    val busCount = bookings.count { it.serviceType == "Bus" }
    val flightCount = bookings.count { it.serviceType == "Flight" }
    val ferryCount = bookings.count { it.serviceType == "Ferry" }
    val cargoCount = bookings.count { it.serviceType == "Cargo" }

    var showReportPdfPreview by remember { mutableStateOf(false) }
    var isDownloadedReportSimulated by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "USALAMA WA MAPATO NA RIPOTI",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentLightText
                )
                Text(
                    text = "Kikagua-chati za mapato na kadi mahususi za hesabu za Mulokozi.",
                    fontSize = 11.sp,
                    color = SoftGrayText
                )
            }
            
            Button(
                onClick = { showReportPdfPreview = true },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(Icons.Default.Print, contentDescription = "Print PDF", tint = SlateDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Chapa PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateDark)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom High fidelity vector Chart showing weekly earnings trend
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Mwenendo wa Mapato ya Wiki (Mamilioni TSh)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Pure Compose Custom Canvas Vector Line Chart
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val points = listOf(1.2f, 2.5f, 1.8f, 3.4f, 2.9f, 4.2f, 3.8f) // Weekly coordinates
                    
                    val maxVal = 5.0f
                    val w = size.width
                    val h = size.height
                    
                    val stepX = w / (points.size - 1)
                    val pointsList = points.mapIndexed { idx, it ->
                        Offset(
                            x = idx * stepX,
                            y = h - (it / maxVal * h)
                        )
                    }

                    // Draw grid reference line
                    for (i in 0..4) {
                        val rowY = h - (i / 4.0f * h)
                        drawLine(
                            color = SlateBorder.copy(alpha = 0.4f),
                            start = Offset(0f, rowY),
                            end = Offset(w, rowY),
                            strokeWidth = 1f
                        )
                    }

                    // Path drawing
                    val path = Path()
                    pointsList.forEachIndexed { index, offset ->
                        if (index == 0) {
                            path.moveTo(offset.x, offset.y)
                        } else {
                            path.lineTo(offset.x, offset.y)
                        }
                    }

                    // Fill gradient area below the line
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(AccentEmerald.copy(alpha = 0.25f), Color.Transparent)
                        )
                    )

                    // Draw main line path
                    drawPath(
                        path = path,
                        color = AccentEmerald,
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )

                    // Draw nodes
                    pointsList.forEach { offset ->
                        drawCircle(
                            color = SlateDark,
                            radius = 6f,
                            center = offset
                        )
                        drawCircle(
                            color = AccentGold,
                            radius = 4f,
                            center = offset
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // X-axis Day markers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Jpili", "Jtatu", "Jne", "Jtano", "Alham", "Ijuma", "Jmosi").forEach {
                        Text(text = it, fontSize = 9.sp, color = SoftGrayText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Breakdown of Service ticket distribution counts
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Mihadi kwa Huduma (Ticket Breakdown)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                ServiceDistributionTrendBar(name = "Mabasi (Bus)", count = busCount, total = bookings.size, accentColor = AccentGold)
                Spacer(modifier = Modifier.height(12.dp))
                ServiceDistributionTrendBar(name = "Ndege (Flight)", count = flightCount, total = bookings.size, accentColor = AccentBlue)
                Spacer(modifier = Modifier.height(12.dp))
                ServiceDistributionTrendBar(name = "Meli (Ferry)", count = ferryCount, total = bookings.size, accentColor = AccentTeal)
                Spacer(modifier = Modifier.height(12.dp))
                ServiceDistributionTrendBar(name = "Mizigo (Cargo)", count = cargoCount, total = bookings.size, accentColor = AccentCoral)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Total Financial Card
        Card(
            colors = CardDefaults.cardColors(containerColor = AccentEmerald.copy(alpha = 0.12f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AccentEmerald.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("JUMLA KUU YA MAPATO (REVENUE)", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AccentEmerald)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "TSh ${String.format(Locale.getDefault(), "%,.0f", revenue)}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentLightText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Asilimia ya Kamisheni ya Agent: ${agentCommissionRate.toInt()}% (Zenye Mapato: TSh ${String.format(Locale.getDefault(), "%,.0f", totalAgentCommission)})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mfumo unashughulikia makadirio yote ya faharasa ya utaratibu tangu nyanja kuanzishwa mnamo 2026.",
                    fontSize = 9.sp,
                    color = SoftGrayText,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        if (isDownloadedReportSimulated) {
            Card(
                colors = CardDefaults.cardColors(containerColor = AccentEmerald.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().border(0.5.dp, AccentEmerald, RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "OK", tint = AccentEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ripoti nzima ya kifedha imepakuliwa kwenye folda ya 'Downloads'!", fontSize = 11.sp, color = AccentLightText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // PDF PREVIEW DIALOG FOR REPORT
    if (showReportPdfPreview) {
        Dialog(
            onDismissRequest = { showReportPdfPreview = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var downloadProgress by remember { mutableStateOf<Float?>(null) }
            val scope = rememberCoroutineScope()

            Scaffold(
                containerColor = SlateDark,
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateCard)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = { showReportPdfPreview = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = AccentLightText)
                            }
                            Column {
                                Text("Hakiki Ripoti ya PDF (PDF Preview)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentLightText)
                                Text("Ukurasa 1 wa 1 • Mulokozi Financial Core", fontSize = 11.sp, color = SoftGrayText)
                            }
                        }
                        
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AccentGold.copy(alpha = 0.15f)),
                            border = BorderStroke(0.5.dp, AccentGold),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                "FINANCE PDF",
                                fontSize = 10.sp,
                                color = AccentGold,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // White simulation of an A4 print sheet
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Watermark
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "MULOKOZI FINANCE\nAUDITED",
                                    fontSize = 28.sp,
                                    color = Color(0xFFF7F7F7),
                                    fontWeight = FontWeight.Black,
                                    lineHeight = 34.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.graphicsLayer(rotationZ = -30f)
                                )
                            }

                            // Document contents
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // PDF Letterhead Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.size(40.dp),
                                        border = BorderStroke(1.dp, Color.Gray)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_company_logo),
                                            contentDescription = "PDF Logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(10.dp))
                                    
                                    Column {
                                        Text(
                                            "MULOKOZI TRANSPORTATION LTD",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black
                                        )
                                        Text(
                                            "Idara ya Hesabu na Usimamizi wa Kifedha mnamo 2026",
                                            fontSize = 7.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = Color.DarkGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                // PDF Document Title
                                Text(
                                    "RIPOTI KUU YA MAPATO NA KAMISHENI ZA MAWAKALA",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Grid values for Reports
                                PdfFieldItem(label = "Jumla ya Tiketi Zote", value = "${bookings.size} Tiketi")
                                PdfFieldItem(label = "Gawio la Mabasi (Bus)", value = "$busCount Tiketi")
                                PdfFieldItem(label = "Gawio la Ndege (Flight)", value = "$flightCount Tiketi")
                                PdfFieldItem(label = "Gawio la Meli (Ferry)", value = "$ferryCount Tiketi")
                                PdfFieldItem(label = "Gawio la Cargo", value = "$cargoCount Tiketi")
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = Color.LightGray, thickness = 0.5.dp)
                                Spacer(modifier = Modifier.height(8.dp))

                                PdfFieldItem(label = "Kiwango cha Kamisheni (Rate)", value = "${agentCommissionRate.toInt()}%")
                                PdfFieldItem(
                                    label = "Jumla ya Kamisheni ya Agent",
                                    value = "TSh ${String.format(Locale.getDefault(), "%,.0f", totalAgentCommission)}",
                                    boldValue = true,
                                    valueColor = Color(0xFFD32F2F)
                                )

                                PdfFieldItem(
                                    label = "JUMLA KUU YA MAPATO (REVENUE)",
                                    value = "TSh ${String.format(Locale.getDefault(), "%,.0f", revenue)}",
                                    boldValue = true,
                                    valueColor = Color(0xFF2E7D32)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                val rawNet = (revenue - totalAgentCommission).coerceAtLeast(0.0)
                                PdfFieldItem(
                                    label = "MAPATO HALISI YA KAMPUNI (NET REVENUE)",
                                    value = "TSh ${String.format(Locale.getDefault(), "%,.0f", rawNet)}",
                                    boldValue = true,
                                    valueColor = Color(0xFF1565C0)
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Little bar chart representation
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(15.dp)
                                        .background(Color(0xFFEEEEEE), RoundedCornerShape(2.dp))
                                        .clip(RoundedCornerShape(2.dp))
                                ) {
                                    val tot = bookings.size.coerceAtLeast(1).toFloat()
                                    if (busCount > 0) Box(modifier = Modifier.weight(busCount / tot).fillMaxHeight().background(Color(0xFFFFB300)))
                                    if (flightCount > 0) Box(modifier = Modifier.weight(flightCount / tot).fillMaxHeight().background(Color(0xFF1E88E5)))
                                    if (ferryCount > 0) Box(modifier = Modifier.weight(ferryCount / tot).fillMaxHeight().background(Color(0xFF00ACC1)))
                                    if (cargoCount > 0) Box(modifier = Modifier.weight(cargoCount / tot).fillMaxHeight().background(Color(0xFFF4511E)))
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                // Stamp / Signature
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(".............................................", color = Color.DarkGray, fontSize = 9.sp)
                                        Text("Afisa wa Uhasibu", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(45.dp)
                                                .border(2.dp, Color(0xFF2E7D32), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "APPROVED\nFINANCE",
                                                fontSize = 7.sp,
                                                color = Color(0xFF2E7D32),
                                                fontWeight = FontWeight.ExtraBold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Sahihi ya Mkaguzi", fontSize = 8.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (downloadProgress != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Inajaza PDF ya Ripoti... ${(downloadProgress!! * 100).toInt()}%", fontSize = 11.sp, color = AccentLightText)
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = downloadProgress!!,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = AccentGold,
                                trackColor = SlateBorder
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (downloadProgress == null) {
                                    scope.launch {
                                        downloadProgress = 0.1f
                                        kotlinx.coroutines.delay(150)
                                        downloadProgress = 0.45f
                                        kotlinx.coroutines.delay(200)
                                        downloadProgress = 0.8f
                                        kotlinx.coroutines.delay(150)
                                        downloadProgress = 1.0f
                                        kotlinx.coroutines.delay(100)
                                        downloadProgress = null
                                        showReportPdfPreview = false
                                        isDownloadedReportSimulated = true
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Download PDF", tint = SlateDark)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pakua PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateDark)
                        }

                        Button(
                            onClick = {
                                showReportPdfPreview = false
                                isDownloadedReportSimulated = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Print PDF", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chapa Sasa", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceDistributionTrendBar(
    name: String,
    count: Int,
    total: Int,
    accentColor: Color
) {
    val progress = if (total > 0) count.toFloat() / total else 0f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, fontSize = 11.sp, color = SoftGrayText, fontWeight = FontWeight.Bold)
            Text(text = "$count tiketi (${String.format(Locale.getDefault(), "%.0f", progress * 100)}%)", fontSize = 11.sp, color = AccentLightText, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            color = accentColor,
            trackColor = SlateBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
        )
    }
}

// ---------------- PAYMENTS CONSOLE (TRACKING) ----------------
@Composable
fun PaymentsConsoleView(viewModel: TransportViewModel) {
    val payments by viewModel.allPayments.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isAppAdmin = userRole == UserRole.ADMIN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(16.dp)
    ) {
        Text(
            text = "MCHAKATO WA MAPATO NA NJIA YA MALIPO",
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = AccentLightText
        )
        Text(
            text = "Kipengele hiki kinaonyesha miamala yote iliyotolewa stakabadhi.",
            fontSize = 12.sp,
            color = SoftGrayText,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Hakuna miamala iliyoingizwa bado kwenye mfumo.", color = SoftGrayText, fontSize = 12.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(payments, key = { it.id }) { payment ->
                    PaymentRow(
                        payment = payment,
                        onDelete = { viewModel.deletePayment(payment) },
                        showDelete = isAppAdmin
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentRow(payment: Payment, onDelete: () -> Unit, showDelete: Boolean = true) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentEmerald.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PriceCheck, contentDescription = "Payment Icon", tint = AccentEmerald, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Invoice: ${payment.invoiceNumber}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLightText
                )
                Text(
                    text = "Njia: ${payment.paymentMethod}  •  Ref: ${payment.referenceNumber}",
                    fontSize = 11.sp,
                    color = SoftGrayText
                )
            }

            Text(
                text = "TSh ${String.format(Locale.getDefault(), "%,.0f", payment.amount)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = AccentEmerald
            )

            if (showDelete) {
                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Futa Malipo",
                        tint = AccentCoral.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ---------------- CUSTOMER INTELLIGENCE VIEW (GEMINI AI REPORT) ----------------
@Composable
fun CustomerIntelligenceView(viewModel: TransportViewModel) {
    val customer by viewModel.selectedCustomerForIntelligence.collectAsState()
    val intelligenceText by viewModel.intelligenceOutput.collectAsState()
    val isLoading by viewModel.isIntelligenceLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = { viewModel.navigateTo(TransportScreen.Wateja) }) {
                Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back", tint = AccentLightText)
            }
            Text(
                text = "AI CUSTOMER INTELLIGENCE",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AccentLightText
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (customer != null) {
            // Customer profile summary card
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(AccentGold.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = customer!!.name.take(2).uppercase(),
                            color = AccentGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = customer!!.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentLightText
                        )
                        Text(
                            text = "Simu: ${customer!!.phone} | Email: ${customer!!.email}",
                            fontSize = 11.sp,
                            color = SoftGrayText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // AI dynamic report title
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Intel", tint = AccentGold)
                Text(
                    text = "Ripoti ya Kijasusi ya AI (Swahili Report)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentLightText
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AccentBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Gemini AI inafanya uchanganuzi mahiri wa data...",
                            fontSize = 12.sp,
                            color = SoftGrayText
                        )
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = intelligenceText.ifEmpty { "Kuna hitilafu au hakuna data ya kutosha kufanya uchambuzi kwa sasa." },
                            fontSize = 13.sp,
                            color = AccentLightText,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom friendly tip
                Text(
                    text = "Ushauri uliotolewa na Gemini unaweza kutumika moja kwa moja kwa kampeni za SMS au barua pepe ili kumweka mteja huyu karibu kiutendaji na Mulokozi Transportation msimu ujao.",
                    fontSize = 10.sp,
                    color = SoftGrayText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ---------------- BOOKING FORM DIALOG (Kata Tiketi) ----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFormDialog(viewModel: TransportViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    val availableServices by viewModel.availableServices.collectAsState()
    
    val custName by viewModel.bookingFormCustomerName.collectAsState()
    val custPhone by viewModel.bookingFormCustomerPhone.collectAsState()
    val serviceType by viewModel.bookingFormServiceType.collectAsState()
    val route by viewModel.bookingFormRoute.collectAsState()
    val travelDate by viewModel.bookingFormTravelDate.collectAsState()
    val travelTime by viewModel.bookingFormTravelTime.collectAsState()
    val seatNumber by viewModel.bookingFormSeatNumber.collectAsState()
    val cargoWeight by viewModel.bookingFormCargoWeight.collectAsState()
    val price by viewModel.bookingFormPrice.collectAsState()
    val paymentStatus by viewModel.bookingFormPaymentStatus.collectAsState()
    val paymentMethod by viewModel.bookingFormPaymentMethod.collectAsState()

    var routeExpanded by remember { mutableStateOf(false) }
    var timeExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.95f)
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KATA TIKETI SMART",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentBlue
                )
                IconButton(onClick = { viewModel.isShowingBookingDialog.value = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = AccentCoral)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Choose Service Row
            Text("Chagua Aina ya Usafiri / Huduma", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                availableServices.forEach { service ->
                    val isSelected = serviceType == service
                    Button(
                        onClick = { viewModel.onServiceTypeChanged(service) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) AccentBlue else SlateDark
                        ),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (isSelected) AccentBlue else SlateBorder,
                                RoundedCornerShape(8.dp)
                            ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (service == "Ferry") "Meli/Ferry" else if (service == "Cargo") "Cargo" else service,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else AccentLightText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Customer selection search panel
            Text("Abiria / Mteja (Customer Link)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = custName,
                onValueChange = { viewModel.bookingFormCustomerName.value = it },
                label = { Text("Jina la Abiria") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = custPhone,
                onValueChange = { viewModel.bookingFormCustomerPhone.value = it },
                label = { Text("Nambari ya Simu") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Fast matching customer selector helper
            if (customers.isNotEmpty() && custName.isNotEmpty() && customers.any { it.name.contains(custName, ignoreCase = true) }) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Usajili uliokaribu nao (Gonga ili Kujaza):", fontSize = 10.sp, color = AccentGold, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 80.dp)) {
                    val mat = customers.filter { it.name.contains(custName, ignoreCase = true) }
                    items(mat) { c ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable { viewModel.setBookingCustomer(c) }
                        ) {
                            Text(
                                text = "${c.name} (${c.phone})",
                                fontSize = 11.sp,
                                modifier = Modifier.padding(6.dp),
                                color = AccentLightText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Route dropdown selection
            Box {
                OutlinedTextField(
                    value = route,
                    onValueChange = { viewModel.bookingFormRoute.value = it },
                    label = { Text("Njia Kuu (Route)") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { routeExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = routeExpanded,
                    onDismissRequest = { routeExpanded = false },
                    modifier = Modifier.background(SlateCard)
                ) {
                    viewModel.standardRoutes.forEach { r ->
                        DropdownMenuItem(
                            text = { Text(r, color = AccentLightText) },
                            onClick = {
                                viewModel.bookingFormRoute.value = r
                                routeExpanded = false
                            }
                        )
                    }
                }
            }

            var showCalendarDialog by remember { mutableStateOf(false) }

            if (showCalendarDialog) {
                CalendarDatePickerDialog(
                    initialDate = travelDate,
                    onDateSelected = { viewModel.bookingFormTravelDate.value = it },
                    onDismissRequest = { showCalendarDialog = false }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Departure Date Form
            OutlinedTextField(
                value = travelDate,
                onValueChange = { viewModel.bookingFormTravelDate.value = it },
                label = { Text("Tarehe ya Safari (YY-MM-DD)") },
                placeholder = { Text("Mfano: 2026-06-25") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { showCalendarDialog = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Chagua Tarehe", tint = AccentGold)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Departure Time dropdown
            Box {
                OutlinedTextField(
                    value = travelTime,
                    onValueChange = { viewModel.bookingFormTravelTime.value = it },
                    label = { Text("Saa ya Msafara (Time)") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { timeExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = timeExpanded,
                    onDismissRequest = { timeExpanded = false },
                    modifier = Modifier.background(SlateCard)
                ) {
                    viewModel.standardTimes.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t, color = AccentLightText) },
                            onClick = {
                                viewModel.bookingFormTravelTime.value = t
                                timeExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Conditionally show Cargo details OR Coastal details OR Seat Number
            if (serviceType == "Cargo") {
                OutlinedTextField(
                    value = cargoWeight,
                    onValueChange = { viewModel.bookingFormCargoWeight.value = it },
                    label = { Text("Uzito wa Mizigo (Kilo - Kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Aina ya usafiri uliopakiwa mzigo
                Text("Aina ya Usafiri uliopakiwa Mzigo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
                Spacer(modifier = Modifier.height(6.dp))
                val cargoTransport by viewModel.bookingFormCargoTransportType.collectAsState()
                val transportOptions = listOf("Basi la Abiria", "Lori la Mzigo", "Meli / Ferry", "Ndege")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    transportOptions.forEach { opt ->
                        val isSelected = cargoTransport == opt
                        Button(
                            onClick = { viewModel.bookingFormCargoTransportType.value = opt },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) AccentBlue else SlateDark
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)
                        ) {
                            Text(opt, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else AccentLightText)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Hali ya Msafara wa Mzigo
                Text("Hali ya Usafirishaji wa Mzigo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
                Spacer(modifier = Modifier.height(6.dp))
                val cargoStat by viewModel.bookingFormCargoStatus.collectAsState()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Upo Safarini", "Umefika").forEach { stat ->
                        val isSelected = cargoStat == stat
                        Button(
                            onClick = { viewModel.bookingFormCargoStatus.value = stat },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) AccentEmerald else SlateDark
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text(stat, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) SlateDark else AccentLightText)
                        }
                    }
                }
                
            } else if (serviceType == "Coastal") {
                // Coastal Hiring Form fields
                val hireDays by viewModel.bookingFormCoastalHireDays.collectAsState()
                val withDriver by viewModel.bookingFormCoastalWithDriver.collectAsState()
                val driverName by viewModel.bookingFormCoastalDriverName.collectAsState()
                val purpose by viewModel.bookingFormCoastalPurpose.collectAsState()
                
                OutlinedTextField(
                    value = hireDays,
                    onValueChange = { viewModel.bookingFormCoastalHireDays.value = it },
                    label = { Text("Idadi ya Siku za Kukodi (Days)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Kukodi Pamoja na Dereva?", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentLightText)
                    Switch(
                        checked = withDriver,
                        onCheckedChange = { viewModel.bookingFormCoastalWithDriver.value = it }
                    )
                }
                
                if (withDriver) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = driverName,
                        onValueChange = { viewModel.bookingFormCoastalDriverName.value = it },
                        label = { Text("Jina la Dereva Mteule") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AccentLightText,
                            unfocusedTextColor = AccentLightText,
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                OutlinedTextField(
                    value = purpose,
                    onValueChange = { viewModel.bookingFormCoastalPurpose.value = it },
                    label = { Text("Dhumuni / Taarifa za ziada") },
                    placeholder = { Text("Mfano: Sherehe ya Harusi au Ziara ya Kitalii") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
            } else {
                OutlinedTextField(
                    value = seatNumber,
                    onValueChange = { viewModel.bookingFormSeatNumber.value = it },
                    label = { Text("Nambari ya Kiti (Seat ID)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AccentLightText,
                        unfocusedTextColor = AccentLightText,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Price / Fare
            OutlinedTextField(
                value = price,
                onValueChange = { viewModel.bookingFormPrice.value = it },
                label = { Text("Kiasi cha Nauli / Ada (TSh)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Payment tracking variables
            Text("Usimamizi wa Ankara na Malipo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SoftGrayText)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Paid", "Pending").forEach { pStatus ->
                    val isS = paymentStatus == pStatus
                    Button(
                        onClick = { viewModel.bookingFormPaymentStatus.value = pStatus },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isS) AccentEmerald else SlateDark
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (isS) AccentEmerald else SlateBorder,
                                RoundedCornerShape(6.dp)
                            )
                    ) {
                        Text(
                            text = if (pStatus == "Paid") "IMELIPWA" else "INASUBIRI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isS) SlateDark else AccentLightText
                        )
                    }
                }
            }

            if (paymentStatus == "Paid") {
                Spacer(modifier = Modifier.height(10.dp))
                // Payment Method
                Box {
                    var payMethodExpanded by remember { mutableStateOf(false) }
                    OutlinedTextField(
                        value = paymentMethod,
                        onValueChange = { viewModel.bookingFormPaymentMethod.value = it },
                        label = { Text("Njia ya Malipo") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { payMethodExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AccentLightText,
                            unfocusedTextColor = AccentLightText,
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = payMethodExpanded,
                        onDismissRequest = { payMethodExpanded = false },
                        modifier = Modifier.background(SlateCard)
                    ) {
                        listOf("M-Pesa", "Tigo Pesa", "Airtel Money", "Cash", "Bank Transfer").forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m, color = AccentLightText) },
                                onClick = {
                                    viewModel.bookingFormPaymentMethod.value = m
                                    payMethodExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Commission configuration BEFORE booking / cutting
            Text("Kamishini ya Tiketi (Hadi TSh 10,000)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AccentGold)
            Spacer(modifier = Modifier.height(6.dp))
            
            val bookingCommission by viewModel.bookingFormCommission.collectAsState()
            
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateDark),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = bookingCommission,
                        onValueChange = { newValue ->
                            val parsed = newValue.toDoubleOrNull() ?: 0.0
                            if (parsed <= 10000.0) {
                                viewModel.bookingFormCommission.value = newValue
                            } else {
                                viewModel.bookingFormCommission.value = "10000.0"
                            }
                        },
                        label = { Text("Kamishini ya Mwanamuziki / Wakala (TSh)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = { Text("TSh", color = SoftGrayText, modifier = Modifier.padding(end = 8.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AccentGold,
                            unfocusedTextColor = AccentGold,
                            focusedBorderColor = AccentGold,
                            unfocusedBorderColor = SlateBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("1000", "2000", "5000", "10000").forEach { preset ->
                            Button(
                                onClick = { viewModel.bookingFormCommission.value = preset },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (bookingCommission == preset) AccentGold else SlateCard
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "+$preset",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (bookingCommission == preset) SlateDark else AccentLightText
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Submit Button
            Button(
                onClick = { viewModel.submitBookingForm() },
                colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_booking_button")
            ) {
                Text(
                    text = "HIFADHI TIKETI NA CHAPA RECEIPT",
                    fontWeight = FontWeight.Black,
                    color = SlateDark,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ---------------- NEW CUSTOMER FORM DIALOG ----------------
@Composable
fun CustomerFormDialog(viewModel: TransportViewModel) {
    val name by viewModel.customerFormName.collectAsState()
    val phone by viewModel.customerFormPhone.collectAsState()
    val email by viewModel.customerFormEmail.collectAsState()
    val notes by viewModel.customerFormNotes.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SAJILI MTEJA MPYA",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentBlue
                )
                IconButton(onClick = { viewModel.isShowingCustomerDialog.value = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = AccentCoral)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.customerFormName.value = it },
                label = { Text("Jina kamili la Mteja") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { viewModel.customerFormPhone.value = it },
                label = { Text("Nambari ya Simu") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { viewModel.customerFormEmail.value = it },
                label = { Text("Barua mpe (Email)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { viewModel.customerFormNotes.value = it },
                label = { Text("Maelezo Kamili ya Tabia") },
                placeholder = { Text("Mfano: Msafiri wa kila mwezi wa Bukoba") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AccentLightText,
                    unfocusedTextColor = AccentLightText,
                    focusedBorderColor = AccentBlue,
                    unfocusedBorderColor = SlateBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { viewModel.registerNewCustomerFromForm() },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                shape = RoundedCornerShape(8.dp),
                enabled = name.isNotEmpty() && phone.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("HIFADHI MTEJA", fontWeight = FontWeight.Bold, color = SlateDark)
            }
        }
    }
}

@Composable
fun CloudSyncConsoleView(viewModel: TransportViewModel) {
    val syncUrl by viewModel.cloudSyncUrl.collectAsState()
    val syncToken by viewModel.cloudSyncToken.collectAsState()
    val syncStatus by viewModel.cloudSyncStatus.collectAsState()
    val syncDetails by viewModel.cloudSyncDetails.collectAsState()
    val lastSync by viewModel.lastSyncTime.collectAsState()

    val bookings by viewModel.allBookings.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val payments by viewModel.allPayments.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // App header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "USALAMA NA USALAMA WA DATA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = AccentBlue
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "HIFADHI YA WINGU",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1).sp,
                        color = AccentLightText
                    )
                    Text(
                        text = ".",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentBlue
                    )
                }
            }
            IconButton(
                onClick = { viewModel.navigateTo(TransportScreen.Dashboard) },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SlateCard)
                    .border(1.dp, SlateBorder, CircleShape)
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = AccentCoral)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.dp, SlateBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hali ya Mawasiliano ya Saver",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftGrayText
                    )
                    
                    val badgeColor = when {
                        syncStatus.contains("Imeunganishwa") -> AccentEmerald
                        syncStatus == "Inasawazisha..." -> AccentGold
                        syncStatus == "Hitilafu" -> AccentCoral
                        else -> SoftGrayText
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = syncStatus.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = badgeColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = syncDetails,
                    fontSize = 12.sp,
                    color = AccentLightText,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(color = SlateBorder, thickness = 1.dp)

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Data Tayari Kusawazishwa", fontSize = 10.sp, color = SoftGrayText)
                        Text(
                            text = "${bookings.size} Tiketi • ${customers.size} Wateja • ${payments.size} Malipo",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentLightText
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Mwisho Kusawazisha", fontSize = 10.sp, color = SoftGrayText)
                        Text(
                            text = lastSync,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentGold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Connection form
        Text(
            text = "Sanidi Muunganisho wa Clouds Saver",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = AccentLightText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Ingiza anwani ya mfumo wako mkuu wa saver ili kuunganisha vifaa vyote pamoja.",
            fontSize = 11.sp,
            color = SoftGrayText
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = syncUrl,
            onValueChange = { viewModel.cloudSyncUrl.value = it },
            label = { Text("Cloud Server Base URL (API)") },
            placeholder = { Text("https://api.mulokozi-transport.cloud/v1") },
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Default.Cloud, contentDescription = "URL", tint = AccentBlue)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AccentLightText,
                unfocusedTextColor = AccentLightText,
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = SlateBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = syncToken,
            onValueChange = { viewModel.cloudSyncToken.value = it },
            label = { Text("Secret Sync Token / Password") },
            placeholder = { Text("Ingiza Tokeni ya Usalama") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            leadingIcon = {
                Icon(Icons.Default.VpnKey, contentDescription = "Token", tint = AccentGold)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AccentLightText,
                unfocusedTextColor = AccentLightText,
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = SlateBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Sync Action Button
        Button(
            onClick = { viewModel.triggerCloudSync() },
            colors = ButtonDefaults.buttonColors(containerColor = AccentGold),
            shape = RoundedCornerShape(8.dp),
            enabled = syncStatus != "Inasawazisha...",
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Sync",
                    tint = SlateDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (syncStatus == "Inasawazisha...") "INASAWAZISHA..." else "SAWAZISHA NA CLOUD SASA",
                    fontWeight = FontWeight.Black,
                    color = SlateDark,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Instruction panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, SlateBorder),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "💡 Jinsi ya Kutumia katika Kifaa Chochote (Kompyuta na Simu)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentGold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "1. **Muunganisho Mkuu**: Unapobofya 'Sawazisha', data zako zote zinasukumwa kwenye saver kuu ya wingu na kusawazisha vifaa vyako vyote vilivyounganishwa kwenye tokeni moja.\n\n" +
                            "2. **Kwenye Kompyuta**: Unaweza kufungua app hii kupitia kivinjari chochote cha kompyuta (kupitia emulator au toleo la wavuti), au kwa kuunganisha kivutio cha CSV/REST katika dashibodi ya kompyuta yako.\n\n" +
                            "3. **Hali ya Nje ya Mtandao**: Programu hii itaendelea kufanga kazi hata bila mtandao, na itajisawazisha yenyewe punde tu mtandao unapopatikana ili usipoteze mauzo yoyote!",
                    fontSize = 11.sp,
                    color = SoftGrayText,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun CalendarDatePickerDialog(
    initialDate: String,
    onDateSelected: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    val parsedDate = try {
        sdf.parse(initialDate) ?: java.util.Date()
    } catch (e: Exception) {
        java.util.Date()
    }

    val calendar = remember {
        java.util.Calendar.getInstance().apply {
            time = parsedDate
        }
    }

    var year by remember { mutableStateOf(calendar.get(java.util.Calendar.YEAR)) }
    var month by remember { mutableStateOf(calendar.get(java.util.Calendar.MONTH)) }
    var selectedDay by remember { mutableStateOf(calendar.get(java.util.Calendar.DAY_OF_MONTH)) }

    val displayCalendar = remember(year, month) {
        java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, year)
            set(java.util.Calendar.MONTH, month)
            set(java.util.Calendar.DAY_OF_MONTH, 1)
        }
    }

    val monthName = remember(month) {
        when (month) {
            java.util.Calendar.JANUARY -> "Januari"
            java.util.Calendar.FEBRUARY -> "Februari"
            java.util.Calendar.MARCH -> "Machi"
            java.util.Calendar.APRIL -> "Apriili"
            java.util.Calendar.MAY -> "Mei"
            java.util.Calendar.JUNE -> "Juni"
            java.util.Calendar.JULY -> "Julai"
            java.util.Calendar.AUGUST -> "Agosti"
            java.util.Calendar.SEPTEMBER -> "Septemba"
            java.util.Calendar.OCTOBER -> "Oktoba"
            java.util.Calendar.NOVEMBER -> "Novemba"
            java.util.Calendar.DECEMBER -> "Desemba"
            else -> ""
        }
    }

    val maxDays = displayCalendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = displayCalendar.get(java.util.Calendar.DAY_OF_WEEK)
    val offset = firstDayOfWeek - 1

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateCard),
            border = BorderStroke(1.dp, SlateBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (month == 0) {
                            month = 11
                            year -= 1
                        } else {
                            month -= 1
                        }
                    }) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Mwezi Uliopita", tint = AccentLightText)
                    }

                    Text(
                        text = "$monthName $year",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold
                    )

                    IconButton(onClick = {
                        if (month == 11) {
                            month = 0
                            year += 1
                        } else {
                            month += 1
                        }
                    }) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Mwezi Ujao", tint = AccentLightText)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val daysOfWeek = listOf("Jp", "Jt", "Jn", "Jt", "Al", "Ij", "Jm")
                Row(modifier = Modifier.fillMaxWidth()) {
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGrayText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val totalSlots = maxDays + offset
                val rows = (totalSlots + 6) / 7

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (c in 0 until 7) {
                            val slotIndex = r * 7 + c
                            val dayNumber = slotIndex - offset + 1
                            if (slotIndex < offset || dayNumber > maxDays) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val isSelected = dayNumber == selectedDay
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) AccentBlue else Color.Transparent)
                                        .clickable {
                                            selectedDay = dayNumber
                                            val resultCal = java.util.Calendar.getInstance().apply {
                                                set(java.util.Calendar.YEAR, year)
                                                set(java.util.Calendar.MONTH, month)
                                                set(java.util.Calendar.DAY_OF_MONTH, dayNumber)
                                            }
                                            onDateSelected(sdf.format(resultCal.time))
                                        }
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else AccentLightText
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text("GHAIRI", color = AccentCoral, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            val resultCal = java.util.Calendar.getInstance().apply {
                                set(java.util.Calendar.YEAR, year)
                                set(java.util.Calendar.MONTH, month)
                                set(java.util.Calendar.DAY_OF_MONTH, selectedDay)
                            }
                            onDateSelected(sdf.format(resultCal.time))
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("THIBITISHA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
