## ADDED Requirements

### Requirement: Platform-abstracted video player
The system SHALL provide a `PlatformVideoPlayer` composable using Kotlin Multiplatform `expect`/`actual` pattern. The common module SHALL define the `@Composable expect fun PlatformVideoPlayer(videoPath: String, modifier: Modifier)` function. The Android `actual` SHALL use ExoPlayer (stub). The iOS `actual` SHALL use AVPlayer (stub).

#### Scenario: Video player composable compiles on both platforms
- **WHEN** the project is built for Android
- **THEN** the Android actual implementation SHALL be used
- **WHEN** the project is built for iOS
- **THEN** the iOS actual implementation SHALL be used

### Requirement: Player placeholder
When no video is available (empty videoPath or platform player not fully implemented), the composable SHALL display a placeholder area with a play icon, indicating where video will appear.

#### Scenario: Empty path shows placeholder
- **WHEN** `PlatformVideoPlayer` is rendered with an empty `videoPath`
- **THEN** a gray placeholder with a play icon SHALL be displayed instead of a player
