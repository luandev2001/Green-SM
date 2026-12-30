export type LocationPermission =
  | 'not-determined'
  | 'denied'
  | 'foreground'
  | 'background'
  | 'approximate';

export type TrackingState =
  | 'stopped'
  | 'starting'
  | 'active'
  | 'degraded'
  | 'permission-required'
  | 'failed';

export interface DriverLocation {
  latitude: number;
  longitude: number;
  accuracyMeters: number | null;
  speedMetersPerSecond: number | null;
  headingDegrees: number | null;
  recordedAt: string;
  sequence: number;
  sessionId: string;
}

export interface LocationTrackingStatus {
  state: TrackingState;
  permission: LocationPermission;
  lastRecordedAt: string | null;
  reason: string | null;
}

/**
 * Contract implemented by platform-native Android and iOS modules.
 * Collection must only start for an explicitly Online, authorized driver session with precise location access.
 * OS suspension, termination, permissions, and battery policy may interrupt tracking.
 */
export interface LocationTracking {
  getStatus(): Promise<LocationTrackingStatus>;
  requestPermission(): Promise<LocationPermission>;
  start(sessionId: string): Promise<void>;
  stop(): Promise<void>;
  getPendingBatch(limit: number): Promise<DriverLocation[]>;
  acknowledgeBatch(sequenceThrough: number): Promise<void>;
}
