package com.tokokharisma.kharismart.ui.screens.inventory.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tokokharisma.kharismart.domain.model.Category
import com.tokokharisma.kharismart.domain.model.CategoryTemplateGroup
import com.tokokharisma.kharismart.domain.model.CategoryTemplates
import com.tokokharisma.kharismart.ui.theme.BackgroundWhite
import com.tokokharisma.kharismart.ui.theme.BorderStroke as ThemeBorderStroke
import com.tokokharisma.kharismart.ui.theme.OceanBluePrimary
import com.tokokharisma.kharismart.ui.theme.SkyBlueContainer
import com.tokokharisma.kharismart.ui.theme.SkyBlueText
import com.tokokharisma.kharismart.ui.theme.StatusSafe
import com.tokokharisma.kharismart.ui.theme.SurfaceVariant
import com.tokokharisma.kharismart.ui.theme.TextPrimary
import com.tokokharisma.kharismart.ui.theme.TextSecondary
import com.tokokharisma.kharismart.ui.theme.TextTertiary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryTemplateDialog(
    existingCategories: List<Category>,
    onDismiss: () -> Unit,
    onApplyTemplate: (List<String>) -> Unit,
    groups: List<CategoryTemplateGroup> = CategoryTemplates.ALL_GROUPS
) {
    val existingNormalized = remember(existingCategories) {
        existingCategories.map { it.name.trim().lowercase() }.toSet()
    }

    var activeGroupId by remember { mutableStateOf(groups.firstOrNull()?.id ?: "") }
    val activeGroup = groups.find { it.id == activeGroupId } ?: groups.first()

    // Pre-select available categories from the default group when store has no categories yet
    var selectedNames by remember {
        val initial = if (existingCategories.isEmpty()) {
            groups.firstOrNull()?.categories
                ?.filterNot { it.trim().lowercase() in existingNormalized }
                ?.toSet()
                ?: emptySet()
        } else {
            emptySet()
        }
        mutableStateOf(initial)
    }

    val activeAvailable = remember(activeGroup, existingNormalized) {
        activeGroup.categories.filterNot { it.trim().lowercase() in existingNormalized }
    }
    val allActiveSelected = activeAvailable.isNotEmpty() && activeAvailable.all { it in selectedNames }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BackgroundWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SkyBlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = OceanBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Template Kategori Toko",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Pilih kategori siap pakai sesuai jenis toko",
                        fontSize = 11.5.sp,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Store type selector tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEach { group ->
                        val isActive = group.id == activeGroup.id
                        val groupSelectedCount = group.categories.count { it in selectedNames }
                        Surface(
                            onClick = { activeGroupId = group.id },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isActive) OceanBluePrimary else SurfaceVariant,
                            border = if (isActive) null else BorderStroke(1.dp, ThemeBorderStroke)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = group.title,
                                    fontSize = 12.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isActive) Color.White else TextPrimary,
                                    maxLines = 1
                                )
                                if (groupSelectedCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isActive) Color.White.copy(alpha = 0.25f) else OceanBluePrimary)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "$groupSelectedCount",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active group description + Select All toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeGroup.description,
                        fontSize = 11.5.sp,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (activeAvailable.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(
                            onClick = {
                                selectedNames = if (allActiveSelected) {
                                    selectedNames - activeAvailable.toSet()
                                } else {
                                    selectedNames + activeAvailable
                                }
                            }
                        ) {
                            Text(
                                text = if (allActiveSelected) "Batal Semua" else "Pilih Semua",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = OceanBluePrimary
                            )
                        }
                    }
                }

                HorizontalDivider(color = ThemeBorderStroke)

                // Scrollable chips
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        activeGroup.categories.forEach { name ->
                            val alreadyExists = name.trim().lowercase() in existingNormalized
                            val isSelected = name in selectedNames && !alreadyExists

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    alreadyExists -> SurfaceVariant.copy(alpha = 0.6f)
                                    isSelected -> SkyBlueContainer
                                    else -> BackgroundWhite
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = when {
                                        alreadyExists -> ThemeBorderStroke
                                        isSelected -> OceanBluePrimary
                                        else -> ThemeBorderStroke
                                    }
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !alreadyExists) {
                                        selectedNames = if (name in selectedNames) {
                                            selectedNames - name
                                        } else {
                                            selectedNames + name
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    when {
                                        alreadyExists -> Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Sudah ada",
                                            tint = StatusSafe.copy(alpha = 0.7f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        isSelected -> Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Dipilih",
                                            tint = OceanBluePrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = if (alreadyExists) "$name (Ada)" else name,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = when {
                                            alreadyExists -> TextTertiary
                                            isSelected -> SkyBlueText
                                            else -> TextPrimary
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (activeAvailable.isEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Semua kategori di paket ini sudah tersedia di toko Anda.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            val orderedSelected = remember(selectedNames, groups) {
                val allInOrder = groups.flatMap { it.categories }.distinctBy { it.lowercase() }
                allInOrder.filter { it in selectedNames }
            }
            Button(
                onClick = {
                    if (orderedSelected.isNotEmpty()) {
                        onApplyTemplate(orderedSelected)
                    }
                    onDismiss()
                },
                enabled = orderedSelected.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OceanBluePrimary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (orderedSelected.isEmpty()) "Tambahkan" else "Tambahkan (${orderedSelected.size})",
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
