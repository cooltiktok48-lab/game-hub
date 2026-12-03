package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LeaderboardPlayer
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  streakDays: Int,
  leaderboard: List<LeaderboardPlayer>
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Habits & Leaderboard", color = MinTextPrimary, fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MinLightBg)
      )
    },
    containerColor = MinLightBg
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Habit Tracking Goal Banner (Inspired by reference UI card 3)
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(22.dp)),
          shape = RoundedCornerShape(22.dp),
          colors = CardDefaults.cardColors(containerColor = MinDarkPill)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(text = "Keep It Up", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Developing Good Gaming Habits", color = MinGreenHighlight, fontSize = 12.sp)
              }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MinPrimary
              ) {
                Text(
                  text = "$streakDays Days",
                  color = Color.White,
                  fontWeight = FontWeight.Black,
                  fontSize = 14.sp,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              HabitStatBadge(title = "Weekly Sessions", count = "14")
              HabitStatBadge(title = "Win Rate", count = "88%")
              HabitStatBadge(title = "Trophies", count = "6 🏆")
            }
          }
        }
      }

      // Cafe Info Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MinSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, MinSurfaceVariant)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "GAME GRID CAFE INFO", color = MinPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(10.dp))
            InfoRow(icon = Icons.Default.LocationOn, text = "Cyber Street 404, Neon District")
            InfoRow(icon = Icons.Default.Schedule, text = "Open Daily: 10:00 AM - 02:00 AM")
            InfoRow(icon = Icons.Default.Phone, text = "+1 (555) 420-GAME")
            InfoRow(icon = Icons.Default.SportsEsports, text = "2 Pool • 1 Foosball • 1 Snooker • 2 PS5")
          }
        }
      }

      item {
        Text(text = "LEADERBOARD RANKINGS", color = MinTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
      }

      items(leaderboard) { player ->
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MinSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, MinSurfaceVariant)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .background(
                    when (player.rank) {
                      1 -> MinPrimary
                      else -> MinSurfaceVariant
                    },
                    RoundedCornerShape(10.dp)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "${player.rank}",
                  color = if (player.rank == 1) Color.White else MinTextPrimary,
                  fontWeight = FontWeight.Bold
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = player.name, color = MinTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(text = player.avatarEmoji, fontSize = 14.sp)
                }
                Text(text = player.game, color = MinTextSecondary, fontSize = 12.sp)
              }
            }

            Text(
              text = player.score,
              color = MinPrimary,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(80.dp))
      }
    }
  }
}

@Composable
fun HabitStatBadge(title: String, count: String) {
  Column(
    modifier = Modifier
      .background(MinSurfaceVariant, RoundedCornerShape(12.dp))
      .padding(12.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(text = count, color = MinTextPrimary, fontWeight = FontWeight.Black, fontSize = 16.sp)
    Spacer(modifier = Modifier.height(2.dp))
    Text(text = title, color = MinTextSecondary, fontSize = 10.sp)
  }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
  Row(
    modifier = Modifier.padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = MinPrimary, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(10.dp))
    Text(text = text, color = MinTextPrimary, fontSize = 13.sp)
  }
}
