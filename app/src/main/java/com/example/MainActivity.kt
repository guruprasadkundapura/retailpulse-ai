package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodels.AuthState
import com.example.ui.viewmodels.RetailViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val authState by viewModel.authState.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SlateBg
                ) {
                    when (val auth = authState) {
                        is AuthState.Unauthenticated -> {
                            AuthenticationScreen(
                                onLoginSuccess = { email, role ->
                                    viewModel.login(email, role)
                                }
                            )
                        }
                        is AuthState.Authenticated -> {
                            MainOperationsAppShell(
                                viewModel = viewModel,
                                userEmail = auth.email,
                                userRole = auth.role,
                                onSignOut = {
                                    viewModel.logout()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainOperationsAppShell(
    viewModel: RetailViewModel,
    userEmail: String,
    userRole: String,
    onSignOut: () -> Unit
) {
    var activeTab by remember { mutableStateOf("dashboard") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Immersive gradient brand icon
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.linearGradient(colors = ImmersiveGradient),
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "RetailPulse ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = HighActive
                                )
                                Text(
                                    text = "AI",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = PulseBlue
                                )
                            }
                            Text(
                                text = "ENTERPRISE CORE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = PulseBlue.copy(alpha = 0.7f),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        // Immersive Role Badge
                        Box(
                            modifier = Modifier
                                .border(1.dp, PulseBlue.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .background(Color(0x1F06B6D4), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = userRole.uppercase(),
                                fontSize = 9.sp,
                                color = PulseBlue,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }

                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0x0CFFFFFF), androidx.compose.foundation.shape.CircleShape)
                                .border(1.dp, Color(0x1AFFFFFF), androidx.compose.foundation.shape.CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Sign Out",
                                tint = HighMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SlateSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateBg,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.border(1.dp, Color(0x11FFFFFF), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                // Dashboard Tab
                NavigationBarItem(
                    selected = activeTab == "dashboard",
                    onClick = { activeTab = "dashboard" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseBlue,
                        selectedTextColor = PulseBlue,
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0x1106B6D4)
                    ),
                    modifier = Modifier.testTag("nav_item_dashboard")
                )

                // Vision Camera
                NavigationBarItem(
                    selected = activeTab == "vision",
                    onClick = { activeTab = "vision" },
                    icon = { Icon(Icons.Default.Search, contentDescription = "AI Scanner") },
                    label = { Text("AI Scan", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseBlue,
                        selectedTextColor = PulseBlue,
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0x1106B6D4)
                    ),
                    modifier = Modifier.testTag("nav_item_vision")
                )

                // Task Assignments Queue
                NavigationBarItem(
                    selected = activeTab == "tasks",
                    onClick = { activeTab = "tasks" },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Tasks Queue") },
                    label = { Text("Tasks", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseBlue,
                        selectedTextColor = PulseBlue,
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0x1106B6D4)
                    ),
                    modifier = Modifier.testTag("nav_item_tasks")
                )

                // Copilot Chat
                NavigationBarItem(
                    selected = activeTab == "chat",
                    onClick = { activeTab = "chat" },
                    icon = { Icon(Icons.Default.Info, contentDescription = "AI Copilot") },
                    label = { Text("AI Chat", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseBlue,
                        selectedTextColor = PulseBlue,
                        unselectedIconColor = Color(0xFF64748B),
                        unselectedTextColor = Color(0xFF64748B),
                        indicatorColor = Color(0x1106B6D4)
                    ),
                    modifier = Modifier.testTag("nav_item_chat")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "dashboard" -> {
                    DashboardScreen(
                        viewModel = viewModel,
                        currentUserRole = userRole,
                        onNavigateToVision = { activeTab = "vision" },
                        onNavigateToTasks = { activeTab = "tasks" }
                    )
                }
                "vision" -> {
                    ShelfAnalysisScreen(viewModel = viewModel)
                }
                "tasks" -> {
                    TasksScreen(viewModel = viewModel, currentUserRole = userRole)
                }
                "chat" -> {
                    ChatbotScreen(viewModel = viewModel)
                }
            }
        }
    }
}
