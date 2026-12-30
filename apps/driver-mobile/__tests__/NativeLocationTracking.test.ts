jest.mock('../specs/NativeLocationTracking', () => ({
  __esModule: true,
  default: {
    getStatus: jest.fn(),
    requestPermission: jest.fn(),
    start: jest.fn(),
    stop: jest.fn(),
    getPendingBatch: jest.fn(),
    acknowledgeBatch: jest.fn(),
  },
}));

import NativeLocationTrackingModule from '../specs/NativeLocationTracking';
import {nativeLocationTracking} from '../src/location/NativeLocationTracking';

const native = jest.mocked(NativeLocationTrackingModule);

describe('nativeLocationTracking adapter', () => {
  beforeEach(() => jest.clearAllMocks());

  it('parses a valid tracking status', async () => {
    native.getStatus.mockResolvedValue(JSON.stringify({
      state: 'active',
      permission: 'background',
      lastRecordedAt: '2026-12-30T05:00:00.000Z',
      reason: null,
    }));

    await expect(nativeLocationTracking.getStatus()).resolves.toEqual({
      state: 'active',
      permission: 'background',
      lastRecordedAt: '2026-12-30T05:00:00.000Z',
      reason: null,
    });
  });

  it('rejects malformed status payloads', async () => {
    native.getStatus.mockResolvedValue('{"state":"unknown","permission":"background"}');
    await expect(nativeLocationTracking.getStatus()).rejects.toThrow('unsupported tracking status');
  });

  it('validates persisted location records before exposing them to JavaScript', async () => {
    native.getPendingBatch.mockResolvedValue(JSON.stringify([{
      sequence: 7,
      sessionId: 'session-7',
      latitude: 21.0285,
      longitude: 105.8542,
      accuracyMeters: 8,
      speedMetersPerSecond: null,
      headingDegrees: null,
      recordedAt: '2026-12-30T05:00:00.000Z',
    }]));

    const batch = await nativeLocationTracking.getPendingBatch(100);
    expect(batch).toHaveLength(1);
    expect(native.getPendingBatch).toHaveBeenCalledWith(100);
  });

  it('rejects invalid coordinates in persisted location records', async () => {
    native.getPendingBatch.mockResolvedValue(JSON.stringify([{
      sequence: 7,
      sessionId: 'session-7',
      latitude: 120,
      longitude: 105.8542,
      accuracyMeters: null,
      speedMetersPerSecond: null,
      headingDegrees: null,
      recordedAt: '2026-12-30T05:00:00.000Z',
    }]));

    await expect(nativeLocationTracking.getPendingBatch(100)).rejects.toThrow('invalid location batch');
  });

  it('caps requested batch size to the native maximum', async () => {
    native.getPendingBatch.mockResolvedValue('[]');
    await nativeLocationTracking.getPendingBatch(1000);
    expect(native.getPendingBatch).toHaveBeenCalledWith(500);
  });

  it('rejects unsafe acknowledgement sequences', async () => {
    await expect(nativeLocationTracking.acknowledgeBatch(Number.MAX_SAFE_INTEGER + 1)).rejects.toThrow('safe integer');
    expect(native.acknowledgeBatch).not.toHaveBeenCalled();
  });
});
