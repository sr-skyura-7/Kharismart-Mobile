package com.tokokharisma.kharismart.ui.screens.inventory.restock.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.RestockPlanItem
import com.tokokharisma.kharismart.ui.components.StockStatusPill
import com.tokokharisma.kharismart.ui.theme.BackgroundOffWhite
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusDanger
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.utils.audio.SoundEffectHelper
import com.tokokharisma.kharismart.utils.ext.toRupiah

@Composable
fun RestockItemRow(
    item: RestockPlanItem,
    onUpdateQuantity: (Int) -> Unit,
    onUpdateCostPrice: (Long) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var isCostFocused by remember { mutableStateOf(false) }
    var costInput by remember(item.costPrice) { mutableStateOf(item.costPrice.toString()) }
    var qtyInputText by remember(item.quantityPlanned) { mutableStateOf(item.quantityPlanned.toString()) }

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
            // Product Name and Category Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.productName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = SkyBlueContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = item.categoryName,
                                fontSize = 11.sp,
                                color = SkyBlueText,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (item.barcode != null) {
                            Text(
                                text = item.barcode,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        SoundEffectHelper.playCartRemove()
                        onDelete()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = StatusDanger,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Current Stock info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Stok saat ini: ${item.currentStock} (Min: ${item.minStock})",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    StockStatusPill(stock = item.currentStock, minStock = item.minStock)
                }

                Text(
                    text = "Subtotal: ${item.subtotal.toRupiah()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OceanBluePrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Kontrol Kuantitas & Input Nominal Statis (Tanpa Layout Shifting)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Quantity Stepper Terintegrasi (Statis Tanpa Layout Shift)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(BackgroundOffWhite)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable {
                                SoundEffectHelper.playQuantityDecrease()
                                if (item.quantityPlanned > 1) {
                                    val nextQty = item.quantityPlanned - 1
                                    onUpdateQuantity(nextQty)
                                    qtyInputText = nextQty.toString()
                                } else {
                                    onDelete()
                                }
                            },
                        color = BackgroundWhite
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Kurang",
                                tint = TextPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = qtyInputText,
                        onValueChange = { newVal ->
                            val digitsOnly = newVal.filter { it.isDigit() }
                            qtyInputText = if (digitsOnly.length <= 4) digitsOnly else digitsOnly.take(4)
                            val parsed = qtyInputText.toIntOrNull()
                            if (parsed != null && parsed > 0) {
                                onUpdateQuantity(parsed)
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                val parsed = qtyInputText.toIntOrNull() ?: item.quantityPlanned
                                if (parsed > 0) onUpdateQuantity(parsed)
                            }
                        ),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = TextPrimary
                        ),
                        modifier = Modifier
                            .width(50.dp)
                            .onFocusChanged { focusState ->
                                if (!focusState.isFocused) {
                                    val parsed = qtyInputText.toIntOrNull() ?: item.quantityPlanned
                                    if (parsed > 0) onUpdateQuantity(parsed)
                                }
                            },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanBluePrimary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    Surface(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable {
                                SoundEffectHelper.playBeep()
                                val nextQty = item.quantityPlanned + 1
                                onUpdateQuantity(nextQty)
                                qtyInputText = nextQty.toString()
                            },
                        color = OceanBluePrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Tambah",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                // Kolom Input Nominal / Harga Modal (Layout Statis Anti-Shifting, Cukup Kursor & Angka Saja)
                OutlinedTextField(
                    value = costInput,
                    onValueChange = { newVal ->
                        val digits = newVal.filter { it.isDigit() }
                        costInput = if (digits.length <= 10) digits else digits.take(10)
                        val parsed = costInput.toLongOrNull()
                        if (parsed != null && parsed >= 0) {
                            onUpdateCostPrice(parsed)
                        }
                    },
                    label = {
                        Text(
                            text = "Modal/Unit",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isCostFocused) OceanBluePrimary else TextSecondary
                        )
                    },
                    prefix = {
                        Text(
                            text = "Rp ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCostFocused) OceanBluePrimary else TextSecondary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            val parsed = costInput.toLongOrNull() ?: item.costPrice
                            onUpdateCostPrice(parsed)
                        }
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .width(138.dp)
                        .onFocusChanged { focusState ->
                            isCostFocused = focusState.isFocused
                            if (!focusState.isFocused) {
                                val parsed = costInput.toLongOrNull() ?: item.costPrice
                                onUpdateCostPrice(parsed)
                            }
                        },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OceanBluePrimary,
                        unfocusedBorderColor = BorderStroke,
                        focusedContainerColor = BackgroundOffWhite,
                        unfocusedContainerColor = BackgroundOffWhite,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }
    }
}
