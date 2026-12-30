import NativeLocationTrackingModule from '../../specs/NativeLocationTracking';
import type {
  DriverLocation,
  LocationPermission,
  LocationTracking,
  LocationTrackingStatus,
} from './LocationTracking';

const permissions: readonly LocationPermission[] = ['not-determined', 'denied', 'foreground', 'background'];
const trackingStates: readonly LocationTrackingStatus['state'][] = ['stopped', 'starting', 'active', 'degraded', 'permission-required', 'failed'];

function parseNativeJson<T>(value: string, description: string): T {
  try {
    return JSON.parse(value) as T;
  } catch {
    throw new Error(`Native location module returned invalid ${description} JSON.`);
  }
}

function isNullableFiniteNumber(value: unknown): value is number | null {
  return value === null || (typeof value === 'number' && Number.isFinite(value));
}

function isDriverLocation(value: unknown): value is DriverLocation {
  if (typeof value !== 'object' || value === null) return false;
  const item = value as Record<string, unknown>;
  return Number.isSafeInteger(item.sequence) && Number(item.sequence) > 0 &&
    typeof item.sessionId === 'string' && item.sessionId.length > 0 &&
    typeof item.latitude === 'number' && Number.isFinite(item.latitude) && item.latitude >= -90 && item.latitude <= 90 &&
    typeof item.longitude === 'number' && Number.isFinite(item.longitude) && item.longitude >= -180 && item.longitude <= 180 &&
    isNullableFiniteNumber(item.accuracyMeters) && isNullableFiniteNumber(item.speedMetersPerSecond) &&
    isNullableFiniteNumber(item.headingDegrees) && typeof item.recordedAt === 'string' &&
    Number.isFinite(Date.parse(item.recordedAt));
}

function isTrackingStatus(value: unknown): value is LocationTrackingStatus {
  if (typeof value !== 'object' || value === null) return false;
  const status = value as Record<string, unknown>;
  return typeof status.state === 'string' && trackingStates.includes(status.state as LocationTrackingStatus['state']) &&
    typeof status.permission === 'string' && permissions.includes(status.permission as LocationPermission) &&
    (status.lastRecordedAt === null || (typeof status.lastRecordedAt === 'string' && Number.isFinite(Date.parse(status.lastRecordedAt)))) &&
    (status.reason === null || typeof status.reason === 'string');
}

export const nativeLocationTracking: LocationTracking = {
  async getStatus(): Promise<LocationTrackingStatus> {
    const status: unknown = parseNativeJson(await NativeLocationTrackingModule.getStatus(), 'tracking status');
    if (!isTrackingStatus(status)) throw new Error('Native location module returned an unsupported tracking status.');
    return status;
  },

  async requestPermission(): Promise<LocationPermission> {
    const permission = await NativeLocationTrackingModule.requestPermission();
    if (!permissions.includes(permission as LocationPermission)) throw new Error('Native location module returned an unsupported permission state.');
    return permission as LocationPermission;
  },

  start(sessionId: string): Promise<void> {
    if (!sessionId.trim()) return Promise.reject(new Error('An authorized tracking session ID is required.'));
    return NativeLocationTrackingModule.start(sessionId);
  },

  stop(): Promise<void> {
    return NativeLocationTrackingModule.stop();
  },

  async getPendingBatch(limit: number): Promise<DriverLocation[]> {
    if (!Number.isInteger(limit) || limit < 1) throw new Error('Batch limit must be a positive integer.');
    const batch: unknown = parseNativeJson(await NativeLocationTrackingModule.getPendingBatch(Math.min(limit, 500)), 'pending location batch');
    if (!Array.isArray(batch) || !batch.every(isDriverLocation)) throw new Error('Native location module returned an invalid location batch.');
    return batch;
  },

  acknowledgeBatch(sequenceThrough: number): Promise<void> {
    if (!Number.isSafeInteger(sequenceThrough) || sequenceThrough < 0) {
      return Promise.reject(new Error('Acknowledgement sequence must be a non-negative safe integer.'));
    }
    return NativeLocationTrackingModule.acknowledgeBatch(sequenceThrough);
  },
};
