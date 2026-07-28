package com.example.model

import org.json.JSONArray
import org.json.JSONObject

/**
 * Letter Grades, Grade Points, and Marks mapping.
 */
data class GradeItem(
    val letter: String,
    val gradePoint: Double,
    val minMarks: Double,
    val maxMarks: Double,
    val description: String
)

object GradeSystem {
    val standardGrades = listOf(
        GradeItem("A+", 4.00, 80.0, 100.0, "Outstanding"),
        GradeItem("A", 3.75, 75.0, 79.9, "Excellent"),
        GradeItem("A−", 3.50, 70.0, 74.9, "Very Good"),
        GradeItem("B+", 3.25, 65.0, 69.9, "Good"),
        GradeItem("B", 3.00, 60.0, 64.9, "Satisfactory"),
        GradeItem("B−", 2.75, 55.0, 59.9, "Above Average"),
        GradeItem("C+", 2.50, 50.0, 54.9, "Average"),
        GradeItem("C", 2.25, 45.0, 49.9, "Below Average"),
        GradeItem("D", 2.00, 40.0, 44.9, "Pass"),
        GradeItem("F", 0.00, 0.0, 39.9, "Fail")
    )

    val scale5Grades = listOf(
        GradeItem("A", 5.00, 80.0, 100.0, "Excellent"),
        GradeItem("B", 4.00, 70.0, 79.9, "Very Good"),
        GradeItem("C", 3.00, 60.0, 69.9, "Good"),
        GradeItem("D", 2.00, 50.0, 59.9, "Pass"),
        GradeItem("E", 1.00, 45.0, 49.9, "Fair"),
        GradeItem("F", 0.00, 0.0, 44.9, "Fail")
    )

    val scale10Grades = listOf(
        GradeItem("O", 10.00, 90.0, 100.0, "Outstanding"),
        GradeItem("A+", 9.00, 80.0, 89.9, "Excellent"),
        GradeItem("A", 8.00, 70.0, 79.9, "Very Good"),
        GradeItem("B+", 7.00, 60.0, 69.9, "Good"),
        GradeItem("B", 6.00, 55.0, 59.9, "Above Average"),
        GradeItem("C", 5.00, 50.0, 54.9, "Average"),
        GradeItem("P", 4.00, 40.0, 49.9, "Pass"),
        GradeItem("F", 0.00, 0.0, 39.9, "Fail")
    )

    fun getGradePointForLetter(
        letter: String,
        customScale: List<GradeItem> = standardGrades
    ): Double {
        val cleanLetter = letter.trim().replace("-", "−")
        val match = customScale.find {
            it.letter.equals(cleanLetter, ignoreCase = true) ||
            it.letter.equals(letter.trim(), ignoreCase = true)
        }
        return match?.gradePoint ?: 0.00
    }

    fun getGradeForMarks(
        marks: Double,
        customScale: List<GradeItem> = standardGrades
    ): GradeItem {
        val clamped = marks.coerceIn(0.0, 100.0)
        val sorted = customScale.sortedByDescending { it.minMarks }
        return sorted.find { clamped >= it.minMarks } ?: (sorted.lastOrNull() ?: standardGrades.last())
    }

    fun getMaxGradePoint(customScale: List<GradeItem> = standardGrades): Double {
        val maxPoint = customScale.maxOfOrNull { it.gradePoint } ?: 4.0
        return if (maxPoint > 0) maxPoint else 4.0
    }

    fun getGradingClassification(
        cgpa: Double,
        customScale: List<GradeItem> = standardGrades
    ): Pair<String, String> {
        val maxPoint = getMaxGradePoint(customScale)
        val ratio = if (maxPoint > 0) cgpa / maxPoint else 0.0
        return when {
            ratio >= 0.9375 -> "First Class Honors" to "Outstanding Performance"
            ratio >= 0.875 -> "First Class" to "Very Good Performance"
            ratio >= 0.75 -> "Second Class (Upper)" to "Good Academic Standing"
            ratio >= 0.625 -> "Second Class (Lower)" to "Satisfactory Standing"
            ratio >= 0.50 -> "Pass Division" to "Minimum Passing Requirement"
            cgpa > 0.0 -> "Academic Warning" to "Below Minimum Passing Grade"
            else -> "No Grades Recorded" to "Add courses to see your cumulative GPA"
        }
    }

    fun serializeGradeScale(scale: List<GradeItem>): String {
        val jsonArray = JSONArray()
        for (item in scale) {
            val obj = JSONObject().apply {
                put("letter", item.letter)
                put("gradePoint", item.gradePoint)
                put("minMarks", item.minMarks)
                put("maxMarks", item.maxMarks)
                put("description", item.description)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }

    fun deserializeGradeScale(jsonStr: String?): List<GradeItem> {
        if (jsonStr.isNullOrBlank()) return standardGrades
        return try {
            val array = JSONArray(jsonStr)
            val list = mutableListOf<GradeItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    GradeItem(
                        letter = obj.getString("letter"),
                        gradePoint = obj.getDouble("gradePoint"),
                        minMarks = obj.optDouble("minMarks", 0.0),
                        maxMarks = obj.optDouble("maxMarks", 100.0),
                        description = obj.optString("description", "")
                    )
                )
            }
            if (list.isEmpty()) standardGrades else list
        } catch (e: Exception) {
            standardGrades
        }
    }
}

