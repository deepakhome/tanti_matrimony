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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.model.ChatMessage
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
  profileId: String,
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val profiles by viewModel.profiles.collectAsState()
  val conversations by viewModel.userConversations.collectAsState()
  val profile = profiles.find { it.id == profileId }
  val targetName = profile?.name ?: ""

  val chatList = remember(conversations, profileId, targetName) {
    viewModel.getChatMessagesWith(profileId, targetName)
  }

  var textInput by remember { mutableStateOf("") }

  val icebreakers = listOf(
    AppStrings.get("icebreaker1", selectedLanguage),
    AppStrings.get("icebreaker2", selectedLanguage),
    AppStrings.get("icebreaker3", selectedLanguage),
    AppStrings.get("icebreaker4", selectedLanguage)
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = profile?.photoPlaceholder ?: "TM",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = profile?.name ?: AppStrings.get("chatsHeader", selectedLanguage),
                  fontWeight = FontWeight.Bold,
                  fontSize = 16.sp
                )
                if (profile?.verified == true) {
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    Icons.Default.Verified,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(15.dp)
                  )
                }
              }
              Text(
                text = if (profile != null) "${profile.age} Yrs • ${profile.location}" else AppStrings.get("connectedBadge", selectedLanguage),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "chat_detail_back" }) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
      )
    },
    bottomBar = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
      ) {
        // Jeevansathi / Shaadi Style Quick Icebreaker Reply Bar
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
          Text(
            text = AppStrings.get("quickReplyTitle", selectedLanguage),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.outline
          )
          Spacer(modifier = Modifier.height(4.dp))
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(icebreakers) { chipText ->
              SuggestionChip(
                onClick = {
                  viewModel.sendMessage(context, profileId, chipText, targetName)
                },
                label = { Text(chipText, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(12.dp)) }
              )
            }
          }
        }

        Surface(
          tonalElevation = 8.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = textInput,
              onValueChange = { textInput = it },
              placeholder = { Text(AppStrings.get("typeMessagePlaceholder", selectedLanguage)) },
              modifier = Modifier
                .weight(1f)
                .semantics { testTag = "chat_input_field" },
              shape = RoundedCornerShape(24.dp),
              singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
              onClick = {
                if (textInput.isNotBlank()) {
                  viewModel.sendMessage(context, profileId, textInput.trim(), targetName)
                  textInput = ""
                }
              },
              colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
              ),
              modifier = Modifier.semantics { testTag = "send_msg_btn" }
            ) {
              Icon(Icons.Default.Send, contentDescription = "Send")
            }
          }
        }
      }
    }
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      item {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF2E7D32))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              AppStrings.get("connectedBadge", selectedLanguage),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF1B5E20)
            )
          }
        }
      }

      items(chatList, key = { it.id }) { msg ->
        ChatBubble(msg = msg)
      }
    }
  }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
  val isMe = msg.isFromMe
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
  ) {
    Surface(
      shape = RoundedCornerShape(
        topStart = 16.dp,
        topEnd = 16.dp,
        bottomStart = if (isMe) 16.dp else 4.dp,
        bottomEnd = if (isMe) 4.dp else 16.dp
      ),
      color = if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.widthIn(max = 280.dp)
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = msg.message,
          fontSize = 14.sp,
          color = if (isMe) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
      }
    }
  }
}
