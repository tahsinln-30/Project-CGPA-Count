package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.GradeItem
import com.example.model.GradeSystem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomGradingSystemDialog(
    currentScale: List<GradeItem>,
    onDismiss: () -> Unit,
    onSaveScale: (List<GradeItem>) -> Unit
) {
    // Editable list of grade items
    val itemsList = remember {
        mutableStateListOf<GradeItem>().apply {
            addAll(currentScale)
        }
    }

    var selectedPreset by remember { mutableStateOf("Custom") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Custom Grading System",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Impacts CGPA & SGPA calculations app-wide",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Content area
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Preset Scales",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedPreset == "Standard 4.0",
                        onClick = {
                            selectedPreset = "Standard 4.0"
                            itemsList.clear()
                            itemsList.addAll(GradeSystem.standardGrades)
                        },
                        label = { Text("4.00 Scale", style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("preset_4_scale")
                    )
                    FilterChip(
                        selected = selectedPreset == "Scale 5.0",
                        onClick = {
                            selectedPreset = "Scale 5.0"
                            itemsList.clear()
                            itemsList.addAll(GradeSystem.scale5Grades)
                        },
                        label = { Text("5.00 Scale", style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("preset_5_scale")
                    )
                    FilterChip(
                        selected = selectedPreset == "Scale 10.0",
                        onClick = {
                            selectedPreset = "Scale 10.0"
                            itemsList.clear()
                            itemsList.addAll(GradeSystem.scale10Grades)
                        },
                        label = { Text("10.00 Scale", style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("preset_10_scale")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Grade Rows (${itemsList.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = {
                            itemsList.clear()
                            itemsList.addAll(GradeSystem.standardGrades)
                            selectedPreset = "Standard 4.0"
                        },
                        modifier = Modifier.testTag("reset_grading_scale_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset Default", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Editable Grade Item Rows
                itemsList.forEachIndexed { index, item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Letter Grade
                                OutlinedTextField(
                                    value = item.letter,
                                    onValueChange = { newLetter ->
                                        itemsList[index] = item.copy(letter = newLetter)
                                        selectedPreset = "Custom"
                                    },
                                    label = { Text("Grade", style = MaterialTheme.typography.labelSmall) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("grade_letter_input_$index")
                                )

                                // Grade Point
                                OutlinedTextField(
                                    value = if (item.gradePoint == 0.0) "0.0" else item.gradePoint.toString(),
                                    onValueChange = { newPtStr ->
                                        val pt = newPtStr.toDoubleOrNull() ?: 0.0
                                        itemsList[index] = item.copy(gradePoint = pt)
                                        selectedPreset = "Custom"
                                    },
                                    label = { Text("Points", style = MaterialTheme.typography.labelSmall) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("grade_point_input_$index")
                                )

                                // Min Marks
                                OutlinedTextField(
                                    value = if (item.minMarks == 0.0) "0.0" else item.minMarks.toString(),
                                    onValueChange = { newMinStr ->
                                        val min = newMinStr.toDoubleOrNull() ?: 0.0
                                        itemsList[index] = item.copy(minMarks = min)
                                        selectedPreset = "Custom"
                                    },
                                    label = { Text("Min %", style = MaterialTheme.typography.labelSmall) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("grade_min_marks_input_$index")
                                )

                                // Delete Row
                                IconButton(
                                    onClick = {
                                        if (itemsList.size > 1) {
                                            itemsList.removeAt(index)
                                            selectedPreset = "Custom"
                                        }
                                    },
                                    enabled = itemsList.size > 1,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Row",
                                        tint = if (itemsList.size > 1) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Description
                            OutlinedTextField(
                                value = item.description,
                                onValueChange = { newDesc ->
                                    itemsList[index] = item.copy(description = newDesc)
                                    selectedPreset = "Custom"
                                },
                                label = { Text("Description (Optional)", style = MaterialTheme.typography.labelSmall) },
                                placeholder = { Text("e.g. Excellent", style = MaterialTheme.typography.bodySmall) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val lastMin = itemsList.lastOrNull()?.minMarks ?: 0.0
                        val newMin = (lastMin - 5.0).coerceAtLeast(0.0)
                        itemsList.add(
                            GradeItem(
                                letter = "Grade ${itemsList.size + 1}",
                                gradePoint = 0.0,
                                minMarks = newMin,
                                maxMarks = 100.0,
                                description = "Custom Grade"
                            )
                        )
                        selectedPreset = "Custom"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_grade_row_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Grade Row")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons pinned safely above navigation bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val validScale = itemsList.filter { it.letter.isNotBlank() }
                            .sortedByDescending { it.gradePoint }
                        onSaveScale(validScale)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_grading_scale_button")
                ) {
                    Text("Save & Apply")
                }
            }
        }
    }
}

