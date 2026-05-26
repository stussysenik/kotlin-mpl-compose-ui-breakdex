# Video Editor

## Purpose
On-device video trimming, speed adjustment, aspect ratio cropping, and rotation. Produces a new video file saved to content-addressed storage.

## ADDED Requirements

### Requirement: Trim
The system SHALL provide left and right drag handles on a timeline strip for trimming. The selected region SHALL be highlighted. The minimum trim length SHALL be 1 second. The preview player SHALL loop the trimmed region.

#### Scenario: Trimming a video
- **WHEN** user drags the left handle to 2s and the right handle to 8s
- **THEN** the region between 2s and 8s is highlighted on the timeline, and the preview player loops within that segment

### Requirement: Speed Adjustment
The system SHALL provide preset speed buttons: 0.5x (slow motion), 1x (normal), 2x (double time). The preview SHALL reflect the speed change in real-time.

#### Scenario: Applying 2x speed
- **WHEN** user taps the "2x" speed button
- **THEN** the preview playback rate doubles immediately and the speed button shows as selected

### Requirement: Aspect Ratio
The system SHALL support crop aspect ratios: FREEFORM (original), SQUARE_1_1 (1:1), LANDSCAPE_16_9 (16:9), STANDARD_4_3 (4:3), PORTRAIT_9_16 (9:16). A crop rectangle overlay SHALL show the active ratio on the preview.

#### Scenario: Cropping to 1:1
- **WHEN** user taps "1:1" aspect ratio
- **THEN** a square crop rectangle overlay appears on the preview, constrained to the video's dimensions

### Requirement: Rotation
The system SHALL support 90-degree rotation increments (0, 90, 180, 270). The rotate button SHALL cycle through these. The preview SHALL display the rotated output.

#### Scenario: Rotating 90 degrees
- **WHEN** user taps the rotate button once
- **THEN** the preview rotates 90 degrees clockwise and rotationDegrees is set to 90

#### Scenario: Cycling through 270 back to 0
- **WHEN** rotation is at 270 degrees and user taps rotate
- **THEN** rotation wraps back to 0 degrees

### Requirement: Preview Player
The system SHALL provide a preview player that loops the trimmed region at the selected speed and aspect ratio with play/pause controls.

#### Scenario: Previewing edits
- **WHEN** user has set trim (3s-7s), speed (1.5x), and aspect ratio (16:9)
- **THEN** the preview plays the 3s-7s region at 1.5x speed, cropped to 16:9, in a continuous loop

### Requirement: Export to Content-Addressed Storage
The system SHALL export the edited video as a new file saved to content-addressed storage at `.breakdex-master/videos/{prefix}/{suffix}.mp4`. An AssetManifest entry SHALL be created. Export progress SHALL display an indeterminate indicator.

#### Scenario: Exporting edited video
- **WHEN** user taps Save with trim/speed/crop/rotate edits applied
- **THEN** VideoService processes the edits, computes SHA-256 of the output, saves to canonical path, inserts AssetManifest, and returns the new path via result channel

### Requirement: Cancel
The system SHALL discard all edits and return to the previous screen without saving when cancel is tapped.

#### Scenario: Cancelling edits
- **WHEN** user taps Cancel after making several edits
- **THEN** no file is exported, the editor screen dismisses, and the source video remains unchanged

## State
```kotlin
data class VideoEditorState(
    val sourcePath: String,
    val trimStartMs: Long,
    val trimEndMs: Long,
    val speed: Float,                // 0.5f, 1.0f, 2.0f
    val aspectRatio: AspectRatio,     // FREEFORM, SQUARE_1_1, LANDSCAPE_16_9, STANDARD_4_3, PORTRAIT_9_16
    val rotationDegrees: Int,         // 0, 90, 180, 270
    val isPlaying: Boolean,
    val isExporting: Boolean,
    val exportProgress: Float?
)

enum class AspectRatio(val width: Int, val height: Int) {
    FREEFORM(0, 0),
    SQUARE_1_1(1, 1),
    LANDSCAPE_16_9(16, 9),
    STANDARD_4_3(4, 3),
    PORTRAIT_9_16(9, 16)
}
```

## UI
```
VideoEditorScreen
├── PreviewPlayer (full-width, respects aspect ratio + rotation)
│   └── PlayPauseButton (overlay center)
├── TimelineStrip
│   ├── VideoThumbnails (generated keyframes along strip)
│   ├── TrimHandleLeft (draggable, left edge)
│   ├── TrimRegion (highlighted between handles)
│   └── TrimHandleRight (draggable, right edge)
├── SpeedRow
│   ├── SpeedButton("0.5x")
│   ├── SpeedButton("1x")
│   └── SpeedButton("2x")
├── AspectRatioRow
│   ├── RatioButton("Free")
│   ├── RatioButton("1:1")
│   ├── RatioButton("16:9")
│   ├── RatioButton("4:3")
│   └── RatioButton("9:16")
├── RotateButton (icon, cycles 90 degrees)
├── TimeDisplay (current / total, formatted mm:ss)
└── BottomBar
    ├── CancelButton
    └── SaveButton → export progress overlay
```

## Data Flow
1. Navigation receives source video path → VideoEditorState initialized with full duration as trim bounds
2. User adjusts trim handles → trimStartMs/trimEndMs updated; preview player seeks to loop region
3. Speed tap → speed factor updated; preview playback rate adjusts via AVPlayer/ExoPlayer rate property
4. Aspect ratio tap → crop overlay updates; preview player frame constrained
5. Rotate tap → rotationDegrees cycles 0 to 90 to 180 to 270 to 0; rotation applied via transform on player surface
6. Save → isExporting=true; VideoService processes: trim → speed adjust → crop → rotate → encode new file
7. On export complete: file written to canonical storage, AssetManifestDao.insert() called, navigation returns new path via result channel
8. Export uses platform-native video processing (AVAssetExportSession on iOS, MediaCodec/MediaMuxer on Android)
