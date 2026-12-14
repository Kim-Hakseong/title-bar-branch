# JetBrains Marketplace Listing

## Short Name
Title Bar Branch

## One-Sentence Summary
Shows the active Git branch of the open project in the IDE window title bar and updates it automatically when the branch changes.

## Description
Title Bar Branch places the active Git branch of your open project right in the IDE window title bar and refreshes it automatically whenever you switch branches or check out a commit.

When a project contains multiple Git repositories, the plugin collects their branches in a consistent order by repository path, removes duplicates, and displays them as a comma-separated list. If a repository is in a detached HEAD state, its short 8-character commit hash is shown instead. Long branch labels are trimmed cleanly with an ellipsis so the title stays readable.

Because the branch appears directly in the native window title, external window managers, alt-tab switchers, and automatic time trackers can identify what you are working on without extra integrations.

## Tags
- Git
- Window Title
- Productivity

## How to Use
Install **Title Bar Branch** and open any project with a Git repository. The current branch appears automatically in the IDE window title bar—no configuration or settings are required.

## Compatibility
JetBrains IDEs 2026.2 and later (`sinceBuild = 262`, open upper bound) with the bundled Git (`Git4Idea`) plugin enabled.

## Links
- Source code: https://github.com/Kim-Hakseong/title-bar-branch
- Issue tracker: https://github.com/Kim-Hakseong/title-bar-branch/issues
