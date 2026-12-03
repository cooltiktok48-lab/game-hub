package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.model.*
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.*

class GameGridViewModel : ViewModel() {

  private val _stations = MutableStateFlow(
    listOf(
      GamingStation(
        id = "pool_1",
        name = "Pool Table #1",
        type = StationType.POOL,
        ratePerHour = 12.0,
        description = "Tournament-grade 8-ball table with precision Simonis cloth and Viper cues.",
        badge = "Popular",
        specs = listOf("8-Foot Table", "Simonis Cloth", "Pro Viper Cues", "Overhead LED Lighting"),
        imageRes = R.drawable.pool_table_img_1796329825663
      ),
      GamingStation(
        id = "pool_2",
        name = "Pool Table #2",
        type = StationType.POOL,
        ratePerHour = 12.0,
        description = "Standard 8-ball pool table with deluxe accessories and comfortable seating.",
        badge = "Standard",
        specs = listOf("8-Foot Table", "Deluxe Felt", "Aramith Balls", "Cup Holders"),
        imageRes = R.drawable.pool_table_img_1796329825663
      ),
      GamingStation(
        id = "foosball_1",
        name = "Foosball Arena",
        type = StationType.FOOSBALL,
        ratePerHour = 10.0,
        description = "High-speed professional table football for intense 2v2 multiplayer showdowns.",
        badge = "Fast Action",
        specs = listOf("Telescopic Rods", "Counterbalanced Men", "Seamless Pitch", "Score Trackers"),
        imageRes = R.drawable.foosball_img_1796329828622
      ),
      GamingStation(
        id = "snooker_1",
        name = "Snooker Table VIP",
        type = StationType.SNOOKER,
        ratePerHour = 18.0,
        description = "Full-size 12ft championship snooker table with Strachan 681 cloth and brass lighting.",
        badge = "VIP Lounge",
        specs = listOf("12-Foot Table", "Strachan Cloth", "Match Snooker Balls", "Private VIP Corner"),
        imageRes = R.drawable.snooker_img_1796329827232
      ),
      GamingStation(
        id = "ps5_1",
        name = "PlayStation 5 Bay #1",
        type = StationType.PS5,
        ratePerHour = 15.0,
        description = "4K OLED 120Hz Gaming Monitor, DualSense Edge controllers, EA FC 26, Tekken 8.",
        badge = "4K 120Hz",
        specs = listOf("PS5 Console", "4K 55\" OLED", "DualSense Edge", "Headset Audio"),
        imageRes = R.drawable.ps5_img_1796329826349
      ),
      GamingStation(
        id = "ps5_2",
        name = "PlayStation 5 Racing Rig",
        type = StationType.PS5,
        ratePerHour = 18.0,
        description = "Full Motion Force Feedback Racing Rig with GT Gran Turismo 7 and F1 24.",
        badge = "Racing Sim",
        specs = listOf("PS5 Console", "Logitech G Pro Wheel", "Hydraulic Pedals", "Curved Ultrawide"),
        imageRes = R.drawable.ps5_img_1796329826349
      )
    )
  )
  val stations: StateFlow<List<GamingStation>> = _stations.asStateFlow()

  private val _bookings = MutableStateFlow<List<Booking>>(
    listOf(
      Booking(
        id = "b1",
        stationId = "pool_1",
        stationName = "Pool Table #1",
        stationType = StationType.POOL,
        date = "Today",
        timeSlot = "05:00 PM - 07:00 PM",
        durationHours = 2,
        totalAmount = 24.0,
        advancePaid = 12.0,
        balanceDue = 12.0,
        bookingCode = "GG-9921",
        paymentMethod = "Credit Card (UPI)"
      )
    )
  )
  val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

  private val _foodItems = MutableStateFlow(
    listOf(
      FoodItem("f1", "Gourmet Double Cheeseburger", "Burgers", 8.50, "Double smash beef patty with melted cheddar & bacon", R.drawable.cheeseburger_img_1796330417937),
      FoodItem("f2", "Crispy French Fries", "Snacks", 4.50, "Golden salted french fries in a crunchy cup", R.drawable.fries_img_1796330431936),
      FoodItem("f3", "KFC Crispy Chicken Bucket", "Combos", 14.00, "Bucket of golden crispy fried chicken tenders & drumsticks", R.drawable.kfc_chicken_img_1796330414749),
      FoodItem("f4", "Blue Rush Energy Mocktail", "Drinks", 5.00, "Refreshing energy drink with citrus and ice cubes", R.drawable.mocktail_img_1796330417396)
    )
  )
  val foodItems: StateFlow<List<FoodItem>> = _foodItems.asStateFlow()

  private val _foodOrders = MutableStateFlow<List<FoodOrder>>(emptyList())
  val foodOrders: StateFlow<List<FoodOrder>> = _foodOrders.asStateFlow()

  private val _leaderboard = MutableStateFlow(
    listOf(
      LeaderboardPlayer(1, "Viper_X", "Tekken 8", "Win Streak: 14", "👑"),
      LeaderboardPlayer(2, "CueMaster99", "Pool 8-Ball", "Clearance: 4.2s", "🎱"),
      LeaderboardPlayer(3, "SpeedRacer", "Gran Turismo 7", "Lap: 1:12.4", "🏎️"),
      LeaderboardPlayer(4, "SnookerKing", "Snooker VIP", "Break: 84 pts", "🎯"),
      LeaderboardPlayer(5, "CyberNinja", "EA FC 26", "Division 1", "⚡")
    )
  )
  val leaderboard: StateFlow<List<LeaderboardPlayer>> = _leaderboard.asStateFlow()

  private val _streakDays = MutableStateFlow(5)
  val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

  private val _activeMission = MutableStateFlow("Book a Foosball or Pool session today to keep your 5-day streak blazing! 🔥")
  val activeMission: StateFlow<String> = _activeMission.asStateFlow()

  private val _aiMessages = MutableStateFlow<List<Pair<String, Boolean>>>(
    listOf("Hey gamer! I'm GridBot 🤖 Your 5-day streak is active! Ready for a match today?" to false)
  )
  val aiMessages: StateFlow<List<Pair<String, Boolean>>> = _aiMessages.asStateFlow()

  private val _isAiLoading = MutableStateFlow(false)
  val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

  private val generativeModel by lazy {
    try {
      Firebase.ai.generativeModel("gemini-2.5-flash")
    } catch (e: Exception) {
      null
    }
  }

  fun createBooking(
    stationId: String,
    date: String,
    timeSlot: String,
    durationHours: Int,
    paymentMethod: String
  ): Booking? {
    val station = _stations.value.find { it.id == stationId } ?: return null
    val total = station.ratePerHour * durationHours
    val advance = total / 2.0
    val code = "GG-" + (1000..9999).random()

    val booking = Booking(
      id = UUID.randomUUID().toString(),
      stationId = station.id,
      stationName = station.name,
      stationType = station.type,
      date = date,
      timeSlot = timeSlot,
      durationHours = durationHours,
      totalAmount = total,
      advancePaid = advance,
      balanceDue = advance,
      bookingCode = code,
      paymentMethod = paymentMethod
    )

    _bookings.update { listOf(booking) + it }
    _streakDays.update { it + 1 }
    _activeMission.update { "Awesome! Streak increased to ${_streakDays.value} days. Keep dominating!" }
    return booking
  }

  fun cancelBooking(bookingId: String) {
    _bookings.update { list ->
      list.map { if (it.id == bookingId) it.copy(status = BookingStatus.CANCELLED) else it }
    }
  }

  fun placeFoodOrder(items: Map<FoodItem, Int>) {
    val total = items.entries.sumOf { it.key.price * it.value }
    val order = FoodOrder(
      id = "ORD-" + (100..999).random(),
      items = items,
      total = total
    )
    _foodOrders.update { listOf(order) + it }
  }

  fun askAi(prompt: String) {
    if (prompt.isBlank()) return
    _aiMessages.update { it + (prompt to true) }
    _isAiLoading.value = true

    viewModelScope.launch {
      try {
        val model = generativeModel
        if (model != null) {
          val response = model.generateContent(
            "You are GridBot, the funny, friendly, energetic cartoon AI mascot at 'Game Grid' gaming cafe. Keep answers punchy, gamer-friendly, and engaging.\nUser prompt: $prompt"
          )
          val answer = response.text ?: "GridBot is locked and loaded for your next gaming session!"
          _aiMessages.update { it + (answer to false) }
        } else {
          val fallback = getFallbackAiResponse(prompt)
          _aiMessages.update { it + (fallback to false) }
        }
      } catch (e: Exception) {
        Log.e("GameGridViewModel", "AI error", e)
        _aiMessages.update { it + ("GridBot error! Try asking about our PS5 games or Foosball tables!" to false) }
      } finally {
        _isAiLoading.value = false
      }
    }
  }

  private fun getFallbackAiResponse(prompt: String): String {
    val p = prompt.lowercase()
    return when {
      p.contains("ps5") || p.contains("game") -> "For PS5 we recommend Tekken 8 or Gran Turismo 7 on our Racing Rig! Your streak is safe with these!"
      p.contains("pool") || p.contains("snooker") || p.contains("foosball") -> "Foosball and Pool tables are prepped! Fast action is waiting for you at Game Grid."
      p.contains("food") || p.contains("snack") -> "Fuel up with our Gourmet Cheeseburger and KFC Crispy Chicken bucket delivered right to your station!"
      else -> "GridBot here! You have a ${_streakDays.value}-day gaming streak going. Book a table now to keep it blazing!"
    }
  }
}
