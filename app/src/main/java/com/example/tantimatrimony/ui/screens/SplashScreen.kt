package com.example.tantimatrimony.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tantimatrimony.ui.components.TantiLogo
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onSplashTimeout: () -> Unit
) {
  LaunchedEffect(Unit) {
    delay(1800) // 1.8 seconds splash duration
    onSplashTimeout()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFFFFFDF5)),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(24.dp)
    ) {
      TantiLogo(size = 180.dp)

      Spacer(modifier = Modifier.height(36.dp))

      CircularProgressIndicator(
        color = Color(0xFF800020),
        strokeWidth = 3.dp,
        modifier = Modifier.size(28.dp)
      )

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "Connecting Families in Tanti Samaj",
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = Color(0xFF800020).copy(alpha = 0.8f)
      )
    }
  }
}
