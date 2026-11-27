package com.example.tantimatrimony.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import java.util.Calendar

data class PostedEventItem(
  val id: String,
  val title: String,
  val startDate: String,
  val endDate: String,
  val location: String,
  val details: String,
  val timestamp: Long = System.currentTimeMillis()
)

fun parseDateTimeToMillis(dateTimeStr: String): Long {
  return try {
    val parts = dateTimeStr.split("•")
    val datePart = parts[0].trim()
    val timePart = if (parts.size > 1) parts[1].trim() else "10:00 AM"

    val dateTokens = datePart.split("/")
    val day = dateTokens[0].trim().toIntOrNull() ?: 1
    val month = dateTokens[1].trim().toIntOrNull() ?: 1
    val yearStr = dateTokens[2].trim().split(" ").firstOrNull() ?: "2024"
    val year = yearStr.toIntOrNull() ?: 2024

    var hour = 10
    var minute = 0

    val timeTokens = timePart.split(" ")
    if (timeTokens.isNotEmpty()) {
      val hm = timeTokens[0].split(":")
      if (hm.size >= 2) {
        hour = hm[0].toIntOrNull() ?: 10
        minute = hm[1].toIntOrNull() ?: 0
      }
      if (timeTokens.size > 1) {
        val amPm = timeTokens[1].uppercase()
        if (amPm == "PM" && hour < 12) hour += 12
        if (amPm == "AM" && hour == 12) hour = 0
      }
    }

    val cal = Calendar.getInstance()
    cal.set(year, month - 1, day, hour, minute, 0)
    cal.timeInMillis
  } catch (_: Exception) {
    System.currentTimeMillis()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishEventScreen(
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val communityEvents by viewModel.communityEvents.collectAsState()
  val agentName = viewModel.currentUserName.ifBlank { "Pandit Ramchandra Tanti" }
  val agentId = viewModel.currentUserId

  var eventTitleInput by remember { mutableStateOf("") }
  var startDateText by remember { mutableStateOf("24/11/2024 • 10:00 AM") }
  var endDateText by remember { mutableStateOf("24/11/2024 • 05:00 PM") }

  var eventState by remember { mutableStateOf("Bihar") }
  var eventDistrict by remember { mutableStateOf("Patna") }
  var eventVenueAddress by remember { mutableStateOf("Tanti Samaj Bhawan, Kankarbagh") }
  var eventDetailsInput by remember { mutableStateOf("Annual Tanti Samaj Vivah Sammelan & Kundali Milan Kendra. All families are cordially invited.") }

  var eventToDelete by remember { mutableStateOf<CommunityEvent?>(null) }

  val myAgentEvents = remember(communityEvents, agentName, agentId) {
    communityEvents.filter { event ->
      (agentId.isNotBlank() && event.agentId == agentId) ||
        (agentName.isNotBlank() && event.agentName.equals(agentName, ignoreCase = true))
    }
  }

  // State to District / City mapping for Indian States
  val stateDistrictsMap = com.example.tantimatrimony.util.IndianStatesData.statesAndDistrictsMap

  // Calendar setup for Start and End Date pickers
  val calendar = Calendar.getInstance()

  val startDatePickerDialog = DatePickerDialog(
    context,
    { _, year, month, dayOfMonth ->
      val formattedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
      TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
          val amPm = if (hourOfDay >= 12) "PM" else "AM"
          val hour12 = if (hourOfDay % 12 == 0) 12 else hourOfDay % 12
          val formattedTime = String.format("%02d:%02d %s", hour12, minute, amPm)
          startDateText = "$formattedDate • $formattedTime"
        },
        10, 0, false
      ).show()
    },
    calendar.get(Calendar.YEAR),
    calendar.get(Calendar.MONTH),
    calendar.get(Calendar.DAY_OF_MONTH)
  )

  val endDatePickerDialog = DatePickerDialog(
    context,
    { _, year, month, dayOfMonth ->
      val formattedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
      TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
          val amPm = if (hourOfDay >= 12) "PM" else "AM"
          val hour12 = if (hourOfDay % 12 == 0) 12 else hourOfDay % 12
          val formattedTime = String.format("%02d:%02d %s", hour12, minute, amPm)
          val candidateEndDate = "$formattedDate • $formattedTime"

          val startMillis = parseDateTimeToMillis(startDateText)
          val endMillis = parseDateTimeToMillis(candidateEndDate)

          if (endMillis < startMillis) {
            Toast.makeText(context, "End Date & Time cannot be before Start Date & Time. Please select a valid End Date.", Toast.LENGTH_LONG).show()
          } else {
            endDateText = candidateEndDate
          }
        },
        17, 0, false
      ).show()
    },
    calendar.get(Calendar.YEAR),
    calendar.get(Calendar.MONTH),
    calendar.get(Calendar.DAY_OF_MONTH)
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(AppStrings.get("publishEventTitle", selectedLanguage), fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "publish_event_back" }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
      )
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

      // --- FORM CARD ---
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Create New Event Post", fontWeight = FontWeight.Bold, fontSize = 16.sp)
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

          OutlinedTextField(
            value = eventTitleInput,
            onValueChange = { eventTitleInput = it },
            label = { Text("Event Title *") },
            placeholder = { Text("e.g. Tanti Samaj Vivah Sammelan & Kundali Milan") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )

          // --- START DATE & END DATE CALENDAR PICKERS ---
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = startDateText,
              onValueChange = {},
              readOnly = true,
              label = { Text("Start Date & Time *") },
              trailingIcon = {
                IconButton(onClick = { startDatePickerDialog.show() }) {
                  Icon(Icons.Default.CalendarToday, contentDescription = "Pick Start Date")
                }
              },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true
            )

            OutlinedTextField(
              value = endDateText,
              onValueChange = {},
              readOnly = true,
              label = { Text("End Date & Time *") },
              trailingIcon = {
                IconButton(onClick = { endDatePickerDialog.show() }) {
                  Icon(Icons.Default.Event, contentDescription = "Pick End Date")
                }
              },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true
            )
          }

          // --- STATE & DISTRICT / CITY DROPDOWNS ---
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            EventDropdownField(
              label = "State *",
              options = stateDistrictsMap.keys.toList(),
              selected = eventState,
              onSelected = {
                eventState = it
                eventDistrict = stateDistrictsMap[it]?.firstOrNull() ?: "Patna"
              },
              modifier = Modifier.weight(1f)
            )

            EventDropdownField(
              label = "District / City *",
              options = stateDistrictsMap[eventState] ?: listOf("Patna"),
              selected = eventDistrict,
              onSelected = { eventDistrict = it },
              modifier = Modifier.weight(1f)
            )
          }

          OutlinedTextField(
            value = eventVenueAddress,
            onValueChange = { eventVenueAddress = it },
            label = { Text("Venue / Hall Address *") },
            placeholder = { Text("e.g. Tanti Samaj Bhawan, Kankarbagh") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )

          OutlinedTextField(
            value = eventDetailsInput,
            onValueChange = { eventDetailsInput = it },
            label = { Text("Event Description & Contact Details *") },
            placeholder = { Text("Describe the program schedule, registration details, and contact person...") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 4
          )

          Spacer(modifier = Modifier.height(6.dp))

          Button(
            onClick = {
              if (eventTitleInput.isBlank()) {
                Toast.makeText(context, "Please enter event title", Toast.LENGTH_SHORT).show()
                return@Button
              }

              val startMillis = parseDateTimeToMillis(startDateText)
              val endMillis = parseDateTimeToMillis(endDateText)

              if (endMillis < startMillis) {
                Toast.makeText(context, "End Date & Time cannot be before Start Date & Time. Please select a valid End Date.", Toast.LENGTH_LONG).show()
                return@Button
              }

              val fullLocation = listOfNotNull(
                eventVenueAddress.takeIf { it.isNotBlank() },
                eventDistrict.takeIf { it.isNotBlank() },
                eventState.takeIf { it.isNotBlank() }
              ).joinToString(", ")

              val newEvent = CommunityEvent(
                id = "event_${System.currentTimeMillis()}",
                title = eventTitleInput.trim(),
                agentName = agentName,
                agentId = agentId,
                startDate = startDateText,
                endDate = endDateText,
                state = eventState,
                district = eventDistrict,
                venueAddress = eventVenueAddress,
                location = fullLocation,
                details = eventDetailsInput.trim(),
                timestamp = System.currentTimeMillis()
              )

              viewModel.postAgentEvent(context, newEvent)

              eventTitleInput = ""
              Toast.makeText(context, "Community Event published & broadcast to Tanti Samaj Network!", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .semantics { testTag = "btn_publish_event" },
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publish & Send Push Notification", fontWeight = FontWeight.Bold, fontSize = 14.sp)
          }
        }
      }

      // --- RECENTLY PUBLISHED EVENTS LIST (AGENT PROFILE SPECIFIC) ---
      Text(
        text = "Your Published Community Events",
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onBackground
      )

      if (myAgentEvents.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Text("You haven't published any community events yet.", color = MaterialTheme.colorScheme.outline)
        }
      } else {
        myAgentEvents.forEach { item ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = item.title,
                  fontWeight = FontWeight.Bold,
                  fontSize = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                  onClick = { eventToDelete = item },
                  modifier = Modifier.semantics { testTag = "btn_delete_event_${item.id}" }
                ) {
                  Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Event",
                    tint = MaterialTheme.colorScheme.error
                  )
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF2E7D32))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Start: ${item.startDate}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

                  Spacer(modifier = Modifier.width(12.dp))

                  Icon(Icons.Default.StopCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFD32F2F))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("End: ${item.endDate}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(item.location, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
              }

              if (item.details.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(item.details, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }
  }

  if (eventToDelete != null) {
    val targetEvent = eventToDelete!!
    AlertDialog(
      onDismissRequest = { eventToDelete = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Delete Community Event")
        }
      },
      text = {
        Text("Are you sure you want to delete '${targetEvent.title}'? This event will be permanently removed from all places across Tanti Matrimony Network.")
      },
      confirmButton = {
        Button(
          onClick = {
            val id = targetEvent.id
            eventToDelete = null
            viewModel.deleteCommunityEvent(id)
            Toast.makeText(context, "Community Event deleted successfully.", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
          Text("Delete Event")
        }
      },
      dismissButton = {
        TextButton(onClick = { eventToDelete = null }) {
          Text("Cancel")
        }
      }
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDropdownField(
  label: String,
  options: List<String>,
  selected: String,
  onSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
    modifier = modifier
  ) {
    OutlinedTextField(
      value = selected,
      onValueChange = {},
      readOnly = true,
      label = { Text(label) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier = Modifier
        .menuAnchor()
        .fillMaxWidth(),
      singleLine = true
    )
    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false }
    ) {
      options.forEach { selectionOption ->
        DropdownMenuItem(
          text = { Text(selectionOption) },
          onClick = {
            onSelected(selectionOption)
            expanded = false
          }
        )
      }
    }
  }
}
