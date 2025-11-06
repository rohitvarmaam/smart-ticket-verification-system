# Complete Setup Guide - Smart Ticket Verification System

This guide will walk you through setting up all three components of your college project.

## Prerequisites

### Hardware Required
- ✅ ESP8266 ESP-12E module
- ✅ 16x2 I2C LCD Display (you have this)
- ✅ Android smartphone with NFC
- ✅ Laptop/computer
- ✅ USB cable for ESP8266
- ✅ NFC card/tag
- ✅ Jumper wires

### Software Required
- Python 3.11+
- Docker (optional, for containerized deployment)
- Android Studio Arctic Fox or newer
- Arduino IDE 1.8.x or 2.x
- Git (to push code to repository)

## Part 1: Web Server Setup (5 minutes)

### Method A: Using Python Directly

1. **Install Dependencies**
   ```bash
   cd server
   pip install -r requirements.txt
   ```

2. **Find Your Laptop IP Address**
   
   **Windows:**
   ```cmd
   ipconfig
   ```
   Look for "IPv4 Address" (e.g., 192.168.43.100)
   
   **Mac/Linux:**
   ```bash
   ifconfig
   # or
   ip addr show
   ```
   Look for "inet" address (e.g., 192.168.43.100)
   
   **IMPORTANT:** Write down this IP address - you'll need it for Android app and ESP8266!

3. **Start Server**
   ```bash
   python app.py
   ```

4. **Test Server**
   - Open browser: http://localhost:5000
   - You should see "Smart Ticket System" interface
   - Also test from phone: http://YOUR_LAPTOP_IP:5000

### Method B: Using Docker

1. **Start with Docker Compose**
   ```bash
   docker-compose up
   ```

2. **Access Server**
   - Local: http://localhost:5000
   - From phone: http://YOUR_LAPTOP_IP:5000

## Part 2: ESP8266 Setup (15 minutes)

### Step 1: Install Arduino IDE

1. Download Arduino IDE from: https://www.arduino.cc/en/software
2. Install and open Arduino IDE

### Step 2: Add ESP8266 Board Support

1. Open Arduino IDE
2. Go to: **File → Preferences**
3. In "Additional Boards Manager URLs", paste:
   ```
   http://arduino.esp8266.com/stable/package_esp8266com_index.json
   ```
4. Click **OK**
5. Go to: **Tools → Board → Boards Manager**
6. Search for "**esp8266**"
7. Install "**ESP8266 by ESP8266 Community**"
8. Wait for installation to complete

### Step 3: Install Required Libraries

1. Go to: **Sketch → Include Library → Manage Libraries**
2. Install these libraries one by one:

   **a) ArduinoJson**
   - Search: "ArduinoJson"
   - By: Benoit Blanchon
   - Install version 6.x (NOT version 7)

   **b) LiquidCrystal I2C**
   - Search: "LiquidCrystal I2C"
   - By: Frank de Brabander
   - Install

### Step 4: Wire the LCD Display

Connect your 16x2 I2C LCD to ESP8266:

```
LCD Pin    →   ESP8266 Pin
────────────────────────────
VCC        →   3.3V or 5V
GND        →   GND
SDA        →   D2 (GPIO4)
SCL        →   D1 (GPIO5)
```

### Step 5: Configure and Upload Code

1. **Open the sketch**
   - Open `esp8266/ticket_verifier/ticket_verifier.ino` in Arduino IDE

2. **Update Server IP** (Line 20)
   ```cpp
   const char* serverUrl = "http://YOUR_LAPTOP_IP:5000/api/verify";
   ```
   Replace `YOUR_LAPTOP_IP` with the IP you noted earlier

3. **Configure Board Settings**
   - Tools → Board → ESP8266 Boards → **NodeMCU 1.0 (ESP-12E Module)**
   - Tools → Upload Speed → **115200**
   - Tools → CPU Frequency → **80 MHz**
   - Tools → Flash Size → **4M (3M SPIFFS)**

4. **Connect ESP8266**
   - Connect ESP8266 to laptop via USB cable
   - Tools → Port → Select your COM port (Windows: COM3, COM4, etc. | Mac/Linux: /dev/ttyUSB0, etc.)

5. **Upload Code**
   - Click the **Upload** button (→ icon)
   - Wait for "Done uploading" message

6. **Monitor Serial Output**
   - Tools → Serial Monitor
   - Set baud rate to **115200**
   - You should see:
     ```
     Smart Ticket Verification System
     Connecting to WiFi: vivo X80 Pro
     .....
     WiFi Connected!
     IP Address: 192.168.x.x
     HTTP server started
     ```

7. **Note ESP8266 IP Address**
   - The LCD will display the IP address
   - Also shown in Serial Monitor
   - **WRITE THIS DOWN** - you need it for Android app!

### Troubleshooting ESP8266

**LCD shows nothing:**
- Check wiring connections
- Try different I2C address in code (line 19):
  ```cpp
  LiquidCrystal_I2C lcd(0x3F, 16, 2);  // Try 0x3F instead of 0x27
  ```

**WiFi won't connect:**
- Verify WiFi name and password
- Make sure WiFi is 2.4GHz (ESP8266 doesn't support 5GHz)
- Check if ESP8266 is within range

**Upload fails:**
- Check USB cable (use data cable, not charging-only cable)
- Try different USB port
- Press FLASH/BOOT button on ESP8266 during upload
- Select correct COM port

## Part 3: Android App Setup (20 minutes)

### Step 1: Install Android Studio

1. Download from: https://developer.android.com/studio
2. Install Android Studio
3. During setup, install Android SDK and emulator (if asked)

### Step 2: Open Project

1. Open Android Studio
2. Select: **Open an Existing Project**
3. Navigate to: `android-app/SmartTicket`
4. Click **OK**
5. Wait for Gradle sync to complete (this may take 5-10 minutes first time)

### Step 3: Configure IP Addresses

**A) Update Server IP**

1. Open: `app/src/main/java/com/smartticket/app/network/ApiService.kt`
2. Find line 8:
   ```kotlin
   private const val BASE_URL = "http://192.168.1.100:5000/"
   ```
3. Replace `192.168.1.100` with your **laptop IP address**
4. Example:
   ```kotlin
   private const val BASE_URL = "http://192.168.43.100:5000/"
   ```

**B) Update ESP8266 IP**

1. Open: `app/src/main/java/com/smartticket/app/utils/VerificationManager.kt`
2. Find line 13:
   ```kotlin
   private const val ESP8266_URL = "http://192.168.1.101/verify"
   ```
3. Replace `192.168.1.101` with your **ESP8266 IP address** (from LCD display)
4. Example:
   ```kotlin
   private const val ESP8266_URL = "http://192.168.43.150/verify"
   ```

### Step 4: Build APK

1. In Android Studio menu: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. Wait for build to complete (3-5 minutes)
3. When done, click **locate** in the notification
4. You'll find the APK at: `app/build/outputs/apk/debug/app-debug.apk`

### Step 5: Install APK on Phone

**Method A: Direct Transfer**
1. Copy `app-debug.apk` to your phone (via USB, email, or cloud storage)
2. On phone, open the APK file
3. Allow "Install from unknown sources" if prompted
4. Install the app

**Method B: Using ADB**
1. Enable Developer Options on phone (Settings → About → Tap "Build number" 7 times)
2. Enable USB Debugging (Settings → Developer Options → USB Debugging)
3. Connect phone to laptop via USB
4. In Android Studio: **Run → Run 'app'**
5. Select your phone from device list

### Step 6: Enable NFC on Phone

1. Open phone Settings
2. Search for "NFC"
3. Turn ON NFC
4. Turn ON Android Beam (if available)

## Part 4: Complete System Test

### Step 1: Verify All Components Running

- [ ] Flask server running (check http://localhost:5000)
- [ ] ESP8266 connected to WiFi (LCD shows IP address)
- [ ] Android app installed on phone
- [ ] All devices on same WiFi: "vivo X80 Pro"

### Step 2: Create Test Ticket

1. Open web browser: http://YOUR_LAPTOP_IP:5000
2. Click **"Create New Ticket"** (it's actually the first screen)
3. Upload a profile photo
4. Fill in details:
   - **Name**: John Doe
   - **Destination**: Chennai
   - **Ticket ID**: 10101010 (must be exactly 8 binary digits)
   - **OTP**: 11001100 (must be exactly 8 binary digits)
5. Click **"Create New Ticket"**
6. You should see success message

### Step 3: View Ticket in Android App

1. Open "Smart Ticket" app on phone
2. Pull down to refresh
3. You should see your ticket in the list
4. Tap on the ticket to view details
5. Verify all information is correct

### Step 4: Test Verification Flow

1. In ticket detail screen, tap **"VERIFY TICKET"** button
2. Phone should vibrate with pattern:
   - 500ms continuous vibration
   - Followed by 20 short bursts (simulating binary data)
3. You should see toast: "Tap NFC card to complete verification"
4. **Touch NFC card/tag to back of phone**
5. You should see toast: "NFC Detected! Sending data..."
6. **Look at ESP8266 LCD:**
   - Should show "Verifying... Please Wait"
   - Then show "VERIFIED! Valid Ticket" (if successful)
7. After 5 seconds, LCD returns to "Ready to Verify"

### Step 5: Test Invalid Ticket

1. Try scanning the same ticket again
2. ESP8266 should show "INVALID! Fake Ticket" (ticket already used)

## Part 5: Demonstration Tips for Presentation

### What to Show

1. **Web Interface**: Show how easy it is to create tickets
2. **Android App**: Show ticket list and beautiful UI
3. **Verification Process**: 
   - Click verify → vibration pattern
   - Tap NFC → instant validation
   - ESP8266 LCD displays result
4. **Security**: Show that used tickets are rejected

### Common Demo Issues

**Phone can't connect to server:**
- Make sure phone WiFi is on
- Disable mobile data temporarily
- Check firewall on laptop (allow port 5000)

**NFC not detected:**
- Try different positions on phone back
- Some phones have NFC reader at top, some at middle
- Use a known working NFC card

**ESP8266 offline:**
- Check WiFi connection
- Verify power supply
- Restart ESP8266 if needed

## Part 6: Pushing to Git (Optional)

If you want to push this to your Git repository:

```bash
# Initialize git (if not already done)
git init

# Add all files
git add .

# Commit
git commit -m "Initial commit - Smart Ticket Verification System"

# Add remote (replace with your GitHub URL)
git remote add origin https://github.com/YOUR_USERNAME/smart-ticket.git

# Push
git push -u origin main
```

## IP Address Summary Sheet

Use this to track all IP addresses:

```
┌─────────────────────────────────────────┐
│     IP ADDRESS CONFIGURATION            │
├─────────────────────────────────────────┤
│                                         │
│ WiFi Network: vivo X80 Pro              │
│ Password: r2345678                      │
│                                         │
│ Laptop IP:    192.168.___._____         │
│ ESP8266 IP:   192.168.___._____         │
│                                         │
│ Update these IPs in:                    │
│ ✓ Android: ApiService.kt (line 8)      │
│ ✓ Android: VerificationManager.kt (13) │
│ ✓ ESP8266: ticket_verifier.ino (20)    │
│                                         │
└─────────────────────────────────────────┘
```

## Binary Ticket ID & OTP Examples

Remember: Must be exactly 8 digits of 0s and 1s!

**Valid Examples:**
- 00000000
- 11111111
- 10101010
- 11001100
- 01010101

**Invalid Examples:**
- 1010101 (only 7 digits)
- 101010101 (9 digits)
- 12345678 (contains non-binary digits)
- ABCD1234 (contains letters)

## Support & Troubleshooting

Check the detailed README files:
- Main: `README.md`
- ESP8266: `esp8266/README.md`
- Android: `android-app/README.md`

## Quick Reference Commands

**Start Server:**
```bash
cd server
python app.py
```

**Build Android APK:**
```
Android Studio → Build → Build APK(s)
```

**Upload ESP8266:**
```
Arduino IDE → Upload (→ button)
```

**View Serial Monitor:**
```
Arduino IDE → Tools → Serial Monitor (115200 baud)
```

---

**Good luck with your presentation!** 🎓🎫

The system demonstrates:
- ✅ Web-based ticket management
- ✅ Mobile app integration
- ✅ NFC detection
- ✅ WiFi communication
- ✅ Hardware validation with LCD display
- ✅ OTP-based security
- ✅ Prevention of ticket reuse
