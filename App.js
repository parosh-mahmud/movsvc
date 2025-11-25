// App.js
import React, { useEffect, useState } from 'react';
import { View, Text, Button, Alert, Platform, PermissionsAndroid, StyleSheet, ScrollView, ActivityIndicator } from 'react-native';
import RecordModule from './RecordModule';
import { NativeEventEmitter, NativeModules } from 'react-native';
import storage from '@react-native-firebase/storage';

export default function App() {
  const [consent, setConsent] = useState(false);
  const [recording, setRecording] = useState(false);
  const [lastFile, setLastFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState(0);
  const [downloadURL, setDownloadURL] = useState(null);

  useEffect(() => {
    const emitter = new NativeEventEmitter(NativeModules.ScreenRecorder);
    const subStart = emitter.addListener('onRecordingStarted', () => {
      console.log('Recording started');
      setRecording(true);
    });
    const subStop = emitter.addListener('onRecordingStopped', (payload) => {
      console.log('Recording stopped:', payload);
      setRecording(false);
      if (payload && payload.filePath) {
        setLastFile(payload.filePath);
        Alert.alert('Recording saved', payload.filePath);
      }
    });
    const subError = emitter.addListener('onRecordingError', (payload) => {
      console.error('Recording error:', payload);
      Alert.alert('Recording error', payload?.message || 'Unknown error');
      setRecording(false);
    });

    return () => {
      subStart.remove();
      subStop.remove();
      subError.remove();
    };
  }, []);

  async function requestAudioPermission() {
    if (Platform.OS !== 'android') return true;
    const granted = await PermissionsAndroid.request(
      PermissionsAndroid.PERMISSIONS.RECORD_AUDIO,
      {
        title: 'Microphone permission',
        message: 'App needs access to microphone to include audio in recordings.',
        buttonPositive: 'OK'
      }
    );
    return granted === PermissionsAndroid.RESULTS.GRANTED;
  }

  async function onStart() {
    if (!consent) {
      Alert.alert('Consent required', 'You must agree before recording.');
      return;
    }
    const ok = await requestAudioPermission();
    if (!ok) {
      Alert.alert('Permission denied', 'Microphone permission is required.');
      return;
    }
    RecordModule.startScreenRecording();
  }

  function onStop() {
    RecordModule.stopScreenRecording();
  }

  async function uploadToFirebase() {
    if (!lastFile) {
      Alert.alert('Error', 'No file to upload');
      return;
    }

    try {
      setUploading(true);
      setUploadProgress(0);
      setDownloadURL(null);

      // Create a unique filename using timestamp
      const timestamp = new Date().getTime();
      const filename = `screen_recordings/${timestamp}_recording.mp4`;

      // Create reference to Firebase Storage
      const reference = storage().ref(filename);

      // Upload file with progress tracking
      const task = reference.putFile(lastFile);

      task.on('state_changed', (taskSnapshot) => {
        const progress = (taskSnapshot.bytesTransferred / taskSnapshot.totalBytes) * 100;
        setUploadProgress(Math.round(progress));
        console.log(`Upload progress: ${progress}%`);
      });

      await task;

      // Get download URL
      const url = await reference.getDownloadURL();
      setDownloadURL(url);

      setUploading(false);
      Alert.alert(
        'Upload Complete',
        'Your recording has been uploaded successfully!',
        [
          { text: 'OK' }
        ]
      );

      console.log('File uploaded successfully. Download URL:', url);
    } catch (error) {
      setUploading(false);
      console.error('Upload error:', error);
      Alert.alert('Upload Error', error.message || 'Failed to upload file');
    }
  }

  return (
    <ScrollView style={styles.container}>
      <View style={styles.content}>
        <Text style={styles.title}>Screen Recorder with Firebase</Text>
        <Text style={styles.description}>
          This app records your screen and microphone AFTER you tap Start. A visible notification will appear while recording.
        </Text>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Step 1: Give Consent</Text>
          <Button
            title={consent ? 'Consent Given ✅' : 'Give Consent'}
            onPress={() => setConsent(true)}
            disabled={consent}
            color={consent ? '#4CAF50' : '#2196F3'}
          />
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Step 2: Start Recording</Text>
          <Button
            title={recording ? 'Recording...' : 'Start Recording'}
            onPress={onStart}
            disabled={recording || !consent}
            color="#FF5722"
          />
        </View>

        <View style={styles.section}>
          <Text style={styles.sectionTitle}>Step 3: Stop Recording</Text>
          <Button
            title="Stop Recording"
            onPress={onStop}
            disabled={!recording}
            color="#F44336"
          />
        </View>

        {lastFile && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Recording Saved</Text>
            <Text style={styles.filePath} numberOfLines={2}>{lastFile}</Text>

            <View style={styles.uploadSection}>
              <Button
                title={uploading ? 'Uploading...' : 'Upload to Firebase'}
                onPress={uploadToFirebase}
                disabled={uploading || !lastFile}
                color="#9C27B0"
              />
            </View>
          </View>
        )}

        {uploading && (
          <View style={styles.section}>
            <Text style={styles.progressText}>Upload Progress: {uploadProgress}%</Text>
            <ActivityIndicator size="large" color="#9C27B0" />
          </View>
        )}

        {downloadURL && (
          <View style={styles.section}>
            <Text style={styles.sectionTitle}>Upload Complete! ✅</Text>
            <Text style={styles.urlText} numberOfLines={3}>{downloadURL}</Text>
          </View>
        )}

        <View style={styles.footer}>
          <Text style={styles.footerText}>
            Note: Recording requires screen capture permission (system dialog) and microphone permission.
          </Text>
        </View>
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f5f5f5',
  },
  content: {
    padding: 20,
    paddingTop: 40,
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 10,
  },
  description: {
    fontSize: 14,
    color: '#666',
    lineHeight: 20,
    marginBottom: 20,
  },
  section: {
    backgroundColor: '#fff',
    padding: 15,
    borderRadius: 8,
    marginBottom: 15,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  sectionTitle: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
    marginBottom: 10,
  },
  filePath: {
    fontSize: 12,
    color: '#666',
    backgroundColor: '#f0f0f0',
    padding: 10,
    borderRadius: 4,
    marginBottom: 10,
  },
  uploadSection: {
    marginTop: 10,
  },
  progressText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#9C27B0',
    marginBottom: 10,
    textAlign: 'center',
  },
  urlText: {
    fontSize: 11,
    color: '#4CAF50',
    backgroundColor: '#e8f5e9',
    padding: 10,
    borderRadius: 4,
  },
  footer: {
    marginTop: 20,
    padding: 15,
    backgroundColor: '#fff3cd',
    borderRadius: 8,
  },
  footerText: {
    fontSize: 12,
    color: '#856404',
    lineHeight: 18,
  },
});
