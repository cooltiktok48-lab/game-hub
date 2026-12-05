package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
      // Fluid Animated Floating Pill Bottom Navigation Bar inspired by reference video
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
      ) {
        Surface(
          modifier = Modifier
            .height(72.dp)
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(36.dp)),
          shape = RoundedCornerShape(36.dp),
          color = Color(0xFF1E281A) // MinDarkPill
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
          ) {
            AnimatedNavPillItem(
              icon = Icons.Default.Home,
              label = "Home",
              isSelected = currentTab == 0,
              onClick = { currentTab = 0 }
            )
            AnimatedNavPillItem(
              icon = Icons.Default.GridView,
              label = "Bookings",
              isSelected = currentTab == 1,
              onClick = { currentTab = 1 }
            )
            AnimatedNavPillItem(
              icon = Icons.Default.Restaurant,
              label = "Cafe",
              isSelected = currentTab == 2,
              onClick = { currentTab = 2 }
            )
            AnimatedNavPillItem(
              icon = Icons.Default.SmartToy,
              label = "GridBot",
              isSelected = currentTab == 3,
              onClick = { currentTab = 3 }
            )
            AnimatedNavPillItem(
              icon = Icons.Default.Leaderboard,
              label = "Habits",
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
fun AnimatedNavPillItem(
  icon: ImageVector,
  label: String,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  val backgroundColor by animateColorAsState(
    targetValue = if (isSelected) Color(0xFF5A9241) else Color.Transparent,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "bgColor"
  )

  val contentColor by animateColorAsState(
    targetValue = if (isSelected) Color.White else Color(0xFF88B06F),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "contentColor"
  )

  val widthAnim by animateDpAsState(
    targetValue = if (isSelected) 105.dp else 48.dp,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow
    ),
    label = "widthAnim"
  )

  Surface(
    modifier = Modifier
      .height(52.dp)
      .width(widthAnim)
      .clip(RoundedCornerShape(26.dp))
      .clickable(onClick = onClick),
    color = backgroundColor,
    shape = RoundedCornerShape(26.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(22.dp)
      )

      AnimatedVisibility(
        visible = isSelected,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
      ) {
        Row {
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = label,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1
          )
        }
      }
    }
  }
}
