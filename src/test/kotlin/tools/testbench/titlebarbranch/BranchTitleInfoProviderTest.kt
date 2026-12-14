package tools.testbench.titlebarbranch

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.impl.TitleInfoProvider
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import git4idea.repo.GitRepository
import java.lang.reflect.Proxy
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import javax.xml.parsers.DocumentBuilderFactory

class BranchTitleInfoProviderTest : BasePlatformTestCase() {

    fun testBorderlessAffixes() {
        val provider = BranchTitleInfoProvider()
        assertEquals(" [", provider.borderlessPrefix)
        assertEquals("]", provider.borderlessSuffix)
    }

    fun testInactiveWhenProjectHasNoGitRepositories() {
        val provider = BranchTitleInfoProvider()
        assertTrue(BranchNames.of(project).isEmpty())
        assertEquals("", provider.getValue(project))
        assertFalse(provider.isActive(project))
    }

    fun testProviderRegisteredAsExtension() {
        val ep = ExtensionPointName.create<TitleInfoProvider>("com.intellij.titleInfoProvider")
        assertTrue(ep.extensionList.any { it is BranchTitleInfoProvider })
    }

    fun testUpdateListenerReceivesGitRepoChangeAndStopsAfterDispose() {
        val provider = BranchTitleInfoProvider()
        val listenerDisposable = Disposer.newDisposable(testRootDisposable, "branch-title-listener-test")
        val notifications = mutableListOf<TitleInfoProvider>()

        provider.addUpdateListener(project, listenerDisposable) { notifiedProvider ->
            notifications.add(notifiedProvider)
        }

        val stubRepository = createStubRepository()

        project.messageBus.syncPublisher(GitRepository.GIT_REPO_CHANGE).repositoryChanged(stubRepository)
        assertEquals(1, notifications.size)
        assertSame(provider, notifications.single())

        Disposer.dispose(listenerDisposable)

        project.messageBus.syncPublisher(GitRepository.GIT_REPO_CHANGE).repositoryChanged(stubRepository)
        assertEquals(1, notifications.size)
    }

    fun testRefreshListenerDispatchesTitleConfigurationChangedOnEdt() {
        val listener = BranchTitleRefreshListener(project)
        val stubRepository = createStubRepository()
        val eventCount = AtomicInteger(0)
        val receivedOnEdt = AtomicBoolean(false)

        val connection = ApplicationManager.getApplication().messageBus.connect(testRootDisposable)
        connection.subscribe(
            TitleInfoProvider.TOPIC,
            object : TitleInfoProvider.TitleInfoProviderListener {
                override fun configurationChanged() {
                    receivedOnEdt.set(ApplicationManager.getApplication().isDispatchThread)
                    eventCount.incrementAndGet()
                }
            },
        )

        // Simulate Git4Idea firing GIT_REPO_CHANGE from a pooled background thread.
        ApplicationManager.getApplication().executeOnPooledThread {
            listener.repositoryChanged(stubRepository)
        }.get(10, TimeUnit.SECONDS)

        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()

        assertEquals(1, eventCount.get())
        assertTrue("Expected TitleInfoProvider.fireConfigurationChanged() to run on EDT", receivedOnEdt.get())

        // Second event with unchanged formatted branch ("") should not trigger another refresh.
        ApplicationManager.getApplication().executeOnPooledThread {
            listener.repositoryChanged(stubRepository)
        }.get(10, TimeUnit.SECONDS)

        PlatformTestUtil.dispatchAllInvocationEventsInIdeEventQueue()

        assertEquals(1, eventCount.get())
    }

    fun testProjectListenerRegisteredInPluginXml() {
        val pluginXmlStream = javaClass.classLoader.getResourceAsStream("META-INF/plugin.xml")
        assertNotNull("META-INF/plugin.xml should be on the test classpath", pluginXmlStream)
        val doc = pluginXmlStream!!.use {
            DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it)
        }
        val listeners = doc.getElementsByTagName("listener")
        var found = false
        for (i in 0 until listeners.length) {
            val attrs = listeners.item(i).attributes
            val clazz = attrs?.getNamedItem("class")?.nodeValue
            val topic = attrs?.getNamedItem("topic")?.nodeValue
            if (clazz == BranchTitleRefreshListener::class.java.name &&
                topic == "git4idea.repo.GitRepositoryChangeListener"
            ) {
                found = true
                break
            }
        }
        assertTrue("Expected BranchTitleRefreshListener registered for GitRepositoryChangeListener in plugin.xml", found)
    }

    private fun createStubRepository(): GitRepository {
        return Proxy.newProxyInstance(
            GitRepository::class.java.classLoader,
            arrayOf(GitRepository::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "toString" -> "StubGitRepository"
                "hashCode" -> 0
                "equals" -> false
                else -> null
            }
        } as GitRepository
    }
}
