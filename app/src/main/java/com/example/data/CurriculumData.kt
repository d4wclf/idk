package com.example.data

import com.example.model.MathChapter

object CurriculumData {
    val allChapters: List<MathChapter> = CurriculumHk1Data.chapters + CurriculumHk2Data.chapters

    fun byId(chapterId: Int): MathChapter =
        allChapters.firstOrNull { it.id == chapterId } ?: allChapters.first()

    fun bySemester(semester: Int): List<MathChapter> =
        allChapters.filter { it.semester == semester }
}
