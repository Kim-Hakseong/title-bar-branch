package tools.testbench.titlebarbranch

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.impl.TitleInfoProvider
import git4idea.repo.GitRepository
import git4idea.repo.GitRepositoryChangeListener
import java.util.concurrent.atomic.AtomicReference

internal class BranchTitleChangeTracker(
    private val isDisposed: () -> Boolean,
    private val formatBranchTitle: () -> String,
    private val scheduleRefresh: () -> Unit,
) {
    private val lastFormattedTitle = AtomicReference<String?>(null)

    fun onRepositoryChanged() {
        if (isDisposed()) return
        val current = formatBranchTitle()
        val previous = lastFormattedTitle.getAndSet(current)
        if (previous != current) {
            scheduleRefresh()
        }
    }
}

internal class BranchTitleRefreshListener(
    private val project: Project,
) : GitRepositoryChangeListener {

    private val tracker = BranchTitleChangeTracker(
        isDisposed = { project.isDisposed },
        formatBranchTitle = { BranchTitleFormat.format(BranchNames.of(project)) },
        scheduleRefresh = {
            ApplicationManager.getApplication().invokeLater(
                {
                    if (!project.isDisposed) {
                        TitleInfoProvider.fireConfigurationChanged()
                    }
                },
                ModalityState.any(),
                project.disposed,
            )
        },
    )

    override fun repositoryChanged(repository: GitRepository) {
        tracker.onRepositoryChanged()
    }
}
