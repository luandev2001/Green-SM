import NativeLocationTrackingModule from '../../specs/NativeLocationTracking';
import type {
  DriverLocation,
  LocationPermission,
  LocationTracking,
  LocationTrackingStatus,
} from './LocationTracking';

function parseNativeJson<T>(value: string, description: string): T {
  try {
    return JSON.parse(value) as T;
  } catch {
    throw new Error(`Native location module returned invalid ${description} JSON.`);
  }
}

const permissions: readonly LocationPermission[] = [
  'not-determined',
  'denied',
  'foreground',
  'background',
];

export const nativeLocationTracking: LocationTracking = {
  async getStatus(): Promise<LocationTrackingStatus> {
    const status = parseNativeJson<LocationTrackingStatus>(
      await NativeLocationTrackingModule.getStatus(),
      'tracking status',
    );
    if (
      !['stopped', 'starting', 'active', 'degraded', 'permission-required', 'failed'].includes(status.state) ||
      !permissions.includes(status.permission)
    ) {
      throw new Error('Native location module returned an unsupported tracking status.');
    }
    return status;
  },

  async requestPermission(): Promise<LocationPermission> {
    const permission = await NativeLocationTrackingModule.requestPermission();
    if (!permissions.includes(permission as LocationPermission)) {
      throw new Error('Native location module returned an unsupported permission state.');
    }
    return permission as LocationPermission;
  },

  start(sessionId: string): Promise<void> {
    if (!sessionId.trim()) {
      return Promise.reject(new Error('An authorized tracking session ID is required.'));
    }
    return NativeLocationTrackingModule.start(sessionId);
  },

  stop(): Promise<void> {
    return NativeLocationTrackingModule.stop();
  },

  async getPendingBatch(limit: number): Promise<DriverLocation[]> {
    if (!Number.isInteger(limit) || limit < 1) {
      throw new Error('Batch limit must be a positive integer.');
    }
    return parseNativeJson<DriverLocation[]>(
      await NativeLocationTrackingModule.getPendingBatch(Math.min(limit, 500)),
      'pending location batch',
    );
  },

  acknowledgeBatch(sequenceThrough: number): Promise<void> {
    if (!Number.isSafeInteger(sequenceThrough) || sequenceThrough < 0) {
      return Promise.reject(new Error('Acknowledgement sequence must be a non-negative safe integer.'));
    }
    return NativeLocationTrackingModule.acknowledgeBatch(sequenceThrough);
  },
};
