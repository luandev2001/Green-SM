import type {TurboModule} from 'react-native';
import {TurboModuleRegistry} from 'react-native';

export interface Spec extends TurboModule {
  getStatus(): Promise<string>;
  requestPermission(): Promise<string>;
  start(sessionId: string): Promise<void>;
  stop(): Promise<void>;
  getPendingBatch(limit: number): Promise<string>;
  acknowledgeBatch(sequenceThrough: number): Promise<void>;
}

export default TurboModuleRegistry.getEnforcing<Spec>('NativeLocationTracking');
