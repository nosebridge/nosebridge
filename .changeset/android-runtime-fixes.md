---
"@nosebridge/core": patch
"@nosebridge/camera": patch
"@nosebridge/display": patch
"@nosebridge/mock-device": patch
"@nosebridge/inputs": patch
"@nosebridge/motion": patch
"@nosebridge/speech": patch
---

Android: fix the crash at launch (`constructor cannot be null`). Every Nosebridge class now has a constructor, and calling it from JS throws `INVALID_REQUEST`, as these objects only come from Nosebridge.

Android: state changes made right after a call (a session starting, the display showing, a photo becoming ready, a connected device) are no longer lost. Their listeners now subscribe before the call returns.
