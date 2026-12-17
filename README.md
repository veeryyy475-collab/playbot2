# Playbot 0.1.1 — Virtual Buttons prototype

This is the first-stage Android prototype. It provides a main screen, dark/light theme preference, an overlay permission flow, and a movable visual four-direction overlay.

## Important technical limitation
The cross is currently a visual overlay only. It does not inject directional input into games. An Android overlay receives touches inside its own window, so those touches do not simultaneously pass through to the game. `AccessibilityService.dispatchGesture()` is not a reliable substitute for a continuously held multi-touch joystick: overlapping gesture dispatches can cancel earlier gestures, and game behavior varies. This project does not bypass game protections.

## Build APK on GitHub using a phone
1. Open the repository's **Actions** tab.
2. Select **Build Playbot APK** and press **Run workflow**. A push to `main` also starts a build.
3. Open the completed run and download the `Playbot-debug-apk` artifact.
4. Extract the ZIP artifact and install `app-debug.apk`. Android may ask permission to install apps from the browser or file manager.

## Overlay permission
Press Start in Playbot, allow **Display over other apps**, then return to Playbot and press Start again.

Accessibility is declared as an experimental service but is not required for this visual prototype. Do not enable it unless you are testing accessibility features and understand the permission.
