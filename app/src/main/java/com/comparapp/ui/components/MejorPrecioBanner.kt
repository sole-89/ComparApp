package com.comparapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.comparapp.ui.theme.PriceWinner
import com.comparapp.ui.theme.PriceWinnerBg

@Composable
fun MejorPrecioBanner(
    mejorEstablecimiento: String,
    precioMinimo: Double,
    ahorro: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PriceWinnerBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Mejor Precio",
                        tint = PriceWinner,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MEJOR PRECIO EN: $mejorEstablecimiento",
                        fontWeight = FontWeight.Bold,
                        color = PriceWinner,
                        fontSize = 14.sp
                    )
                }

                Text(
                    text = "$${String.format("%,.0f", precioMinimo)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = PriceWinner
                )
            }

            if (ahorro > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.8f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Savings,
                        contentDescription = "Ahorro",
                        tint = PriceWinner,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ahorras hasta $${String.format("%,.0f", ahorro)} frente a otros comercios",
                        fontWeight = FontWeight.Medium,
                        color = PriceWinner,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
