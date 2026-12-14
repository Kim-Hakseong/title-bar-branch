plugins {
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    testImplementation(kotlin("stdlib"))
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.intellij.remoterobot:remote-robot:0.11.23")
    testImplementation("com.intellij.remoterobot:remote-fixtures:0.11.23")
}

tasks.test {
    val repoPath = providers.systemProperty("uiTestRepoPath")
    val robotUrl = providers.systemProperty("robotServerUrl")

    onlyIf { !repoPath.orNull.isNullOrBlank() }

    jvmArgumentProviders += CommandLineArgumentProvider {
        buildList {
            add("--add-opens=java.base/java.lang=ALL-UNNAMED")
            add("--add-opens=java.base/java.util=ALL-UNNAMED")
            add("--add-opens=java.base/java.time=ALL-UNNAMED")
            repoPath.orNull?.takeIf { it.isNotBlank() }?.let { add("-DuiTestRepoPath=$it") }
            robotUrl.orNull?.takeIf { it.isNotBlank() }?.let { add("-DrobotServerUrl=$it") }
        }
    }

    outputs.upToDateWhen { false }

    testLogging {
        showStandardStreams = true
        events("passed", "skipped", "failed")
    }
}
