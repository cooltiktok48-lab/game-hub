package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FoodItem
import com.example.model.FoodOrder
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CafeMenuScreen(
  foodItems: List<FoodItem>,
  orders: List<FoodOrder>,
  onPlaceOrder: (Map<FoodItem, Int>) -> Unit
) {
  var cart by remember { mutableStateOf(mapOf<FoodItem, Int>()) }
  var showOrderSuccess by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Game Grid Cafe & Bar", color = MinTextPrimary, fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MinLightBg)
      )
    },
    containerColor = MinLightBg,
    bottomBar = {
      if (cart.isNotEmpty()) {
        Surface(
          color = MinDarkPill,
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          shape = RoundedCornerShape(20.dp),
          shadowElevation = 12.dp
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              val total = cart.entries.sumOf { it.key.price * it.value }
              Text(text = "Cart (${cart.values.sum()} items)", color = MinGreenHighlight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Text(text = "$${String.format("%.2f", total)}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            }

            Button(
              onClick = {
                onPlaceOrder(cart)
                cart = emptyMap()
                showOrderSuccess = true
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MinPrimary)
            ) {
              Text(text = "Order to Table", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  ) { padding ->
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      modifier = Modifier
        .fillMaxSize()
        .padding(padding),
      contentPadding = PaddingValues(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (showOrderSuccess) {
        item(span = { GridItemSpan(2) }) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MinPrimary.copy(alpha = 0.2f))
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MinPrimary)
              Spacer(modifier = Modifier.width(12.dp))
              Text(text = "Snack order placed! Delivering to your station shortly.", color = MinTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
          }
        }
      }

      item(span = { GridItemSpan(2) }) {
        Text(
          text = "3D CAFE MENU & SNACKS",
          color = MinTextSecondary,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.sp,
          modifier = Modifier.padding(vertical = 4.dp)
        )
      }

      items(foodItems) { item ->
        val qty = cart[item] ?: 0
        Product3DGridCard(
          item = item,
          quantity = qty,
          onAdd = {
            cart = cart.toMutableMap().apply { put(item, qty + 1) }
          },
          onRemove = {
            if (qty > 1) {
              cart = cart.toMutableMap().apply { put(item, qty - 1) }
            } else {
              cart = cart.toMutableMap().apply { remove(item) }
            }
          }
        )
      }
    }
  }
}

@Composable
fun Product3DGridCard(
  item: FoodItem,
  quantity: Int,
  onAdd: () -> Unit,
  onRemove: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .shadow(8.dp, RoundedCornerShape(20.dp)),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MinSurface),
    border = BorderStroke(1.dp, MinSurfaceVariant)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(130.dp)
          .clip(RoundedCornerShape(14.dp))
      ) {
        Image(
          painter = painterResource(id = item.imageRes),
          contentDescription = item.name,
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop
        )

        Surface(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp),
          shape = RoundedCornerShape(8.dp),
          color = MinPrimary
        ) {
          Text(
            text = "$${String.format("%.2f", item.price)}",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = item.name,
        color = MinTextPrimary,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        maxLines = 1
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = item.description,
        color = MinTextSecondary,
        fontSize = 11.sp,
        maxLines = 2,
        lineHeight = 14.sp
      )

      Spacer(modifier = Modifier.height(10.dp))

      if (quantity == 0) {
        Button(
          onClick = onAdd,
          modifier = Modifier
            .fillMaxWidth()
            .height(38.dp),
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MinDarkPill)
        ) {
          Text(text = "+ Add to Cart", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.Remove, contentDescription = null, tint = MinTextPrimary)
          }
          Text(text = "$quantity", color = MinTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
          IconButton(onClick = onAdd, modifier = Modifier.size(32.dp)) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = MinPrimary)
          }
        }
      }
    }
  }
}
