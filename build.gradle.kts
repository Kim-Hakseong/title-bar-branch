import java.io.File
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.changelog")
}

dependencies {
    testImplementation("junit:junit:4.13.2")

    intellijPlatform {
        intellijIdea(providers.gradleProperty("platformVersion").getOrElse("2026.2.6"))
        bundledPlugin("Git4Idea")
        testFramework(TestFrameworkType.Platform)
    }
}

val jetbrainsTokenPath = System.getProperty("user.home") + "/.config/ops-agent/jetbrains/token"

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "262"
        }
    }

    publishing {
        token = providers.fileContents(layout.projectDirectory.file(jetbrainsTokenPath))
            .asText
            .map { it.trim() }
    }
}

tasks.named("publishPlugin") {
    val tokenPath = jetbrainsTokenPath
    doFirst {
        if (!File(tokenPath).isFile) {
            throw GradleException("token file missing: $tokenPath")
        }
    }
}

intellijPlatformTesting {
    runIde {
        register("runIdeForUiTests") {
            task {
                jvmArgumentProviders += CommandLineArgumentProvider {
                    listOf(
                        "-Drobot-server.port=8082",
                        "-Dide.mac.message.dialogs.as.sheets=false",
                        "-Djb.privacy.policy.text=<!--999.999-->",
                        "-Djb.consents.confirmation.enabled=false",
                        "-Dide.show.tips.on.startup.default.value=false",
                        "-Didea.trust.all.projects=true",
                    )
                }
                val projectPath = providers.gradleProperty("uiTestProjectPath")
                argumentProviders += CommandLineArgumentProvider {
                    projectPath.orNull?.takeIf { it.isNotBlank() }?.let { listOf(it) } ?: emptyList()
                }
            }

            plugins {
                robotServerPlugin()
            }
        }
    }
}
