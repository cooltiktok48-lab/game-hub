package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCompanionScreen(
  streakDays: Int,
  messages: List<Pair<String, Boolean>>,
  isLoading: Boolean,
  onSendMessage: (String) -> Unit
) {
  var inputText by remember { mutableStateOf("") }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
              painter = painterResource(id = R.drawable.ai_mascot),
              contentDescription = "GridBot",
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .border(1.dp, CyberNeonCyan, CircleShape),
              contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(text = "GridBot AI Assistant", color = CyberTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
              Text(text = "Streak: $streakDays Days 🔥", color = CyberNeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberDarkBg)
      )
    },
    containerColor = CyberDarkBg,
    bottomBar = {
      Surface(
        color = CyberSurface,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text("Ask GridBot about PS5 games, pool tips...", color = CyberTextSecondary) },
            modifier = Modifier
              .weight(1f)
              .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = CyberNeonCyan,
              unfocusedBorderColor = CyberSurfaceVariant,
              focusedTextColor = CyberTextPrimary,
              unfocusedTextColor = CyberTextPrimary
            )
          )

          Spacer(modifier = Modifier.width(8.dp))

          IconButton(
            onClick = {
              if (inputText.isNotBlank()) {
                onSendMessage(inputText)
                inputText = ""
              }
            },
            modifier = Modifier
              .background(CyberNeonCyan, RoundedCornerShape(14.dp))
              .size(52.dp)
          ) {
            Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = CyberDarkBg)
          }
        }
      }
    }
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      items(messages) { (msg, isUser) ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
          verticalAlignment = Alignment.Bottom
        ) {
          if (!isUser) {
            Image(
              painter = painterResource(id = R.drawable.ai_mascot),
              contentDescription = null,
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(1.dp, CyberNeonCyan, CircleShape),
              contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
          }

          Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
              topStart = 16.dp,
              topEnd = 16.dp,
              bottomStart = if (isUser) 16.dp else 4.dp,
              bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) CyberNeonPink else CyberSurface
          ) {
            Text(
              text = msg,
              color = Color.White,
              fontSize = 14.sp,
              modifier = Modifier.padding(14.dp),
              lineHeight = 20.sp
            )
          }
        }
      }

      if (isLoading) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Image(
              painter = painterResource(id = R.drawable.ai_mascot),
              contentDescription = null,
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .border(1.dp, CyberNeonCyan, CircleShape),
              contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = CyberSurface
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CyberNeonCyan, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "GridBot is thinking...", color = CyberTextSecondary, fontSize = 13.sp)
              }
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(40.dp))
      }
    }
  }
}
