## Why

The iOS build of Breakdex was producing a white screen at launch due to two blocking runtime errors: a missing `CADisableMinimumFrameDurationOnPhone` plist entry (Compose Multiplatform 1.7.1 strict sanity check) and a `ClassCastException` in tab navigation where composable screen functions returned `Unit` instead of `Screen` objects. No E2E testing infrastructure existed to catch these issues, and several tasks in the `breakdex-full-port` checklist were incorrectly marked as done (Xcode project existed but was untested). This change fixes all launch-blocking bugs and establishes a Maestro E2E test suite that validates core functionality end-to-end.

## What Changes

- Fix `CADisableMinimumFrameDurationOnPhone` plist crash by configuring `enforceStrictPlistSanityCheck = false` on `ComposeUIViewController`
- Fix Voyager tab `Content()` ClassCastException by wrapping composable screen functions in `Screen` objects
- Write Maestro E2E flows for: home screen, add move, review session, combo creation
- Verify all flows pass against the live iOS simulator build

## Capabilities

### New Capabilities
- `e2e-testing`: Maestro E2E flows covering core user journeys (home screen rendering, move creation, combo CRUD, review drill)

### Modified Capabilities
- `navigation`: Fix tab content to use proper Screen objects instead of raw @Composable functions
- `design-system`: Update iOS entry point to bypass strict plist sanity check for generated Info.plist

## Impact

- **Code**: 2 files modified (`MainViewController.kt`, `AppNavigation.kt`), 4 Maestro flow files created
- **Dependencies**: Maestro 2.1.0, Flowdeck CLI (already installed)
- **Platforms**: iOS simulator (iPhone 17 Pro Max, iOS 26.4)
- **Testing**: 4 E2E flows covering the 4 core tabs
