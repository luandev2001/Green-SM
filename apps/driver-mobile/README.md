# Driver Mobile

React Native 0.89.1 / React 19.3.0 application using native Android and iOS location capabilities.

## Native project foundations
The Android and iOS projects were generated from the official React Native Community CLI 0.89.1 template by `infrastructure/scripts/bootstrap-driver-native.sh`.

- React Native Community CLI 21.1.2.
- Android package / iOS bundle identifier: `com.greensm.driver`.
- Android: Gradle 9.4.1, compile/target SDK 36, Build Tools 36.0.0, NDK 28.2.13676358, Kotlin 2.3.21.
- iOS: Xcode project `GreenSMDriver.xcodeproj` and CocoaPods Podfile.
- React Native Safe Area Context 5.11.1; this release removes the legacy `UIImplementation` usage that broke the previous React Native 0.89 native build.

## Native location implementation
- `specs/NativeLocationTracking.ts` is the typed Codegen contract.
- `src/location/LocationTracking.ts` defines the application-facing interface.
- `src/location/NativeLocationTracking.ts` adapts and validates native JSON payloads.
- `src/location/DriverLocationSession.ts` serializes explicit Online/Offline transitions, requires explicit consent and a backend-issued session ID, and fails closed if native startup cannot be cleaned up.
- Android uses a native `location` foreground service, `LocationManager`, a persistent notification with a Go Offline action, and app-private SQLite queue.
- iOS uses Core Location, staged When In Use / Always and temporary full-accuracy permission requests, the `location` background mode, and a SQLite queue protected with `NSFileProtectionCompleteUntilFirstUserAuthentication` and excluded from device backups.
- Both queues retain at most 15 minutes of samples, expose batches up to 500 records, and delete records only through explicit sequence acknowledgement.
- No third-party location dependency was added.

### Lifecycle and privacy invariants
1. The app must obtain an authenticated tracking session ID from the backend Online workflow.
2. Call `requestPermission()` before Online; Android requires location access and iOS requires Always authorization for background collection.
3. Call `start(sessionId)` only from a visible/active app after explicit driver consent.
4. Call `stop()` immediately when the driver goes Offline or the backend revokes the session.
5. Upload records through an authenticated, idempotent backend endpoint; call `acknowledgeBatch(sequenceThrough)` only after the server confirms durable commit.
6. Do not log coordinates, session IDs, or raw location payloads.
7. OS suspension, process termination, permission changes, force-quit behavior, and battery policies may interrupt tracking. The app must expose degraded state and must not promise uninterrupted collection.

The native queue and API boundary are implemented, but backend upload, authenticated session lifecycle, physical-device validation, and production privacy review remain incomplete.

## Local build commands

JavaScript:
```bash
npm ci
npm run typecheck
npm test -- --runInBand
```

Android:
```bash
cd android
./gradlew generateCodegenArtifactsFromSchema
./gradlew :app:assembleDebug
```

iOS (macOS with Xcode and Ruby):
```bash
bundle install
cd ios
bundle exec pod install
xcodebuild -workspace GreenSMDriver.xcworkspace -scheme GreenSMDriver -sdk iphonesimulator -configuration Debug CODE_SIGNING_ALLOWED=NO build
```

## Toolchain
- Node.js 26.15.0 and npm 11.21.3.
- React Native 0.89.1 / React 19.3.0.
- Android SDK 36 / Build Tools 36.0.0 / NDK 28.2.13676358 / Kotlin 2.3.21.
- Xcode and CocoaPods according to the React Native 0.89 environment setup.
