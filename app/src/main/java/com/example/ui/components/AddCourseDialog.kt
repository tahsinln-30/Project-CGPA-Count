package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CourseEntity
import com.example.model.GradeItem
import com.example.model.GradeSystem
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCourseDialog(
    initialCourse: CourseEntity? = null,
    activeGradeScale: List<GradeItem> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (code: String, title: String, creditHours: Double, gradeLetter: String, marksObtained: Double?) -> Unit
) {
    val effectiveScale = activeGradeScale.ifEmpty { GradeSystem.standardGrades }

    var code by remember { mutableStateOf(initialCourse?.code ?: "") }
    var title by remember { mutableStateOf(initialCourse?.title ?: "") }
    var creditText by remember { mutableStateOf(initialCourse?.creditHours?.let { String.format(Locale.US, "%.1f", it) } ?: "3.0") }
    
    // Mode 0: Select Letter Grade, Mode 1: Enter Obtained Marks
    var inputMode by remember { mutableIntStateOf(if (initialCourse?.marksObtained != null) 1 else 0) }
    
    var selectedGrade by remember { mutableStateOf(initialCourse?.gradeLetter ?: (effectiveScale.firstOrNull()?.letter ?: "A+")) }
    var marksText by remember { mutableStateOf(initialCourse?.marksObtained?.let { String.format(Locale.US, "%.1f", it) } ?: "") }

    var gradeDropdownExpanded by remember { mutableStateOf(false) }

    // Calculated values when entering marks
    val calculatedGrade = remember(marksText, effectiveScale) {
        val marks = marksText.toDoubleOrNull()
        if (marks != null) GradeSystem.getGradeForMarks(marks, effectiveScale) else null
    }

    val finalGradeLetter = if (inputMode == 1 && calculatedGrade != null) {
        calculatedGrade.letter
    } else {
        selectedGrade
    }

    val finalGradePoint = GradeSystem.getGradePointForLetter(finalGradeLetter, effectiveScale)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialCourse != null) "Edit Course" else "Add New Course",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Course Code") },
                    placeholder = { Text("e.g. CSE-101") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_code_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title") },
                    placeholder = { Text("e.g. Data Structures") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = creditText,
                    onValueChange = { creditText = it },
                    label = { Text("Credit Hours") },
                    placeholder = { Text("e.g. 3.0") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_credits_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Grade Input Method",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = inputMode == 0,
                        onClick = { inputMode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) {
                        Text("Letter Grade")
                    }
                    SegmentedButton(
                        selected = inputMode == 1,
                        onClick = { inputMode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) {
                        Text("Marks (0-100)")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (inputMode == 0) {
                    // Letter Grade Dropdown using ExposedDropdownMenuBox
                    ExposedDropdownMenuBox(
                        expanded = gradeDropdownExpanded,
                        onExpandedChange = { gradeDropdownExpanded = !gradeDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = "$selectedGrade  (Point: ${String.format(Locale.US, "%.2f", finalGradePoint)})",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Letter Grade") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradeDropdownExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("grade_dropdown")
                        )

                        ExposedDropdownMenu(
                            expanded = gradeDropdownExpanded,
                            onDismissRequest = { gradeDropdownExpanded = false }
                        ) {
                            effectiveScale.forEach { gradeItem ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (gradeItem.description.isNotBlank()) "${gradeItem.letter} (${gradeItem.description})" else gradeItem.letter,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = String.format(Locale.US, "%.2f", gradeItem.gradePoint),
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedGrade = gradeItem.letter
                                        gradeDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    // Enter Obtained Marks
                    OutlinedTextField(
                        value = marksText,
                        onValueChange = { marksText = it },
                        label = { Text("Obtained Marks (out of 100)") },
                        placeholder = { Text("e.g. 85.0") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("course_marks_input")
                    )

                    if (calculatedGrade != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Auto Calculated Grade:",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${calculatedGrade.letter} (${String.format(Locale.US, "%.2f", calculatedGrade.gradePoint)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val credits = creditText.toDoubleOrNull() ?: 3.0
                    val marks = if (inputMode == 1) marksText.toDoubleOrNull() else null
                    onConfirm(code, title, credits, finalGradeLetter, marks)
                },
                enabled = creditText.toDoubleOrNull() != null && creditText.toDoubleOrNull()!! > 0,
                modifier = Modifier.testTag("confirm_course_button")
            ) {
                Text(if (initialCourse != null) "Save" else "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(20.dp)
    )
}
