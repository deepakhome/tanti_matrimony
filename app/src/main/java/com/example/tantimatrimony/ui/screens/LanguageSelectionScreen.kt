package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.ui.components.TantiLogo

data class LanguageOption(
  val code: String,
  val englishName: String,
  val nativeName: String,
  val regionHint: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectionScreen(
  onLanguageSelected: (String) -> Unit
) {
  val languages = listOf(
    LanguageOption("hi", "Hindi", "हिंदी", "बिहार, झारखंड, दिल्ली, उत्तर प्रदेश"),
    LanguageOption("en", "English", "English", "All India / Global"),
    LanguageOption("bn", "Bengali", "বাংলা", "पश्चिम बंगाल, त्रिपुरा"),
    LanguageOption("or", "Odia", "ଓଡ଼ିଆ", "ओडिशा"),
    LanguageOption("as", "Assamese", "অসমীয়া", "असम")
  )

  var selectedLangCode by remember { mutableStateOf("hi") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Language, contentDescription = "Language", tint = Color.White)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              "Select Language / भाषा चुनें",
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
              color = Color.White
            )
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
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(8.dp))

      TantiLogo(size = 130.dp)

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = "Welcome to Tanti Matrimony",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF800020)
      )

      Text(
        text = "Please select your preferred language to continue\nकृपया अपनी पसंदीदा भाषा चुनें",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 8.dp)
      )

      Spacer(modifier = Modifier.height(16.dp))

      languages.forEach { lang ->
        val isSelected = lang.code == selectedLangCode
        val borderColor = if (isSelected) Color(0xFF800020) else Color(0xFFE0E0E0)
        val bgColor = if (isSelected) Color(0xFFFFF8F8) else Color.White

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
              width = if (isSelected) 2.dp else 1.dp,
              color = borderColor,
              shape = RoundedCornerShape(12.dp)
            )
            .clickable { selectedLangCode = lang.code }
            .semantics { testTag = "lang_option_${lang.code}" },
          color = bgColor
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = lang.nativeName,
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) Color(0xFF800020) else Color(0xFF1B2A4A)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "(${lang.englishName})",
                  fontSize = 13.sp,
                  color = MaterialTheme.colorScheme.outline
                )
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = lang.regionHint,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            if (isSelected) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = Color(0xFF800020),
                modifier = Modifier.size(24.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = {
          val chosenName = languages.firstOrNull { it.code == selectedLangCode }?.englishName ?: "English"
          onLanguageSelected(chosenName)
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .semantics { testTag = "btn_continue_language" },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800020)),
        shape = RoundedCornerShape(12.dp)
      ) {
        Text(
          text = "Continue / आगे बढ़ें",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next")
      }
    }
  }
}
