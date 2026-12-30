jest.mock('../../specs/NativeLocationTracking', () => ({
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

import NativeLocationTrackingModule from '../../specs/NativeLocationTracking';
import {nativeLocationTracking} from './NativeLocationTracking';

const nativeModule = jest.mocked(NativeLocationTrackingModule);

describe('nativeLocationTracking adapter', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it('parses a valid native tracking status', async () => {
    nativeModule.getStatus.mockResolvedValue(
      JSON.stringify({
        state: 'active',
        permission: 'foreground',
        lastRecordedAt: '2026-12-30T09:00:00.000Z',
        reason: null,
      }),
    );

    await expect(nativeLocationTracking.getStatus()).resolves.toEqual({
      state: 'active',
      permission: 'foreground',
      lastRecordedAt: '2026-12-30T09:00:00.000Z',
      reason: null,
    });
  });

  it('rejects a blank tracking session before calling native code', async () => {
    await expect(nativeLocationTracking.start('  ')).rejects.toThrow(
      'An authorized tracking session ID is required.',
    );
    expect(nativeModule.start).not.toHaveBeenCalled();
  });

  it('caps pending batch reads at 500 records', async () => {
    nativeModule.getPendingBatch.mockResolvedValue('[]');

    await expect(nativeLocationTracking.getPendingBatch(2_000)).resolves.toEqual([]);
    expect(nativeModule.getPendingBatch).toHaveBeenCalledWith(500);
  });

  it('rejects malformed native location records', async () => {
    nativeModule.getPendingBatch.mockResolvedValue('[{"latitude": "invalid"}]');

    await expect(nativeLocationTracking.getPendingBatch(10)).rejects.toThrow(
      'Native location module returned an invalid pending location batch.',
    );
  });

  it('rejects invalid queue acknowledgement sequences', async () => {
    await expect(nativeLocationTracking.acknowledgeBatch(-1)).rejects.toThrow(
      'Acknowledgement sequence must be a non-negative safe integer.',
    );
    expect(nativeModule.acknowledgeBatch).not.toHaveBeenCalled();
  });
});
