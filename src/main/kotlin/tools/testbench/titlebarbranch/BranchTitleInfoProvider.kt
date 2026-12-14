package tools.testbench.titlebarbranch

import com.intellij.openapi.Disposable
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.impl.TitleInfoProvider
import git4idea.repo.GitRepository
import git4idea.repo.GitRepositoryChangeListener

class BranchTitleInfoProvider : TitleInfoProvider {
    override val borderlessPrefix: String = " ["
    override val borderlessSuffix: String = "]"

    override fun isActive(project: Project): Boolean = getValue(project).isNotEmpty()

    override fun getValue(project: Project): String = BranchTitleFormat.format(BranchNames.of(project))

    override fun addUpdateListener(
        project: Project,
        disp: Disposable,
        value: (provider: TitleInfoProvider) -> Unit,
    ) {
        project.messageBus.connect(disp).subscribe(
            GitRepository.GIT_REPO_CHANGE,
            GitRepositoryChangeListener { value(this) },
        )
    }
}
