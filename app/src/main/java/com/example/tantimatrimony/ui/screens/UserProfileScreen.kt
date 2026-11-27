package com.example.tantimatrimony.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.example.tantimatrimony.model.UserRole
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
  viewModel: MatrimonyViewModel,
  onLogout: () -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val selectedUserRole by viewModel.selectedUserRole.collectAsState()
  val maleUser by viewModel.registeredMaleUser.collectAsState()
  val femaleUser by viewModel.registeredFemaleUser.collectAsState()
  val agentUser by viewModel.registeredAgentUser.collectAsState()

  val currentRegisteredName by viewModel.currentRegisteredName.collectAsState()

  var showDeleteDialog by remember { mutableStateOf(false) }

  val rawName = when (selectedUserRole) {
    UserRole.MALE -> maleUser?.name?.ifBlank { "Rohit Tanti" } ?: "Rohit Tanti"
    UserRole.FEMALE -> femaleUser?.name?.ifBlank { "Pooja Tanti" } ?: "Pooja Tanti"
    UserRole.AGENT -> agentUser?.agentName?.ifBlank { "Pandit Ramchandra Tanti" } ?: "Pandit Ramchandra Tanti"
    null -> currentRegisteredName.ifBlank { "Rohit Tanti" }
  }

  val name = remember(rawName) {
    val clean = rawName.split("(").firstOrNull()?.trim() ?: rawName.trim()
    if (clean.isBlank() || clean.equals("User", ignoreCase = true)) "Tanti Member" else clean
  }

  val approvalStatus = when (selectedUserRole) {
    UserRole.MALE -> maleUser?.approvalStatus ?: "APPROVED"
    UserRole.FEMALE -> femaleUser?.approvalStatus ?: "APPROVED"
    UserRole.AGENT -> agentUser?.approvalStatus ?: "APPROVED"
    null -> "APPROVED"
  }

  val isApproved = approvalStatus.equals("APPROVED", ignoreCase = true) ||
    (maleUser?.verified == true || femaleUser?.verified == true || agentUser?.verifiedB2B == true)

  val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "TM" }

  val roleBadge = when (selectedUserRole) {
    UserRole.MALE -> AppStrings.get("groomBadge", selectedLanguage)
    UserRole.FEMALE -> AppStrings.get("brideBadge", selectedLanguage)
    UserRole.AGENT -> AppStrings.get("agentBadge", selectedLanguage)
    null -> AppStrings.get("memberBadge", selectedLanguage)
  }

  val roleBadgeColor = when (selectedUserRole) {
    UserRole.MALE -> Color(0xFF1E88E5)
    UserRole.FEMALE -> Color(0xFFE91E63)
    UserRole.AGENT -> Color(0xFF4CAF50)
    null -> Color(0xFF800020)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            AppStrings.get("myProfileTitle", selectedLanguage),
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = Color.White
          )
        },
        actions = {
          IconButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.semantics { testTag = "top_profile_delete_btn" }
          ) {
            Icon(Icons.Default.DeleteForever, contentDescription = AppStrings.get("deleteProfile", selectedLanguage), tint = Color.White)
          }
          IconButton(
            onClick = onLogout,
            modifier = Modifier.semantics { testTag = "profile_logout_btn" }
          ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = AppStrings.get("logout", selectedLanguage), tint = Color.White)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF800020))
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      // User Header Avatar & Name Card
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(84.dp)
              .clip(CircleShape)
              .background(roleBadgeColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = initials,
              fontSize = 28.sp,
              fontWeight = FontWeight.Bold,
              color = roleBadgeColor
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = name,
              fontSize = 22.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1B2A4A)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = if (isApproved) Icons.Default.CheckCircle else Icons.Default.Cancel,
              contentDescription = if (isApproved) "Approved" else "Not Approved",
              tint = if (isApproved) Color(0xFF2E7D32) else Color(0xFFD32F2F),
              modifier = Modifier.size(22.dp)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              color = roleBadgeColor.copy(alpha = 0.15f),
              shape = RoundedCornerShape(6.dp)
            ) {
              Text(
                text = roleBadge,
                color = roleBadgeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }

            // Approval Status Flag (Green Tick if Approved, Red Cross if Not Approved)
            Surface(
              color = if (isApproved) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
              shape = RoundedCornerShape(6.dp)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (isApproved) Icons.Default.CheckCircle else Icons.Default.Cancel,
                  contentDescription = null,
                  tint = if (isApproved) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isApproved) "Approved ✓" else "Not Approved ✖",
                  color = if (isApproved) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Registration Details Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = AppStrings.get("registrationHeader", selectedLanguage),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF800020)
          )

          HorizontalDivider()

          // Admin Approval Flag Row
          ProfileDetailRow(
            icon = if (isApproved) Icons.Default.CheckCircle else Icons.Default.Cancel,
            label = "Admin Approval Flag",
            value = if (isApproved) "Approved (Green Tick ✓)" else "Not Approved (Red Cross ✖)"
          )

          if (selectedUserRole == UserRole.AGENT) {
            val agent = agentUser
            ProfileDetailRow(icon = Icons.Default.Phone, label = AppStrings.get("contactPhone", selectedLanguage), value = agent?.phone?.ifBlank { "Not Provided" } ?: "Not Provided")
            ProfileDetailRow(icon = Icons.Default.ChatBubble, label = AppStrings.get("whatsappLabel", selectedLanguage), value = agent?.whatsapp?.ifBlank { "Not Provided" } ?: "Not Provided")
            ProfileDetailRow(icon = Icons.Default.Business, label = AppStrings.get("bureauKendra", selectedLanguage), value = agent?.bureauName?.ifBlank { "Tanti Samaj Vivah Kendra" } ?: "Tanti Samaj Vivah Kendra")
            ProfileDetailRow(icon = Icons.Default.LocationOn, label = AppStrings.get("stateLocation", selectedLanguage), value = agent?.location?.ifBlank { "Patna, Bihar" } ?: "Patna, Bihar")
            ProfileDetailRow(icon = Icons.Default.Star, label = AppStrings.get("experienceLabel", selectedLanguage), value = "${agent?.experienceYears ?: 10} Years")
            ProfileDetailRow(icon = Icons.Default.Celebration, label = AppStrings.get("successfulWeddingsLabel", selectedLanguage), value = agent?.successfulWeddings?.ifBlank { "50+" } ?: "50+")
            ProfileDetailRow(icon = Icons.Default.Payments, label = AppStrings.get("feesChargedLabel", selectedLanguage), value = agent?.feesCharged?.ifBlank { "Nominal Fee" } ?: "Nominal Fee")
            ProfileDetailRow(icon = Icons.Default.WorkspacePremium, label = AppStrings.get("specializationLabel", selectedLanguage), value = agent?.specialization?.ifBlank { "Gotra Matching" } ?: "Gotra Matching")
            ProfileDetailRow(icon = Icons.Default.Description, label = AppStrings.get("agentServicesLabel", selectedLanguage), value = agent?.bio?.ifBlank { "Matchmaking consultant for Tanti Samaj" } ?: "Matchmaking consultant for Tanti Samaj")
          } else {
            val contact = if (selectedUserRole == UserRole.FEMALE) femaleUser?.contactNumber else maleUser?.contactNumber
            val dateOfBirth = if (selectedUserRole == UserRole.FEMALE) femaleUser?.dateOfBirth else maleUser?.dateOfBirth
            val age = if (selectedUserRole == UserRole.FEMALE) femaleUser?.age else maleUser?.age
            val gotra = if (selectedUserRole == UserRole.FEMALE) femaleUser?.gotra else maleUser?.gotra
            val subCaste = if (selectedUserRole == UserRole.FEMALE) femaleUser?.subCaste else maleUser?.subCaste
            val profession = if (selectedUserRole == UserRole.FEMALE) femaleUser?.profession else maleUser?.profession
            val education = if (selectedUserRole == UserRole.FEMALE) femaleUser?.education else maleUser?.education
            val state = if (selectedUserRole == UserRole.FEMALE) femaleUser?.state else maleUser?.state
            val district = if (selectedUserRole == UserRole.FEMALE) femaleUser?.district else maleUser?.district
            val income = if (selectedUserRole == UserRole.FEMALE) femaleUser?.income else maleUser?.income
            val height = if (selectedUserRole == UserRole.FEMALE) femaleUser?.height else maleUser?.height
            val maritalStatus = if (selectedUserRole == UserRole.FEMALE) femaleUser?.maritalStatus else maleUser?.maritalStatus
            val isAgentManaged = if (selectedUserRole == UserRole.FEMALE) femaleUser?.isAgentManaged else maleUser?.isAgentManaged
            val agentBrokerName = if (selectedUserRole == UserRole.FEMALE) femaleUser?.agentBrokerName else maleUser?.agentBrokerName
            val agentContactNumber = if (selectedUserRole == UserRole.FEMALE) femaleUser?.agentContactNumber else maleUser?.agentContactNumber

            ProfileDetailRow(icon = Icons.Default.Phone, label = AppStrings.get("loginContactNumber", selectedLanguage), value = contact?.ifBlank { "Not Provided" } ?: "Not Provided")
            ProfileDetailRow(icon = Icons.Default.Cake, label = AppStrings.get("dobAndAge", selectedLanguage), value = "${dateOfBirth?.ifBlank { "15/08/1998" }} (${age ?: 25} Yrs)")
            ProfileDetailRow(icon = Icons.Default.Groups, label = AppStrings.get("casteSubcaste", selectedLanguage), value = "Tanti Samaj (${subCaste?.ifBlank { "Pan / Swasi" }})")
            ProfileDetailRow(icon = Icons.Default.AutoAwesome, label = AppStrings.get("gotra", selectedLanguage), value = gotra?.ifBlank { "Kashyap" } ?: "Kashyap")
            ProfileDetailRow(icon = Icons.Default.Work, label = AppStrings.get("professionLabel", selectedLanguage), value = profession?.ifBlank { "Software Professional" } ?: "Software Professional")
            ProfileDetailRow(icon = Icons.Default.School, label = AppStrings.get("educationLabel", selectedLanguage), value = education?.ifBlank { "Graduate" } ?: "Graduate")
            ProfileDetailRow(icon = Icons.Default.LocationOn, label = AppStrings.get("stateDistrict", selectedLanguage), value = "${district?.ifBlank { "Patna" }}, ${state?.ifBlank { "Bihar" }}")
            ProfileDetailRow(icon = Icons.Default.CurrencyRupee, label = AppStrings.get("annualIncome", selectedLanguage), value = income?.ifBlank { "6 - 8 LPA" } ?: "6 - 8 LPA")
            ProfileDetailRow(icon = Icons.Default.Straighten, label = AppStrings.get("heightStatus", selectedLanguage), value = "${height?.ifBlank { "5'7\"" }} • ${maritalStatus?.ifBlank { "Never Married" }}")

            if (isAgentManaged == true && !agentContactNumber.isNullOrBlank()) {
              ProfileDetailRow(
                icon = Icons.Default.SupportAgent,
                label = AppStrings.get("managedByAgent", selectedLanguage),
                value = "${agentBrokerName?.ifBlank { "Agent" }} (${agentContactNumber})"
              )
            } else {
              ProfileDetailRow(icon = Icons.Default.CheckCircle, label = AppStrings.get("managedByLabel", selectedLanguage), value = AppStrings.get("selfManaged", selectedLanguage))
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Button(
          onClick = onLogout,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .semantics { testTag = "footer_logout_btn" },
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = AppStrings.get("logout", selectedLanguage),
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
        }

        OutlinedButton(
          onClick = { showDeleteDialog = true },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F)),
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .semantics { testTag = "footer_delete_profile_btn" },
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFFD32F2F))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = AppStrings.get("profileDeleteBtn", selectedLanguage),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color(0xFFD32F2F)
          )
        }
      }
    }
  }

  // Profile DELETE Confirmation Dialog
  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color(0xFFD32F2F))
          Spacer(modifier = Modifier.width(8.dp))
          Text(AppStrings.get("deleteDialogTitle", selectedLanguage), color = Color(0xFFD32F2F))
        }
      },
      text = {
        Text(
          AppStrings.get("deleteDialogMsg", selectedLanguage),
          fontSize = 14.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            viewModel.deleteCurrentProfile()
            Toast.makeText(context, AppStrings.get("deleteToastMsg", selectedLanguage), Toast.LENGTH_LONG).show()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
          modifier = Modifier.semantics { testTag = "confirm_delete_btn" }
        ) {
          Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(AppStrings.get("profileDeleteBtn", selectedLanguage))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) {
          Text(AppStrings.get("cancelBtn", selectedLanguage))
        }
      }
    )
  }
}

@Composable
private fun ProfileDetailRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  value: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .clip(CircleShape)
        .background(Color(0xFF800020).copy(alpha = 0.08f)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = Color(0xFF800020),
        modifier = Modifier.size(18.dp)
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.outline
      )
      Text(
        text = value,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF1B2A4A)
      )
    }
  }
}
