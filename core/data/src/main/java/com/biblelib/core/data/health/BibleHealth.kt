package com.biblelib.core.data.health

/** Pure completeness rules, free of Android and database types. */

enum class Testament { OLD, NEW, OTHER }

data class ChapterInput(
    val id: String,
    val number: String,
    /** Verse count reported by the server, or null if the chapter was never saved. */
    val expectedVerses: Int?,
    /** Verses actually stored, or null if the chapter was never saved. */
    val foundVerses: Int?,
)

data class BookInput(val id: String, val name: String, val chapters: List<ChapterInput>)

data class ChapterIssue(
    val chapterId: String,
    val number: String,
    /** 0 when the whole chapter is absent. */
    val foundVerses: Int,
    val expectedVerses: Int,
) {
    val isAbsent: Boolean get() = foundVerses == 0
}

data class BookHealth(
    val id: String,
    val name: String,
    val testament: Testament,
    val totalChapters: Int,
    val issues: List<ChapterIssue>,
) {
    /** The book is listed but we hold no chapter list for it. */
    val hasNoChapters: Boolean get() = totalChapters == 0
    val completeChapters: Int get() = totalChapters - issues.size
    val isComplete: Boolean get() = !hasNoChapters && issues.isEmpty()
}

data class BibleHealthSummary(val done: Int, val total: Int, val checkedAt: Long) {
    val isComplete: Boolean get() = total > 0 && done == total

    /** Rounded down, so an incomplete Bible never reads as 100%. */
    val percent: Int get() = if (total == 0) 0 else (done * 100L / total).toInt()
}

data class BibleHealth(val books: List<BookHealth>, val verseTotal: Int) {
    fun summary(now: Long): BibleHealthSummary {
        // A book without a chapter list counts as one missing unit.
        val total = books.sumOf { if (it.hasNoChapters) 1 else it.totalChapters }
        val done = books.sumOf { it.completeChapters }
        return BibleHealthSummary(done, total, now)
    }

    val incompleteBooks: List<BookHealth> get() = books.filterNot { it.isComplete }
    val isComplete: Boolean get() = books.isNotEmpty() && incompleteBooks.isEmpty()
}

object BibleHealthCalculator {
    private val OLD = ("GEN EXO LEV NUM DEU JOS JDG RUT 1SA 2SA 1KI 2KI 1CH 2CH EZR NEH EST JOB PSA " +
            "PRO ECC SNG ISA JER LAM EZK DAN HOS JOL AMO OBA JON MIC NAM HAB ZEP HAG ZEC MAL")
        .split(" ").toSet()
    private val NEW = ("MAT MRK LUK JHN ACT ROM 1CO 2CO GAL EPH PHP COL 1TH 2TH 1TI 2TI TIT PHM " +
            "HEB JAS 1PE 2PE 1JN 2JN 3JN JUD REV")
        .split(" ").toSet()

    fun testamentOf(bookId: String): Testament = when (bookId.uppercase()) {
        in OLD -> Testament.OLD
        in NEW -> Testament.NEW
        else -> Testament.OTHER
    }

    /**
     * @param confirmed chapter ids that were re-fetched and found to be exactly what the
     * server publishes (e.g. a translation that omits or merges verses).
     */
    fun evaluate(books: List<BookInput>, confirmed: Set<String>): BibleHealth {
        var verses = 0
        val result = books.map { book ->
            // "intro" pages are not scripture and never count for or against a book.
            val chapters = book.chapters.filter { it.number.toIntOrNull() != null }
            val issues = chapters.mapNotNull { chapter ->
                val found = chapter.foundVerses
                val expected = chapter.expectedVerses ?: 0
                verses += found ?: 0
                val ok = found != null &&
                        (chapter.id in confirmed || (found > 0 && found >= expected))
                if (ok) null else ChapterIssue(chapter.id, chapter.number, found ?: 0, expected)
            }
            BookHealth(book.id, book.name, testamentOf(book.id), chapters.size, issues)
        }
        return BibleHealth(result, verses)
    }

    /** [1, 2, 3, 5] -> "1–3, 5" */
    fun formatRanges(numbers: List<Int>): String {
        val ranges = mutableListOf<IntRange>()
        numbers.sorted().forEach { n ->
            val last = ranges.lastOrNull()
            if (last != null && n <= last.last + 1) ranges[ranges.lastIndex] = last.first..n
            else ranges.add(n..n)
        }
        return ranges.joinToString(", ") {
            if (it.first == it.last) "${it.first}" else "${it.first}–${it.last}"
        }
    }
}
