package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Retailer

@Composable
fun StoreLogoBadge(
    retailer: Retailer,
    modifier: Modifier = Modifier,
    sizeDp: Int = 36
) {
    val brandColor = Color(retailer.brandHexColor)
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(brandColor),
        contentAlignment = Alignment.Center
    ) {
        val initials = when {
            retailer.id == "amazon" -> "a"
            retailer.id == "bestbuy" -> "BB"
            retailer.id == "walmart" -> "W"
            retailer.id == "target" -> "◎"
            retailer.id == "bhphoto" -> "B&H"
            retailer.id == "newegg" -> "NE"
            retailer.id == "ebay" -> "eB"
            else -> retailer.name.take(2).uppercase()
        }
        Text(
            text = initials,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = if (initials.length > 2) (sizeDp / 3.5).sp else (sizeDp / 2.2).sp
        )
    }
}

@Composable
fun DealBadgePill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
