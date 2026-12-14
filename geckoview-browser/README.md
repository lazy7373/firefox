# LAZY Browser (GeckoView)

A clean, standalone Android browser app using Mozilla GeckoView. This project does not reuse the previous LAZY Browser implementation or its feature set.

## Identity
- App name: LAZY Browser
- Application ID: `com.cisco.wx2.android`
- Engine: Mozilla GeckoView (Firefox's Gecko engine)
- ABI: ARM64 only
- UI: Kotlin + Jetpack Compose

## Build
Open this directory as an Android Gradle project, or run:

```bash
gradle assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

The build resolves the current stable GeckoView release from Mozilla's Maven repository. GeckoView is bundled in the APK, so the app does not depend on the device's Android System WebView.

## Scope
This is deliberately a minimal browser: address/search field, back, forward, reload, and a GeckoView page surface. Additional browser features are not included.
