# Driver Mobile

React Native 0.89.1 / React 19.3.0 foundation.

## Important status
This directory contains the JavaScript/TypeScript application shell and native-location contract only. The generated Android and iOS native project directories have not yet been added, so `run-android` and `run-ios` are not expected to work yet.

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
- Node.js 22.11.0 or newer.
- React Native 0.89.1.
- React 19.3.0.
- Android Studio / Android SDK and Xcode toolchains according to the official React Native 0.89 environment setup.

The exact native toolchain versions and generated platform projects remain to be pinned and verified.
