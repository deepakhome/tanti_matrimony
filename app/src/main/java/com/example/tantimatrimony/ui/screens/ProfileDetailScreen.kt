package com.example.tantimatrimony.ui.screens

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(
  profileId: String,
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit,
  onOpenChat: (String) -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val profiles by viewModel.profiles.collectAsState()
  val profile = profiles.find { it.id == profileId }

  if (profile == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text(AppStrings.get("profileNotFound", selectedLanguage)) },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
          }
        )
      }
    ) { padding ->
      Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Text(AppStrings.get("noMatchingProfiles", selectedLanguage))
      }
    }
    return
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(profile.name, fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "back_button" }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = { viewModel.toggleShortlist(profile.id) }) {
            Icon(
              imageVector = if (profile.isShortlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
              contentDescription = "Shortlist",
              tint = if (profile.isShortlisted) Color.Red else MaterialTheme.colorScheme.onSurface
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
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .verticalScroll(rememberScrollState())
        .background(MaterialTheme.colorScheme.background)
        .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

      // --- SECTION 1: HERO PROFILE HEADER CARD ---
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          val isImageUri = profile.photoPlaceholder.startsWith("http") || profile.photoPlaceholder.startsWith("content") || profile.photoPlaceholder.startsWith("file")

          if (isImageUri) {
            Box(
              modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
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
            Box(
              modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = profile.photoPlaceholder.ifBlank { "TM" },
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = profile.name,
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            if (profile.verified) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                Icons.Default.Verified,
                contentDescription = "Verified Member",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(22.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "${profile.age} Yrs • ${profile.height} • ${profile.maritalStatus}",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
          )

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = profile.location,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.outline
          )

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
          ) {
            Text(
              text = "${profile.community} • Gotra: ${profile.gotra} • Sub-caste: ${profile.subCaste.ifBlank { "Pan / Swasi" }}",
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
        }
      }

      // --- SECTION 2: KUNDALI & HOROSCOPE MATCH CARD ---
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(Color(0xFFC8E6C9)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = Color(0xFF1B5E20),
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              AppStrings.get("horoscopeTitle", selectedLanguage),
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = Color(0xFF1B5E20)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              "${profile.kundaliMatchScore}% ${AppStrings.get("gunaMatch", selectedLanguage)} match for Gotra ${profile.gotra}. Auspicious match in Tanti Samaj.",
              fontSize = 12.sp,
              color = Color(0xFF2E7D32)
            )
          }
        }
      }

      // --- SECTION 3: PERSONAL & PHYSICAL ATTRIBUTES ---
      SectionCard(
        title = "Personal & Physical Details",
        icon = Icons.Default.Person
      ) {
        DetailRow("Full Name", profile.name)
        DetailRow("Gender", profile.gender)
        DetailRow("Date of Birth", profile.dateOfBirth.ifBlank { "15/08/1998" })
        DetailRow("Age", "${profile.age} Years")
        DetailRow("Height", profile.height)
        DetailRow("Weight", if (profile.weightKg.isNotBlank()) "${profile.weightKg} Kg" else "62 Kg")
        DetailRow("Complexion", profile.complexion.ifBlank { "Wheatish" })
        DetailRow("Blood Group", profile.bloodGroup.ifBlank { "A+" })
        DetailRow("Marital Status", profile.maritalStatus)
        DetailRow("Mother Tongue", profile.motherTongue.ifBlank { "Hindi" })
        DetailRow("Diet", profile.diet.ifBlank { "Occasionally Non-Veg" })
        DetailRow("Disability", profile.disability.ifBlank { "None" })
      }

      // --- SECTION 4: CAREER, EDUCATION & INCOME ---
      SectionCard(
        title = AppStrings.get("profPersonalTitle", selectedLanguage),
        icon = Icons.Default.Work
      ) {
        DetailRow(AppStrings.get("professionLabel", selectedLanguage), profile.profession)
        DetailRow("Job Nature", profile.jobNature.ifBlank { "Private Sector Job" })
        DetailRow("Company / Firm", profile.companyName.ifBlank { "Tanti Textile & Services" })
        DetailRow("Job Location", "${profile.jobDistrict.ifBlank { "Patna" }}, ${profile.jobState.ifBlank { "Bihar" }}")
        DetailRow(AppStrings.get("educationLabel", selectedLanguage), profile.education)
        DetailRow("College / University", profile.collegeName.ifBlank { "Patna University" })
        DetailRow(AppStrings.get("annualIncome", selectedLanguage), profile.income)
      }

      // --- SECTION 5: RESIDENCE & ANCESTRAL LOCATION ---
      SectionCard(
        title = "Residence & Location Details",
        icon = Icons.Default.LocationOn
      ) {
        DetailRow("Current Location", profile.location)
        DetailRow("State", profile.state.ifBlank { "Bihar" })
        DetailRow("District", profile.district.ifBlank { "Patna" })
        DetailRow("Native Village / Town", profile.villageTown.ifBlank { "Nathnagar, Bhagalpur" })
      }

      // --- SECTION 6: FAMILY BACKGROUND & RELATIONS ---
      SectionCard(
        title = AppStrings.get("familyBgTitle", selectedLanguage),
        icon = Icons.Default.Groups
      ) {
        DetailRow("Father's Name", profile.fatherName.ifBlank { "Shri Rameshwar Tanti" })
        DetailRow("Father's Occupation", profile.fatherOccupation.ifBlank { "Businessman / Weaver" })
        DetailRow("Mother's Name", profile.motherName.ifBlank { "Smt. Sunita Tanti" })
        DetailRow("Mother's Occupation", profile.motherOccupation.ifBlank { "Homemaker" })
        DetailRow("Brothers", "${profile.marriedBrothers.ifBlank { "0" }} Married, ${profile.unmarriedBrothers.ifBlank { "1" }} Unmarried")
        DetailRow("Sisters", "${profile.marriedSisters.ifBlank { "0" }} Married, ${profile.unmarriedSisters.ifBlank { "0" }} Unmarried")
        Spacer(modifier = Modifier.height(4.dp))
        Text("Family Summary:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
        Text(profile.familyDetails.ifBlank { "Respected family in Tanti Samaj." }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      // --- SECTION 7: PROPERTY & ASSETS ---
      SectionCard(
        title = "Property & Asset Details",
        icon = Icons.Default.HomeWork
      ) {
        Text(profile.propertyDetails.ifBlank { "Own House (Pucca) • Two Wheeler & Car" }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      // --- SECTION 8: CONTACT & AGENT MANAGEMENT ---
      SectionCard(
        title = AppStrings.get("registrationHeader", selectedLanguage),
        icon = Icons.Default.SupportAgent
      ) {
        DetailRow("Contact Number", profile.activeContactNumber.ifBlank { "+91 98350 00000" })
        DetailRow(
          label = AppStrings.get("managedByLabel", selectedLanguage),
          value = if (profile.isAgentManaged) "Agent: ${profile.agentBrokerName}" else AppStrings.get("selfManaged", selectedLanguage)
        )
        if (profile.isAgentManaged && profile.agentContactNumber.isNotBlank()) {
          DetailRow("Agent Contact Phone", profile.agentContactNumber)
        }
      }

      // --- SECTION 9: ABOUT ME / BIO ---
      SectionCard(
        title = "${AppStrings.get("aboutMember", selectedLanguage)} ${profile.name}",
        icon = Icons.Default.Info
      ) {
        Text(profile.bio.ifBlank { "Looking for a compatible, educated life partner from Tanti Samaj." }, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

@Composable
fun SectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable ColumnScope.() -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
      content()
    }
  }
}

@Composable
fun DetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.outline)
    Text(
      text = value.ifBlank { "N/A" },
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}
