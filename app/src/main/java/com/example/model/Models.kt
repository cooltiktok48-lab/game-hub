package com.example.model

data class GamingStation(
  val id: String,
  val name: String,
  val type: StationType,
  val ratePerHour: Double,
  val description: String,
  val badge: String,
  val specs: List<String>,
  val imageRes: Int,
  var isAvailable: Boolean = true
)

enum class StationType(val displayName: String) {
  POOL("Pool Table"),
  FOOSBALL("Foosball Table"),
  SNOOKER("Snooker Table"),
  PS5("PlayStation 5")
}

data class Booking(
  val id: String,
  val stationId: String,
  val stationName: String,
  val stationType: StationType,
  val date: String,
  val timeSlot: String,
  val durationHours: Int,
  val totalAmount: Double,
  val advancePaid: Double,
  val balanceDue: Double,
  val bookingCode: String,
  val paymentMethod: String,
  val status: BookingStatus = BookingStatus.CONFIRMED,
  val timestamp: Long = System.currentTimeMillis()
)

enum class BookingStatus {
  CONFIRMED, COMPLETED, CANCELLED
}

data class FoodItem(
  val id: String,
  val name: String,
  val category: String,
  val price: Double,
  val description: String,
  val imageRes: Int
)

data class FoodOrder(
  val id: String,
  val items: Map<FoodItem, Int>,
  val total: Double,
  val status: String = "Preparing",
  val timestamp: Long = System.currentTimeMillis()
)

data class LeaderboardPlayer(
  val rank: Int,
  val name: String,
  val game: String,
  val score: String,
  val avatarEmoji: String
)
