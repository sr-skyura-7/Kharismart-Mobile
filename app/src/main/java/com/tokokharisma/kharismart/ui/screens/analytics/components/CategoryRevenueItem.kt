package com.tokokharisma.kharismart.ui.screens.analytics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.CategoryRevenueAnalytics
import com.tokokharisma.kharismart.ui.components.rememberCategoryVisual
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.StatusWarning
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.ext.toRupiah

@Composable
fun CategoryRevenueItem(
    item: CategoryRevenueAnalytics,
    rank: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Rank Badge + Category Name + Omzet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    RankBadge(rank = rank)
                    Spacer(modifier = Modifier.width(8.dp))
                    val revCatVisual = rememberCategoryVisual(item.categoryName)
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(revCatVisual.container),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = revCatVisual.icon,
                            contentDescription = null,
                            tint = revCatVisual.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = item.categoryName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "${item.totalQuantitySold} unit terjual • ${item.transactionCount} transaksi",
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = item.totalRevenue.toRupiah(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OceanBluePrimary
                    )
                    Text(
                        text = "${String.format("%.1f", item.revenueContributionPercentage)}% dari total omzet",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar of Revenue Contribution
            LinearProgressIndicator(
                progress = (item.revenueContributionPercentage / 100f).coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (rank == 1) StatusSafe else OceanBluePrimary,
                trackColor = BorderStroke
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Gross Profit & Margin Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(BackgroundOffWhite)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = StatusSafe,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Laba Kotor: ",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = item.totalGrossProfit.toRupiah(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = StatusSafe
                    )
                }

                Surface(
                    color = if (item.profitMarginPercentage >= 20f) StatusSafe.copy(alpha = 0.15f) else SkyBlueContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Margin ${String.format("%.1f", item.profitMarginPercentage)}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.profitMarginPercentage >= 20f) StatusSafe else OceanBluePrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RankBadge(rank: Int) {
    val (bgColor, textColor, label) = when (rank) {
        1 -> Triple(Color(0xFFFFD700), Color(0xFF5A4500), "1") // Gold
        2 -> Triple(Color(0xFFC0C0C0), Color(0xFF333333), "2") // Silver
        3 -> Triple(Color(0xFFCD7F32), Color(0xFFFFFFFF), "3") // Bronze
        else -> Triple(BackgroundOffWhite, TextSecondary, rank.toString())
    }

    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
