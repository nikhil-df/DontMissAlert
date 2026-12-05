// import { StatusBar, StyleSheet, useColorScheme, } from 'react-native';
// import {
//   SafeAreaProvider,
//   SafeAreaView
// } from 'react-native-safe-area-context';
// import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
// import { NavigationContainer } from '@react-navigation/native';
// import HomeScreen from './appScreens/mainScreens/homeScreen';
// import EmergencyContactsScreen from './appScreens/mainScreens/emergencyContactsScreen';


// function App() {
//   const isDarkMode = useColorScheme() === 'dark';
//   const Tab = createBottomTabNavigator();

//   return (
//     <SafeAreaProvider>
//       <StatusBar barStyle={isDarkMode ? 'light-content' : 'dark-content'} />
//       <SafeAreaView style={{ flex: 1 }}>
//         <NavigationContainer>
//           <Tab.Navigator
//             screenOptions={{
//               headerShown : false
//             }}
//           >
//             <Tab.Screen name="Home" component={HomeScreen} />
//             <Tab.Screen name="emergency" component={EmergencyContactsScreen} />
//           </Tab.Navigator>
//         </NavigationContainer>
//       </SafeAreaView>
//     </SafeAreaProvider>
//   );
// }

// export default App;

import React, { useEffect, useState } from 'react';
import { Button, Platform, Text, View, NativeModules, NativeEventEmitter, PermissionsAndroid, Alert } from 'react-native';

const { NotificationNative } = NativeModules;
const emitter = new NativeEventEmitter(NotificationNative);

export default function App() {
  const [granted, setGranted] = useState(false);

  useEffect(() => {
    // Android 13+ needs POST_NOTIFICATIONS runtime permission
    async function init() {
      if (Platform.OS === 'android' && Platform.Version >= 33) {
        const res = await PermissionsAndroid.request(PermissionsAndroid.PERMISSIONS.POST_NOTIFICATIONS);
        if (res !== PermissionsAndroid.RESULTS.GRANTED) {
          Alert.alert('Permission required', 'Please allow notifications so the alarm can run.');
        }
      }

      const ok = await NotificationNative.isNotificationAccessGranted();
      setGranted(ok);

      const sub = emitter.addListener('onNotification', (n) => {
        // purely for debugging / UI
        console.log('Notification:', n);
      });
      return () => sub.remove();
    }
    init();
  }, []);

  const openAccess = async () => {
    NotificationNative.openNotificationAccessSettings();
  };

  const saveTargets = async () => {
    // Example list — you will collect from user UI
    const targets = ['Alice', 'Bob', 'Delivery', 'Bank'];
    NotificationNative.setTargets(targets);
    Alert.alert('Saved', `Targets:\n${targets.join(', ')}`);
  };

  const enable = () => NotificationNative.setEnabled(true);
  const disable = () => NotificationNative.setEnabled(false);

  return (
    <View style={{ flex: 1, gap: 12, padding: 24, justifyContent: 'center' }}>
      <Text style={{ fontSize: 18, fontWeight: '600' }}>
        Notification → Alarm
      </Text>
      <Text>Access granted: {granted ? 'Yes' : 'No'}</Text>

      <Button title="1) Grant Notification Access" onPress={openAccess} />
      <Button title="2) Save Target Names" onPress={saveTargets} />
      <Button title="Enable Alarm Filter" onPress={enable} />
      <Button title="Disable Alarm Filter" onPress={disable} />
      <Button title="Test Alarm" onPress={() => NotificationNative.triggerTestAlarm('Test Alarm', 'This is only a test.')} />
      <Button title="Stop Alarm" onPress={() => NotificationNative.stopAlarm()} />
    </View>
  );
}
