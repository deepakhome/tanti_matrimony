package com.example.tantimatrimony.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifyProfileScreen(
  viewModel: MatrimonyViewModel,
  onBack: () -> Unit
) {
  val context = LocalContext.current
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val verifications by viewModel.verifications.collectAsState()

  val currentRegisteredName = viewModel.currentUserName

  var fullName by remember { mutableStateOf(currentRegisteredName.ifBlank { "Rohit Tanti" }) }
  var rawAadhaarDigits by remember { mutableStateOf("") }
  var gotra by remember { mutableStateOf("Kashyap") }
  var aadhaarDocUri by remember { mutableStateOf<String?>(null) }

  var isOtpSent by remember { mutableStateOf(false) }
  var otpInput by remember { mutableStateOf("") }
  var showSuccessDialog by remember { mutableStateOf(false) }

  val docPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri != null) {
      aadhaarDocUri = uri.toString()
    }
  }

  // Format 12 digits into "XXXX XXXX XXXX"
  val formattedAadhaar = remember(rawAadhaarDigits) {
    rawAadhaarDigits.chunked(4).joinToString(" ")
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(AppStrings.get("verifyScreenTitle", selectedLanguage), fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "verify_back_btn" }) {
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
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .background(MaterialTheme.colorScheme.background),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

      // --- HERO BADGE CARD ---
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF2E7D32)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.Verified,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                AppStrings.get("getVerifiedBadge", selectedLanguage),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                AppStrings.get("verifyDesc", selectedLanguage),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
              )
            }
          }
        }
      }

      // --- AADHAAR VERIFICATION FORM CARD ---
      item {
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
              Icon(Icons.Default.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Aadhaar & Community Verification Form", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            OutlinedTextField(
              value = fullName,
              onValueChange = { fullName = it },
              label = { Text("Full Name (as per Aadhaar Card) *") },
              modifier = Modifier.fillMaxWidth().semantics { testTag = "verify_name_input" },
              singleLine = true
            )

            OutlinedTextField(
              value = formattedAadhaar,
              onValueChange = { input ->
                val digitsOnly = input.filter { it.isDigit() }
                if (digitsOnly.length <= 12) {
                  rawAadhaarDigits = digitsOnly
                }
              },
              label = { Text("Aadhaar Number (12 Digits) *") },
              placeholder = { Text("1234 5678 9012") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              trailingIcon = {
                if (rawAadhaarDigits.length == 12) {
                  Icon(Icons.Default.CheckCircle, contentDescription = "12 Digits Valid", tint = Color(0xFF2E7D32))
                }
              },
              modifier = Modifier.fillMaxWidth().semantics { testTag = "verify_aadhaar_input" },
              singleLine = true
            )

            OutlinedTextField(
              value = gotra,
              onValueChange = { gotra = it },
              label = { Text("Tanti Gotra (e.g. Kashyap, Sandilya) *") },
              modifier = Modifier.fillMaxWidth().semantics { testTag = "verify_gotra_input" },
              singleLine = true
            )

            // --- AADHAAR CARD DOCUMENT UPLOAD ---
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("Aadhaar Card Document Photo (Optional)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.outline)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedButton(
                  onClick = {
                    try {
                      docPickerLauncher.launch("image/*")
                    } catch (_: Exception) {}
                  },
                  modifier = Modifier.weight(1f).height(40.dp)
                ) {
                  Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Upload Card Photo", fontSize = 11.sp)
                }

                Button(
                  onClick = {
                    aadhaarDocUri = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=400&q=80"
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                  modifier = Modifier.weight(1f).height(40.dp)
                ) {
                  Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Add Sample Doc", fontSize = 11.sp)
                }
              }

              if (!aadhaarDocUri.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(Color.LightGray)
                  ) {
                    AsyncImage(
                      model = aadhaarDocUri,
                      contentDescription = "Aadhaar Card Document",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize()
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Badge(containerColor = Color(0xFFE8F5E9)) {
                    Text("Aadhaar Photo Attached ✓", color = Color(0xFF2E7D32), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // --- UIDAI AADHAAR OTP SECTION ---
            if (!isOtpSent) {
              Button(
                onClick = {
                  if (fullName.isBlank()) {
                    Toast.makeText(context, "Please enter full name", Toast.LENGTH_SHORT).show()
                    return@Button
                  }
                  if (rawAadhaarDigits.length < 12) {
                    Toast.makeText(context, "Please enter complete 12-digit Aadhaar number", Toast.LENGTH_SHORT).show()
                    return@Button
                  }
                  isOtpSent = true
                  otpInput = "789012" // Pre-filled simulated UIDAI OTP
                  Toast.makeText(context, "Aadhaar OTP sent via UIDAI to linked mobile!", Toast.LENGTH_LONG).show()
                },
                enabled = rawAadhaarDigits.length == 12 && fullName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .semantics { testTag = "btn_get_aadhaar_otp" },
                shape = RoundedCornerShape(12.dp)
              ) {
                Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Get Aadhaar OTP via UIDAI", fontWeight = FontWeight.Bold, fontSize = 14.sp)
              }
            } else {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LockClock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enter 6-Digit Aadhaar OTP", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                  }

                  OutlinedTextField(
                    value = otpInput,
                    onValueChange = { otpInput = it.filter { char -> char.isDigit() }.take(6) },
                    label = { Text("UIDAI Aadhaar OTP (6 Digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    trailingIcon = {
                      if (otpInput.length == 6) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "OTP Ready", tint = Color(0xFF2E7D32))
                      }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                  )

                  Button(
                    onClick = {
                      if (otpInput.length < 6) {
                        Toast.makeText(context, "Please enter valid 6-digit Aadhaar OTP", Toast.LENGTH_SHORT).show()
                        return@Button
                      }

                      viewModel.submitVerification(
                        fullName = fullName.trim(),
                        aadhaar = rawAadhaarDigits,
                        gotra = gotra.ifBlank { "Kashyap" },
                        aadhaarDocUrl = aadhaarDocUri.orEmpty()
                      )

                      showSuccessDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(48.dp)
                      .semantics { testTag = "submit_verification_btn" },
                    shape = RoundedCornerShape(12.dp)
                  ) {
                    Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verify OTP & Activate Verified Badge", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                  }
                }
              }
            }
          }
        }
      }

      // --- VERIFICATION HISTORY LIST ---
      item {
        Text(AppStrings.get("verifyHistoryTitle", selectedLanguage), fontWeight = FontWeight.Bold, fontSize = 16.sp)
      }

      if (verifications.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("No verification records yet.", color = MaterialTheme.colorScheme.outline)
          }
        }
      } else {
        items(verifications, key = { it.id }) { req ->
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(req.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                  Text("Aadhaar: ${req.aadhaarNumber} • Gotra: ${req.gotra}", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                }
              }
              Badge(containerColor = Color(0xFFE8F5E9)) {
                Text(
                  "VERIFIED ✓",
                  color = Color(0xFF2E7D32),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
          }
        }
      }
    }
  }

  // --- VERIFICATION SUCCESS CELEBRATION DIALOG ---
  if (showSuccessDialog) {
    AlertDialog(
      onDismissRequest = {
        showSuccessDialog = false
        onBack()
      },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(26.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Aadhaar Verified! ✓", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Aadhaar OTP verification successful for $fullName.", fontWeight = FontWeight.SemiBold)
          Text("Your Green Verified Checkmark has been activated on your profile across Tanti Matrimony Network.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showSuccessDialog = false
            onBack()
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
          Text("Done & View Profile")
        }
      }
    )
  }
}
