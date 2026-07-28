package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseEntity
import com.example.data.SemesterEntity
import com.example.ui.components.AddCourseDialog
import com.example.ui.components.AddSemesterDialog
import com.example.ui.components.CgpaGaugeCard
import com.example.ui.components.CustomGradingSystemDialog
import com.example.ui.components.SemesterCard
import com.example.ui.components.SettingsDialog
import com.example.viewmodel.CgpaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: CgpaViewModel
) {
    val summary by viewModel.cgpaSummary.collectAsState()
    val semesters by viewModel.semestersWithCourses.collectAsState()
    val currentTheme by viewModel.themeMode.collectAsState()
    val customScale by viewModel.customGradeScale.collectAsState()

    // Dialog state controllers
    var showAddSemesterDialog by remember { mutableStateOf(false) }
    var editingSemester by remember { mutableStateOf<SemesterEntity?>(null) }

    var addingCourseSemesterId by remember { mutableStateOf<Int?>(null) }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showGradingSystemDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "CGPA Count",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "University GPA Calculator",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showGradingSystemDialog = true },
                        modifier = Modifier.testTag("grading_system_action")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatListNumbered,
                            contentDescription = "Grading System",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier.testTag("settings_action")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSemester = null
                    showAddSemesterDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("add_semester_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Semester")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // CGPA Gauge Hero
                CgpaGaugeCard(
                    summary = summary,
                    customScale = customScale
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Semesters Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "${semesters.size} Added",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (semesters.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Semesters Yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap the + button below to add your first semester and start calculating your CGPA.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    editingSemester = null
                                    showAddSemesterDialog = true
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add First Semester")
                            }
                        }
                    }
                }
            } else {
                items(
                    items = semesters,
                    key = { it.semester.id }
                ) { sem ->
                    SemesterCard(
                        semesterWithCourses = sem,
                        onAddCourseClick = {
                            addingCourseSemesterId = sem.semester.id
                            editingCourse = null
                        },
                        onEditSemesterClick = {
                            editingSemester = sem.semester
                            showAddSemesterDialog = true
                        },
                        onDeleteSemesterClick = {
                            viewModel.deleteSemester(sem.semester)
                        },
                        onEditCourseClick = { course ->
                            addingCourseSemesterId = sem.semester.id
                            editingCourse = course
                        },
                        onDeleteCourseClick = { course ->
                            viewModel.deleteCourse(course)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp)) // Padding for FAB
            }
        }
    }

    // Dialogs & Sheets
    if (showAddSemesterDialog) {
        AddSemesterDialog(
            initialName = editingSemester?.name ?: "",
            isEditing = editingSemester != null,
            onDismiss = { showAddSemesterDialog = false },
            onConfirm = { name ->
                if (editingSemester != null) {
                    viewModel.updateSemester(editingSemester!!.id, name)
                } else {
                    viewModel.addSemester(name)
                }
                showAddSemesterDialog = false
            }
        )
    }

    if (addingCourseSemesterId != null) {
        AddCourseDialog(
            initialCourse = editingCourse,
            activeGradeScale = customScale,
            onDismiss = {
                addingCourseSemesterId = null
                editingCourse = null
            },
            onConfirm = { code, title, credits, grade, marks ->
                val semId = addingCourseSemesterId!!
                val calculatedPt = if (marks != null) {
                    com.example.model.GradeSystem.getGradeForMarks(marks, customScale).gradePoint
                } else {
                    com.example.model.GradeSystem.getGradePointForLetter(grade, customScale)
                }
                if (editingCourse != null) {
                    viewModel.updateCourse(
                        editingCourse!!.copy(
                            code = code,
                            title = title,
                            creditHours = credits,
                            gradeLetter = grade,
                            gradePoint = calculatedPt,
                            marksObtained = marks
                        )
                    )
                } else {
                    viewModel.addCourse(semId, code, title, credits, grade, marks)
                }
                addingCourseSemesterId = null
                editingCourse = null
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentTheme = currentTheme,
            onThemeSelected = { viewModel.setThemeMode(it) },
            onOpenGradingSystem = { showGradingSystemDialog = true },
            onResetData = {
                viewModel.clearAllData()
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showGradingSystemDialog) {
        CustomGradingSystemDialog(
            currentScale = customScale,
            onDismiss = { showGradingSystemDialog = false },
            onSaveScale = { newScale ->
                viewModel.updateCustomGradeScale(newScale)
                showGradingSystemDialog = false
            }
        )
    }
}
