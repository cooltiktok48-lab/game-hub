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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Booking
import com.example.model.BookingStatus
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(
  bookings: List<Booking>,
  onCancelBooking: (String) -> Unit
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("My Pre-Bookings", color = CyberTextPrimary, fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberDarkBg)
      )
    },
    containerColor = CyberDarkBg
  ) { padding ->
    if (bookings.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = Icons.Default.EventBusy,
            contentDescription = null,
            tint = CyberTextSecondary,
            modifier = Modifier.size(64.dp)
          )
          Spacer(modifier = Modifier.height(16.dp))
          Text(text = "No active pre-bookings found", color = CyberTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
          Spacer(modifier = Modifier.height(4.dp))
          Text(text = "Book a pool table or PS5 bay from the home screen!", color = CyberTextSecondary, fontSize = 13.sp)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(padding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        items(bookings) { booking ->
          BookingCard(booking = booking, onCancel = { onCancelBooking(booking.id) })
        }
        item {
          Spacer(modifier = Modifier.height(80.dp))
        }
      }
    }
  }
}

@Composable
fun BookingCard(
  booking: Booking,
  onCancel: () -> Unit
) {
  val isCancelled = booking.status == BookingStatus.CANCELLED

  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isCancelled) CyberSurface.copy(alpha = 0.5f) else CyberSurface
    )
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
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.ConfirmationNumber,
            contentDescription = null,
            tint = if (isCancelled) CyberTextSecondary else CyberNeonPink
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = booking.bookingCode,
            color = if (isCancelled) CyberTextSecondary else CyberNeonPink,
            fontWeight = FontWeight.Black,
            fontSize = 16.sp
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = when (booking.status) {
            BookingStatus.CONFIRMED -> CyberGreen.copy(alpha = 0.2f)
            BookingStatus.COMPLETED -> CyberNeonCyan.copy(alpha = 0.2f)
            BookingStatus.CANCELLED -> CyberTextSecondary.copy(alpha = 0.2f)
          }
        ) {
          Text(
            text = booking.status.name,
            color = when (booking.status) {
              BookingStatus.CONFIRMED -> CyberGreen
              BookingStatus.COMPLETED -> CyberNeonCyan
              BookingStatus.CANCELLED -> CyberTextSecondary
            },
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = booking.stationName,
        color = CyberTextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "${booking.date} | ${booking.timeSlot}",
        color = CyberTextSecondary,
        fontSize = 13.sp
      )

      Spacer(modifier = Modifier.height(12.dp))
      Divider(color = CyberSurfaceVariant)
      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(text = "Advance Paid (50%)", color = CyberTextSecondary, fontSize = 11.sp)
          Text(text = "$${String.format("%.2f", booking.advancePaid)}", color = CyberGreen, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(text = "Balance at Cafe", color = CyberTextSecondary, fontSize = 11.sp)
          Text(text = "$${String.format("%.2f", booking.balanceDue)}", color = CyberNeonCyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      }

      if (booking.status == BookingStatus.CONFIRMED) {
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(
          onClick = onCancel,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberNeonPink)
        ) {
          Text(text = "Cancel Booking")
        }
      }
    }
  }
}
