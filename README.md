# Smart Ticket Verification System

A college hardware project implementing a smart ticket verification system using:
- **Web Server** (Flask) - Ticket management and API
- **Android App** (Kotlin) - Mobile ticket display and verification
- **ESP8266 Hardware** - Physical verification with LCD display

## Project Overview

This system prevents ticket fraud by using OTP-based verification with a physical hardware component. The workflow:

1. **Ticket Creation**: Create virtual tickets on the web server with profile photo, name, destination, 8-bit Ticket ID, and 8-bit OTP
2. **Ticket Display**: Android app displays tickets to passengers
3. **Verification**: 
   - User clicks "Verify" → phone vibrates with binary pattern
   - User taps NFC card → triggers WiFi transmission to ESP8266
   - ESP8266 validates with server and displays "Verified" or "Invalid" on LCD

## System Components

### 1. Web Server (Flask)
Location: `server/`

**Features:**
- Create tickets with image upload
- Store tickets in SQLite database
- REST API for ticket management
- Verification endpoint for ESP8266

**Run Locally:**
```bash
cd server
python app.py
```

**Run with Docker:**
```bash
docker-compose up
```

Access at: http://localhost:5000

### 2. Android App (Kotlin)
Location: `android-app/SmartTicket/`

**Features:**
- List all tickets (active and verified)
- View ticket details
- Vibration pattern (500ms + 20x 30ms binary pattern)
- NFC detection
- WiFi communication with ESP8266

**Setup:**
1. Open `android-app/SmartTicket` in Android Studio
2. Update server IP in `app/src/main/java/com/smartticket/app/network/ApiService.kt`
3. Update ESP8266 IP in `app/src/main/java/com/smartticket/app/utils/VerificationManager.kt`
4. Build APK: Build → Build Bundle(s) / APK(s) → Build APK(s)
5. Install APK on Android phone

See: `android-app/README.md` for detailed instructions

### 3. ESP8266 Firmware (Arduino)
Location: `esp8266/`

**Hardware:**
- ESP8266 ESP-12E module
- 16x2 I2C LCD Display

**Setup:**
1. Install Arduino IDE
2. Add ESP8266 board support
3. Install libraries: ArduinoJson, LiquidCrystal I2C
4. Update server IP in `ticket_verifier.ino`
5. Upload to ESP8266

See: `esp8266/README.md` for detailed instructions

## Network Configuration

**All devices must be on the same WiFi network:**
- **SSID**: vivo X80 Pro
- **Password**: r2345678

**Required IP Configuration:**
1. Find your laptop's IP address
2. Update in Android app: `ApiService.kt` (line 8)
3. Update in ESP8266: `ticket_verifier.ino` (line 20)
4. After ESP8266 connects, note its IP from LCD
5. Update in Android app: `VerificationManager.kt` (line 13)

## Quick Start Guide

### Step 1: Start Web Server
```bash
# Option A: Direct Python
cd server
python app.py

# Option B: Docker
docker-compose up
```

Access: http://localhost:5000

### Step 2: Create Tickets
1. Open web interface
2. Click "Create New Ticket"
3. Upload profile photo
4. Enter name, destination, Ticket ID (8-bit binary), OTP (8-bit binary)
5. Click "Create New Ticket"

### Step 3: Build Android App
1. Open `android-app/SmartTicket` in Android Studio
2. Update IP addresses (server and ESP8266)
3. Build APK
4. Install on phone

### Step 4: Upload ESP8266 Firmware
1. Open `esp8266/ticket_verifier/ticket_verifier.ino` in Arduino IDE
2. Update server IP address
3. Upload to ESP8266
4. Note ESP8266 IP from LCD display
5. Update Android app with ESP8266 IP

### Step 5: Test the System
1. Open Android app
2. Pull down to refresh tickets
3. Tap a ticket to view details
4. Click "VERIFY TICKET" (phone vibrates)
5. Tap NFC card to phone
6. ESP8266 receives data and displays verification result

## API Endpoints

### GET /api/tickets
Get all tickets
```json
Response: [
  {
    "id": 1,
    "name": "John Doe",
    "destination": "Chennai",
    "ticket_id": "10101010",
    "otp": "11001100",
    "image": "base64_encoded_image",
    "verified": false,
    "created_at": "2025-11-06 10:30:00"
  }
]
```

### POST /api/tickets
Create new ticket
```json
Request: {
  "name": "John Doe",
  "destination": "Chennai",
  "ticket_id": "10101010",
  "otp": "11001100",
  "image": "data:image/jpeg;base64,..."
}
```

### POST /api/verify
Verify ticket (called by ESP8266)
```json
Request: {
  "ticket_id": "10101010",
  "otp": "11001100"
}

Response: {
  "valid": true,
  "message": "Verified",
  "name": "John Doe",
  "destination": "Chennai"
}
```

## Data Format

**Ticket ID**: 8-bit binary (e.g., `10101010`)
**OTP**: 8-bit binary (e.g., `11001100`)

Binary only contains 0s and 1s, exactly 8 characters.

## Vibration Pattern

When "VERIFY TICKET" is clicked:
1. Vibrate for 500ms continuously
2. For each bit in Ticket ID + OTP (16 bits total):
   - If bit is `1`: Vibrate for 30ms
   - If bit is `0`: Pause for 30ms
   - Gap of 30ms between bits

## Troubleshooting

### Web Server Won't Start
- Check if port 5000 is available
- Verify Python and Flask are installed
- Check server logs for errors

### Android App Can't Connect
- Verify server IP is correct
- Ensure phone and laptop are on same WiFi
- Check if server is running
- Disable phone's mobile data

### ESP8266 Can't Connect
- Verify WiFi credentials
- Check if WiFi is 2.4GHz (ESP8266 doesn't support 5GHz)
- Ensure ESP8266 is in range
- Check Serial Monitor for connection logs

### NFC Not Working
- Enable NFC in phone settings
- Use any NFC card/tag
- Ensure phone supports NFC
- Try tapping card in different positions

### LCD Not Displaying
- Check I2C connections (SDA → D2, SCL → D1)
- Verify I2C address (try 0x27 or 0x3F)
- Run I2C scanner to find correct address
- Check power connections

## Project Structure
```
.
├── server/                    # Flask web server
│   ├── app.py                # Main Flask application
│   ├── templates/
│   │   └── index.html        # Web interface
│   └── requirements.txt      # Python dependencies
├── android-app/              # Android application
│   └── SmartTicket/          # Android Studio project
│       └── app/
│           └── src/main/
│               ├── java/     # Kotlin source files
│               └── res/      # Resources and layouts
├── esp8266/                  # ESP8266 firmware
│   ├── ticket_verifier/
│   │   └── ticket_verifier.ino  # Arduino code
│   └── README.md            # ESP8266 setup guide
├── uploads/                  # Ticket profile images
├── Dockerfile               # Docker configuration
├── docker-compose.yml       # Docker Compose config
└── README.md               # This file
```

## Technologies Used

- **Backend**: Python 3.11, Flask, SQLite
- **Frontend**: HTML, CSS, JavaScript
- **Mobile**: Kotlin, Android SDK, Retrofit, NFC API
- **Hardware**: ESP8266 ESP-12E, Arduino IDE, ArduinoJson, LiquidCrystal I2C
- **Deployment**: Docker, Docker Compose

## License

This is a college project for educational purposes.

## Author

College Student - Hardware Project Demonstration

## Demo Flow

1. **Ticket Purchase Simulation**: Create ticket on web server
2. **Ticket Display**: View ticket in Android app
3. **Verification Request**: Click verify → vibration pattern
4. **NFC Trigger**: Tap NFC card (simulates vibration sensor)
5. **WiFi Transmission**: App sends data to ESP8266
6. **Server Validation**: ESP8266 validates with Flask server
7. **Result Display**: LCD shows "Verified" or "Invalid"

This demonstrates the complete ticket verification system without relying on the vibration sensor (which doesn't work perfectly), using NFC as a trigger mechanism for the presentation.
