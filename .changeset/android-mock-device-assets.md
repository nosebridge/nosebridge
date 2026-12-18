---
"@nosebridge/mock-device": patch
---

Android: `setCapturedImage`, `setCapturedPhoto`, `setCameraFeedFile` and `setMotionFeedFile` accept a bundled asset's `localUri`. In release builds that is a resource name, not a `file://` URI. `MockDisplayPreview` no longer goes blank when its screen is hidden and shown again (switching tabs, for example).
