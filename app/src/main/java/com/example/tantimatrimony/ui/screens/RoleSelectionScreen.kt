package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.model.UserRole
import com.example.tantimatrimony.ui.components.TantiLogo
import com.example.tantimatrimony.ui.theme.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSelectionScreen(
  selectedLanguage: String = "English",
  onRoleSelected: (UserRole) -> Unit
) {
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
              AppStrings.get("appSubtitle", selectedLanguage),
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
      Spacer(modifier = Modifier.height(8.dp))

      TantiLogo(size = 160.dp)

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = AppStrings.get("welcomeTitle", selectedLanguage),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = Color(0xFF800020)
      )

      Text(
        text = AppStrings.get("welcomeSubtitle", selectedLanguage),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
      )

      Spacer(modifier = Modifier.height(24.dp))

      // 1. Male Role Card
      RoleCard(
        title = AppStrings.get("maleTitle", selectedLanguage),
        description = AppStrings.get("maleDesc", selectedLanguage),
        icon = Icons.Default.Man,
        badgeText = "MALE USER",
        badgeColor = Color(0xFF1E88E5),
        testTag = "role_male_card",
        onClick = { onRoleSelected(UserRole.MALE) }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 2. Female Role Card
      RoleCard(
        title = AppStrings.get("femaleTitle", selectedLanguage),
        description = AppStrings.get("femaleDesc", selectedLanguage),
        icon = Icons.Default.Woman,
        badgeText = "FEMALE USER",
        badgeColor = Color(0xFFE91E63),
        testTag = "role_female_card",
        onClick = { onRoleSelected(UserRole.FEMALE) }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 3. Agent Role Card
      RoleCard(
        title = AppStrings.get("agentTitle", selectedLanguage),
        description = AppStrings.get("agentDesc", selectedLanguage),
        icon = Icons.Default.SupportAgent,
        badgeText = "AGENT USER",
        badgeColor = Color(0xFF4CAF50),
        testTag = "role_agent_card",
        onClick = { onRoleSelected(UserRole.AGENT) }
      )

      Spacer(modifier = Modifier.height(24.dp))

      Card(
        colors = CardDefaults.cardColors(
          containerColor = Color(0xFFFFF8E1)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = "Verified",
            tint = Color(0xFFD4AF37),
            modifier = Modifier.size(32.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = AppStrings.get("verifiedBanner", selectedLanguage),
            fontSize = 13.sp,
            color = Color(0xFF5D4037)
          )
        }
      }
    }
  }
}

@Composable
private fun RoleCard(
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
          modifier = Modifier.size(32.dp)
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
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
