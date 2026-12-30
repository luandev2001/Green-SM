# Driver Mobile

React Native 0.89.1 / React 19.3.0 foundation.

## Native project foundations
The Android and iOS projects were generated from the official React Native Community CLI 0.89.1 template by `infrastructure/scripts/bootstrap-driver-native.sh`.

- React Native Community CLI 21.1.2 (compatible with React Native 0.89.x).
- Android package / iOS bundle identifier: `com.greensm.driver`.
- Android: Gradle 9.4.1, compile/target SDK 36, Build Tools 36.0.0, NDK 28.2.13676358, Kotlin 2.3.21.
- iOS: Xcode project `GreenSMDriver.xcodeproj` and CocoaPods Podfile.
- iOS location usage descriptions are present in Info.plist. The actual location service and background execution capability are not implemented yet.

The Android template initially referenced SDK 37, but that platform package was not available from the stable SDK repository in CI. The project was aligned to stable SDK 36 / Build Tools 36.0.0; native build verification is still pending.

The native bootstrap script refuses to overwrite existing Android or iOS directories.

## Local build commands

Android:
```bash
npm ci
cd android
./gradlew :app:assembleDebug
```

iOS (macOS with Xcode and Ruby):
```bash
npm ci
bundle install
cd ios
bundle exec pod install
```

Then open `GreenSMDriver.xcworkspace` in Xcode or use the CI xcodebuild command. CI native build verification is in progress; do not treat the project scaffolds as verified native builds until those jobs pass.

## Native location boundary
`src/location/LocationTracking.ts` defines the typed contract for the future native Android/iOS implementation. The native implementation must provide:
- Explicit permission handling and permission-state reporting.
- Explicit driver Online/session gating.
- Background-capable platform execution with lifecycle-aware degraded states.
- Durable offline location buffering.
- Session-scoped sequence numbers.
- Bounded batch reads and server-acknowledged deletion.
- Idempotent synchronization and safe session revocation.

Do not implement background tracking as a JavaScript timer. OS suspension, termination, battery policies, and permission changes can interrupt tracking. Validate Android and iOS independently on physical devices.

## Toolchain
- Node.js 26.15.0 and npm 11.21.3.
- React Native 0.89.1.
- React 19.3.0.
- Android Studio / Android SDK and Xcode toolchains according to the official React Native 0.89 environment setup.
