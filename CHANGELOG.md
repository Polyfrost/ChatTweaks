# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Compact Chat, Chat Timestamps and Image Preview options are now grayed out while their switch is off

### Fixed

- Fixed the first messages after joining a server getting lost when chat still showed another server's messages
- Fixed messages that arrive right as you join ending up on the wrong side of the session marker
- Fixed chat history being shown to and saved for the wrong account after switching accounts
- Fixed chat history being lost when its file can't be read, the old file is now kept as a backup
- Fixed chat history being replaced when a message arrived before you rejoined a server with Don't Clear Chat History off
- Fixed the wrong lines disappearing when a repeated message stacks while Chatting's chat tabs or search hide messages on 1.21.1 and 1.21.11
- Fixed image previews showing an empty box on 1.21.1
- Fixed image previews opening for the wrong message while Chatting's chat tabs or search hide messages on 1.21.1 and 1.21.11
- Fixed image previews using twice as much memory as needed before 26.4, and never freeing it on 1.8.9
- Reduced stuttering when image previews appear on 1.8.9
- Fixed a memory leak on 1.21.1 and newer when many image previews were opened while they were still loading
- Fixed an error on 1.8.9 when watching a Keyframe replay before joining a world or server

## [1.2.9] - 2026-12-25

### Changed

- Improved how Mention Ping detects messages (#44)
- Saving chat history now uses much less CPU
- Updated to OneConfig 1.12.1
- Moved the build to the shared Polyfrost Gradle plugin and fixed the problems its code checks found
- Now requires Fabric Loader 0.19.5 or newer (0.20.1 on Minecraft 26.4)

### Fixed

- Fixed chat freezing with a long history when opening it, changing its settings or using Chatting's tabs and search
- Fixed Only Show New Timestamps sometimes hiding a timestamp completely
- Fixed the Up key skipping messages just sent with Shift+Enter or by clicking a command in chat
- Fixed Shift+Enter in Chatting's search box sending the half-typed message
- Fixed Shift+Enter ignoring Chatting's command shortcuts and tab prefixes on 1.8.9
- Fixed Shift+Enter sending messages while chat is turned off or restricted on 26.1+

## [1.2.8] - 2026-12-24

### Added

- Added Mention Ping, an optional sound when another player says your username in chat (#25)

### Changed

- Chat history is no longer saved again when nothing new was said (#43)

## [1.2.7] - 2026-12-22

### Changed

- On 1.8.9, Extended Chat Length replaced Bypass Command Length Limit and raises the chat and command limit from 100 to 256 characters in singleplayer and on Hypixel (#26)
- Timestamp and counter settings now apply to existing messages (#39)

### Fixed

- Fixed Chatting's tabs hiding messages with a timestamp or stack counter (#39)
- Fixed compact chat not stacking messages with some Chat Heads settings (#39)
- Fixed FPS drops when changing chat settings (#37)

## [1.2.6] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [1.2.5] - 2026-11-29

### Changed

- Image previews now only load from trusted hosts, or after holding Ctrl and confirming once, so they can no longer leak your IP

### Fixed

- Fixed compact chat wrongly merging messages that end in a number
- Fixed the image preview position with Chatting's chat offset

## [1.2.4] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [1.2.3] - 2026-10-30

### Fixed

- Fixed compatibility with OneConfig 1.6.0

## [1.2.2] - 2026-10-11

### Added

- Added support for Minecraft 1.8.9 on Ornithe
- Added a global mod toggle

## [1.2.1] - 2026-09-26

### Added

- Added a mod icon

## [1.2.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

## [1.1.4] - 2026-08-30

### Added

- Added an option to not compact screenshots

### Changed

- Made fuzzy autocomplete disabled by default

## [1.1.3] - 2026-08-27

### Fixed

- Fixed image preview not working on long URLs

## [1.1.2] - 2026-08-27

### Added

- Added Save Chat History, which restores chat history when you reconnect (#14)
- Added Bypass Command Length Limit, which allows you to send commands of any length (#13)
- Added Fuzzy Command Suggestions, which helps you find commands more easily (#13)

### Changed

- Redesigned Image Preview, with improved error handling (#15)

### Fixed

- Fixed timestamp indents being inconsistent (#12)
- Fixed Compact Chat stacking the wrong messages

## [1.1.1] - 2026-08-10

### Added

- Added Increase Chat History Limit (#17)
- Added Don't Clear Chat History (#18)

## [1.1.0] - 2026-07-26

### Added

- Exposed vanilla chat options in the config (#11)

### Changed

- Marked Chat Patches as incompatible

## [1.0.1] - 2026-07-24

### Fixed

- Fixed Safe Chat Clicks History not working on 1.21.11–26.2

## [1.0.0] - 2026-07-16

### Added

- Compact Chat, which cleans up the chat by stacking duplicate messages
- Shift Chat, which keeps chat open while sending a message if Shift is held while pressing Enter
- Chat Timestamps, which add timestamps before a message
- Safe Chat Clicks, which shows the command or link a chat message runs or opens on click, and can add clicked commands to the chat history
- Remove Blank Messages, which stops messages with no content from showing up in chat
- Image Preview, which previews image links when hovering over them
