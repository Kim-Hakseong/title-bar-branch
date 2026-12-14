package tools.testbench.titlebarbranch

import org.junit.Assert.assertEquals
import org.junit.Test

class BranchTitleRefreshListenerTest {

    @Test
    fun triggersRefreshOnlyWhenFormattedBranchChanges() {
        var currentBranch = "feature/alpha"
        var refreshes = 0

        val tracker = BranchTitleChangeTracker(
            isDisposed = { false },
            formatBranchTitle = { currentBranch },
            scheduleRefresh = { refreshes++ },
        )

        tracker.onRepositoryChanged()
        assertEquals(1, refreshes)

        // Repeated notification with unchanged formatted branch must not trigger refresh.
        tracker.onRepositoryChanged()
        assertEquals(1, refreshes)

        // Switching branch triggers a refresh.
        currentBranch = "feature/beta"
        tracker.onRepositoryChanged()
        assertEquals(2, refreshes)

        // Unchanged again -> no refresh.
        tracker.onRepositoryChanged()
        assertEquals(2, refreshes)

        // Clearing branch (e.g. repo removed) triggers a refresh.
        currentBranch = ""
        tracker.onRepositoryChanged()
        assertEquals(3, refreshes)

        // Repeated empty -> no refresh.
        tracker.onRepositoryChanged()
        assertEquals(3, refreshes)
    }

    @Test
    fun doesNotTriggerRefreshWhenProjectIsDisposed() {
        var disposed = true
        var formatCalls = 0
        var refreshes = 0

        val tracker = BranchTitleChangeTracker(
            isDisposed = { disposed },
            formatBranchTitle = {
                formatCalls++
                "main"
            },
            scheduleRefresh = { refreshes++ },
        )

        tracker.onRepositoryChanged()
        assertEquals(0, formatCalls)
        assertEquals(0, refreshes)

        disposed = false
        tracker.onRepositoryChanged()
        assertEquals(1, formatCalls)
        assertEquals(1, refreshes)

        disposed = true
        tracker.onRepositoryChanged()
        assertEquals(1, formatCalls)
        assertEquals(1, refreshes)
    }
}
