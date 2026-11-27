package com.example.tantimatrimony.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tantimatrimony.model.AgentUser
import com.example.tantimatrimony.model.FemaleUser
import com.example.tantimatrimony.model.MaleUser
import com.example.tantimatrimony.model.UserApprovalRequest
import com.example.tantimatrimony.model.UserRole
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingRegisterScreen(
  role: UserRole,
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit,
  onRegistrationComplete: () -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()

  // Step state for multi-page registration wizard (Steps 1 to 8)
  var currentStep by remember { mutableStateOf(1) }
  val totalSteps = 8

  var showApprovalDialog by remember { mutableStateOf(false) }

  // Photo upload states for Groom/Bride (up to 5 photos)
  var uploadedPhotoUris by remember { mutableStateOf<List<String>>(emptyList()) }
  var selectedMainPhotoUri by remember { mutableStateOf<String?>(null) }

  // Photo upload state for Agent (exactly 1 photo optional)
  var agentPhotoUri by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetMultipleContents()
  ) { uris ->
    if (uris.isNotEmpty()) {
      val newUris = uris.map { it.toString() }
      val combined = (uploadedPhotoUris + newUris).distinct().take(5)
      uploadedPhotoUris = combined
      if (selectedMainPhotoUri == null || selectedMainPhotoUri !in combined) {
        selectedMainPhotoUri = combined.randomOrNull()
      }
    }
  }

  val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri != null) {
      agentPhotoUri = uri.toString()
    }
  }

  val samplePhotosList = listOf(
    "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
    "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
    "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80",
    "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=400&q=80",
    "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=400&q=80"
  )

  // State to District / City mapping for Indian States
  val stateDistrictsMap = com.example.tantimatrimony.util.IndianStatesData.statesAndDistrictsMap

  // --- Step 1: Personal Details State ---
  var name by remember { mutableStateOf("") }
  var contactNumberText by remember { mutableStateOf("") }
  var dateOfBirthText by remember { mutableStateOf("15/08/1998") }
  var ageText by remember { mutableStateOf("26") }
  var gotra by remember { mutableStateOf("Kashyap") }
  var community by remember { mutableStateOf("Tanti Samaj") }
  var subCaste by remember { mutableStateOf("Pan / Swasi") }
  var height by remember { mutableStateOf("5'7\"") }
  var weightKgText by remember { mutableStateOf("65") }
  var complexion by remember { mutableStateOf("Wheatish") }
  var bloodGroup by remember { mutableStateOf("A+") }
  var disability by remember { mutableStateOf("None") }
  var motherTongue by remember { mutableStateOf("Hindi") }
  var diet by remember { mutableStateOf("Occasionally Non-Veg") }
  var maritalStatus by remember { mutableStateOf("Never Married") }
  var bio by remember { mutableStateOf("") }

  // --- Step 2: Job & Career Details State ---
  var profession by remember { mutableStateOf("Software Engineer") }
  var customProfessionText by remember { mutableStateOf("") }
  var companyNameText by remember { mutableStateOf("") }
  var jobState by remember { mutableStateOf("Bihar") }
  var jobDistrict by remember { mutableStateOf("Patna") }
  var jobNature by remember { mutableStateOf("Private Sector Job") }
  var income by remember { mutableStateOf("8 - 10 LPA") }

  // --- Step 3: Education Details State ---
  var education by remember { mutableStateOf("B.Tech / B.E.") }
  var customEducationText by remember { mutableStateOf("") }
  var collegeNameText by remember { mutableStateOf("") }
  var eduState by remember { mutableStateOf("Bihar") }
  var eduDistrict by remember { mutableStateOf("Patna") }

  // --- Step 4: Location & Residence Details State ---
  var selectedState by remember { mutableStateOf("Bihar") }
  var districtText by remember { mutableStateOf("Patna") }
  var villageTownText by remember { mutableStateOf("") }

  // --- Step 5: Family Details State ---
  var fatherNameText by remember { mutableStateOf("") }
  var fatherOccupationText by remember { mutableStateOf("Businessman") }
  var motherNameText by remember { mutableStateOf("") }
  var motherOccupationText by remember { mutableStateOf("Homemaker") }
  var marriedBrothersText by remember { mutableStateOf("0") }
  var unmarriedBrothersText by remember { mutableStateOf("1") }
  var marriedSistersText by remember { mutableStateOf("0") }
  var unmarriedSistersText by remember { mutableStateOf("0") }
  var familyDetails by remember { mutableStateOf("") }

  // --- Step 6: Property & Asset Details State ---
  var houseType by remember { mutableStateOf("Own House (Pucca)") }
  var vehicleType by remember { mutableStateOf("Two Wheeler & Car") }

  // --- Step 7: Agent Assistance State ---
  var agentBrokerNameText by remember { mutableStateOf("") }
  var agentContactNumberText by remember { mutableStateOf("") }
  var isAgentManagedChecked by remember { mutableStateOf(false) }

  // --- Agent User Registration State (Single-Page Form) ---
  var agentName by remember { mutableStateOf("") }
  var bureauName by remember { mutableStateOf("") }
  var agentState by remember { mutableStateOf("Bihar") }
  var agentDistrictText by remember { mutableStateOf("Patna") }
  var agentLocationFull by remember { mutableStateOf("Patna, Bihar") }
  var experienceText by remember { mutableStateOf("10 Years") }
  var successfulWeddingsText by remember { mutableStateOf("50 - 100 Weddings") }
  var feesChargedText by remember { mutableStateOf("Nominal Fee") }
  var customFeesText by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var whatsapp by remember { mutableStateOf("") }
  var specialization by remember { mutableStateOf("Gotra Matching & Verified Families") }
  var agentBio by remember { mutableStateOf("") }

  // DatePickerDialog setup
  val calendar = Calendar.getInstance()
  val datePickerDialog = DatePickerDialog(
    context,
    { _, year, month, dayOfMonth ->
      val formattedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
      dateOfBirthText = formattedDate
      val currentYear = Calendar.getInstance().get(Calendar.YEAR)
      val calculatedAge = currentYear - year
      if (calculatedAge in 18..80) {
        ageText = calculatedAge.toString()
      }
    },
    calendar.get(Calendar.YEAR) - 26,
    calendar.get(Calendar.MONTH),
    calendar.get(Calendar.DAY_OF_MONTH)
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = when (role) {
              UserRole.MALE -> AppStrings.get("regMaleHeader", selectedLanguage)
              UserRole.FEMALE -> AppStrings.get("regFemaleHeader", selectedLanguage)
              UserRole.AGENT -> AppStrings.get("regAgentHeader", selectedLanguage)
            },
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
          )
        },
        navigationIcon = {
          IconButton(
            onClick = {
              if (role != UserRole.AGENT && currentStep > 1) {
                currentStep--
              } else {
                onBack()
              }
            },
            modifier = Modifier.semantics { testTag = "btn_reg_back" }
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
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
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // Banner badge
      Surface(
        color = Color(0xFF800020),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = AppStrings.get("verifiedBanner", selectedLanguage),
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      if (role != UserRole.AGENT) {
        // Multi-Step Wizard Progress Bar
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Step $currentStep of $totalSteps",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF800020)
              )
              Text(
                text = when (currentStep) {
                  1 -> AppStrings.get("secPersonal", selectedLanguage)
                  2 -> AppStrings.get("secJob", selectedLanguage)
                  3 -> AppStrings.get("secEducation", selectedLanguage)
                  4 -> AppStrings.get("secLocation", selectedLanguage)
                  5 -> AppStrings.get("secFamily", selectedLanguage)
                  6 -> AppStrings.get("secProperty", selectedLanguage)
                  7 -> AppStrings.get("secAgent", selectedLanguage)
                  else -> AppStrings.get("secUploadPhotos", selectedLanguage)
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF5D4037)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
              progress = { currentStep.toFloat() / totalSteps.toFloat() },
              color = Color(0xFF800020),
              trackColor = Color(0xFFE0E0E0),
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
            )
          }
        }

        when (currentStep) {
          1 -> {
            FormSectionCard(
              title = AppStrings.get("secPersonal", selectedLanguage),
              icon = Icons.Default.Person
            ) {
              OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(AppStrings.get("fullName", selectedLanguage)) },
                modifier = Modifier
                  .fillMaxWidth()
                  .semantics { testTag = "input_full_name" },
                singleLine = true
              )

              OutlinedTextField(
                value = contactNumberText,
                onValueChange = { input ->
                  val digitsOnly = input.filter { it.isDigit() || it == '+' }
                  if (digitsOnly.length <= 15) {
                    contactNumberText = digitsOnly
                  }
                },
                label = { Text(AppStrings.get("contactNumber", selectedLanguage)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                  .fillMaxWidth()
                  .semantics { testTag = "input_contact_number" },
                singleLine = true
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                  value = dateOfBirthText,
                  onValueChange = {},
                  readOnly = true,
                  label = { Text(AppStrings.get("dob", selectedLanguage)) },
                  trailingIcon = {
                    IconButton(onClick = { datePickerDialog.show() }) {
                      Icon(Icons.Default.CalendarToday, contentDescription = "Pick Date")
                    }
                  },
                  modifier = Modifier.weight(1f),
                  singleLine = true
                )

                OutlinedTextField(
                  value = ageText,
                  onValueChange = { ageText = it.filter { char -> char.isDigit() }.take(3) },
                  label = { Text(AppStrings.get("age", selectedLanguage)) },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier.weight(0.7f),
                  singleLine = true
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = AppStrings.get("gotra", selectedLanguage),
                  options = listOf("Kashyap", "Sandilya", "Bharadwaj", "Vashistha", "Kausik", "Gautam", "Agastya", "Atri"),
                  selected = gotra,
                  onSelected = { gotra = it },
                  modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                  value = community,
                  onValueChange = { community = it },
                  label = { Text(AppStrings.get("community", selectedLanguage)) },
                  readOnly = true,
                  modifier = Modifier.weight(1f),
                  singleLine = true
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = AppStrings.get("subCaste", selectedLanguage),
                  options = listOf("Pan / Swasi", "Tanti Weaver", "Tanti Business", "Patre", "Tanti Das", "Other Subcaste"),
                  selected = subCaste,
                  onSelected = { subCaste = it },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = AppStrings.get("height", selectedLanguage),
                  options = listOf("5'0\"", "5'2\"", "5'4\"", "5'5\"", "5'7\"", "5'9\"", "5'11\"", "6'0\"", "6'2\""),
                  selected = height,
                  onSelected = { height = it },
                  modifier = Modifier.weight(1f)
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = "Complexion",
                  options = listOf("Wheatish", "Fair", "Very Fair", "Dark"),
                  selected = complexion,
                  onSelected = { complexion = it },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = "Blood Group",
                  options = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"),
                  selected = bloodGroup,
                  onSelected = { bloodGroup = it },
                  modifier = Modifier.weight(1f)
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = "Diet",
                  options = listOf("Vegetarian", "Non-Vegetarian", "Occasionally Non-Veg", "Eggetarian"),
                  selected = diet,
                  onSelected = { diet = it },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = AppStrings.get("maritalStatus", selectedLanguage),
                  options = listOf("Never Married", "Divorced", "Widowed", "Awaiting Divorce"),
                  selected = maritalStatus,
                  onSelected = { maritalStatus = it },
                  modifier = Modifier.weight(1f)
                )
              }

              OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text(AppStrings.get("aboutBio", selectedLanguage)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
              )
            }
          }

          2 -> {
            FormSectionCard(
              title = AppStrings.get("secJob", selectedLanguage),
              icon = Icons.Default.Work
            ) {
              DropdownField(
                label = AppStrings.get("profession", selectedLanguage),
                options = listOf(
                  "Software Engineer", "Government Employee", "Bank Officer",
                  "School Teacher", "Textile Business Owner", "Civil Engineer",
                  "Chartered Accountant", "Doctor / Medical Officer", "Advocate / Legal",
                  "Private Firm Manager", "Other Profession"
                ),
                selected = profession,
                onSelected = { profession = it },
                modifier = Modifier.fillMaxWidth()
              )

              DropdownField(
                label = AppStrings.get("jobNature", selectedLanguage),
                options = listOf("Government Job", "PSU / Bank Job", "Private Sector Job", "Self Employed / Business", "Consultant / Freelancer"),
                selected = jobNature,
                onSelected = { jobNature = it },
                modifier = Modifier.fillMaxWidth()
              )

              if (profession == "Other Profession") {
                OutlinedTextField(
                  value = customProfessionText,
                  onValueChange = { customProfessionText = it },
                  label = { Text(AppStrings.get("customProfession", selectedLanguage)) },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
              }

              OutlinedTextField(
                value = companyNameText,
                onValueChange = { companyNameText = it },
                label = { Text("Company / Office Name") },
                placeholder = { Text("e.g. TCS / SBI / Govt Department") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = "Job State",
                  options = stateDistrictsMap.keys.toList(),
                  selected = jobState,
                  onSelected = {
                    jobState = it
                    jobDistrict = stateDistrictsMap[it]?.firstOrNull() ?: "Patna"
                  },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = "Job City/District",
                  options = stateDistrictsMap[jobState] ?: listOf("Patna"),
                  selected = jobDistrict,
                  onSelected = { jobDistrict = it },
                  modifier = Modifier.weight(1f)
                )
              }

              DropdownField(
                label = AppStrings.get("income", selectedLanguage),
                options = listOf("Below 3 LPA", "3 - 5 LPA", "5 - 8 LPA", "8 - 12 LPA", "12 - 15 LPA", "15 - 20 LPA", "20+ LPA"),
                selected = income,
                onSelected = { income = it },
                modifier = Modifier.fillMaxWidth()
              )
            }
          }

          3 -> {
            FormSectionCard(
              title = AppStrings.get("secEducation", selectedLanguage),
              icon = Icons.Default.School
            ) {
              DropdownField(
                label = AppStrings.get("education", selectedLanguage),
                options = listOf(
                  "B.Tech / B.E.", "MBA / PGDM", "M.Com / B.Com",
                  "M.Sc / B.Sc", "MBBS / MD", "CA / CS",
                  "B.Ed / M.Ed", "MA / BA", "Diploma Engineering", "Other Education"
                ),
                selected = education,
                onSelected = { education = it },
                modifier = Modifier.fillMaxWidth()
              )

              if (education == "Other Education") {
                OutlinedTextField(
                  value = customEducationText,
                  onValueChange = { customEducationText = it },
                  label = { Text("Enter Qualification Details") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
              }

              OutlinedTextField(
                value = collegeNameText,
                onValueChange = { collegeNameText = it },
                label = { Text("College / University Name") },
                placeholder = { Text("e.g. Patna University / NIT") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = "Education State",
                  options = stateDistrictsMap.keys.toList(),
                  selected = eduState,
                  onSelected = {
                    eduState = it
                    eduDistrict = stateDistrictsMap[it]?.firstOrNull() ?: "Patna"
                  },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = "Education District",
                  options = stateDistrictsMap[eduState] ?: listOf("Patna"),
                  selected = eduDistrict,
                  onSelected = { eduDistrict = it },
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }

          4 -> {
            FormSectionCard(
              title = AppStrings.get("secLocation", selectedLanguage),
              icon = Icons.Default.LocationOn
            ) {
              DropdownField(
                label = AppStrings.get("state", selectedLanguage),
                options = stateDistrictsMap.keys.toList(),
                selected = selectedState,
                onSelected = {
                  selectedState = it
                  districtText = stateDistrictsMap[it]?.firstOrNull() ?: "Patna"
                },
                modifier = Modifier.fillMaxWidth()
              )

              DropdownField(
                label = AppStrings.get("district", selectedLanguage),
                options = stateDistrictsMap[selectedState] ?: listOf("Patna"),
                selected = districtText,
                onSelected = { districtText = it },
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = villageTownText,
                onValueChange = { villageTownText = it },
                label = { Text("Native Village / Ancestral Town") },
                placeholder = { Text("e.g. Nathnagar, Bhagalpur") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
              )
            }
          }

          5 -> {
            FormSectionCard(
              title = AppStrings.get("secFamily", selectedLanguage),
              icon = Icons.Default.Groups
            ) {
              OutlinedTextField(
                value = fatherNameText,
                onValueChange = { fatherNameText = it },
                label = { Text("Father's Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
              )

              DropdownField(
                label = "Father's Occupation",
                options = listOf("Businessman", "Government Servant", "Retired Employee", "Farmer / Weaver", "Homemaker", "Passed Away"),
                selected = fatherOccupationText,
                onSelected = { fatherOccupationText = it },
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = motherNameText,
                onValueChange = { motherNameText = it },
                label = { Text("Mother's Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
              )

              DropdownField(
                label = "Mother's Occupation",
                options = listOf("Homemaker", "Teacher", "Government Employee", "Passed Away"),
                selected = motherOccupationText,
                onSelected = { motherOccupationText = it },
                modifier = Modifier.fillMaxWidth()
              )

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = "Married Brothers",
                  options = listOf("0", "1", "2", "3+"),
                  selected = marriedBrothersText,
                  onSelected = { marriedBrothersText = it },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = "Unmarried Brothers",
                  options = listOf("0", "1", "2", "3+"),
                  selected = unmarriedBrothersText,
                  onSelected = { unmarriedBrothersText = it },
                  modifier = Modifier.weight(1f)
                )
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                  label = "Married Sisters",
                  options = listOf("0", "1", "2", "3+"),
                  selected = marriedSistersText,
                  onSelected = { marriedSistersText = it },
                  modifier = Modifier.weight(1f)
                )

                DropdownField(
                  label = "Unmarried Sisters",
                  options = listOf("0", "1", "2", "3+"),
                  selected = unmarriedSistersText,
                  onSelected = { unmarriedSistersText = it },
                  modifier = Modifier.weight(1f)
                )
              }

              OutlinedTextField(
                value = familyDetails,
                onValueChange = { familyDetails = it },
                label = { Text(AppStrings.get("familyDetails", selectedLanguage)) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
              )
            }
          }

          6 -> {
            FormSectionCard(
              title = AppStrings.get("secProperty", selectedLanguage),
              icon = Icons.Default.HomeWork
            ) {
              DropdownField(
                label = AppStrings.get("houseType", selectedLanguage),
                options = listOf("Own House (Pucca)", "Ancestral House & Land", "Rented House in City", "Apartment / Flat Owner"),
                selected = houseType,
                onSelected = { houseType = it },
                modifier = Modifier.fillMaxWidth()
              )

              DropdownField(
                label = AppStrings.get("vehicleAsset", selectedLanguage),
                options = listOf("Two Wheeler & Car", "Car (4 Wheeler)", "Two Wheeler Only", "No Vehicle"),
                selected = vehicleType,
                onSelected = { vehicleType = it },
                modifier = Modifier.fillMaxWidth()
              )
            }
          }

          7 -> {
            FormSectionCard(
              title = AppStrings.get("secAgent", selectedLanguage),
              icon = Icons.Default.SupportAgent
            ) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                  value = agentBrokerNameText,
                  onValueChange = { agentBrokerNameText = it },
                  label = { Text(AppStrings.get("brokerName", selectedLanguage)) },
                  placeholder = { Text("Optional") },
                  modifier = Modifier.weight(1f),
                  singleLine = true
                )

                OutlinedTextField(
                  value = agentContactNumberText,
                  onValueChange = { input ->
                    val digitsOnly = input.filter { it.isDigit() || it == '+' }
                    if (digitsOnly.length <= 15) {
                      agentContactNumberText = digitsOnly
                    }
                  },
                  label = { Text(AppStrings.get("brokerContact", selectedLanguage)) },
                  placeholder = { Text("Optional") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                  modifier = Modifier.weight(1f),
                  singleLine = true
                )
              }

              val isAgentContactEntered = agentContactNumberText.isNotBlank()

              LaunchedEffect(isAgentContactEntered) {
                if (!isAgentContactEntered) {
                  isAgentManagedChecked = false
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable(enabled = isAgentContactEntered) {
                    isAgentManagedChecked = !isAgentManagedChecked
                  }
                  .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Checkbox(
                  checked = isAgentManagedChecked && isAgentContactEntered,
                  onCheckedChange = { if (isAgentContactEntered) isAgentManagedChecked = it },
                  enabled = isAgentContactEntered
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isAgentContactEntered) {
                    AppStrings.get("brokerCheckbox", selectedLanguage)
                  } else {
                    AppStrings.get("brokerCheckboxDisabled", selectedLanguage)
                  },
                  fontSize = 12.sp,
                  color = if (isAgentContactEntered) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                )
              }
            }
          }

          else -> {
            // STEP 8 PAGE: Upload Pictures (Max 5 Photos)
            FormSectionCard(
              title = AppStrings.get("secUploadPhotos", selectedLanguage),
              icon = Icons.Default.AddAPhoto
            ) {
              Text(
                text = AppStrings.get("uploadDesc", selectedLanguage),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedButton(
                  onClick = {
                    if (uploadedPhotoUris.size >= 5) {
                      Toast.makeText(context, AppStrings.get("maxPhotoWarning", selectedLanguage), Toast.LENGTH_SHORT).show()
                    } else {
                      try {
                        photoPickerLauncher.launch("image/*")
                      } catch (_: Exception) {}
                    }
                  },
                  modifier = Modifier.weight(1f).height(44.dp),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(AppStrings.get("addPhotoBtn", selectedLanguage), fontSize = 12.sp)
                }

                Button(
                  onClick = {
                    val remainingSpace = 5 - uploadedPhotoUris.size
                    if (remainingSpace > 0) {
                      val toAdd = samplePhotosList.filter { it !in uploadedPhotoUris }.take(remainingSpace)
                      val combined = (uploadedPhotoUris + toAdd).take(5)
                      uploadedPhotoUris = combined
                      if (selectedMainPhotoUri == null || selectedMainPhotoUri !in combined) {
                        selectedMainPhotoUri = combined.randomOrNull()
                      }
                    } else {
                      Toast.makeText(context, AppStrings.get("maxPhotoWarning", selectedLanguage), Toast.LENGTH_SHORT).show()
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
                  modifier = Modifier.weight(1f).height(44.dp),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(AppStrings.get("addSamplePhotosBtn", selectedLanguage), fontSize = 12.sp)
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = "${AppStrings.get("uploadedCount", selectedLanguage)}: ${uploadedPhotoUris.size} / 5",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF800020)
              )

              Spacer(modifier = Modifier.height(8.dp))

              if (uploadedPhotoUris.isEmpty()) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFD32F2F).copy(alpha = 0.08f)),
                  contentAlignment = Alignment.Center
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(32.dp), tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Mandatory: Please upload at least 1 photo to complete registration.", fontSize = 12.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.SemiBold)
                  }
                }
              } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  items(uploadedPhotoUris) { photoUri ->
                    val isMain = photoUri == selectedMainPhotoUri
                    Box(
                      modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                        .border(
                          width = if (isMain) 3.dp else 1.dp,
                          color = if (isMain) Color(0xFF2E7D32) else Color.Gray,
                          shape = RoundedCornerShape(12.dp)
                        )
                    ) {
                      AsyncImage(
                        model = photoUri,
                        contentDescription = "Uploaded Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                      )

                      if (isMain) {
                        Surface(
                          color = Color(0xFF2E7D32),
                          shape = RoundedCornerShape(bottomEnd = 8.dp),
                          modifier = Modifier.align(Alignment.TopStart)
                        ) {
                          Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                          ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Profile Photo", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                          }
                        }
                      }

                      IconButton(
                        onClick = {
                          val remaining = uploadedPhotoUris.filter { it != photoUri }
                          uploadedPhotoUris = remaining
                          if (selectedMainPhotoUri == photoUri) {
                            selectedMainPhotoUri = remaining.randomOrNull()
                          }
                        },
                        modifier = Modifier
                          .align(Alignment.TopEnd)
                          .size(24.dp)
                          .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                      ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step Navigation Buttons (Previous & Next/Submit)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          if (currentStep > 1) {
            OutlinedButton(
              onClick = { currentStep-- },
              modifier = Modifier
                .weight(1f)
                .height(50.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Prev")
              Spacer(modifier = Modifier.width(6.dp))
              Text("Previous", fontWeight = FontWeight.Bold)
            }
          }

          Button(
            onClick = {
              if (currentStep < totalSteps) {
                if (currentStep == 1) {
                  if (name.isBlank()) {
                    Toast.makeText(context, "Please enter full name", Toast.LENGTH_SHORT).show()
                    return@Button
                  }
                  if (contactNumberText.isBlank()) {
                    Toast.makeText(context, "Please enter contact number", Toast.LENGTH_SHORT).show()
                    return@Button
                  }
                }
                currentStep++
              } else {
                // Final Submit on Step 8
                if (uploadedPhotoUris.isEmpty()) {
                  Toast.makeText(context, "Mandatory: Please upload at least 1 photo to complete registration.", Toast.LENGTH_LONG).show()
                  return@Button
                }

                val fullLocation = listOfNotNull(villageTownText.takeIf { it.isNotBlank() }, districtText.takeIf { it.isNotBlank() }, selectedState.takeIf { it.isNotBlank() }).joinToString(", ")
                val effectiveProfession = if (profession == "Other Profession") {
                  customProfessionText.ifBlank { "Other Profession" }
                } else {
                  profession
                }
                val effEducation = if (education == "Other Education") {
                  customEducationText.ifBlank { "Other Education" }
                } else {
                  education
                }

                val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "TM" }
                val randomPickedPhoto = selectedMainPhotoUri ?: uploadedPhotoUris.randomOrNull() ?: initials

                if (role == UserRole.MALE) {
                  val user = MaleUser(
                    name = name,
                    contactNumber = contactNumberText,
                    agentBrokerName = agentBrokerNameText,
                    agentContactNumber = agentContactNumberText,
                    isAgentManaged = isAgentManagedChecked,
                    age = ageText.toIntOrNull() ?: 25,
                    dateOfBirth = dateOfBirthText,
                    gender = "Male",
                    gotra = gotra,
                    community = community,
                    subCaste = subCaste,
                    profession = effectiveProfession,
                    companyName = companyNameText,
                    jobState = jobState,
                    jobDistrict = jobDistrict,
                    education = effEducation,
                    customEducation = customEducationText,
                    collegeName = collegeNameText,
                    eduState = eduState,
                    eduDistrict = eduDistrict,
                    jobNature = jobNature,
                    state = selectedState,
                    district = districtText,
                    villageTown = villageTownText,
                    location = fullLocation,
                    income = income.ifBlank { "6 - 8 LPA" },
                    height = height,
                    weightKg = weightKgText.ifBlank { "65" },
                    complexion = complexion,
                    bloodGroup = bloodGroup,
                    disability = disability,
                    motherTongue = motherTongue,
                    diet = diet,
                    maritalStatus = maritalStatus,
                    bio = bio.ifBlank { "Looking for a compatible partner from Tanti Samaj." },
                    fatherName = fatherNameText,
                    fatherOccupation = fatherOccupationText,
                    motherName = motherNameText,
                    motherOccupation = motherOccupationText,
                    marriedBrothers = marriedBrothersText.ifBlank { "0" },
                    unmarriedBrothers = unmarriedBrothersText.ifBlank { "0" },
                    marriedSisters = marriedSistersText.ifBlank { "0" },
                    unmarriedSisters = unmarriedSistersText.ifBlank { "0" },
                    familyDetails = familyDetails.ifBlank { "Respected family in Tanti Samaj." },
                    propertyDetails = "$houseType • $vehicleType",
                    photoPlaceholder = randomPickedPhoto,
                    verified = false,
                    isApproved = false,
                    approvalStatus = "PENDING_APPROVAL"
                  )
                  viewModel.registerMaleUser(user)

                  val approvalReq = UserApprovalRequest(
                    id = "approval_${System.currentTimeMillis()}",
                    userId = user.id,
                    userName = user.name,
                    userRole = "MALE",
                    contactNumber = user.contactNumber,
                    location = user.location,
                    gotra = user.gotra,
                    photoUrl = user.photoPlaceholder,
                    isApproved = false,
                    status = "PENDING_APPROVAL",
                    submittedAt = System.currentTimeMillis()
                  )
                  viewModel.submitForApproval(context, approvalReq)
                  Toast.makeText(context, AppStrings.get("profileLiveAfterApproval", selectedLanguage), Toast.LENGTH_LONG).show()
                  showApprovalDialog = true
                } else if (role == UserRole.FEMALE) {
                  val user = FemaleUser(
                    name = name,
                    contactNumber = contactNumberText,
                    agentBrokerName = agentBrokerNameText,
                    agentContactNumber = agentContactNumberText,
                    isAgentManaged = isAgentManagedChecked,
                    age = ageText.toIntOrNull() ?: 24,
                    dateOfBirth = dateOfBirthText,
                    gender = "Female",
                    gotra = gotra,
                    community = community,
                    subCaste = subCaste,
                    profession = effectiveProfession,
                    companyName = companyNameText,
                    jobState = jobState,
                    jobDistrict = jobDistrict,
                    education = effEducation,
                    customEducation = customEducationText,
                    collegeName = collegeNameText,
                    eduState = eduState,
                    eduDistrict = eduDistrict,
                    jobNature = jobNature,
                    state = selectedState,
                    district = districtText,
                    villageTown = villageTownText,
                    location = fullLocation,
                    income = income.ifBlank { "6 - 8 LPA" },
                    height = height,
                    weightKg = weightKgText.ifBlank { "55" },
                    complexion = complexion,
                    bloodGroup = bloodGroup,
                    disability = disability,
                    motherTongue = motherTongue,
                    diet = diet,
                    maritalStatus = maritalStatus,
                    bio = bio.ifBlank { "Looking for a compatible partner from Tanti Samaj." },
                    fatherName = fatherNameText,
                    fatherOccupation = fatherOccupationText,
                    motherName = motherNameText,
                    motherOccupation = motherOccupationText,
                    marriedBrothers = marriedBrothersText.ifBlank { "0" },
                    unmarriedBrothers = unmarriedBrothersText.ifBlank { "0" },
                    marriedSisters = marriedSistersText.ifBlank { "0" },
                    unmarriedSisters = unmarriedSistersText.ifBlank { "0" },
                    familyDetails = familyDetails.ifBlank { "Respected family in Tanti Samaj." },
                    propertyDetails = "$houseType • $vehicleType",
                    photoPlaceholder = randomPickedPhoto,
                    verified = false,
                    isApproved = false,
                    approvalStatus = "PENDING_APPROVAL"
                  )
                  viewModel.registerFemaleUser(user)

                  val approvalReq = UserApprovalRequest(
                    id = "approval_${System.currentTimeMillis()}",
                    userId = user.id,
                    userName = user.name,
                    userRole = "FEMALE",
                    contactNumber = user.contactNumber,
                    location = user.location,
                    gotra = user.gotra,
                    photoUrl = user.photoPlaceholder,
                    isApproved = false,
                    status = "PENDING_APPROVAL",
                    submittedAt = System.currentTimeMillis()
                  )
                  viewModel.submitForApproval(context, approvalReq)
                  Toast.makeText(context, AppStrings.get("profileLiveAfterApproval", selectedLanguage), Toast.LENGTH_LONG).show()
                  showApprovalDialog = true
                }
              }
            },
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .semantics { testTag = "btn_step_next" },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text(
              text = if (currentStep < totalSteps) "Next Step" else AppStrings.get("completeReg", selectedLanguage),
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = if (currentStep < totalSteps) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
              contentDescription = "Action"
            )
          }
        }

      } else {
        // AGENT FORM (Single-page for Agent registration)
        OutlinedTextField(
          value = agentName,
          onValueChange = { agentName = it },
          label = { Text(AppStrings.get("agentNameField", selectedLanguage)) },
          modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "input_agent_name" },
          singleLine = true
        )

        OutlinedTextField(
          value = bureauName,
          onValueChange = { bureauName = it },
          label = { Text(AppStrings.get("bureauNameField", selectedLanguage)) },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          DropdownField(
            label = AppStrings.get("state", selectedLanguage),
            options = stateDistrictsMap.keys.toList(),
            selected = agentState,
            onSelected = {
              agentState = it
              agentDistrictText = stateDistrictsMap[it]?.firstOrNull() ?: "Patna"
              agentLocationFull = "$agentDistrictText, $agentState"
            },
            modifier = Modifier.weight(1f)
          )

          DropdownField(
            label = AppStrings.get("locationField", selectedLanguage),
            options = stateDistrictsMap[agentState] ?: listOf("Patna"),
            selected = agentDistrictText,
            onSelected = {
              agentDistrictText = it
              agentLocationFull = "$agentDistrictText, $agentState"
            },
            modifier = Modifier.weight(1f)
          )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          DropdownField(
            label = AppStrings.get("experienceField", selectedLanguage),
            options = listOf("5 Years", "10 Years", "15 Years", "20+ Years"),
            selected = experienceText,
            onSelected = { experienceText = it },
            modifier = Modifier.weight(1f)
          )

          DropdownField(
            label = AppStrings.get("successfulWeddingsField", selectedLanguage),
            options = listOf("25 - 50 Weddings", "50 - 100 Weddings", "100+ Weddings", "500+ Weddings"),
            selected = successfulWeddingsText,
            onSelected = { successfulWeddingsText = it },
            modifier = Modifier.weight(1f)
          )
        }

        DropdownField(
          label = AppStrings.get("feesChargedField", selectedLanguage),
          options = listOf("Nominal Fee", "Free Community Service", "5000 INR", "10000 INR", "Custom Fee"),
          selected = feesChargedText,
          onSelected = { feesChargedText = it },
          modifier = Modifier.fillMaxWidth()
        )

        if (feesChargedText == "Custom Fee") {
          OutlinedTextField(
            value = customFeesText,
            onValueChange = { customFeesText = it },
            label = { Text(AppStrings.get("customFeesField", selectedLanguage)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
          )
        }

        OutlinedTextField(
          value = phone,
          onValueChange = { input ->
            val digitsOnly = input.filter { it.isDigit() || it == '+' }
            if (digitsOnly.length <= 15) phone = digitsOnly
          },
          label = { Text(AppStrings.get("phoneField", selectedLanguage)) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "input_agent_phone" },
          singleLine = true
        )

        OutlinedTextField(
          value = whatsapp,
          onValueChange = { input ->
            val digitsOnly = input.filter { it.isDigit() || it == '+' }
            if (digitsOnly.length <= 15) whatsapp = digitsOnly
          },
          label = { Text(AppStrings.get("whatsappField", selectedLanguage)) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        DropdownField(
          label = AppStrings.get("specializationField", selectedLanguage),
          options = listOf(
            "Gotra Matching & Verified Families",
            "Professional & Govt Job Matches",
            "Business & Elite Families",
            "Inter-District & State Matches"
          ),
          selected = specialization,
          onSelected = { specialization = it },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = agentBio,
          onValueChange = { agentBio = it },
          label = { Text(AppStrings.get("agentBioField", selectedLanguage)) },
          modifier = Modifier.fillMaxWidth(),
          maxLines = 3
        )

        // Mandatory Agent / Bureau Photo Upload Section
        FormSectionCard(
          title = "Upload Agent / Bureau Photo (Mandatory) *",
          icon = Icons.Default.AddAPhoto
        ) {
          Text(
            text = "Please upload 1 official photo of yourself or your Marriage Bureau office (Mandatory field).",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = {
                try {
                  singlePhotoPickerLauncher.launch("image/*")
                } catch (_: Exception) {}
              },
              modifier = Modifier.weight(1f).height(44.dp),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Select Photo from Gallery", fontSize = 12.sp)
            }

            Button(
              onClick = {
                agentPhotoUri = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80"
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
              modifier = Modifier.weight(1f).height(44.dp),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Sample Photo", fontSize = 12.sp)
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          if (agentPhotoUri.isNullOrBlank()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFD32F2F).copy(alpha = 0.08f)),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(28.dp), tint = Color(0xFFD32F2F))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Mandatory: Please upload 1 photo to complete registration.", fontSize = 12.sp, color = Color(0xFFD32F2F), fontWeight = FontWeight.SemiBold)
              }
            }
          } else {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(110.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color.LightGray)
                  .border(2.dp, Color(0xFF2E7D32), RoundedCornerShape(12.dp))
              ) {
                AsyncImage(
                  model = agentPhotoUri,
                  contentDescription = "Uploaded Agent Photo",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )

                IconButton(
                  onClick = {
                    agentPhotoUri = null
                  },
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                  Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                }
              }

              Column {
                Badge(containerColor = Color(0xFFE8F5E9)) {
                  Text("1 Photo Uploaded", color = Color(0xFF2E7D32), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Tap 'X' to remove photo.", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = {
            if (agentName.isBlank()) {
              Toast.makeText(context, "Please enter agent name", Toast.LENGTH_SHORT).show()
              return@Button
            }
            if (agentPhotoUri.isNullOrBlank()) {
              Toast.makeText(context, "Mandatory: Please upload 1 Agent/Bureau photo to complete registration.", Toast.LENGTH_LONG).show()
              return@Button
            }
            val effectiveFees = if (feesChargedText == "Custom Fee") {
              customFeesText.ifBlank { "Nominal Fee" }
            } else {
              feesChargedText
            }
            val agent = AgentUser(
              agentName = agentName,
              bureauName = bureauName.ifBlank { "Tanti Samaj Matchmaking Kendra" },
              state = agentState,
              location = agentLocationFull.ifBlank { agentState },
              phone = phone.ifBlank { "+91 98350 00000" },
              whatsapp = whatsapp.ifBlank { phone.ifBlank { "+919830000000" } },
              experienceYears = experienceText.filter { it.isDigit() }.toIntOrNull() ?: 10,
              totalMatches = successfulWeddingsText.filter { it.isDigit() }.toIntOrNull() ?: 100,
              successfulWeddings = successfulWeddingsText.ifBlank { "50 - 100 Weddings" },
              feesCharged = effectiveFees,
              verifiedB2B = true,
              isApproved = false,
              approvalStatus = "PENDING_APPROVAL",
              specialization = specialization,
              bio = agentBio.ifBlank { "Serving Tanti Samaj for marriage consultations." },
              photoPlaceholder = agentPhotoUri.orEmpty()
            )
            viewModel.registerAgentUser(agent)

            val approvalReq = UserApprovalRequest(
              id = "approval_${System.currentTimeMillis()}",
              userId = agent.id,
              userName = agent.agentName,
              userRole = "AGENT",
              contactNumber = agent.phone,
              location = agent.location,
              gotra = "N/A",
              photoUrl = agent.photoPlaceholder,
              isApproved = false,
              status = "PENDING_APPROVAL",
              submittedAt = System.currentTimeMillis()
            )
            viewModel.submitForApproval(context, approvalReq)
            Toast.makeText(context, AppStrings.get("profileLiveAfterApproval", selectedLanguage), Toast.LENGTH_LONG).show()
            showApprovalDialog = true
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .semantics { testTag = "btn_submit_registration" },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            text = AppStrings.get("completeReg", selectedLanguage),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
          )
        }
      }
    }
  }

  if (showApprovalDialog) {
    AlertDialog(
      onDismissRequest = {
        showApprovalDialog = false
        onRegistrationComplete()
      },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF2E7D32))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Submitted to TantiUserApproval")
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Your Profile will Live after Admin Approval.", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF2E7D32))
          Text("Registration details have been submitted to TantiUserApproval with default approval flag 'false'. Once approved by Tanti Samaj committee, your profile will become live across the network.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showApprovalDialog = false
            onRegistrationComplete()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020))
        ) {
          Text("Proceed to App")
        }
      }
    )
  }
}

@Composable
fun FormSectionCard(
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
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color(0xFF800020),
          modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = Color(0xFF800020)
        )
      }
      HorizontalDivider(color = Color(0xFF800020).copy(alpha = 0.2f))
      content()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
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
