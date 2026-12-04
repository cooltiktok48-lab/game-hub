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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Booking
import com.example.model.GamingStation
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
  station: GamingStation,
  onConfirmBooking: (date: String, slot: String, duration: Int, payment: String) -> Booking?,
  onBookingSuccess: (Booking) -> Unit,
  onBack: () -> Unit
) {
  val scope = rememberCoroutineScope()
  val dates = listOf("Today (Dec 3)", "Tomorrow (Dec 4)", "Friday (Dec 5)", "Saturday (Dec 6)")
  val timeSlots = listOf(
    "02:00 PM - 04:00 PM",
    "04:00 PM - 06:00 PM",
    "06:00 PM - 08:00 PM",
    "08:00 PM - 10:00 PM",
    "10:00 PM - 12:00 AM"
  )
  val durations = listOf(1, 2, 3, 4)

  var selectedDate by remember { mutableStateOf(dates[0]) }
  var selectedSlot by remember { mutableStateOf(timeSlots[1]) }
  var selectedDuration by remember { mutableStateOf(2) }

  var showGpayQrModal by remember { mutableStateOf(false) }
  var isVerifyingPayment by remember { mutableStateOf(false) }
  var createdBooking by remember { mutableStateOf<Booking?>(null) }

  val totalAmount = station.ratePerHour * selectedDuration
  val advanceAmount = totalAmount / 2.0

  if (createdBooking != null) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(MinLightBg)
        .padding(24.dp),
      contentAlignment = Alignment.Center
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(24.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MinSurface),
        border = BorderStroke(1.dp, MinPrimary)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .background(MinPrimary.copy(alpha = 0.15f), RoundedCornerShape(36.dp))
              .border(2.dp, MinPrimary, RoundedCornerShape(36.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MinPrimary, modifier = Modifier.size(40.dp))
          }

          Spacer(modifier = Modifier.height(18.dp))
          Text(text = "UPI PAYMENT VERIFIED!", color = MinTextPrimary, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 1.sp)
          Spacer(modifier = Modifier.height(4.dp))
          Text(text = "50% Advance Received • Table Booked!", color = MinPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)

          Spacer(modifier = Modifier.height(20.dp))

          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MinSurfaceVariant)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              BookingDetailRow(label = "Booking Pass ID", value = createdBooking!!.bookingCode)
              BookingDetailRow(label = "Station", value = createdBooking!!.stationName)
              BookingDetailRow(label = "Date & Slot", value = "${createdBooking!!.date}\n${createdBooking!!.timeSlot}")
              BookingDetailRow(label = "Advance Paid (UPI)", value = "$${String.format("%.2f", createdBooking!!.advancePaid)}")
              BookingDetailRow(label = "Balance Due at Cafe", value = "$${String.format("%.2f", createdBooking!!.balanceDue)}")
            }
          }

          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "Show this pass at Game Grid counter upon arrival.",
            color = MinTextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(24.dp))

          Button(
            onClick = { onBookingSuccess(createdBooking!!) },
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .shadow(8.dp, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MinDarkPill)
          ) {
            Text(text = "View My Bookings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
          }
        }
      }
    }
    return
  }

  // GPay QR Code Payment Dialog Modal
  if (showGpayQrModal) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.6f))
        .padding(20.dp),
      contentAlignment = Alignment.Center
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(24.dp, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MinSurface)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(text = "Scan GPay QR to Pay Advance", color = MinTextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
          Spacer(modifier = Modifier.height(4.dp))
          Text(text = "UPI ID: virumgamiya-3@oksbi", color = MinPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)

          Spacer(modifier = Modifier.height(16.dp))

          // GPay QR Code Image uploaded by user
          Box(
            modifier = Modifier
              .size(240.dp)
              .clip(RoundedCornerShape(16.dp))
              .border(2.dp, MinPrimary, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(id = R.drawable.gpay_qr),
              contentDescription = "Dinesh Virumgamiya GPay QR",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Fit
            )
          }

          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = "Amount Due: $${String.format("%.2f", advanceAmount)} (or test ₹1)",
            color = MinTextSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
          )

          Spacer(modifier = Modifier.height(20.dp))

          if (isVerifyingPayment) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MinPrimary, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(10.dp))
              Text(text = "Verifying GPay Transaction...", color = MinTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
          } else {
            Button(
              onClick = {
                isVerifyingPayment = true
                scope.launch {
                  delay(2500) // Verification simulation
                  isVerifyingPayment = false
                  showGpayQrModal = false
                  val b = onConfirmBooking(selectedDate, selectedSlot, selectedDuration, "Google Pay (virumgamiya-3@oksbi)")
                  if (b != null) {
                    createdBooking = b
                  }
                }
              },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MinPrimary)
            ) {
              Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text(text = "I Have Paid • Verify & Book", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = { showGpayQrModal = false }) {
              Text(text = "Cancel", color = MinTextSecondary)
            }
          }
        }
      }
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Pre-Book & GPay Advance", color = MinTextPrimary, fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = MinTextPrimary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MinLightBg)
      )
    },
    containerColor = MinLightBg,
    bottomBar = {
      Surface(
        color = MinSurface,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 16.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(text = "50% ADVANCE DUE NOW", color = MinTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
              text = "$${String.format("%.2f", advanceAmount)}",
              color = MinPrimary,
              fontWeight = FontWeight.Black,
              fontSize = 26.sp
            )
            Text(text = "Total: $${totalAmount.toInt()} (${selectedDuration} hrs)", color = MinTextSecondary, fontSize = 11.sp)
          }

          Button(
            onClick = {
              // Open GPay QR code payment modal
              showGpayQrModal = true
            },
            modifier = Modifier
              .height(52.dp)
              .width(180.dp)
              .shadow(8.dp, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MinDarkPill)
          ) {
            Icon(imageVector = Icons.Default.QrCode, contentDescription = null, tint = MinGreenHighlight)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "Pay via GPay", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
          }
        }
      }
    }
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(20.dp)
    ) {
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(18.dp)),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MinSurface),
          border = BorderStroke(1.dp, MinSurfaceVariant)
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text(text = station.name, color = MinTextPrimary, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = station.description, color = MinTextSecondary, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(text = "Hourly Rate", color = MinTextSecondary, fontSize = 13.sp)
              Text(text = "$${station.ratePerHour.toInt()} / hour", color = MinPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }

      item {
        Text(text = "SELECT DATE", color = MinTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(dates) { date ->
            val isSelected = date == selectedDate
            Surface(
              modifier = Modifier.clickable { selectedDate = date },
              shape = RoundedCornerShape(12.dp),
              color = if (isSelected) MinDarkPill else MinSurface,
              border = if (isSelected) null else BorderStroke(1.dp, MinSurfaceVariant)
            ) {
              Text(
                text = date,
                color = if (isSelected) Color.White else MinTextPrimary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }

      item {
        Text(text = "DURATION (HOURS)", color = MinTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          durations.forEach { hours ->
            val isSelected = hours == selectedDuration
            Surface(
              modifier = Modifier
                .weight(1f)
                .clickable { selectedDuration = hours },
              shape = RoundedCornerShape(12.dp),
              color = if (isSelected) MinPrimary else MinSurface,
              border = if (isSelected) null else BorderStroke(1.dp, MinSurfaceVariant)
            ) {
              Column(
                modifier = Modifier.padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "$hours Hr${if (hours > 1) "s" else ""}",
                  color = if (isSelected) Color.White else MinTextPrimary,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }

      item {
        Text(text = "SELECT TIME SLOT", color = MinTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(10.dp))
      }

      items(timeSlots) { slot ->
        val isSelected = slot == selectedSlot
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { selectedSlot = slot },
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MinSurfaceVariant else MinSurface
          ),
          border = if (isSelected) BorderStroke(1.dp, MinPrimary) else BorderStroke(1.dp, MinSurfaceVariant)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = if (isSelected) MinPrimary else MinTextSecondary
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(
                text = slot,
                color = MinTextPrimary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 15.sp
              )
            }
            if (isSelected) {
              Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MinPrimary)
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(100.dp))
      }
    }
  }
}

@Composable
fun BookingDetailRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(text = label, color = MinTextSecondary, fontSize = 13.sp)
    Text(text = value, color = MinTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.End)
  }
}
