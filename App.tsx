import { StatusBar, StyleSheet, useColorScheme, } from 'react-native';
import {
  SafeAreaProvider,
  SafeAreaView
} from 'react-native-safe-area-context';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { NavigationContainer } from '@react-navigation/native';
import HomeScreen from './appScreens/mainScreens/homeScreen';
import EmergencyContactsScreen from './appScreens/mainScreens/emergencyContactsScreen';
import Ionicons from 'react-native-vector-icons/Ionicons';


function App() {
  const isDarkMode = useColorScheme() === 'dark';
  const Tab = createBottomTabNavigator();

  return (
    <SafeAreaProvider>
      <StatusBar barStyle={isDarkMode ? 'light-content' : 'dark-content'} />
      <SafeAreaView style={{ flex: 1 }}>
        <NavigationContainer>
          <Tab.Navigator
            screenOptions={{
              headerShown : false
            }}
          >
            <Tab.Screen name="Home" component={HomeScreen} />
            <Tab.Screen name="emergency" component={EmergencyContactsScreen} />
          </Tab.Navigator>
        </NavigationContainer>
      </SafeAreaView>
    </SafeAreaProvider>
  );
}

export default App;
