package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GamingStation
import com.example.model.StationType
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  stations: List<GamingStation>,
  streakDays: Int,
  activeMission: String,
  onSelectStationForBooking: (GamingStation) -> Unit,
  onNavigateToAi: () -> Unit
) {
  var selectedFilter by remember { mutableStateOf<StationType?>(null) }
  var selectedDay by remember { mutableStateOf(24) } // Default Tue 24

  val filteredStations = remember(stations, selectedFilter) {
    if (selectedFilter == null) stations else stations.filter { it.type == selectedFilter }
  }

  val daysList = listOf(
    Triple("Sun", 22, false),
    Triple("Mon", 23, false),
    Triple("Tue", 24, true),
    Triple("Wed", 25, false),
    Triple("Thu", 26, false),
    Triple("Fri", 27, false)
  )

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MinLightBg),
    contentPadding = PaddingValues(bottom = 110.dp)
  ) {
    // Header & Habit / Streak Widget
    item {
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
            Text(
              text = "GAME GRID",
              color = MinTextPrimary,
              fontWeight = FontWeight.Black,
              fontSize = 26.sp,
              letterSpacing = 1.5.sp
            )
            Text(
              text = "Daily Goals & 3D Bookings",
              color = MinTextSecondary,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium
            )
          }

          IconButton(
            onClick = onNavigateToAi,
            modifier = Modifier
              .size(48.dp)
              .background(MinDarkPill, CircleShape)
          ) {
            Image(
              painter = painterResource(id = R.drawable.ai_mascot),
              contentDescription = "GridBot Mascot",
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
              contentScale = ContentScale.Crop
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Habit / Streak Widget card
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp)),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MinDarkPill)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = "Keep It Up 🔥", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = "$streakDays Days Streak Active", color = MinGreenHighlight, fontSize = 13.sp)
              Spacer(modifier = Modifier.height(8.dp))
              Text(text = activeMission, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, lineHeight = 15.sp)
            }

            Box(
              modifier = Modifier
                .size(60.dp)
                .background(MinPrimary, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Circular Day & Streak Selector Widget (Inspired by reference image b543d0ed)
        Text(
          text = "SELECT BOOKING DATE",
          color = MinTextSecondary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(daysList) { (dayName, dateNum, _) ->
            val isSelected = dateNum == selectedDay
            Column(
              modifier = Modifier
                .width(58.dp)
                .height(82.dp)
                .background(
                  color = if (isSelected) MinDarkPill else MinSurface,
                  shape = RoundedCornerShape(29.dp) // Circular pill shape
                )
                .border(
                  width = 1.dp,
                  color = if (isSelected) MinPrimary else MinSurfaceVariant,
                  shape = RoundedCornerShape(29.dp)
                )
                .clickable { selectedDay = dateNum }
                .padding(vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (isSelected) MinGreenHighlight else MinTextSecondary,
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = "$dateNum",
                color = if (isSelected) Color.White else MinTextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
              )
              Text(
                text = dayName,
                color = if (isSelected) MinGreenHighlight else MinTextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
              )
            }
          }
        }
      }
    }

    // Filter Chips Row
    item {
      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        Text(
          text = "EXPLORE STATIONS",
          color = MinTextSecondary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          item {
            FilterChip(
              selected = selectedFilter == null,
              onClick = { selectedFilter = null },
              label = { Text("All (6)") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MinDarkPill,
                selectedLabelColor = Color.White,
                containerColor = MinSurface,
                labelColor = MinTextPrimary
              )
            )
          }
          item {
            FilterChip(
              selected = selectedFilter == StationType.POOL,
              onClick = { selectedFilter = StationType.POOL },
              label = { Text("Pool 🎱") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MinDarkPill,
                selectedLabelColor = Color.White,
                containerColor = MinSurface,
                labelColor = MinTextPrimary
              )
            )
          }
          item {
            FilterChip(
              selected = selectedFilter == StationType.FOOSBALL,
              onClick = { selectedFilter = StationType.FOOSBALL },
              label = { Text("Foosball ⚽") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MinDarkPill,
                selectedLabelColor = Color.White,
                containerColor = MinSurface,
                labelColor = MinTextPrimary
              )
            )
          }
          item {
            FilterChip(
              selected = selectedFilter == StationType.SNOOKER,
              onClick = { selectedFilter = StationType.SNOOKER },
              label = { Text("Snooker 🎯") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MinDarkPill,
                selectedLabelColor = Color.White,
                containerColor = MinSurface,
                labelColor = MinTextPrimary
              )
            )
          }
          item {
            FilterChip(
              selected = selectedFilter == StationType.PS5,
              onClick = { selectedFilter = StationType.PS5 },
              label = { Text("PS5 🎮") },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MinDarkPill,
                selectedLabelColor = Color.White,
                containerColor = MinSurface,
                labelColor = MinTextPrimary
              )
            )
          }
        }
      }
    }

    // 3D Minimalist Station Cards
    items(filteredStations) { station ->
      Minimalist3DStationCard(
        station = station,
        onBookClick = { onSelectStationForBooking(station) }
      )
    }
  }
}

@Composable
fun Minimalist3DStationCard(
  station: GamingStation,
  onBookClick: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 10.dp)
      .shadow(10.dp, RoundedCornerShape(22.dp)),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = MinSurface),
    border = BorderStroke(1.dp, MinSurfaceVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(170.dp)
          .clip(RoundedCornerShape(16.dp))
      ) {
        Image(
          painter = painterResource(id = station.imageRes),
          contentDescription = station.name,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)),
                startY = 90f
              )
            )
        )

        Surface(
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp),
          shape = RoundedCornerShape(8.dp),
          color = MinDarkPill
        ) {
          Text(
            text = station.badge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }

        Surface(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(12.dp),
          shape = RoundedCornerShape(8.dp),
          color = MinPrimary
        ) {
          Text(
            text = "$${station.ratePerHour.toInt()}/hr",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }

        Text(
          text = station.name,
          color = Color.White,
          fontWeight = FontWeight.Black,
          fontSize = 20.sp,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = station.description,
        color = MinTextSecondary,
        fontSize = 13.sp,
        lineHeight = 18.sp
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        station.specs.take(3).forEach { spec ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MinSurfaceVariant
          ) {
            Text(
              text = spec,
              color = MinTextPrimary,
              fontSize = 11.sp,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Button(
        onClick = onBookClick,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .shadow(4.dp, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MinDarkPill
        )
      ) {
        Icon(imageVector = Icons.Default.ElectricBolt, contentDescription = null, tint = MinGreenHighlight)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Pre-Book • Pay 50% Advance",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp
        )
      }
    }
  }
}
