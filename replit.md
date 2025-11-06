# Smart Ticket Verification System

## Project Overview
A college hardware project implementing a smart ticket verification system combining:
- Web server (Flask) for ticket management
- Android app for ticket display and verification
- ESP8266 (ESP-12E) hardware with 16x2 I2C LCD display

## System Architecture

### Components
1. **Web Server (Flask)** - Ticket creation, management, and validation API
   - SQLite database for ticket storage
   - REST API endpoints for CRUD operations
   - Image upload support (Base64 encoding)
   - OTP verification with one-time use enforcement

2. **Android App (Kotlin)** - Mobile ticket display and verification trigger
   - Ticket list view (RecyclerView)
   - Ticket detail view with all information
   - Vibration pattern generator (500ms + 20x 30ms binary encoding)
   - NFC detection to trigger verification
   - WiFi communication with ESP8266

3. **ESP8266 Hardware (Arduino/C++)** - Physical ticket validator
   - Connects to WiFi: "vivo X80 Pro"
   - 16x2 I2C LCD display for verification results
   - Receives verification requests from Android app
   - Validates with Flask server via HTTP
   - Displays "Verified" or "Invalid" on LCD

### Communication Flow
- All devices connect via WiFi: "vivo X80 Pro" (password: r2345678)
- Android app fetches tickets from Flask server via REST API
- User clicks "Verify" → vibration pattern plays (simulating binary transmission)
- User taps NFC card → triggers WiFi transmission from app to ESP8266
- ESP8266 receives Ticket ID + OTP and validates with Flask server
- Server checks if ticket exists and hasn't been used
- ESP8266 displays result on LCD and marks ticket as verified

### Data Format
- **Ticket ID**: 8-bit binary (e.g., "10101010")
- **OTP**: 8-bit binary (e.g., "11001100")
- **Additional fields**: Name, Destination, Profile Image (Base64)
- **Verification status**: Boolean (prevents ticket reuse)

## Project Structure
```
.
├── server/                      # Flask web server
│   ├── app.py                  # Main Flask application
│   ├── templates/
│   │   └── index.html          # Web UI for ticket creation
│   └── requirements.txt        # Python dependencies
├── android-app/                # Android application
│   └── SmartTicket/            # Android Studio project
│       └── app/
│           ├── src/main/
│           │   ├── java/com/smartticket/app/
│           │   │   ├── MainActivity.kt
│           │   │   ├── TicketDetailActivity.kt
│           │   │   ├── models/Ticket.kt
│           │   │   ├── network/ApiService.kt
│           │   │   ├── adapters/TicketAdapter.kt
│           │   │   └── utils/VerificationManager.kt
│           │   ├── res/        # Layouts, resources
│           │   └── AndroidManifest.xml
│           └── build.gradle
├── esp8266/                    # ESP8266 firmware
│   ├── ticket_verifier/
│   │   └── ticket_verifier.ino # Arduino code for ESP8266
│   └── README.md               # ESP8266 setup guide
├── uploads/                    # Uploaded ticket images
├── Dockerfile                  # Docker configuration
├── docker-compose.yml          # Docker Compose setup
├── README.md                   # Main documentation
├── SETUP_GUIDE.md             # Complete setup instructions
└── QUICK_REFERENCE.md         # Quick demo reference
```

## Recent Changes
- 2025-11-06: Complete project implementation
  - Created Flask server with SQLite database and REST API
  - Built Android app with NFC detection and vibration patterns
  - Developed ESP8266 firmware with I2C LCD support
  - Added comprehensive documentation and setup guides
  - Configured Docker for easy deployment
  - Tested complete end-to-end workflow

## Technical Details

### Flask Server (Python 3.11)
- **Framework**: Flask 3.0.0 with CORS support
- **Database**: SQLite with proper schema for tickets
- **Endpoints**:
  - `GET /api/tickets` - Retrieve all tickets
  - `POST /api/tickets` - Create new ticket
  - `POST /api/verify` - Verify ticket (called by ESP8266)
- **Features**: Binary validation, image upload, one-time ticket verification

### Android App
- **Language**: Kotlin
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 34
- **Libraries**:
  - Retrofit 2.9.0 for API communication
  - Glide 4.16.0 for image loading
  - Material Design Components
  - AndroidX libraries
- **Permissions**: INTERNET, VIBRATE, NFC

### ESP8266 Firmware
- **Hardware**: ESP8266 ESP-12E (NodeMCU)
- **Display**: 16x2 I2C LCD (PCF8574 backpack)
- **Libraries**:
  - ESP8266WiFi
  - ESP8266WebServer
  - ESP8266HTTPClient
  - ArduinoJson 6.x
  - LiquidCrystal_I2C
- **I2C Pins**: SDA→D2 (GPIO4), SCL→D1 (GPIO5)

## IP Configuration Requirements

All components need proper IP addresses configured:

1. **Find Laptop IP**: Used by Android app and ESP8266 to connect to Flask server
2. **Find ESP8266 IP**: Displayed on LCD after WiFi connection, used by Android app

**Update locations**:
- Android `ApiService.kt` line 8 → Laptop IP + port 5000
- Android `VerificationManager.kt` line 13 → ESP8266 IP
- ESP8266 `ticket_verifier.ino` line 20 → Laptop IP + port 5000

## Demo Workflow

1. **Create Ticket**: Use web interface to create ticket with binary ID/OTP
2. **View in App**: Android app fetches and displays ticket
3. **Initiate Verification**: User clicks "Verify Ticket" button
4. **Vibration Pattern**: Phone vibrates encoding the ticket data
5. **NFC Trigger**: User taps NFC card to phone
6. **Transmission**: App sends ticket data to ESP8266 via WiFi
7. **Validation**: ESP8266 queries Flask server to verify ticket
8. **Display Result**: LCD shows "Verified" or "Invalid"
9. **Security**: Used tickets are marked and rejected on reuse

## User Preferences
- Comfortable with: Kotlin, Java, JavaScript, Python
- Using Docker for local server deployment
- All devices on WiFi: "vivo X80 Pro" (password: r2345678)
- Focus on demonstration functionality for college presentation
- NFC used to simulate vibration sensor working (for presentation purposes)

## Key Innovation
The system uses NFC detection as a trigger to demonstrate the concept without relying on the vibration sensor (which has accuracy issues). The vibration pattern still plays to show the binary encoding concept, but NFC detection ensures reliable demonstration during the college presentation.

## Deployment

**Local Development**:
```bash
cd server
python app.py
```

**Docker Deployment**:
```bash
docker-compose up
```

**Access**: http://localhost:5000 or http://YOUR_IP:5000

## Next Steps for Enhancement
- Add user authentication for ticket creation
- Implement ticket expiration dates
- Add support for multiple ticket types (single, return, multi-journey)
- Create admin dashboard for ticket statistics
- Add SMS/email notification on ticket purchase
- Implement offline mode for ESP8266 with cached ticket database
