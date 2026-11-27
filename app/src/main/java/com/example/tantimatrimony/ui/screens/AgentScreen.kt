package com.example.tantimatrimony.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tantimatrimony.model.AgentDetail
import com.example.tantimatrimony.model.CommunityEvent
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel
import java.util.Calendar

fun isEventActive(endDateStr: String, createdTimestamp: Long): Boolean {
  val now = System.currentTimeMillis()
  val oneDayMillis = 86_400_000L // 24 hours in ms

  return try {
    val cleanDateStr = endDateStr.split("•").firstOrNull()?.trim() ?: endDateStr
    val parts = cleanDateStr.split("/")
    if (parts.size >= 3) {
      val day = parts[0].trim().toIntOrNull() ?: 1
      val month = parts[1].trim().toIntOrNull() ?: 1
      val yearStr = parts[2].trim().split(" ").firstOrNull() ?: "2024"
      val year = yearStr.toIntOrNull() ?: 2024

      val calendar = Calendar.getInstance()
      calendar.set(year, month - 1, day, 23, 59, 59)
      val endDateMillis = calendar.timeInMillis
      val expirationMillis = endDateMillis + oneDayMillis

      now <= expirationMillis
    } else {
      now <= (createdTimestamp + 30 * oneDayMillis)
    }
  } catch (_: Exception) {
    now <= (createdTimestamp + 30 * oneDayMillis)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentScreen(
  viewModel: MatrimonyViewModel,
  onEventClick: (String) -> Unit = {},
  onBack: () -> Unit
) {
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val agents by viewModel.agents.collectAsState()
  val communityEvents by viewModel.communityEvents.collectAsState()
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showBookingDialog by remember { mutableStateOf<AgentDetail?>(null) }
  var bookingSuccess by remember { mutableStateOf(false) }

  val activeCommunityEvents = remember(communityEvents) {
    communityEvents.filter { isEventActive(it.endDate, it.timestamp) }
  }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = { Text(AppStrings.get("bureauBannerTitle", selectedLanguage), fontWeight = FontWeight.Bold) },
          navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "agent_back_button" }) {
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
            text = { Text("Agents Details", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("Events Published", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
          )
        }
      }
    }
  ) { paddingValues ->
    when (selectedTab) {
      0 -> AgentsListContent(
        agents = agents,
        selectedLanguage = selectedLanguage,
        paddingValues = paddingValues,
        context = context,
        onBook = { agent -> showBookingDialog = agent }
      )
      1 -> PublishedEventsContent(
        events = activeCommunityEvents,
        paddingValues = paddingValues,
        onEventClick = onEventClick
      )
    }
  }

  if (showBookingDialog != null) {
    val agent = showBookingDialog!!
    AlertDialog(
      onDismissRequest = { showBookingDialog = null; bookingSuccess = false },
      title = { Text(AppStrings.get("bookConsultation", selectedLanguage)) },
      text = {
        if (bookingSuccess) {
          Text("Consultation request sent successfully to ${agent.agentName}. They will contact you shortly.")
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Request direct consultation with ${agent.bureauName} (${agent.agentName}).")
            Text("${AppStrings.get("specializationLabel", selectedLanguage)}: ${agent.specialization}", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
          }
        }
      },
      confirmButton = {
        if (!bookingSuccess) {
          Button(
            onClick = { bookingSuccess = true },
            modifier = Modifier.semantics { testTag = "confirm_booking_btn" }
          ) {
            Text(AppStrings.get("confirmRequest", selectedLanguage))
          }
        } else {
          Button(onClick = { showBookingDialog = null; bookingSuccess = false }) {
            Text(AppStrings.get("closeBtn", selectedLanguage))
          }
        }
      }
    )
  }
}

@Composable
private fun AgentsListContent(
  agents: List<AgentDetail>,
  selectedLanguage: String,
  paddingValues: PaddingValues,
  context: Context,
  onBook: (AgentDetail) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(paddingValues)
      .background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    items(agents, key = { it.id }) { agent ->
      AgentCard(
        agent = agent,
        selectedLanguage = selectedLanguage,
        onCall = {
          val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${agent.phone}"))
          try {
            context.startActivity(intent)
          } catch (_: Exception) {}
        },
        onWhatsApp = {
          val cleanPhone = agent.whatsapp.replace("+", "").replace(" ", "")
          val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$cleanPhone?text=Namaste,%20I%20am%20looking%20for%20a%20matrimonial%20match%20in%20Tanti%20community."))
          try {
            context.startActivity(intent)
          } catch (_: Exception) {}
        },
        onBook = {
          onBook(agent)
        }
      )
    }
  }
}

@Composable
private fun PublishedEventsContent(
  events: List<CommunityEvent>,
  paddingValues: PaddingValues,
  onEventClick: (String) -> Unit
) {
  if (events.isEmpty()) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .padding(32.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Event,
            contentDescription = null,
            modifier = Modifier.size(36.dp),
            tint = MaterialTheme.colorScheme.primary
          )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          "No Active Community Events",
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          "Official Vivah Sammelans and Kundali Milan meets published by agents will appear here.",
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.outline,
          textAlign = TextAlign.Center
        )
      }
    }
  } else {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      items(events, key = { it.id }) { item ->
        PrettyEventCard(item = item, onClick = { onEventClick(item.id) })
      }
    }
  }
}

@Composable
fun PrettyEventCard(
  item: CommunityEvent,
  onClick: () -> Unit = {}
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .semantics { testTag = "event_card_${item.id}" }
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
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
              .size(46.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.Campaign,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(26.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.title,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            if (item.agentName.isNotBlank()) {
              Spacer(modifier = Modifier.height(2.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Default.SupportAgent,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Organizer: ${item.agentName}",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Badge(containerColor = Color(0xFFE8F5E9)) {
          Text(
            "VERIFIED EVENT",
            color = Color(0xFF2E7D32),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // --- STYLED DATE & VENUE SURFACE BOX ---
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.PlayCircle,
              contentDescription = null,
              tint = Color(0xFF2E7D32),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start: ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            Text(
              item.startDate.ifBlank { "Upcoming Date & Time" },
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.StopCircle,
              contentDescription = null,
              tint = Color(0xFFD32F2F),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("End:   ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
            Text(
              item.endDate.ifBlank { "Upcoming Date & Time" },
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Venue: ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
              item.location.ifBlank { "Patna, Bihar" },
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "View Event Details & Agenda",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }
  }
}

@Composable
fun AgentCard(
  agent: AgentDetail,
  selectedLanguage: String = "English",
  onCall: () -> Unit,
  onWhatsApp: () -> Unit,
  onBook: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .semantics { testTag = "agent_card_${agent.id}" }
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val isImageUri = agent.photoPlaceholder.startsWith("http") ||
            agent.photoPlaceholder.startsWith("content") ||
            agent.photoPlaceholder.startsWith("file")

          if (isImageUri) {
            Box(
              modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
            ) {
              AsyncImage(
                model = agent.photoPlaceholder,
                contentDescription = agent.agentName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
          } else {
            Box(
              modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(28.dp)
              )
            }
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = agent.agentName,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = agent.bureauName,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        if (agent.verifiedB2B) {
          Spacer(modifier = Modifier.width(8.dp))
          Badge(containerColor = Color(0xFFE8F5E9)) {
            Text(
              AppStrings.get("verifiedAgentBadge", selectedLanguage),
              color = Color(0xFF2E7D32),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            AgentStatPill(
              icon = Icons.Default.LocationOn,
              label = AppStrings.get("stateLocation", selectedLanguage),
              value = agent.location,
              modifier = Modifier.weight(1f)
            )
            AgentStatPill(
              icon = Icons.Default.WorkHistory,
              label = AppStrings.get("experienceLabel", selectedLanguage),
              value = "${agent.experienceYears} Years",
              modifier = Modifier.weight(1f)
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            AgentStatPill(
              icon = Icons.Default.Celebration,
              label = AppStrings.get("successfulWeddingsLabel", selectedLanguage),
              value = if (agent.successfulWeddings.isNotBlank()) agent.successfulWeddings else "50+",
              modifier = Modifier.weight(1f)
            )
            AgentStatPill(
              icon = Icons.Default.Payments,
              label = AppStrings.get("feesChargedLabel", selectedLanguage),
              value = if (agent.feesCharged.isNotBlank()) agent.feesCharged else "Nominal Fee",
              modifier = Modifier.weight(1f)
            )
          }
        }
      }

      if (agent.bio.isNotBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = agent.bio,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis
        )
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = onCall,
          modifier = Modifier.weight(1f).height(40.dp)
        ) {
          Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(AppStrings.get("callBtn", selectedLanguage), fontSize = 12.sp, maxLines = 1)
        }

        OutlinedButton(
          onClick = onWhatsApp,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF2E7D32)),
          modifier = Modifier.weight(1f).height(40.dp)
        ) {
          Icon(Icons.Default.ChatBubble, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("WhatsApp", fontSize = 12.sp, maxLines = 1)
        }

        Button(
          onClick = onBook,
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1f).height(40.dp).semantics { testTag = "book_consultation_btn_${agent.id}" }
        ) {
          Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(AppStrings.get("consultBtn", selectedLanguage), fontSize = 12.sp, maxLines = 1, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun AgentStatPill(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(16.dp)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Column {
      Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
      Text(
        value,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
