## Architecture Decision: Plist Sanity Check

**Decision**: Configure `enforceStrictPlistSanityCheck = false` on the iOS `ComposeUIViewController` rather than adding `CADisableMinimumFrameDurationOnPhone` to the Info.plist.

**Why**: The Xcode project uses `GENERATE_INFOPLIST_FILE = YES` which means the Info.plist is auto-generated. While `INFOPLIST_KEY_CADisableMinimumFrameDurationOnPhone` was added to both Debug and Release build configurations in `project.pbxproj`, Xcode's plist generator does not pick up non-Apple-recognized keys through `INFOPLIST_KEY_*` settings. The only reliable way to add the key would be a custom Info.plist file, which adds maintenance overhead. Disabling the strict check in code is explicit, version-controlled, and consistent across build configs.

## Architecture Decision: Tab Screen Wrapping

**Decision**: Wrap each tab's `@Composable` screen function in a Voyager `Screen` object (e.g., `HomeTabScreen`, `AddTabScreen`) rather than refactoring all screens into `Screen` classes.

**Why**: The existing screen architecture uses composable functions with callbacks for navigation, not Voyager Screen classes. Converting all screens to Screen classes would be a >200 LOC refactor touching 10+ files. The minimal wrapping approach preserves the existing architecture while fixing the crash. When per-tab internal navigation is required later, screens can be individually promoted to Screen classes.
