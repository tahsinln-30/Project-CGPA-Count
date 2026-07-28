package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class SemesterWithCourses(
    val semester: SemesterEntity,
    val courses: List<CourseEntity>
) {
    val totalCredits: Double
        get() = courses.sumOf { it.creditHours }

    val earnedCredits: Double
        get() = courses.filter { it.gradePoint > 0.0 }.sumOf { it.creditHours }

    val totalGradePoints: Double
        get() = courses.sumOf { it.creditHours * it.gradePoint }

    val sgpa: Double
        get() = if (totalCredits > 0) totalGradePoints / totalCredits else 0.0
}

class CgpaRepository(
    private val semesterDao: SemesterDao,
    private val courseDao: CourseDao
) {
    val semestersWithCourses: Flow<List<SemesterWithCourses>> = combine(
        semesterDao.getAllSemesters(),
        courseDao.getAllCourses()
    ) { semesters, allCourses ->
        semesters.map { semester ->
            val semesterCourses = allCourses.filter { it.semesterId == semester.id }
            SemesterWithCourses(semester, semesterCourses)
        }
    }

    suspend fun insertSemester(semester: SemesterEntity): Long {
        return semesterDao.insertSemester(semester)
    }

    suspend fun updateSemester(semester: SemesterEntity) {
        semesterDao.updateSemester(semester)
    }

    suspend fun deleteSemester(semester: SemesterEntity) {
        semesterDao.deleteSemester(semester)
    }

    suspend fun insertCourse(course: CourseEntity) {
        courseDao.insertCourse(course)
    }

    suspend fun updateCourse(course: CourseEntity) {
        courseDao.updateCourse(course)
    }

    suspend fun deleteCourse(course: CourseEntity) {
        courseDao.deleteCourse(course)
    }

    suspend fun clearAllData() {
        courseDao.deleteAllCourses()
        semesterDao.deleteAllSemesters()
    }
}
