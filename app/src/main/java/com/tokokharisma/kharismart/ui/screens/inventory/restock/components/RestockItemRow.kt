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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import com.tokokharisma.kharismart.utils.ext.RupiahAmountVisualTransformation
import com.tokokharisma.kharismart.utils.ext.toRupiah

@Composable
fun RestockItemRow(
    item: RestockPlanItem,
    onUpdateQuantity: (Int) -> Unit,
    onUpdateCostPrice: (Long) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingCost by remember { mutableStateOf(false) }
    var costInput by remember(item.costPrice) { mutableStateOf(item.costPrice.toString()) }
    var isEditingQty by remember { mutableStateOf(false) }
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

            // Stepper and Editable Unit Cost
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Quantity Stepper with Direct Tap-To-Edit Input (Kasus 2 & 5)
                if (isEditingQty) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BackgroundOffWhite)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        OutlinedTextField(
                            value = qtyInputText,
                            onValueChange = { newVal: String ->
                                val digitsOnly = newVal.filter { it.isDigit() }
                                qtyInputText = if (digitsOnly.length <= 4) digitsOnly else digitsOnly.take(4)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            ),
                            modifier = Modifier
                                .width(56.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OceanBluePrimary,
                                unfocusedBorderColor = BorderStroke,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            )
                        )
                        IconButton(
                            onClick = {
                                val parsed = qtyInputText.toIntOrNull() ?: item.quantityPlanned
                                if (parsed > 0) {
                                    SoundEffectHelper.playBeep()
                                    onUpdateQuantity(parsed)
                                }
                                isEditingQty = false
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Simpan",
                                tint = OceanBluePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = { isEditingQty = false },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Batal",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(BackgroundOffWhite)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable {
                                    SoundEffectHelper.playQuantityDecrease()
                                    if (item.quantityPlanned > 1) {
                                        onUpdateQuantity(item.quantityPlanned - 1)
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
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    qtyInputText = item.quantityPlanned.toString()
                                    isEditingQty = true
                                },
                            color = Color.Transparent
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${item.quantityPlanned} Unit",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable {
                                    SoundEffectHelper.playBeep()
                                    onUpdateQuantity(item.quantityPlanned + 1)
                                },
                            color = OceanBluePrimary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Cost Price (tap to edit with Rupiah formatting)
                if (isEditingCost) {
                    OutlinedTextField(
                        value = costInput,
                        onValueChange = { costInput = it.filter { ch -> ch.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        visualTransformation = RupiahAmountVisualTransformation(),
                        prefix = { Text("Rp ", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        modifier = Modifier.width(140.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanBluePrimary,
                            unfocusedBorderColor = BorderStroke
                        ),
                        trailingIcon = {
                            Text(
                                text = "OK",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanBluePrimary,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .clickable {
                                        val newCost = costInput.toLongOrNull() ?: item.costPrice
                                        onUpdateCostPrice(newCost)
                                        isEditingCost = false
                                    }
                            )
                        }
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isEditingCost = true },
                        color = BackgroundOffWhite
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "@ ${item.costPrice.toRupiah()}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Ubah Modal",
                                fontSize = 10.sp,
                                color = OceanBluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
