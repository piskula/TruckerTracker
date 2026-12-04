# app:ios

SwiftUI iOS entry point. **Not a Gradle module** — a separate Xcode project (`iosApp.xcodeproj`) that consumes `app:shared`'s Kotlin/Native `Shared.framework` via direct integration (Gradle's `embedAndSignAppleFrameworkForXcode`, invoked from the repo root as `:app:app:shared:embedAndSignAppleFrameworkForXcode`).

## Key Files

```
iosApp/
  iOSApp.swift        ← @main App entry point. Hands the DeviceKit device name to Kotlin, reads the TT* Info.plist keys and calls IosAppInitializerKt.bootstrapIosApp(isDebug:apiBaseUrl:realmUrl:oauthClientId:appScheme:) before rendering ContentView(). Also holds the AppDelegate (UIApplicationDelegateAdaptor) for push notifications
  ContentView.swift    ← Wraps MainViewControllerKt.MainViewController() (from app:shared, iosMain) in a UIViewControllerRepresentable
  Info.plist           ← App display name/icon, CADisableMinimumFrameDurationOnPhone (required — its absence caused a 20s watchdog kill on every launch, see git history), UIBackgroundModes remote-notification, FirebaseMessagingInstallationIdEnabled (FCM registration by Firebase Installation ID instead of the deprecated registration token), NSCameraUsageDescription (required by the FileKit camera picker used to photograph issues; iOS terminates the app without it)
  iosApp.entitlements  ← aps-environment (push notifications), set as CODE_SIGN_ENTITLEMENTS for every configuration of the iosApp target
  GoogleService-Info.plist  ← Firebase config, not committed — see setup-local-tools skill
  PrivacyInfo.xcprivacy     ← App privacy manifest: collected data + required-reason APIs (UserDefaults, file timestamps/disk space via Coil's disk cache, boot time via Compose). Update it when adding a dependency or platform API in one of Apple's required-reason categories; keep it consistent with docs/privacy-policy.md
Environment.xcconfig   ← Per-environment values (bundle ID, display name, API/realm URLs, OAuth client, scheme), selected by APP_ENVIRONMENT (staging|prod, default staging). Project-level base configuration. It also maps PROVISIONING_PROFILE_SPECIFIER to TT_PROVISIONING_PROFILE, which CI passes to xcodebuild instead of PROVISIONING_PROFILE_SPECIFIER itself: command-line build settings reach every target, and the Swift package targets reject a provisioning profile. See app/README.md → "Build variants"
iosApp.xcodeproj/project.xcworkspace/xcshareddata/swiftpm/Package.resolved  ← Pinned Swift package versions (Firebase, DeviceKit and their transitive packages). CI builds with -onlyUsePackageVersionsFromResolvedFile, so update it from Xcode (File → Packages → Update to Latest Package Versions) and commit it with any package change
```

## Responsibilities

- `iOSApp.swift` is the only place platform bootstrap happens (`bootstrapIosApp`) — mirrors what `TruckTrackApplication` does on Android.
- Universal Links enter through `ContentView().onOpenURL` and forward `url.absoluteString` to `openIosAppLink`. SwiftUI delivers Universal Links as URLs rather than browsing-web activities, so `onContinueUserActivity` is not a substitute. Keep URL validation, authentication checks, queuing, and navigation in Kotlin.
- `iOSApp.init` sets `IosPushBridge.shared.deviceName` before bootstrapping: DeviceKit's `Device.current.realDevice.description` (the simulator reports the simulated model), or `UIDevice.current.model` when DeviceKit doesn't know the device. `UIDevice.name` is not used — it's generic ("iPhone") since iOS 16.
- `AppDelegate` (in `iOSApp.swift`) is the only place Swift talks to Firebase Cloud Messaging. Firebase itself is configured earlier, from Kotlin (`bootstrapIosApp` → `CrashReporting.init()`), because `App.init` runs before `didFinishLaunching`. In `didFinishLaunching` it becomes the `UNUserNotificationCenter` and `Messaging` delegate and always calls `registerForRemoteNotifications()` — that needs no user permission, and the app registers its push device regardless of the permission. The APNs token is mapped explicitly to `Messaging.apnsToken` (required for SwiftUI apps, where method swizzling can't find the delegate); the Firebase Installation ID from `messaging(_:didReceiveRegistration:)` goes to `IosPushBridge.shared.onFirebaseInstallationIdReceived(firebaseInstallationId:)`; foreground notifications are shown with `[.banner, .sound, .list]` and their string `userInfo` values go to `IosPushBridge.shared.onMessageReceived(data:)`. A default notification tap forwards the optional string `deepLink` from `userInfo` to the existing `openIosAppLink` bridge; dismissals and custom actions do not navigate. Everything else (registration, permission gate) lives in Kotlin, see `core/push/AGENTS.md`.
- `ContentView.swift` is the only bridge between SwiftUI and Compose — it hosts `app:shared`'s `MainViewController()` and does nothing else. All actual UI lives in Compose Multiplatform code in `app:shared`/`feature/*/impl`, not here.

## Rules

- Do **not** add SwiftUI screens here. Every screen lives in a `feature/*/impl` module as a Compose Multiplatform Composable, shared with Android.
- Do **not** add business logic here — this target is a thin shell, same as `app:android`.
- Building requires macOS + Xcode 27+. Open `iosApp.xcodeproj` directly; Xcode fetches the Swift packages itself. There is no CocoaPods, no `.xcworkspace` and no `pod install`.
- Native iOS dependencies are Swift packages added to `iosApp.xcodeproj` (Xcode → File → Add Package Dependencies), never CocoaPods: CocoaPods trunk is read-only since December 2026, and Firebase only ships new versions as Swift packages.
- Builds uploaded to App Store Connect (TestFlight/App Store) must use the iOS 27 SDK, i.e. Xcode 27+ (Apple enforces it from April 2027, ITMS-90725). CI's iOS jobs therefore run on GitHub's `xcode-27` runner image with `latest-stable` Xcode — don't move them back to a `macos-*` image that only ships Xcode 26.

## Depends On

- `app:shared`'s `Shared.framework` (Kotlin/Native, static), embedded via Gradle, not as a Swift package.
- Swift packages: `firebase-ios-sdk` (FirebaseCore, FirebaseCrashlytics, FirebaseMessaging) and `DeviceKit`. FirebaseCore and FirebaseCrashlytics are linked for the GitLive Kotlin SDK inside `Shared.framework`, which doesn't bring the native Firebase SDK along.
