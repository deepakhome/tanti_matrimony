package com.example.tantimatrimony.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.ui.components.TantiLogo
import com.example.tantimatrimony.ui.theme.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserTypeSelectionScreen(
  selectedLanguage: String = "English",
  onNewUserSelected: () -> Unit,
  onExistingUserLogin: (String) -> Unit
) {
  val context = LocalContext.current
  var showLoginDialog by remember { mutableStateOf(false) }
  var registeredPhone by remember { mutableStateOf("") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              AppStrings.get("appName", selectedLanguage),
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = Color.White
            )
            Text(
              AppStrings.get("userTypeTitle", selectedLanguage),
              fontSize = 12.sp,
              color = Color.White.copy(alpha = 0.85f)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = Color(0xFF800020)
        )
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      TantiLogo(size = 150.dp)

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = AppStrings.get("userTypeTitle", selectedLanguage),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = Color(0xFF800020)
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = AppStrings.get("userTypeSubtitle", selectedLanguage),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Option 1: Existing User Card
      UserTypeCard(
        title = AppStrings.get("existingUserTitle", selectedLanguage),
        description = AppStrings.get("existingUserDesc", selectedLanguage),
        icon = Icons.AutoMirrored.Filled.Login,
        badgeText = "EXISTING MEMBER",
        badgeColor = Color(0xFF2E7D32),
        testTag = "btn_existing_user",
        onClick = { showLoginDialog = true }
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Option 2: New User Card
      UserTypeCard(
        title = AppStrings.get("newUserTitle", selectedLanguage),
        description = AppStrings.get("newUserDesc", selectedLanguage),
        icon = Icons.Default.PersonAdd,
        badgeText = "NEW REGISTRATION",
        badgeColor = Color(0xFF800020),
        testTag = "btn_new_user",
        onClick = onNewUserSelected
      )
    }
  }

  // Mobile Login Dialog for Existing User
  if (showLoginDialog) {
    AlertDialog(
      onDismissRequest = { showLoginDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            tint = Color(0xFF800020)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = AppStrings.get("loginDialogTitle", selectedLanguage),
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = AppStrings.get("existingUserDesc", selectedLanguage),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          OutlinedTextField(
            value = registeredPhone,
            onValueChange = { input ->
              val digitsOnly = input.filter { it.isDigit() || it == '+' }
              if (digitsOnly.length <= 15) {
                registeredPhone = digitsOnly
              }
            },
            label = { Text(AppStrings.get("loginPhoneLabel", selectedLanguage)) },
            placeholder = { Text("e.g. +91 98765 43210") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .semantics { testTag = "input_existing_phone" }
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (registeredPhone.isBlank()) {
              Toast.makeText(context, "Please enter registered mobile number", Toast.LENGTH_SHORT).show()
            } else {
              showLoginDialog = false
              Toast.makeText(context, "Welcome back! Login successful", Toast.LENGTH_SHORT).show()
              onExistingUserLogin(registeredPhone)
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
          modifier = Modifier.semantics { testTag = "btn_confirm_login" }
        ) {
          Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(AppStrings.get("loginBtn", selectedLanguage))
        }
      },
      dismissButton = {
        TextButton(onClick = { showLoginDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun UserTypeCard(
  title: String,
  description: String,
  icon: ImageVector,
  badgeText: String,
  badgeColor: Color,
  testTag: String,
  onClick: () -> Unit
) {
  ElevatedCard(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .semantics { this.testTag = testTag },
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
    colors = CardDefaults.elevatedCardColors(
      containerColor = MaterialTheme.colorScheme.surface
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(badgeColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = badgeColor,
          modifier = Modifier.size(30.dp)
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Surface(
          color = badgeColor.copy(alpha = 0.15f),
          shape = RoundedCornerShape(4.dp)
        ) {
          Text(
            text = badgeText,
            color = badgeColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Icon(
        imageVector = Icons.Default.ChevronRight,
        contentDescription = "Select",
        tint = MaterialTheme.colorScheme.outline
      )
    }
  }
}
