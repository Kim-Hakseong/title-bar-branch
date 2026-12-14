package tools.testbench.titlebarbranch

object BranchTitleFormat {
    const val DEFAULT_MAX_LENGTH = 40

    fun format(branches: List<String?>, maxLength: Int = DEFAULT_MAX_LENGTH): String {
        require(maxLength >= 2) { "maxLength must be at least 2, was $maxLength" }

        val joined = branches
            .asSequence()
            .mapNotNull { entry -> entry?.trim()?.takeIf { it.isNotEmpty() } }
            .distinct()
            .joinToString(", ")

        return if (joined.length <= maxLength) {
            joined
        } else {
            joined.substring(0, maxLength - 1) + "\u2026"
        }
    }
}
