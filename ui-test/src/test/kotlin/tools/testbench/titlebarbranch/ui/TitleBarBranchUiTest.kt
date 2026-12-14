package tools.testbench.titlebarbranch.ui

import com.intellij.remoterobot.RemoteRobot
import com.intellij.remoterobot.fixtures.CommonContainerFixture
import com.intellij.remoterobot.search.locators.byXpath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.Duration
import java.util.concurrent.TimeUnit

class TitleBarBranchUiTest {

    @Test
    fun windowTitleShowsCurrentBranchAndUpdatesOnCheckout() {
        val repoPath = System.getProperty("uiTestRepoPath")?.trim().orEmpty()
        assertTrue("System property uiTestRepoPath must be set", repoPath.isNotEmpty())
        val repoDir = File(repoPath)
        assertTrue("Temp git repo directory must exist: $repoPath", repoDir.isDirectory)

        val robotUrl = System.getProperty("robotServerUrl")?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "http://127.0.0.1:8082"

        val remoteRobot = RemoteRobot(robotUrl)

        val ideFrame = waitForIdeFrame(remoteRobot, Duration.ofMinutes(3))

        val title1 = waitForTitleContaining(
            ideFrame = ideFrame,
            repoDir = repoDir,
            expectedSubstring = "feature/alpha",
            timeout = Duration.ofSeconds(120),
            refreshPeriodically = true,
        )
        assertTrue(
            "Expected initial IDE frame title to contain 'feature/alpha', was: '$title1'",
            title1.contains("feature/alpha"),
        )

        runGitCheckoutNewBranch(repoDir, "feature/beta")
        triggerVfsRefresh(ideFrame, repoDir)

        val title2 = waitForTitleContaining(
            ideFrame = ideFrame,
            repoDir = repoDir,
            expectedSubstring = "feature/beta",
            timeout = Duration.ofSeconds(60),
            refreshPeriodically = true,
        )
        assertTrue(
            "Expected updated IDE frame title to contain 'feature/beta', was: '$title2'",
            title2.contains("feature/beta"),
        )

        println("TITLE1=$title1")
        println("TITLE2=$title2")
    }

    private fun waitForIdeFrame(
        remoteRobot: RemoteRobot,
        timeout: Duration,
    ): CommonContainerFixture {
        val deadline = System.nanoTime() + timeout.toNanos()
        var lastError: Throwable? = null
        while (System.nanoTime() < deadline) {
            try {
                return remoteRobot.find(
                    CommonContainerFixture::class.java,
                    byXpath("//div[@class='IdeFrameImpl']"),
                    Duration.ofSeconds(5),
                )
            } catch (t: Throwable) {
                lastError = t
                Thread.sleep(2000)
            }
        }
        throw AssertionError(
            "Timed out after ${timeout.seconds}s waiting for IdeFrameImpl via Remote Robot",
            lastError,
        )
    }

    private fun waitForTitleContaining(
        ideFrame: CommonContainerFixture,
        repoDir: File,
        expectedSubstring: String,
        timeout: Duration,
        refreshPeriodically: Boolean,
    ): String {
        val deadline = System.nanoTime() + timeout.toNanos()
        var lastTitle = ""
        var lastError: Throwable? = null
        var attempt = 0
        while (System.nanoTime() < deadline) {
            try {
                lastTitle = ideFrame.callJs("component.getTitle()", true)
                if (lastTitle.contains(expectedSubstring)) {
                    return lastTitle
                }
                if (refreshPeriodically && attempt > 0 && attempt % 5 == 0) {
                    triggerVfsRefresh(ideFrame, repoDir)
                }
            } catch (t: Throwable) {
                lastError = t
            }
            attempt++
            Thread.sleep(1000)
        }
        throw AssertionError(
            "Timed out after ${timeout.seconds}s waiting for frame title to contain '$expectedSubstring'. " +
                "Last observed title: '$lastTitle'",
            lastError,
        )
    }

    private fun triggerVfsRefresh(ideFrame: CommonContainerFixture, repoDir: File) {
        val gitDirPath = File(repoDir, ".git").absolutePath
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
        val script = """
            var vfm = Packages.com.intellij.openapi.vfs.VirtualFileManager.getInstance();
            vfm.refreshWithoutFileWatcher(true);
            var lfs = Packages.com.intellij.openapi.vfs.LocalFileSystem.getInstance();
            var gitDir = lfs.refreshAndFindFileByIoFile(new java.io.File("$gitDirPath"));
            if (gitDir != null) {
                gitDir.markDirtyRecursively();
                gitDir.refresh(true, true);
            }
        """.trimIndent()
        try {
            ideFrame.runJs(script, true)
        } catch (t: Throwable) {
            System.err.println("VFS refresh JS warning: ${t.message}")
        }
    }

    private fun runGitCheckoutNewBranch(repoDir: File, branchName: String) {
        val process = ProcessBuilder("git", "-C", repoDir.absolutePath, "checkout", "-q", "-b", branchName)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        val finished = process.waitFor(30, TimeUnit.SECONDS)
        assertTrue("git checkout timed out", finished)
        assertEquals(
            "git checkout -q -b $branchName failed (output: $output)",
            0,
            process.exitValue(),
        )
    }
}
