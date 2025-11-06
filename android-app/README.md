# Smart Ticket Android App

## Overview
This is the Android application component of the Smart Ticket Verification System. It displays virtual tickets and uses NFC detection to trigger verification via WiFi communication with the ESP8266 hardware.

## Features
- View list of active and verified tickets
- Display ticket details (profile image, name, destination, Ticket ID, OTP)
- Vibration pattern simulation (500ms + 20x 30ms pattern)
- NFC detection to trigger WiFi transmission
- Sends Ticket ID and OTP to ESP8266 for verification

## Setup Instructions

### 1. Import Project in Android Studio
1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to the `android-app/SmartTicket` folder
4. Click "OK" and wait for Gradle sync

### 2. Configure Server URL
Edit `app/src/main/java/com/smartticket/app/network/ApiService.kt`:
```kotlin
private const val BASE_URL = "http://YOUR_LAPTOP_IP:5000/"
```
Replace `YOUR_LAPTOP_IP` with your laptop's local IP address (e.g., 192.168.43.100)

### 3. Configure ESP8266 URL
Edit `app/src/main/java/com/smartticket/app/utils/VerificationManager.kt`:
```kotlin
private const val ESP8266_URL = "http://YOUR_ESP8266_IP/"
```
Replace `YOUR_ESP8266_IP` with your ESP8266's IP address after it connects to WiFi

### 4. Build APK
1. In Android Studio, go to: Build → Build Bundle(s) / APK(s) → Build APK(s)
2. Wait for build to complete
3. Click "locate" in the notification to find the APK file
4. Transfer APK to your phone and install

## Permissions Required
- INTERNET - To communicate with server and ESP8266
- VIBRATE - For vibration pattern
- NFC - To detect NFC card tap

## Usage
1. Open the app
2. Pull down to refresh and load tickets from server
3. Tap on a ticket to view details
4. Tap "VERIFY TICKET" button
5. Phone will vibrate with the pattern
6. Touch NFC card to phone to trigger verification
7. ESP8266 will receive data and validate

## Important Notes
- Make sure your phone, laptop, and ESP8266 are all on the same WiFi network: "vivo X80 Pro"
- NFC must be enabled in phone settings
- The app requires Android 5.0 (API 21) or higher
