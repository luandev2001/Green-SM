# Driver Mobile

React Native 0.89.1 / React 19.3.0 foundation.

## Native project generation
The Android and iOS project directories are generated from the official React Native Community CLI 0.89.1 template by:

```bash
bash infrastructure/scripts/bootstrap-driver-native.sh
```

The generator uses:
- React Native Community CLI 21.1.2, compatible with React Native 0.89.x.
- React Native 0.89.1.
- Android package / iOS bundle identifier: `com.greensm.driver`.
- CocoaPods project configuration without running pod installation during generation.

The script refuses to overwrite existing Android or iOS directories. After generation:
- Android builds must be verified with the pinned Gradle wrapper and Android SDK.
- iOS builds must be verified with Xcode and the selected CocoaPods integration.
- Physical-device tests are required for background location behavior.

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
