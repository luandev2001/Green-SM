import type {LocationPermission, LocationTracking, LocationTrackingStatus} from './LocationTracking';

export interface AuthorizedDriverOnlineSession {
  sessionId: string;
  locationSharingAuthorized: boolean;
}

/**
 * Coordinates the explicit Online/Offline boundary.
 * The caller must obtain this session from the authenticated backend after the
 * driver explicitly chooses Online; this class does not authenticate sessions.
 */
export class DriverLocationSessionManager {
  private operation: Promise<void> = Promise.resolve();

  constructor(private readonly tracking: LocationTracking) {}

  getStatus(): Promise<LocationTrackingStatus> {
    return this.tracking.getStatus();
  }

  requestPermission(): Promise<LocationPermission> {
    return this.enqueue(() => this.tracking.requestPermission());
  }

  goOnline(session: AuthorizedDriverOnlineSession): Promise<void> {
    return this.enqueue(async () => {
      if (!session.sessionId.trim() || session.locationSharingAuthorized !== true) {
        throw new Error('An authorized driver session and explicit location-sharing consent are required.');
      }
      const status = await this.tracking.getStatus();
      if (status.permission !== 'foreground' && status.permission !== 'background') {
        throw new Error('Location permission must be granted before the driver can go Online.');
      }
      try {
        await this.tracking.start(session.sessionId);
      } catch (startError) {
        try {
          await this.tracking.stop();
        } catch (stopError) {
          const cleanupFailure = new Error(
            'Native tracking failed to start and cleanup could not be confirmed.',
          ) as Error & {startError?: unknown; stopError?: unknown};
          cleanupFailure.startError = startError;
          cleanupFailure.stopError = stopError;
          throw cleanupFailure;
        }
        throw startError;
      }
    });
  }

  goOffline(): Promise<void> {
    return this.enqueue(() => this.tracking.stop());
  }

  private enqueue<T>(operation: () => Promise<T>): Promise<T> {
    const result = this.operation.then(operation, operation);
    this.operation = result.then(() => undefined, () => undefined);
    return result;
  }
}
