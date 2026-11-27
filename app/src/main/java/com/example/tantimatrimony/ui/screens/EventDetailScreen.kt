package com.example.tantimatrimony.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.model.CommunityEvent
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
  eventId: String,
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val communityEvents by viewModel.communityEvents.collectAsState()

  val event = communityEvents.find { it.id == eventId } ?: CommunityEvent(
    id = eventId,
    title = "Tanti Samaj Vivah Sammelan",
    agentName = "Pandit Ramchandra Tanti",
    startDate = "15/12/2024 • 10:00 AM",
    endDate = "15/12/2024 • 06:00 PM",
    state = "Bihar",
    district = "Patna",
    venueAddress = "Tanti Samaj Community Hall, Kankarbagh",
    location = "Patna, Bihar",
    details = "Annual matrimonial meet for all Tanti Samaj families. Horoscope matching and family introductions available."
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(AppStrings.get("publishEventTitle", selectedLanguage), fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "event_detail_back" }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = {
              val shareText = "Official Tanti Samaj Event:\n*${event.title}*\n\nStart: ${event.startDate}\nEnd: ${event.endDate}\nVenue: ${event.location}\n\nOrganizer: ${event.agentName}\nDetails: ${event.details}"
              val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
              }
              context.startActivity(Intent.createChooser(intent, "Share Event Details"))
            }
          ) {
            Icon(Icons.Default.Share, contentDescription = "Share")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
      )
    },
    bottomBar = {
      Surface(
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = {
              val shareText = "Official Tanti Samaj Event:\n*${event.title}*\n\nStart: ${event.startDate}\nEnd: ${event.endDate}\nVenue: ${event.location}\n\nOrganizer: ${event.agentName}"
              val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
              }
              context.startActivity(Intent.createChooser(intent, "Share Event"))
            },
            modifier = Modifier.weight(1f).height(48.dp)
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share Event", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = {
              val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919835000000"))
              try { context.startActivity(intent) } catch (_: Exception) {}
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f).height(48.dp)
          ) {
            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Call Organizer", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  ) { paddingValues ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .verticalScroll(rememberScrollState())
        .background(MaterialTheme.colorScheme.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // --- HERO HEADER CARD ---
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(68.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.Campaign,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(38.dp)
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = event.title,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.SupportAgent,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Organizer: ${event.agentName.ifBlank { "Tanti Samaj Kendra" }}",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Badge(containerColor = Color(0xFFE8F5E9)) {
            Text(
              "VERIFIED COMMUNITY EVENT",
              color = Color(0xFF2E7D32),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }

      // --- STYLED DATE & TIMINGS CARD ---
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Event Schedule & Timings", fontWeight = FontWeight.Bold, fontSize = 16.sp)
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.PlayCircle,
              contentDescription = null,
              tint = Color(0xFF2E7D32),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start Date & Time:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              event.startDate.ifBlank { "Upcoming Date" },
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.StopCircle,
              contentDescription = null,
              tint = Color(0xFFD32F2F),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("End Date & Time:  ", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              event.endDate.ifBlank { "Upcoming Date" },
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }

      // --- VENUE & LOCATION CARD ---
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Venue & Address", fontWeight = FontWeight.Bold, fontSize = 16.sp)
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          Text(
            text = event.venueAddress.ifBlank { "Tanti Samaj Bhawan" },
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )

          Text(
            text = "${event.district.ifBlank { "Patna" }}, ${event.state.ifBlank { "Bihar" }}",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.outline
          )
        }
      }

      // --- EVENT DESCRIPTION & INSTRUCTIONS CARD ---
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Program Description & Details", fontWeight = FontWeight.Bold, fontSize = 16.sp)
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          Text(
            text = event.details.ifBlank { "Official matrimonial meet for all Tanti Samaj families." },
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}
