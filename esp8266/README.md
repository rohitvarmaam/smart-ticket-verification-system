# ESP8266 Ticket Verification Firmware

## Hardware Requirements
- ESP8266 ESP-12E module (NodeMCU or similar)
- 16x2 I2C LCD Display (with PCF8574 I2C backpack)
- Jumper wires
- Power supply (5V via USB)

## Wiring Diagram

### LCD to ESP8266 Connections:
```
LCD Pin     →  ESP8266 Pin
VCC         →  3.3V or 5V
GND         →  GND
SDA         →  D2 (GPIO4)
SCL         →  D1 (GPIO5)
```

### Pin Configuration:
- **SDA (Data)**: D2 (GPIO4)
- **SCL (Clock)**: D1 (GPIO5)

## Arduino IDE Setup

### 1. Install Arduino IDE
Download from: https://www.arduino.cc/en/software

### 2. Add ESP8266 Board Support
1. Open Arduino IDE
2. Go to: File → Preferences
3. In "Additional Boards Manager URLs", add:
   ```
   http://arduino.esp8266.com/stable/package_esp8266com_index.json
   ```
4. Go to: Tools → Board → Boards Manager
5. Search for "esp8266" and install "ESP8266 by ESP8266 Community"

### 3. Install Required Libraries
Go to: Sketch → Include Library → Manage Libraries

Install these libraries:
1. **ESP8266WiFi** (included with ESP8266 board package)
2. **ESP8266WebServer** (included with ESP8266 board package)
3. **ESP8266HTTPClient** (included with ESP8266 board package)
4. **ArduinoJson** by Benoit Blanchon (version 6.x)
5. **LiquidCrystal I2C** by Frank de Brabander

### 4. Configure Arduino IDE
1. Go to: Tools → Board → ESP8266 Boards → NodeMCU 1.0 (ESP-12E Module)
2. Set Port: Tools → Port → (select your COM port)
3. Set Upload Speed: 115200
4. Set CPU Frequency: 80 MHz
5. Set Flash Size: 4M (3M SPIFFS)

### 5. Update Server IP Address
Before uploading, edit line 20 in `ticket_verifier.ino`:
```cpp
const char* serverUrl = "http://YOUR_LAPTOP_IP:5000/api/verify";
```
Replace `YOUR_LAPTOP_IP` with your laptop's local IP address.

**To find your laptop's IP:**
- Windows: Open CMD and type `ipconfig`, look for IPv4 Address
- Mac/Linux: Open Terminal and type `ifconfig` or `ip addr`, look for inet address

### 6. Upload Code
1. Connect ESP8266 to computer via USB
2. Open `ticket_verifier.ino` in Arduino IDE
3. Click "Upload" button (→)
4. Wait for upload to complete

### 7. Monitor Serial Output
1. Go to: Tools → Serial Monitor
2. Set baud rate to 115200
3. You should see:
   ```
   Smart Ticket Verification System
   Connecting to WiFi: vivo X80 Pro
   WiFi Connected!
   IP Address: 192.168.x.x
   HTTP server started
   ```

## LCD Display Messages

### Startup:
```
Smart Ticket
Starting...
```

### After WiFi Connection:
```
WiFi Connected
192.168.x.x
```

### Ready State:
```
Ready to Verify
Waiting...
```

### During Verification:
```
Verifying...
Please Wait
```

### Valid Ticket:
```
   VERIFIED!
  Valid Ticket
```

### Invalid Ticket:
```
   INVALID!
  Fake Ticket
```

## Troubleshooting

### LCD Not Displaying Anything:
1. Check I2C address (common addresses: 0x27, 0x3F)
2. Run I2C scanner sketch to find correct address
3. Change line 19 in code if needed:
   ```cpp
   LiquidCrystal_I2C lcd(0x3F, 16, 2);  // Try 0x3F if 0x27 doesn't work
   ```

### WiFi Not Connecting:
1. Verify WiFi credentials in code
2. Make sure ESP8266 is in range
3. Check if WiFi is 2.4GHz (ESP8266 doesn't support 5GHz)

### Server Communication Failed:
1. Verify server IP address in code
2. Make sure Flask server is running
3. Ping the server IP from another device
4. Check if all devices are on same network

## Testing the System

### 1. Test WiFi Connection:
- Power on ESP8266
- LCD should show "WiFi Connected" and IP address
- Note down the IP address

### 2. Test Web Interface:
- Open browser on your phone
- Go to: `http://ESP8266_IP_ADDRESS`
- You should see "Smart Ticket Verification System" page

### 3. Test Complete Flow:
1. Create a ticket on web server
2. Open ticket in Android app
3. Click "VERIFY TICKET"
4. Tap NFC card to phone
5. ESP8266 should show "Verifying..." then "VERIFIED!" or "INVALID!"

## Notes
- ESP8266 IP address will be displayed on LCD after WiFi connection
- Update this IP in Android app's `VerificationManager.kt`
- The system validates tickets with the Flask server before displaying results
- All three components (Server, App, ESP8266) must be on same WiFi network
