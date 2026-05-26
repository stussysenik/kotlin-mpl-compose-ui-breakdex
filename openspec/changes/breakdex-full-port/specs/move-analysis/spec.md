# Move Analysis

## Purpose
On-device pose detection overlay on breakdance videos. Visualizes body skeleton (2D/3D) overlaid on the video to analyze form, angles, and positioning.

## ADDED Requirements

### Requirement: Pose Detection Overlay
The system SHALL detect body pose landmarks in real-time on each video frame via platform ML (Apple Vision on iOS, ML Kit Pose Detection on Android) and draw a skeleton overlay on the video canvas.

#### Scenario: 2D skeleton on video frame
- **WHEN** user plays a video with SkeletonMode SKELETON_2D active
- **THEN** each frame is processed by the platform pose detector and colored lines connecting detected joints are drawn on the video canvas

### Requirement: 3D Skeleton Mode
The system SHALL support a 3D skeleton mode on iOS only using SceneKit. A 3D stick figure SHALL be rendered alongside the video with orbit controls for viewing angle and joint labels shown on hover.

#### Scenario: Viewing 3D skeleton
- **WHEN** user on iOS switches to SKELETON_3D mode
- **THEN** a SceneKit 3D stick figure appears next to or overlaid on the video, responding to orbit drag controls

### Requirement: Analysis Toolbar
The system SHALL provide playback controls: play/pause, frame stepping forward/back by 1 frame, and speed control (0.5x, 1x, 2x).

#### Scenario: Frame stepping
- **WHEN** user taps frame-step-forward while paused at frame 50
- **THEN** the video seeks to frame 51 and the pose is re-detected at the new position

### Requirement: Pose Frame Capture
The system SHALL allow capturing the current frame with skeleton overlay as an image saved to the managed photo album.

#### Scenario: Capturing a frame
- **WHEN** user taps CaptureFrame while paused on a frame showing an elbow angle of 90 degrees
- **THEN** the current frame with skeleton overlay is rendered to a bitmap and saved to the photo album

### Requirement: Joint Angle Display
The system SHALL allow selecting a triple of joint types (e.g., shoulder-elbow-wrist) and SHALL compute and display the angle in degrees using vector dot product between joint segments.

#### Scenario: Computing elbow angle
- **WHEN** user selects LEFT_SHOULDER, LEFT_ELBOW, LEFT_WRIST
- **THEN** the angle between shoulder-to-elbow vector and elbow-to-wrist vector is computed and displayed as a number in degrees with a visual arc

### Requirement: Skeleton Data Management
The system SHALL store per-frame joint positions (x, y, z, confidence) temporarily in memory during a session. Optionally, pose data SHALL be persisted as JSON for bookmarked frames.

#### Scenario: Session scoped data
- **WHEN** user exits MoveAnalysisScreen
- **THEN** in-memory pose frame data is released and the platform pose detector resources are freed

## State
```kotlin
data class MoveAnalysisState(
    val videoPath: String,
    val isPlaying: Boolean,
    val currentFrameMs: Long,
    val speed: Float,
    val skeletonMode: SkeletonMode,       // DISABLED, SKELETON_2D, SKELETON_3D
    val currentPose: PoseFrame?,
    val selectedAngleJoints: Triple<JointType, JointType, JointType>?,
    val computedAngle: Float?,
    val capturedFrames: List<String>      // paths to captured skeleton images
)

enum class SkeletonMode { DISABLED, SKELETON_2D, SKELETON_3D }

data class PoseFrame(
    val landmarks: List<Landmark>,
    val timestampMs: Long
)

data class Landmark(
    val jointType: JointType,
    val x: Float,
    val y: Float,
    val z: Float?,
    val confidence: Float
)

enum class JointType {
    NOSE, LEFT_EYE, RIGHT_EYE, LEFT_EAR, RIGHT_EAR,
    LEFT_SHOULDER, RIGHT_SHOULDER,
    LEFT_ELBOW, RIGHT_ELBOW,
    LEFT_WRIST, RIGHT_WRIST,
    LEFT_HIP, RIGHT_HIP,
    LEFT_KNEE, RIGHT_KNEE,
    LEFT_ANKLE, RIGHT_ANKLE
}
```

## UI
```
MoveAnalysisScreen
├── VideoWithOverlay (main area)
│   ├── VideoPlayer (frame-accurate, pause at current frame)
│   ├── SkeletonOverlay2D (Canvas drawing over video, colored lines + joint dots)
│   └── Skeleton3DScene (iOS SceneKit view, orbit controls)
├── AnalysisToolbar
│   ├── PlayPauseButton
│   ├── FrameStepBackButton
│   ├── FrameStepForwardButton
│   ├── SpeedSelector (0.5x / 1x / 2x)
│   ├── SkeletonModeToggle (off / 2D / 3D)
│   └── CaptureFrameButton
├── JointAnglePanel
│   ├── JointSelector1 (dropdown)
│   ├── JointSelector2 (dropdown)
│   ├── JointSelector3 (dropdown)
│   └── AngleDisplay (large number + degree symbol + visual arc)
└── CapturedFramesStrip (horizontal scroll of captured images)
```

## Data Flow
1. Screen opens with videoPath → platform pose detector initialized (Vision/ML Kit)
2. Video plays → each frame is sent to pose detector → PoseFrame returned with landmarks
3. SkeletonOverlay2D draws Canvas lines between connected joints (predefined skeleton topology)
4. iOS 3D mode: SceneKit scene receives landmarks → 3D joint positions projected → SceneKit node graph updated
5. User pauses and selects 3 joints → angle computed via vector dot product between joint segments → displayed
6. CaptureFrame → current frame rendered to bitmap with skeleton overlay → saved via NativeVideoAlbum → path returned
7. Frame stepping pauses video and seeks plus or minus 1 frame (computed from video FPS); pose is re-detected at new frame position
8. On screen exit, pose detector resources released
