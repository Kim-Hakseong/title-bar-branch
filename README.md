# Title Bar Branch

A lightweight JetBrains IDE plugin (`tools.testbench.titlebarbranch`) by [testbench.tools](https://testbench.tools) that shows the current Git branch of the open project in the IDE window title bar and updates it automatically when the branch changes.

## What It Does

- Registers a `TitleInfoProvider` extension that formats the open project's Git branch names as ` [<branches>]` in the IDE frame title.
- Supports multi-repository projects by sorting repositories by `root.path` ascending, deduplicating branch names while preserving first-occurrence order, and joining them with `", "`.
- Falls back to the first 8 characters of `currentRevision` when a repository is in a detached `HEAD` state, and skips repositories that have neither a branch name nor a revision.
- Truncates formatted labels longer than 40 characters to 39 characters plus `…` (`U+2026`).
- Subscribes to `GitRepository.GIT_REPO_CHANGE` on the project message bus (tied to the provided `Disposable`) so the window title updates automatically without leaking listeners.
- Zero configuration required.

## Requirements

- JDK 21
- JetBrains IDE 2026.2+ (build `262+`) with the bundled `Git4Idea` plugin

## Build

```bash
./gradlew --no-daemon buildPlugin
```

The plugin distribution archive is generated in `build/distributions/`.

To run the JetBrains Plugin Verifier against the default recommended IDE builds:

```bash
./gradlew --no-daemon verifyPlugin
```

## Test

Run unit and platform tests against IntelliJ IDEA 2026.2.6 (default):

```bash
./gradlew --no-daemon test -PplatformVersion=2026.2.6
```

Run tests against another platform version (or EAP build number, such as `263.9005.22` for 2026.3.2 Preview):

```bash
./gradlew --no-daemon test -PplatformVersion=263.9005.22
```

## Acknowledgements

- Prior art: [Branch in Window Title](https://github.com/wisetime-io/intellij-branch-in-window-title) by `wisetime-io` (Apache-2.0), an earlier JetBrains plugin with a similar purpose; all code, icon, and documentation in this repository were written independently from scratch.
- Project scaffold based on the [JetBrains IntelliJ Platform Plugin Template](https://github.com/JetBrains/intellij-platform-plugin-template) (Apache-2.0).

## License

Licensed under the [Apache License, Version 2.0](LICENSE).

## Installation

- **From JetBrains Marketplace:** Settings → Plugins → Marketplace → search "Title Bar Branch". Marketplace page: https://plugins.jetbrains.com/plugin/37331-title-bar-branch.
- **From disk:** download the zip from this repository's Releases (or build it with `./gradlew buildPlugin`, output in `build/distributions/`), then Settings → Plugins → ⚙ → Install Plugin from Disk…

## Links

- Source: https://github.com/Kim-Hakseong/title-bar-branch
- Issues: https://github.com/Kim-Hakseong/title-bar-branch/issues
- JetBrains Marketplace: https://plugins.jetbrains.com/plugin/37331-title-bar-branch
