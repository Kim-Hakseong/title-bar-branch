package tools.testbench.titlebarbranch

import com.intellij.openapi.project.Project
import git4idea.repo.GitRepositoryManager

object BranchNames {
    private const val DETACHED_HEAD_LENGTH = 8

    fun of(project: Project): List<String> {
        return GitRepositoryManager.getInstance(project)
            .repositories
            .sortedBy { it.root.path }
            .mapNotNull { repository ->
                repository.currentBranchName?.takeIf { it.isNotBlank() }
                    ?: repository.currentRevision?.takeIf { it.isNotBlank() }?.take(DETACHED_HEAD_LENGTH)
            }
    }
}
