# Changelog

All notable changes to **Title Bar Branch** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.1] - 2026-12-14

### Fixed
- Fixed: window title now updates when the branch changes.

## [0.1.0] - 2026-12-12

### Added
- Show the open project's current Git branch in the IDE window title bar via `TitleInfoProvider`.
- Update the title automatically whenever a project Git repository changes.
- Support multi-repository projects by sorting repositories by root path, deduplicating branch names, and joining them with `", "`.
- Display the first 8 characters of the current commit hash when HEAD is detached.
- Truncate formatted labels longer than 40 characters with an ellipsis (`…`).
- Add a custom 40×40 SVG plugin icon.
