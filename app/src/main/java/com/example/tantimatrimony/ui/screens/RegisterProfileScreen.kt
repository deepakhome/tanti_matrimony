package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.model.MatrimonyProfile
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterProfileScreen(
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit
) {
  var name by remember { mutableStateOf("") }
  var age by remember { mutableStateOf("") }
  var gender by remember { mutableStateOf("Female") }
  var gotra by remember { mutableStateOf("") }
  var profession by remember { mutableStateOf("") }
  var education by remember { mutableStateOf("") }
  var location by remember { mutableStateOf("") }
  var income by remember { mutableStateOf("5-10 LPA") }
  var height by remember { mutableStateOf("5'5\"") }
  var bio by remember { mutableStateOf("") }
  var family by remember { mutableStateOf("") }
  var registered by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Register New Profile") },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "register_back_btn" }) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Create Matrimony Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
          Text("Add your details or your family member's details to the Tanti Samaj Matrimony network.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)

          OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_name" },
            singleLine = true
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = age,
              onValueChange = { age = it },
              label = { Text("Age") },
              modifier = Modifier.weight(1f).semantics { testTag = "reg_age" },
              singleLine = true
            )
            OutlinedTextField(
              value = gender,
              onValueChange = { gender = it },
              label = { Text("Gender (Male/Female)") },
              modifier = Modifier.weight(1f).semantics { testTag = "reg_gender" },
              singleLine = true
            )
          }

          OutlinedTextField(
            value = gotra,
            onValueChange = { gotra = it },
            label = { Text("Gotra (e.g. Kashyap)") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_gotra" },
            singleLine = true
          )

          OutlinedTextField(
            value = profession,
            onValueChange = { profession = it },
            label = { Text("Profession") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_profession" },
            singleLine = true
          )

          OutlinedTextField(
            value = education,
            onValueChange = { education = it },
            label = { Text("Education") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_education" },
            singleLine = true
          )

          OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location (City, State)") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_location" },
            singleLine = true
          )

          OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Bio / Partner Expectations") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_bio" }
          )

          OutlinedTextField(
            value = family,
            onValueChange = { family = it },
            label = { Text("Family Background") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "reg_family" }
          )

          if (registered) {
            Text("Profile registered successfully!", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = {
              if (name.isNotBlank()) {
                val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()
                val newProfile = MatrimonyProfile(
                  id = "p_${System.currentTimeMillis()}",
                  name = name,
                  age = age.toIntOrNull() ?: 25,
                  gender = gender,
                  gotra = gotra.ifBlank { "Kashyap" },
                  community = "Tanti Samaj",
                  profession = profession.ifBlank { "Professional" },
                  education = education.ifBlank { "Graduate" },
                  location = location.ifBlank { "Patna, Bihar" },
                  income = income,
                  height = height,
                  maritalStatus = "Never Married",
                  bio = bio.ifBlank { "Looking for a cultured life partner." },
                  familyDetails = family.ifBlank { "Respected Tanti family." },
                  verified = false,
                  photoPlaceholder = initials.ifBlank { "TS" },
                  kundaliMatchScore = 88
                )
                viewModel.addProfile(newProfile)
                registered = true
              }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).semantics { testTag = "save_profile_btn" }
          ) {
            Icon(Icons.Default.Done, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publish Profile")
          }
        }
      }
    }
  }
}
