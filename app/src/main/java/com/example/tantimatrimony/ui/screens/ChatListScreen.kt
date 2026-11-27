package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.model.ChatMessage
import com.example.tantimatrimony.model.InterestRequest
import com.example.tantimatrimony.model.MatrimonyProfile
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
  viewModel: MatrimonyViewModel,
  onOpenChat: (String) -> Unit,
  onBack: () -> Unit
) {
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val activeChats by viewModel.userConversations.collectAsState()
  val receivedRequests by viewModel.requestsReceivedList.collectAsState()
  val sentRequests by viewModel.requestsSentList.collectAsState()
  var selectedTab by remember { mutableStateOf(0) }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = { Text(AppStrings.get("chatsHeader", selectedLanguage)) },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "chat_list_back" }) {
              Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            text = { Text(AppStrings.get("activeChatsTab", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(AppStrings.get("requestsReceivedTab", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (receivedRequests.isNotEmpty()) {
                  Spacer(modifier = Modifier.width(4.dp))
                  Badge(containerColor = MaterialTheme.colorScheme.error) {
                    Text("${receivedRequests.size}", color = Color.White)
                  }
                }
              }
            }
          )
          Tab(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            text = { Text(AppStrings.get("requestsSentTab", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 13.sp) }
          )
        }
      }
    }
  ) { paddingValues ->
    when (selectedTab) {
      0 -> ActiveChatsTabContent(
        activeChats = activeChats,
        selectedLanguage = selectedLanguage,
        paddingValues = paddingValues,
        onOpenChat = onOpenChat
      )
      1 -> ReceivedRequestsTabContent(
        requests = receivedRequests,
        selectedLanguage = selectedLanguage,
        paddingValues = paddingValues,
        onAccept = { profileId ->
          viewModel.acceptInterest(profileId)
          onOpenChat(profileId)
        },
        onDecline = { profileId ->
          viewModel.declineInterest(profileId)
        }
      )
      2 -> SentRequestsTabContent(
        requests = sentRequests,
        selectedLanguage = selectedLanguage,
        paddingValues = paddingValues
      )
    }
  }
}

@Composable
private fun ActiveChatsTabContent(
  activeChats: List<Pair<MatrimonyProfile, ChatMessage>>,
  selectedLanguage: String,
  paddingValues: PaddingValues,
  onOpenChat: (String) -> Unit
) {
  if (activeChats.isEmpty()) {
    EmptyChatsBox(
      title = AppStrings.get("noChatsFound", selectedLanguage),
      subtitle = AppStrings.get("startChatPrompt", selectedLanguage),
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
      item {
        Text(
          text = AppStrings.get("recentChatsTitle", selectedLanguage),
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.primary
        )
      }

      items(activeChats, key = { it.first.id }) { (partnerProfile, lastMsgObj) ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenChat(partnerProfile.id) }
            .semantics { testTag = "chat_item_${partnerProfile.id}" }
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = partnerProfile.photoPlaceholder,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = partnerProfile.name,
                  fontWeight = FontWeight.Bold,
                  fontSize = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                if (partnerProfile.verified) {
                  Icon(
                    Icons.Default.Verified,
                    contentDescription = "Verified Member",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(16.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(4.dp))

              Text(
                text = lastMsgObj.message,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Normal,
                maxLines = 1
              )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
              Icons.Default.ChevronRight,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.outline
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ReceivedRequestsTabContent(
  requests: List<Pair<MatrimonyProfile, InterestRequest>>,
  selectedLanguage: String,
  paddingValues: PaddingValues,
  onAccept: (String) -> Unit,
  onDecline: (String) -> Unit
) {
  if (requests.isEmpty()) {
    EmptyChatsBox(
      title = AppStrings.get("noRequestsReceived", selectedLanguage),
      subtitle = AppStrings.get("startChatPrompt", selectedLanguage),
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
      items(requests, key = { it.first.id }) { (partnerProfile, req) ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = partnerProfile.photoPlaceholder,
                  fontWeight = FontWeight.Bold,
                  fontSize = 18.sp,
                  color = MaterialTheme.colorScheme.onPrimaryContainer
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(partnerProfile.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                  "${partnerProfile.age} Yrs • ${partnerProfile.location}",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.outline
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Text(
                text = "Namaste! Expressed interest in your profile on Tanti Matrimony.",
                fontSize = 13.sp,
                modifier = Modifier.padding(10.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Button(
                onClick = { onAccept(partnerProfile.id) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.weight(1f).height(40.dp)
              ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(AppStrings.get("acceptBtn", selectedLanguage), fontSize = 13.sp)
              }

              OutlinedButton(
                onClick = { onDecline(partnerProfile.id) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
                modifier = Modifier.weight(1f).height(40.dp)
              ) {
                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(AppStrings.get("declineBtn", selectedLanguage), fontSize = 13.sp)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SentRequestsTabContent(
  requests: List<Pair<MatrimonyProfile, InterestRequest>>,
  selectedLanguage: String,
  paddingValues: PaddingValues
) {
  if (requests.isEmpty()) {
    EmptyChatsBox(
      title = AppStrings.get("noRequestsSent", selectedLanguage),
      subtitle = AppStrings.get("startChatPrompt", selectedLanguage),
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
      items(requests, key = { it.first.id }) { (partnerProfile, req) ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = partnerProfile.photoPlaceholder,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(partnerProfile.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
              Spacer(modifier = Modifier.height(2.dp))
              Text("Expressed interest on Tanti Matrimony.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline, maxLines = 1)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
              Text(
                AppStrings.get("awaitingAcceptance", selectedLanguage),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyChatsBox(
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
          Icons.Default.ChatBubbleOutline,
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
