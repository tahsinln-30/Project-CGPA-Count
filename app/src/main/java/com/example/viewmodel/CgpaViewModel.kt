package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CgpaRepository
import com.example.data.CourseEntity
import com.example.data.SemesterEntity
import com.example.data.SemesterWithCourses
import com.example.model.GradeItem
import com.example.model.GradeSystem
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CgpaSummary(
    val cgpa: Double = 0.0,
    val totalCredits: Double = 0.0,
    val earnedCredits: Double = 0.0,
    val totalGradePoints: Double = 0.0,
    val totalSemesters: Int = 0,
    val totalCourses: Int = 0,
    val maxScale: Double = 4.0
)

class CgpaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CgpaRepository
    private val prefs = application.getSharedPreferences("cgpa_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(getSavedThemeMode())
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _customGradeScale = MutableStateFlow(getSavedGradeScale())
    val customGradeScale: StateFlow<List<GradeItem>> = _customGradeScale.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CgpaRepository(db.semesterDao(), db.courseDao())
        
        // Seed default sample semester if database is brand new so user gets instant interactive preview
        viewModelScope.launch {
            if (prefs.getBoolean("is_first_launch", true)) {
                seedInitialData()
                prefs.edit().putBoolean("is_first_launch", false).apply()
            }
        }
    }

    val semestersWithCourses: StateFlow<List<SemesterWithCourses>> =
        combine(repository.semestersWithCourses, customGradeScale) { list, scale ->
            list.map { sem ->
                val updatedCourses = sem.courses.map { course ->
                    val dynamicGradePoint = if (course.marksObtained != null) {
                        GradeSystem.getGradeForMarks(course.marksObtained, scale).gradePoint
                    } else {
                        GradeSystem.getGradePointForLetter(course.gradeLetter, scale)
                    }
                    val dynamicGradeLetter = if (course.marksObtained != null) {
                        GradeSystem.getGradeForMarks(course.marksObtained, scale).letter
                    } else {
                        course.gradeLetter
                    }
                    course.copy(gradePoint = dynamicGradePoint, gradeLetter = dynamicGradeLetter)
                }
                sem.copy(courses = updatedCourses)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val cgpaSummary: StateFlow<CgpaSummary> =
        combine(semestersWithCourses, customGradeScale) { list, scale ->
            val totalCredits = list.sumOf { it.totalCredits }
            val earnedCredits = list.sumOf { it.earnedCredits }
            val totalGradePoints = list.sumOf { it.totalGradePoints }
            val cgpa = if (totalCredits > 0) totalGradePoints / totalCredits else 0.0
            val totalCourses = list.sumOf { it.courses.size }
            val maxScale = GradeSystem.getMaxGradePoint(scale)

            CgpaSummary(
                cgpa = cgpa,
                totalCredits = totalCredits,
                earnedCredits = earnedCredits,
                totalGradePoints = totalGradePoints,
                totalSemesters = list.size,
                totalCourses = totalCourses,
                maxScale = maxScale
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CgpaSummary()
        )

    // Active Selected Semester for Detail view or null for dashboard
    private val _selectedSemesterId = MutableStateFlow<Int?>(null)
    val selectedSemesterId: StateFlow<Int?> = _selectedSemesterId.asStateFlow()

    fun selectSemester(semesterId: Int?) {
        _selectedSemesterId.value = semesterId
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    private fun getSavedThemeMode(): AppThemeMode {
        val name = prefs.getString("theme_mode", AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        return try {
            AppThemeMode.valueOf(name)
        } catch (e: Exception) {
            AppThemeMode.SYSTEM
        }
    }

    private fun getSavedGradeScale(): List<GradeItem> {
        val json = prefs.getString("custom_grade_scale", null)
        return GradeSystem.deserializeGradeScale(json)
    }

    fun updateCustomGradeScale(newScale: List<GradeItem>) {
        if (newScale.isEmpty()) return
        _customGradeScale.value = newScale
        val json = GradeSystem.serializeGradeScale(newScale)
        prefs.edit().putString("custom_grade_scale", json).apply()

        // Sync stored courses with the new scale
        viewModelScope.launch {
            val currentSemesters = repository.semestersWithCourses
            currentSemesters.collect { semesters ->
                semesters.forEach { sem ->
                    sem.courses.forEach { course ->
                        val point = if (course.marksObtained != null) {
                            GradeSystem.getGradeForMarks(course.marksObtained, newScale).gradePoint
                        } else {
                            GradeSystem.getGradePointForLetter(course.gradeLetter, newScale)
                        }
                        val letter = if (course.marksObtained != null) {
                            GradeSystem.getGradeForMarks(course.marksObtained, newScale).letter
                        } else {
                            course.gradeLetter
                        }
                        if (course.gradePoint != point || course.gradeLetter != letter) {
                            repository.updateCourse(course.copy(gradePoint = point, gradeLetter = letter))
                        }
                    }
                }
            }
        }
    }

    // CRUD Semester
    fun addSemester(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertSemester(SemesterEntity(name = name.trim()))
        }
    }

    fun updateSemester(id: Int, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.updateSemester(SemesterEntity(id = id, name = newName.trim()))
        }
    }

    fun deleteSemester(semester: SemesterEntity) {
        viewModelScope.launch {
            repository.deleteSemester(semester)
            if (_selectedSemesterId.value == semester.id) {
                _selectedSemesterId.value = null
            }
        }
    }

    // CRUD Course
    fun addCourse(
        semesterId: Int,
        code: String,
        title: String,
        creditHours: Double,
        gradeLetter: String,
        marksObtained: Double? = null
    ) {
        val gradePoint = if (marksObtained != null) {
            GradeSystem.getGradeForMarks(marksObtained, _customGradeScale.value).gradePoint
        } else {
            GradeSystem.getGradePointForLetter(gradeLetter, _customGradeScale.value)
        }
        val course = CourseEntity(
            semesterId = semesterId,
            code = code.trim().ifEmpty { "COURSE" },
            title = title.trim().ifEmpty { "Untitled Course" },
            creditHours = creditHours,
            gradeLetter = gradeLetter,
            gradePoint = gradePoint,
            marksObtained = marksObtained
        )
        viewModelScope.launch {
            repository.insertCourse(course)
        }
    }

    fun updateCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.updateCourse(course)
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.deleteCourse(course)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _selectedSemesterId.value = null
        }
    }

    private suspend fun seedInitialData() {
        val sem1Id = repository.insertSemester(SemesterEntity(name = "Semester 1 (Fall 2024)")).toInt()
        repository.insertCourse(
            CourseEntity(
                semesterId = sem1Id,
                code = "CSE-1101",
                title = "Computer Programming I",
                creditHours = 3.0,
                gradeLetter = "A+",
                gradePoint = 4.00,
                marksObtained = 88.0
            )
        )
        repository.insertCourse(
            CourseEntity(
                semesterId = sem1Id,
                code = "MATH-1103",
                title = "Differential Calculus",
                creditHours = 3.0,
                gradeLetter = "A",
                gradePoint = 3.75,
                marksObtained = 78.0
            )
        )
        repository.insertCourse(
            CourseEntity(
                semesterId = sem1Id,
                code = "EEE-1105",
                title = "Electrical Circuits",
                creditHours = 3.0,
                gradeLetter = "A−",
                gradePoint = 3.50,
                marksObtained = 72.0
            )
        )

        val sem2Id = repository.insertSemester(SemesterEntity(name = "Semester 2 (Spring 2025)")).toInt()
        repository.insertCourse(
            CourseEntity(
                semesterId = sem2Id,
                code = "CSE-1201",
                title = "Data Structures & Algorithms",
                creditHours = 3.0,
                gradeLetter = "A+",
                gradePoint = 4.00,
                marksObtained = 85.0
            )
        )
        repository.insertCourse(
            CourseEntity(
                semesterId = sem2Id,
                code = "MATH-1203",
                title = "Linear Algebra",
                creditHours = 3.0,
                gradeLetter = "B+",
                gradePoint = 3.25,
                marksObtained = 68.0
            )
        )
    }
}
