import type {LocationTracking, LocationTrackingStatus} from '../src/location/LocationTracking';
import {DriverLocationSessionManager} from '../src/location/DriverLocationSession';

const grantedStatus: LocationTrackingStatus = {state: 'stopped', permission: 'foreground', lastRecordedAt: null, reason: null};

function createTracking(): jest.Mocked<LocationTracking> {
  return {
    getStatus: jest.fn().mockResolvedValue(grantedStatus),
    requestPermission: jest.fn().mockResolvedValue('foreground'),
    start: jest.fn().mockResolvedValue(undefined),
    stop: jest.fn().mockResolvedValue(undefined),
    getPendingBatch: jest.fn().mockResolvedValue([]),
    acknowledgeBatch: jest.fn().mockResolvedValue(undefined),
  };
}

describe('DriverLocationSessionManager', () => {
  it('does not start collection without explicit consent', async () => {
    const tracking = createTracking();
    const manager = new DriverLocationSessionManager(tracking);
    await expect(manager.goOnline({sessionId: 'session-1', locationSharingAuthorized: false})).rejects.toThrow('explicit location-sharing consent');
    expect(tracking.start).not.toHaveBeenCalled();
  });

  it('does not start collection when permission is missing', async () => {
    const tracking = createTracking();
    tracking.getStatus.mockResolvedValue({...grantedStatus, permission: 'denied'});
    const manager = new DriverLocationSessionManager(tracking);
    await expect(manager.goOnline({sessionId: 'session-1', locationSharingAuthorized: true})).rejects.toThrow('Location permission must be granted');
    expect(tracking.start).not.toHaveBeenCalled();
  });

  it('does not start collection with approximate location permission', async () => {
    const tracking = createTracking();
    tracking.getStatus.mockResolvedValue({...grantedStatus, permission: 'approximate'});
    const manager = new DriverLocationSessionManager(tracking);
    await expect(manager.goOnline({sessionId: 'session-1', locationSharingAuthorized: true})).rejects.toThrow(
      'Location permission must be granted',
    );
    expect(tracking.start).not.toHaveBeenCalled();
  });

  it('starts only the authorized Online session', async () => {
    const tracking = createTracking();
    const manager = new DriverLocationSessionManager(tracking);
    await manager.goOnline({sessionId: 'session-42', locationSharingAuthorized: true});
    expect(tracking.start).toHaveBeenCalledWith('session-42');
  });

  it('stops collection when the driver goes Offline', async () => {
    const tracking = createTracking();
    await new DriverLocationSessionManager(tracking).goOffline();
    expect(tracking.stop).toHaveBeenCalledTimes(1);
  });

  it('fails closed when native tracking cannot start', async () => {
    const tracking = createTracking();
    tracking.start.mockRejectedValue(new Error('native start failed'));
    const manager = new DriverLocationSessionManager(tracking);
    await expect(manager.goOnline({sessionId: 'session-42', locationSharingAuthorized: true})).rejects.toThrow('native start failed');
    expect(tracking.stop).toHaveBeenCalledTimes(1);
  });

  it('surfaces cleanup failure when native start partially fails', async () => {
    const tracking = createTracking();
    tracking.start.mockRejectedValue(new Error('native start failed'));
    tracking.stop.mockRejectedValue(new Error('native stop failed'));
    const manager = new DriverLocationSessionManager(tracking);

    await expect(manager.goOnline({sessionId: 'session-42', locationSharingAuthorized: true})).rejects.toThrow(
      'Native tracking failed to start and cleanup could not be confirmed.',
    );
    expect(tracking.stop).toHaveBeenCalledTimes(1);
  });

  it('serializes Online and Offline transitions', async () => {
    const tracking = createTracking();
    let releaseStart: (() => void) | undefined;
    let signalStartEntered: (() => void) | undefined;
    const startEntered = new Promise<void>(resolve => { signalStartEntered = resolve; });
    tracking.start.mockImplementation(() => new Promise<void>(resolve => {
      releaseStart = resolve;
      signalStartEntered?.();
    }));
    const manager = new DriverLocationSessionManager(tracking);
    const online = manager.goOnline({sessionId: 'session-42', locationSharingAuthorized: true});
    const offline = manager.goOffline();
    await startEntered;
    expect(tracking.stop).not.toHaveBeenCalled();
    releaseStart?.();
    await Promise.all([online, offline]);
    expect(tracking.start).toHaveBeenCalledTimes(1);
    expect(tracking.stop).toHaveBeenCalledTimes(1);
  });
});
