# @nosebridge/mock-device

## 0.1.1

### Patch Changes

- [#21](https://github.com/nosebridge/nosebridge/pull/21) [`5191334`](https://github.com/nosebridge/nosebridge/commit/51913347b9dd0977e20c038b21305c95cadd9359) Thanks [@artem-simutin](https://github.com/artem-simutin)! - Android: `setCapturedImage`, `setCapturedPhoto`, `setCameraFeedFile` and `setMotionFeedFile` accept a bundled asset's `localUri`. In release builds that is a resource name, not a `file://` URI. `MockDisplayPreview` no longer goes blank when its screen is hidden and shown again (switching tabs, for example).

- [#21](https://github.com/nosebridge/nosebridge/pull/21) [`5191334`](https://github.com/nosebridge/nosebridge/commit/51913347b9dd0977e20c038b21305c95cadd9359) Thanks [@artem-simutin](https://github.com/artem-simutin)! - Android: fix the crash at launch (`constructor cannot be null`). Every Nosebridge class now has a constructor, and calling it from JS throws `INVALID_REQUEST`, as these objects only come from Nosebridge.
  
  Android: state changes made right after a call (a session starting, the display showing, a photo becoming ready, a connected device) are no longer lost. Their listeners now subscribe before the call returns.
- Updated dependencies [[`5191334`](https://github.com/nosebridge/nosebridge/commit/51913347b9dd0977e20c038b21305c95cadd9359)]:
  - @nosebridge/core@0.1.1

## 0.1.0

### Minor Changes

- [#2](https://github.com/Docutiv-Inc/nosebridge/pull/2) [`26081ef`](https://github.com/Docutiv-Inc/nosebridge/commit/26081ef00f413a32458f1bab5f142cf259a6837e) Thanks [@artem-simutin](https://github.com/artem-simutin)! - First release: Expo and React Native bindings for Meta's Wearables Device Access Toolkit 1.1 on iOS and Android.

### Patch Changes

- Updated dependencies [[`26081ef`](https://github.com/Docutiv-Inc/nosebridge/commit/26081ef00f413a32458f1bab5f142cf259a6837e)]:
  - @nosebridge/core@0.1.0
