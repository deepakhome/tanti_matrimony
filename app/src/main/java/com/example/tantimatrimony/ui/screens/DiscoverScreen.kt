package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tantimatrimony.model.CommunityEvent
import com.example.tantimatrimony.model.MatrimonyProfile
import com.example.tantimatrimony.model.UserRole
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
  viewModel: MatrimonyViewModel,
  onProfileClick: (String) -> Unit,
  onEventClick: (String) -> Unit = {},
  onOpenAgent: () -> Unit = {},
  onOpenVerify: () -> Unit = {},
  onOpenRegister: () -> Unit = {},
  onOpenShortlist: () -> Unit = {}
) {
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val profiles by viewModel.filteredProfiles.collectAsState()
  val communityEvents by viewModel.communityEvents.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val selectedGender by viewModel.selectedGenderFilter.collectAsState()
  val verifiedOnly by viewModel.verifiedOnlyFilter.collectAsState()
  val selectedUserRole by viewModel.selectedUserRole.collectAsState()
  var showLogoutDialog by remember { mutableStateOf(false) }

  val activeEvents = remember(communityEvents) {
    communityEvents.filter { isEventActive(it.endDate, it.timestamp) }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(AppStrings.get("discoverTitle", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
              AppStrings.get("discoverSubtitle", selectedLanguage),
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
          }
        },
        actions = {
          IconButton(
            onClick = onOpenVerify,
            modifier = Modifier.semantics { testTag = "verify_badge_icon" }
          ) {
            Icon(
              Icons.Default.Verified,
              contentDescription = "Verify",
              tint = Color(0xFF2E7D32)
            )
          }
          IconButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.semantics { testTag = "logout_top_btn" }
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Logout,
              contentDescription = "Logout",
              tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
      )
    }
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

      // --- FEATURED COMMUNITY EVENT(S) CAROUSEL SECTION ---
      if (activeEvents.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Default.Campaign,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Upcoming Community Events",
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onBackground
                )
              }
              if (activeEvents.size > 1) {
                Text(
                  text = "Swipe ➔",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }

            if (activeEvents.size == 1) {
              DiscoverEventCard(
                event = activeEvents.first(),
                onClick = { onEventClick(activeEvents.first().id) },
                modifier = Modifier.fillMaxWidth()
              )
            } else {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                items(activeEvents, key = { it.id }) { eventItem ->
                  DiscoverEventCard(
                    event = eventItem,
                    onClick = { onEventClick(eventItem.id) },
                    modifier = Modifier.widthIn(max = 300.dp)
                  )
                }
              }
            }
          }
        }
      }

      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { viewModel.searchQuery.value = it },
          placeholder = { Text(AppStrings.get("searchPlaceholder", selectedLanguage), fontSize = 13.sp) },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
              }
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "search_input_field" },
          shape = RoundedCornerShape(12.dp),
          singleLine = true
        )
      }

      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          item {
            FilterChip(
              selected = selectedGender == "All",
              onClick = { viewModel.selectedGenderFilter.value = "All" },
              label = { Text(AppStrings.get("allProfiles", selectedLanguage), fontSize = 12.sp) }
            )
          }
          if (selectedUserRole == UserRole.AGENT || selectedUserRole == null) {
            item {
              FilterChip(
                selected = selectedGender == "Female",
                onClick = { viewModel.selectedGenderFilter.value = "Female" },
                label = { Text(AppStrings.get("bridesFemale", selectedLanguage), fontSize = 12.sp) }
              )
            }
            item {
              FilterChip(
                selected = selectedGender == "Male",
                onClick = { viewModel.selectedGenderFilter.value = "Male" },
                label = { Text(AppStrings.get("groomsMale", selectedLanguage), fontSize = 12.sp) }
              )
            }
          } else if (selectedUserRole == UserRole.MALE) {
            item {
              FilterChip(
                selected = true,
                onClick = {},
                label = { Text(AppStrings.get("brideMatches", selectedLanguage), fontSize = 12.sp) }
              )
            }
          } else if (selectedUserRole == UserRole.FEMALE) {
            item {
              FilterChip(
                selected = true,
                onClick = {},
                label = { Text(AppStrings.get("groomMatches", selectedLanguage), fontSize = 12.sp) }
              )
            }
          }
          item {
            FilterChip(
              selected = verifiedOnly,
              onClick = { viewModel.verifiedOnlyFilter.value = !verifiedOnly },
              label = { Text(AppStrings.get("verifiedOnly", selectedLanguage), fontSize = 12.sp) },
              leadingIcon = { Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(14.dp)) }
            )
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            AppStrings.get("featuredProfiles", selectedLanguage),
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onBackground
          )
          Text(
            "${profiles.size} Profiles",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
          )
        }
      }

      if (profiles.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                Icons.Default.SearchOff,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.outline
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(AppStrings.get("noMatchingProfiles", selectedLanguage), color = MaterialTheme.colorScheme.outline, fontSize = 13.sp)
            }
          }
        }
      } else {
        items(profiles, key = { it.id }) { profile ->
          ProfileCard(
            profile = profile,
            selectedLanguage = selectedLanguage,
            onClick = { onProfileClick(profile.id) },
            onShortlistClick = { viewModel.toggleShortlist(profile.id) }
          )
        }
      }
    }
  }

  if (showLogoutDialog) {
    AlertDialog(
      onDismissRequest = { showLogoutDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFF800020))
          Spacer(modifier = Modifier.width(8.dp))
          Text(AppStrings.get("logoutDialogTitle", selectedLanguage))
        }
      },
      text = { Text(AppStrings.get("logoutDialogMsg", selectedLanguage)) },
      confirmButton = {
        Button(
          onClick = {
            showLogoutDialog = false
            viewModel.resetRegistration()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020))
        ) {
          Text(AppStrings.get("logout", selectedLanguage))
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutDialog = false }) {
          Text(AppStrings.get("cancelBtn", selectedLanguage))
        }
      }
    )
  }
}

@Composable
fun DiscoverEventCard(
  event: CommunityEvent,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .clickable(onClick = onClick)
      .semantics { testTag = "discover_event_card_${event.id}" }
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.Campaign,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(20.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = event.title,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            if (event.agentName.isNotBlank()) {
              Text(
                text = "By ${event.agentName}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(6.dp))
        Badge(containerColor = Color(0xFFE8F5E9)) {
          Text(
            "EVENT",
            color = Color(0xFF2E7D32),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(8.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = event.startDate.ifBlank { "Upcoming Date" },
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = event.location.ifBlank { "Patna, Bihar" },
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.outline,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Tap to view schedule ➔",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
      }
    }
  }
}

@Composable
fun ProfileCard(
  profile: MatrimonyProfile,
  selectedLanguage: String = "English",
  onClick: () -> Unit,
  onShortlistClick: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .semantics { testTag = "profile_card_${profile.id}" }
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val isImageUri = profile.photoPlaceholder.startsWith("http") ||
            profile.photoPlaceholder.startsWith("content") ||
            profile.photoPlaceholder.startsWith("file")

          if (isImageUri) {
            Box(
              modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.LightGray)
            ) {
              AsyncImage(
                model = profile.photoPlaceholder,
                contentDescription = profile.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
          } else {
            val initials = profile.photoPlaceholder.ifBlank {
              profile.name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "TM" }
            }.take(2)

            Box(
              modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = initials,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = profile.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              if (profile.verified) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  Icons.Default.Verified,
                  contentDescription = "Verified Profile",
                  tint = Color(0xFF2E7D32),
                  modifier = Modifier.size(15.dp)
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${profile.age} Yrs • ${profile.height} • ${profile.maritalStatus.ifBlank { "Never Married" }}",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${profile.community} • Gotra: ${profile.gotra}",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(
          onClick = onShortlistClick,
          modifier = Modifier
            .size(36.dp)
            .semantics { testTag = "shortlist_btn_${profile.id}" }
        ) {
          Icon(
            imageVector = if (profile.isShortlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Shortlist",
            tint = if (profile.isShortlisted) Color.Red else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // --- Compact Attribute Box ---
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          ProfileStatItem(
            icon = Icons.Default.Work,
            label = AppStrings.get("professionLabel", selectedLanguage),
            value = profile.profession,
            modifier = Modifier.weight(1f)
          )

          Box(
            modifier = Modifier
              .width(1.dp)
              .height(24.dp)
              .background(MaterialTheme.colorScheme.outlineVariant)
          )

          Spacer(modifier = Modifier.width(6.dp))

          ProfileStatItem(
            icon = Icons.Default.School,
            label = AppStrings.get("educationLabel", selectedLanguage),
            value = profile.education,
            modifier = Modifier.weight(1f)
          )

          Box(
            modifier = Modifier
              .width(1.dp)
              .height(24.dp)
              .background(MaterialTheme.colorScheme.outlineVariant)
          )

          Spacer(modifier = Modifier.width(6.dp))

          ProfileStatItem(
            icon = Icons.Default.AutoAwesome,
            label = AppStrings.get("horoscopeTitle", selectedLanguage),
            value = "${profile.kundaliMatchScore}% ${AppStrings.get("gunaMatch", selectedLanguage)}",
            isHighlight = true,
            modifier = Modifier.weight(1f)
          )
        }
      }

      if (profile.bio.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = profile.bio,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              Icons.Default.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = profile.location,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "View Details",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(13.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatItem(
  icon: ImageVector,
  label: String,
  value: String,
  isHighlight: Boolean = false,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (isHighlight) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(14.dp)
    )
    Spacer(modifier = Modifier.width(4.dp))
    Column {
      Text(
        text = label,
        fontSize = 9.sp,
        color = MaterialTheme.colorScheme.outline,
        maxLines = 1
      )
      Text(
        text = value,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = if (isHighlight) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
