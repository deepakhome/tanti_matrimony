package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.ui.theme.AppStrings
import com.example.tantimatrimony.ui.viewmodel.MatrimonyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortlistScreen(
  viewModel: MatrimonyViewModel,
  onProfileClick: (String) -> Unit,
  onBack: () -> Unit
) {
  val selectedLanguage by viewModel.selectedLanguage.collectAsState()
  val profiles by viewModel.profiles.collectAsState()
  val shortlisted = profiles.filter { it.isShortlisted }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(AppStrings.get("shortlistHeader", selectedLanguage)) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.semantics { testTag = "shortlist_back_btn" }) {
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
    if (shortlisted.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            Icons.Default.FavoriteBorder,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.outline
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(AppStrings.get("noShortlisted", selectedLanguage), color = MaterialTheme.colorScheme.outline, fontSize = 16.sp)
          Text(AppStrings.get("shortlistHint", selectedLanguage), color = MaterialTheme.colorScheme.outline, fontSize = 12.sp)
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
        items(shortlisted, key = { it.id }) { profile ->
          ProfileCard(
            profile = profile,
            selectedLanguage = selectedLanguage,
            onClick = { onProfileClick(profile.id) },
            onShortlistClick = { viewModel.toggleShortlist(profile.id) }
          )
        }
      }
    }
  }
}
