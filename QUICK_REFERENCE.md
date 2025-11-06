# Quick Reference Card - Smart Ticket Verification System

## 🚀 Quick Start (For Demonstration Day)

### Step 1: Start Server (1 minute)
```bash
cd server
python app.py
```
Access: http://localhost:5000

### Step 2: Power On ESP8266 (30 seconds)
- Plug in USB power
- Wait for LCD to show IP address
- Note the IP: `192.168.x.x`

### Step 3: Open Android App
- Launch "Smart Ticket" app
- Pull down to refresh tickets

### Step 4: Demo Flow
1. Show web interface (create ticket)
2. Show ticket in app
3. Click "VERIFY TICKET" → vibration
4. Tap NFC card → verification sent
5. ESP8266 displays result

---

## 📱 Important IP Addresses

```
WiFi: vivo X80 Pro
Password: r2345678

WRITE THESE DOWN:
┌────────────────────────────┐
│ Laptop IP:    ___.___.___.___  │
│ ESP8266 IP:   ___.___.___.___  │
└────────────────────────────┘
```

**Where to Update:**
- Android `ApiService.kt` line 8 → Laptop IP
- Android `VerificationManager.kt` line 13 → ESP8266 IP  
- ESP8266 `ticket_verifier.ino` line 20 → Laptop IP

---

## 🎫 Creating Test Tickets

**Requirements:**
- Profile photo (any JPG/PNG)
- Name: Any text
- Destination: Any text (e.g., "Chennai")
- Ticket ID: **8-bit binary** (e.g., `10101010`)
- OTP: **8-bit binary** (e.g., `11001100`)

**Binary Rules:**
- ✅ Exactly 8 digits
- ✅ Only 0s and 1s
- ❌ No letters, no numbers 2-9

**Quick Binary Examples:**
- `00000000` - All zeros
- `11111111` - All ones
- `10101010` - Alternating
- `11001100` - Pattern
- `01010101` - Inverse alternating

---

## 🔧 Common Issues & Fixes

### Server Won't Start
```bash
# Check if port 5000 is in use
netstat -an | grep 5000

# Solution: Use different port or kill process
```

### Android App Can't Connect
- [ ] Server is running
- [ ] Phone on same WiFi
- [ ] Correct IP in `ApiService.kt`
- [ ] Turn off mobile data

### ESP8266 Shows "WiFi Failed"
- [ ] Check WiFi name: "vivo X80 Pro"
- [ ] Check password: "r2345678"
- [ ] WiFi is 2.4GHz (not 5GHz)
- [ ] ESP8266 in range

### NFC Not Working
- [ ] NFC enabled in phone settings
- [ ] Try different tap positions
- [ ] Use known working NFC card
- [ ] Phone supports NFC

### LCD Display Blank
- [ ] Check I2C wiring (SDA→D2, SCL→D1)
- [ ] Try different address (0x3F instead of 0x27)
- [ ] Check power connections

---

## 📋 Presentation Checklist

### Before Demo:
- [ ] Laptop fully charged
- [ ] ESP8266 tested and working
- [ ] Phone fully charged, NFC enabled
- [ ] All devices on "vivo X80 Pro" WiFi
- [ ] At least 2-3 test tickets created
- [ ] NFC card available
- [ ] Know your IP addresses

### During Demo:
1. **Show Problem**: Explain fake ticket screenshots
2. **Show Solution**: OTP + Hardware verification
3. **Demo Web**: Create ticket live
4. **Demo App**: Show ticket list & details
5. **Demo Verification**: 
   - Click verify (vibration)
   - Tap NFC (transmission)
   - Show LCD result
6. **Show Security**: Try same ticket again (rejected)

### Key Points to Mention:
- Binary format for efficiency
- WiFi for communication
- NFC trigger (simulating vibration sensor)
- Server validates to prevent tampering
- One-time use tickets (can't reuse)

---

## 🎯 Demo Script (30 seconds)

> "This is a smart ticket verification system. When passengers buy a ticket, it's stored with an 8-bit binary OTP. The ticket checker uses this device [show ESP8266] to verify tickets. 
> 
> Watch: I select a ticket [tap in app], press verify [vibration], tap my phone to the checker [NFC tap], and the device validates with our server via WiFi. 
> 
> [LCD shows VERIFIED] 
> 
> If someone tries to reuse it [tap again], it's rejected. 
> 
> [LCD shows INVALID]
> 
> This prevents screenshot fraud while being fast enough for crowded buses."

---

## 🛠️ Emergency Fixes

### Server Crashed During Demo
```bash
cd server
python app.py
```

### App Crashed
- Force close and reopen
- Pull down to refresh

### ESP8266 Frozen
- Unplug and replug USB power
- Wait 10 seconds for WiFi reconnect

### Can't Create Ticket
- Make sure Ticket ID and OTP are exactly 8 binary digits
- Check image file is not too large (< 5MB)

---

## 📞 File Locations

```
Project Root
├── server/
│   └── app.py           ← Start this
├── android-app/SmartTicket/
│   └── app/build/outputs/apk/debug/
│       └── app-debug.apk  ← Install this
└── esp8266/ticket_verifier/
    └── ticket_verifier.ino  ← Upload this
```

---

## 🎓 Questions Professors Might Ask

**Q: Why binary format?**
A: Efficient for vibration transmission and hardware processing.

**Q: Why NFC instead of vibration sensor?**
A: Vibration sensor accuracy issues, NFC ensures reliable demo.

**Q: What if WiFi is unavailable?**
A: Could implement offline mode with pre-downloaded ticket database.

**Q: Security concerns?**
A: Server-side validation prevents tampering, one-time OTP prevents reuse.

**Q: Can this scale?**
A: Yes, with cloud deployment and multiple ESP8266 devices.

**Q: Real-world applications?**
A: Buses, trains, event tickets, parking systems, access control.

---

## 💡 Pro Tips

1. **Keep IP addresses on a sticky note** during presentation
2. **Pre-create 3-4 tickets** before demo starts
3. **Test the full flow once** right before presenting
4. **Have a backup phone** with app installed
5. **Bring extra USB cable** for ESP8266
6. **Know how to find IP addresses** quickly

---

## 📊 System Stats (To Impress)

- **3 Components**: Web, Mobile, Hardware
- **3 Programming Languages**: Python, Kotlin, C++
- **4 Technologies**: Flask, Android SDK, Arduino, SQLite
- **2 Communication Methods**: HTTP REST API, WiFi
- **1 Security Layer**: Server-side OTP validation
- **16 bits** of data transmitted per verification (8-bit ID + 8-bit OTP)

---

## ⚡ Speed Commands

```bash
# Start server
cd server && python app.py

# Find laptop IP (Windows)
ipconfig | findstr IPv4

# Find laptop IP (Mac/Linux)
ifconfig | grep inet

# Check server is running
curl http://localhost:5000

# View server logs
# Just look at terminal where server is running
```

---

**Good Luck! 🍀**

Remember: 
- Test before demo
- Keep calm
- Explain clearly
- Show enthusiasm

You've got this! 🎓✨
