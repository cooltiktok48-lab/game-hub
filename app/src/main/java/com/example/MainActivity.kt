package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Booking
import com.example.model.GamingStation
import com.example.ui.screens.*
import com.example.ui.theme.GameGridTheme
import com.example.viewmodel.GameGridViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      GameGridTheme {
        GameGridApp()
      }
    }
  }
}

@Composable
fun GameGridApp() {
  val viewModel: GameGridViewModel = viewModel()
  val stations by viewModel.stations.collectAsState()
  val bookings by viewModel.bookings.collectAsState()
  val foodItems by viewModel.foodItems.collectAsState()
  val foodOrders by viewModel.foodOrders.collectAsState()
  val leaderboard by viewModel.leaderboard.collectAsState()
  val aiMessages by viewModel.aiMessages.collectAsState()
  val isAiLoading by viewModel.isAiLoading.collectAsState()
  val streakDays by viewModel.streakDays.collectAsState()
  val activeMission by viewModel.activeMission.collectAsState()

  var currentTab by remember { mutableStateOf(0) } // 0: Home, 1: Bookings, 2: Cafe, 3: AI, 4: Info
  var bookingStationTarget by remember { mutableStateOf<GamingStation?>(null) }

  if (bookingStationTarget != null) {
    BookingScreen(
      station = bookingStationTarget!!,
      onConfirmBooking = { date, slot, duration, payment ->
        viewModel.createBooking(bookingStationTarget!!.id, date, slot, duration, payment)
      },
      onBookingSuccess = { _ ->
        bookingStationTarget = null
        currentTab = 1
      },
      onBack = {
        bookingStationTarget = null
      }
    )
    return
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      // Floating pill bottom navigation bar inspired by reference image b543d0ed
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
      ) {
        Surface(
          modifier = Modifier
            .height(68.dp)
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(34.dp)),
          shape = RoundedCornerShape(34.dp),
          color = Color(0xFF1E281A)
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
          ) {
            FloatingNavButton(
              icon = Icons.Default.Home,
              isSelected = currentTab == 0,
              onClick = { currentTab = 0 }
            )
            FloatingNavButton(
              icon = Icons.Default.GridView,
              isSelected = currentTab == 1,
              onClick = { currentTab = 1 }
            )
            FloatingNavButton(
              icon = Icons.Default.Restaurant,
              isSelected = currentTab == 2,
              onClick = { currentTab = 2 }
            )
            FloatingNavButton(
              icon = Icons.Default.SmartToy,
              isSelected = currentTab == 3,
              onClick = { currentTab = 3 }
            )
            FloatingNavButton(
              icon = Icons.Default.Leaderboard,
              isSelected = currentTab == 4,
              onClick = { currentTab = 4 }
            )
          }
        }
      }
    }
  ) { innerPadding ->
    Box(modifier = Modifier.padding(innerPadding)) {
      when (currentTab) {
        0 -> HomeScreen(
          stations = stations,
          streakDays = streakDays,
          activeMission = activeMission,
          onSelectStationForBooking = { station ->
            bookingStationTarget = station
          },
          onNavigateToAi = {
            currentTab = 3
          }
        )
        1 -> MyBookingsScreen(
          bookings = bookings,
          onCancelBooking = { id ->
            viewModel.cancelBooking(id)
          }
        )
        2 -> CafeMenuScreen(
          foodItems = foodItems,
          orders = foodOrders,
          onPlaceOrder = { items ->
            viewModel.placeFoodOrder(items)
          }
        )
        3 -> AiCompanionScreen(
          streakDays = streakDays,
          messages = aiMessages,
          isLoading = isAiLoading,
          onSendMessage = { prompt ->
            viewModel.askAi(prompt)
          }
        )
        4 -> ProfileScreen(
          streakDays = streakDays,
          leaderboard = leaderboard
        )
      }
    }
  }
}

@Composable
fun FloatingNavButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  Box(
    modifier = Modifier
      .size(52.dp)
      .clip(CircleShape)
      .background(if (isSelected) Color(0xFF5A9241) else Color.Transparent)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (isSelected) Color.White else Color(0xFF88B06F),
      modifier = Modifier.size(24.dp)
    )
  }
}
