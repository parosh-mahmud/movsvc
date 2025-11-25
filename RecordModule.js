// RecordModule.js
import { NativeModules, Platform } from 'react-native';
const { ScreenRecorder } = NativeModules;

export default {
  startScreenRecording: () => {
    if (Platform.OS !== 'android') {
      console.warn('Screen recording is only supported on Android');
      return Promise.reject(new Error('Not supported on this platform'));
    }
    return ScreenRecorder.startScreenRecording();
  },
  stopScreenRecording: () => {
    if (Platform.OS !== 'android') {
      console.warn('Screen recording is only supported on Android');
      return Promise.reject(new Error('Not supported on this platform'));
    }
    return ScreenRecorder.stopScreenRecording();
  },
};
