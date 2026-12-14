package tools.testbench.titlebarbranch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BranchTitleFormatTest {

    @Test
    fun defaultMaxLengthIsForty() {
        assertEquals(40, BranchTitleFormat.DEFAULT_MAX_LENGTH)
    }

    @Test
    fun emptyAndBlankInputsReturnEmptyString() {
        assertEquals("", BranchTitleFormat.format(emptyList()))
        assertEquals("", BranchTitleFormat.format(listOf(null, "", "   ", "\t\n")))
    }

    @Test
    fun trimsDropsNullsBlanksAndDeduplicatesPreservingOrder() {
        val input = listOf("  main  ", null, "feature/ui", "", "main", "   ", "feature/ui ", "bugfix/123")
        assertEquals("main, feature/ui, bugfix/123", BranchTitleFormat.format(input))
    }

    @Test
    fun doesNotTruncateAtExactMaxLength() {
        val exact = "a".repeat(BranchTitleFormat.DEFAULT_MAX_LENGTH)
        val result = BranchTitleFormat.format(listOf(exact))
        assertEquals(exact, result)
        assertEquals(BranchTitleFormat.DEFAULT_MAX_LENGTH, result.length)
    }

    @Test
    fun truncatesLongerThanMaxLengthWithEllipsis() {
        val tooLong = "a".repeat(BranchTitleFormat.DEFAULT_MAX_LENGTH) + "b"
        val result = BranchTitleFormat.format(listOf(tooLong))
        assertEquals("a".repeat(BranchTitleFormat.DEFAULT_MAX_LENGTH - 1) + "\u2026", result)
        assertEquals(BranchTitleFormat.DEFAULT_MAX_LENGTH, result.length)
    }

    @Test
    fun respectsCustomMaxLengthIncludingMinimumOfTwo() {
        assertEquals("ab", BranchTitleFormat.format(listOf("ab"), maxLength = 2))
        val truncated = BranchTitleFormat.format(listOf("abc"), maxLength = 2)
        assertEquals("a\u2026", truncated)
        assertEquals(2, truncated.length)

        val multi = BranchTitleFormat.format(listOf("main", "release/2026"), maxLength = 10)
        assertEquals("main, rel\u2026", multi)
        assertEquals(10, multi.length)
    }

    @Test
    fun throwsForMaxLengthLessThanTwo() {
        assertThrows(IllegalArgumentException::class.java) {
            BranchTitleFormat.format(listOf("main"), maxLength = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BranchTitleFormat.format(emptyList(), maxLength = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BranchTitleFormat.format(listOf("main"), maxLength = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            BranchTitleFormat.format(listOf("main"), maxLength = -5)
        }
    }
}
