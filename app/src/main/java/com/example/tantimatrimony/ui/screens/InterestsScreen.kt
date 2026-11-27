package com.example.tantimatrimony.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tantimatrimony.model.InterestRequest
import com.example.tantimatrimony.model.MatrimonyProfile
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterestsScreen(
  viewModel: MatrimonyViewModel,
  onProfileClick: (String) -> Unit,
  onBack: () -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val receivedRequests by viewModel.requestsReceivedList.collectAsState()
  val sentRequests by viewModel.requestsSentList.collectAsState()
  var selectedTab by remember { mutableIntStateOf(0) }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = { Text(AppStrings.get("interestsPageHeader", selectedLanguage), fontWeight = FontWeight.Bold) },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "interests_back_btn" }) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
          )
        )

        PrimaryTabRow(
          selectedTabIndex = selectedTab,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(AppStrings.get("requestsReceivedTab", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (receivedRequests.isNotEmpty()) {
                  Spacer(modifier = Modifier.width(6.dp))
                  Badge(containerColor = MaterialTheme.colorScheme.error) {
                    Text("${receivedRequests.size}", color = Color.White, fontSize = 11.sp)
                  }
                }
              }
            }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text(AppStrings.get("requestsSentTab", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
          )
        }
      }
    }
  ) { paddingValues ->
    when (selectedTab) {
      0 -> ReceivedInterestsContent(
        requests = receivedRequests,
        selectedLanguage = selectedLanguage,
        paddingValues = paddingValues,
        onProfileClick = onProfileClick,
        onAccept = { profileId, name ->
          viewModel.acceptInterest(profileId)
          Toast.makeText(context, "Accepted Interest from $name!", Toast.LENGTH_SHORT).show()
        },
        onDecline = { profileId ->
          viewModel.declineInterest(profileId)
          Toast.makeText(context, "Request Declined", Toast.LENGTH_SHORT).show()
        }
      )
      1 -> SentInterestsContent(
        requests = sentRequests,
        selectedLanguage = selectedLanguage,
        paddingValues = paddingValues,
        onProfileClick = onProfileClick
      )
    }
  }
}

@Composable
private fun ReceivedInterestsContent(
  requests: List<Pair<MatrimonyProfile, InterestRequest>>,
  selectedLanguage: String,
  paddingValues: PaddingValues,
  onProfileClick: (String) -> Unit,
  onAccept: (String, String) -> Unit,
  onDecline: (String) -> Unit
) {
  if (requests.isEmpty()) {
    EmptyInterestsBox(
      title = AppStrings.get("noRequestsReceived", selectedLanguage),
      subtitle = "When other members express interest in your profile, they will appear here.",
      paddingValues = paddingValues
    )
  } else {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      items(requests, key = { "${it.first.id}_${it.second.id}" }) { (partnerProfile, req) ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onProfileClick(partnerProfile.id) }
            .semantics { testTag = "received_interest_${partnerProfile.id}" }
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              val isImageUri = partnerProfile.photoPlaceholder.startsWith("http") || partnerProfile.photoPlaceholder.startsWith("content") || partnerProfile.photoPlaceholder.startsWith("file")

              if (isImageUri) {
                Box(
                  modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
                ) {
                  AsyncImage(
                    model = partnerProfile.photoPlaceholder,
                    contentDescription = partnerProfile.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                  )
                }
              } else {
                Box(
                  modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = partnerProfile.photoPlaceholder.ifBlank { "TM" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(partnerProfile.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                  if (partnerProfile.verified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                  }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  "${partnerProfile.age} Yrs • ${partnerProfile.location} • Gotra: ${partnerProfile.gotra}",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Text(
                text = "Namaste! Expressed interest in your profile on Tanti Matrimony.",
                fontSize = 13.sp,
                modifier = Modifier.padding(10.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = { onAccept(partnerProfile.id, partnerProfile.name) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.weight(1f).height(42.dp)
              ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.get("acceptBtn", selectedLanguage), fontSize = 13.sp, fontWeight = FontWeight.Bold)
              }

              OutlinedButton(
                onClick = { onDecline(partnerProfile.id) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                modifier = Modifier.weight(1f).height(42.dp)
              ) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.get("declineBtn", selectedLanguage), fontSize = 13.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SentInterestsContent(
  requests: List<Pair<MatrimonyProfile, InterestRequest>>,
  selectedLanguage: String,
  paddingValues: PaddingValues,
  onProfileClick: (String) -> Unit
) {
  if (requests.isEmpty()) {
    EmptyInterestsBox(
      title = AppStrings.get("noRequestsSent", selectedLanguage),
      subtitle = "Express interest on profiles in Discover to connect with Tanti Samaj families.",
      paddingValues = paddingValues
    )
  } else {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      items(requests, key = { "${it.first.id}_${it.second.id}" }) { (partnerProfile, req) ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onProfileClick(partnerProfile.id) }
            .semantics { testTag = "sent_interest_${partnerProfile.id}" }
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            val isImageUri = partnerProfile.photoPlaceholder.startsWith("http") || partnerProfile.photoPlaceholder.startsWith("content") || partnerProfile.photoPlaceholder.startsWith("file")

            if (isImageUri) {
              Box(
                modifier = Modifier
                  .size(52.dp)
                  .clip(CircleShape)
                  .background(Color.LightGray)
              ) {
                AsyncImage(
                  model = partnerProfile.photoPlaceholder,
                  contentDescription = partnerProfile.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
            } else {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = partnerProfile.photoPlaceholder.ifBlank { "TM" },
                  fontWeight = FontWeight.Bold,
                  fontSize = 18.sp,
                  color = MaterialTheme.colorScheme.onPrimaryContainer
                )
              }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(partnerProfile.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
              Spacer(modifier = Modifier.height(2.dp))
              Text("${partnerProfile.age} Yrs • ${partnerProfile.location}", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (req.status == "ACCEPTED") {
              Badge(containerColor = Color(0xFFE8F5E9)) {
                Text(
                  "Connected",
                  color = Color(0xFF2E7D32),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
              }
            } else {
              Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                  AppStrings.get("awaitingAcceptance", selectedLanguage),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  fontSize = 11.sp,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyInterestsBox(
  title: String,
  subtitle: String,
  paddingValues: PaddingValues
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(paddingValues)
      .padding(32.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(80.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          Icons.Default.Favorite,
          contentDescription = null,
          modifier = Modifier.size(42.dp),
          tint = MaterialTheme.colorScheme.primary
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        title,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        subtitle,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.outline,
        textAlign = TextAlign.Center
      )
    }
  }
}
