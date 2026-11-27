package com.example.tantimatrimony

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tantimatrimony.model.UserRole
import com.example.tantimatrimony.ui.screens.*
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.theme.MyApplicationTheme
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel
import com.example.tantimatrimony.util.MatrimonyNotificationHelper

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    MatrimonyNotificationHelper.createNotificationChannels(this)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
      }
    }

    setContent {
      MyApplicationTheme {
        val viewModel: MatrimonyViewModel = viewModel()
        val isRegistered by viewModel.isRegistered.collectAsState()
        val selectedUserRole by viewModel.selectedUserRole.collectAsState()
        val hasSelectedLanguage by viewModel.hasSelectedLanguage.collectAsState()
        val selectedLanguage by viewModel.selectedLanguage.collectAsState()
        val hasChosenUserType by viewModel.hasChosenUserType.collectAsState()

        val isAgentUser = selectedUserRole == UserRole.AGENT
        val targetRouteExtra = intent?.getStringExtra("route")

        var isSplashActive by remember { mutableStateOf(true) }
        var currentRoute by remember { mutableStateOf(if (targetRouteExtra == "agents" || targetRouteExtra == "publish_event" || targetRouteExtra == "shortlist") targetRouteExtra else "discover") }
        var selectedProfileId by remember { mutableStateOf<String?>(null) }
        var selectedEventId by remember { mutableStateOf<String?>(null) }

        BackHandler(enabled = isRegistered && currentRoute != "discover") {
          currentRoute = "discover"
        }

        when {
          isSplashActive -> {
            SplashScreen(
              onSplashTimeout = {
                isSplashActive = false
              }
            )
          }
          !hasSelectedLanguage -> {
            LanguageSelectionScreen(
              onLanguageSelected = { lang ->
                viewModel.selectLanguage(lang)
              }
            )
          }
          !hasChosenUserType -> {
            UserTypeSelectionScreen(
              selectedLanguage = selectedLanguage,
              onNewUserSelected = {
                viewModel.selectNewUser()
              },
              onExistingUserLogin = { phone ->
                viewModel.loginExistingUser(phone)
              }
            )
          }
          !isRegistered -> {
            when (val role = selectedUserRole) {
              null -> {
                RoleSelectionScreen(
                  selectedLanguage = selectedLanguage,
                  onRoleSelected = { roleChoice ->
                    viewModel.selectRole(roleChoice)
                  }
                )
              }
              else -> {
                OnboardingRegisterScreen(
                  role = role,
                  viewModel = viewModel,
                  onBack = {
                    viewModel.resetRegistration()
                  },
                  onRegistrationComplete = {
                    currentRoute = "discover"
                  }
                )
              }
            }
          }
          else -> {
            Scaffold(
              modifier = Modifier.fillMaxSize(),
              bottomBar = {
                if (currentRoute == "discover" || currentRoute == "agents" || currentRoute == "publish_event" || currentRoute == "shortlist" || currentRoute == "profile") {
                  NavigationBar {
                    NavigationBarItem(
                      selected = currentRoute == "discover",
                      onClick = { currentRoute = "discover" },
                      icon = { Icon(Icons.Default.Home, contentDescription = "Discover") },
                      label = { Text(AppStrings.get("navDiscover", selectedLanguage)) },
                      modifier = Modifier.semantics { testTag = "nav_discover" }
                    )

                    if (isAgentUser) {
                      NavigationBarItem(
                        selected = currentRoute == "publish_event",
                        onClick = { currentRoute = "publish_event" },
                        icon = { Icon(Icons.Default.Campaign, contentDescription = "Publish Event") },
                        label = { Text(AppStrings.get("navPublishEvent", selectedLanguage)) },
                        modifier = Modifier.semantics { testTag = "nav_publish_event" }
                      )
                    } else {
                      NavigationBarItem(
                        selected = currentRoute == "agents",
                        onClick = { currentRoute = "agents" },
                        icon = { Icon(Icons.Default.SupportAgent, contentDescription = "Agents") },
                        label = { Text(AppStrings.get("navAgents", selectedLanguage)) },
                        modifier = Modifier.semantics { testTag = "nav_agents" }
                      )
                    }

                    NavigationBarItem(
                      selected = currentRoute == "shortlist",
                      onClick = { currentRoute = "shortlist" },
                      icon = { Icon(Icons.Default.Favorite, contentDescription = "Shortlist") },
                      label = { Text(AppStrings.get("navShortlist", selectedLanguage)) },
                      modifier = Modifier.semantics { testTag = "nav_shortlist" }
                    )
                    NavigationBarItem(
                      selected = currentRoute == "profile",
                      onClick = { currentRoute = "profile" },
                      icon = { Icon(Icons.Default.AccountCircle, contentDescription = "My Profile") },
                      label = { Text(AppStrings.get("navProfile", selectedLanguage)) },
                      modifier = Modifier.semantics { testTag = "nav_profile" }
                    )
                  }
                }
              }
            ) { innerPadding ->
              Box(modifier = Modifier.padding(innerPadding)) {
                when {
                  currentRoute == "discover" -> {
                    DiscoverScreen(
                      viewModel = viewModel,
                      onProfileClick = { id ->
                        selectedProfileId = id
                        currentRoute = "profile_detail"
                      },
                      onEventClick = { id ->
                        selectedEventId = id
                        currentRoute = "event_detail"
                      },
                      onOpenAgent = {
                        if (isAgentUser) {
                          currentRoute = "publish_event"
                        } else {
                          currentRoute = "agents"
                        }
                      },
                      onOpenVerify = { currentRoute = "verify" },
                      onOpenRegister = { viewModel.resetRegistration() },
                      onOpenShortlist = { currentRoute = "shortlist" }
                    )
                  }
                  currentRoute == "agents" -> {
                    AgentScreen(
                      viewModel = viewModel,
                      onEventClick = { id ->
                        selectedEventId = id
                        currentRoute = "event_detail"
                      },
                      onBack = { currentRoute = "discover" }
                    )
                  }
                  currentRoute == "publish_event" -> {
                    PublishEventScreen(
                      viewModel = viewModel,
                      onBack = { currentRoute = "discover" }
                    )
                  }
                  currentRoute == "verify" -> {
                    VerifyProfileScreen(
                      viewModel = viewModel,
                      onBack = { currentRoute = "discover" }
                    )
                  }
                  currentRoute == "register" -> {
                    OnboardingRegisterScreen(
                      role = selectedUserRole ?: UserRole.MALE,
                      viewModel = viewModel,
                      onBack = { currentRoute = "discover" },
                      onRegistrationComplete = { currentRoute = "discover" }
                    )
                  }
                  currentRoute == "shortlist" -> {
                    ShortlistScreen(
                      viewModel = viewModel,
                      onProfileClick = { id ->
                        selectedProfileId = id
                        currentRoute = "profile_detail"
                      },
                      onBack = { currentRoute = "discover" }
                    )
                  }
                  currentRoute == "profile" -> {
                    UserProfileScreen(
                      viewModel = viewModel,
                      onLogout = {
                        viewModel.resetRegistration()
                      }
                    )
                  }
                  currentRoute == "profile_detail" && selectedProfileId != null -> {
                    ProfileDetailScreen(
                      profileId = selectedProfileId!!,
                      viewModel = viewModel,
                      onBack = { currentRoute = "discover" },
                      onOpenChat = {}
                    )
                  }
                  currentRoute == "event_detail" && selectedEventId != null -> {
                    EventDetailScreen(
                      eventId = selectedEventId!!,
                      viewModel = viewModel,
                      onBack = { currentRoute = "discover" }
                    )
                  }
                  else -> {
                    DiscoverScreen(
                      viewModel = viewModel,
                      onProfileClick = { id ->
                        selectedProfileId = id
                        currentRoute = "profile_detail"
                      },
                      onEventClick = { id ->
                        selectedEventId = id
                        currentRoute = "event_detail"
                      },
                      onOpenAgent = {
                        if (isAgentUser) {
                          currentRoute = "publish_event"
                        } else {
                          currentRoute = "agents"
                        }
                      },
                      onOpenVerify = { currentRoute = "verify" },
                      onOpenRegister = { viewModel.resetRegistration() },
                      onOpenShortlist = { currentRoute = "shortlist" }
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

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
  }
}
