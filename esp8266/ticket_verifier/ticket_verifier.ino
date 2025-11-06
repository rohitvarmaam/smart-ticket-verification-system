/*
 * Smart Ticket Verification System - ESP8266 Firmware
 * Hardware: ESP8266 ESP-12E with 16x2 I2C LCD Display
 * 
 * This code runs on the ESP8266 and handles:
 * 1. WiFi connection to "vivo X80 Pro"
 * 2. Receives verification requests from Android app
 * 3. Validates tickets with the Flask server
 * 4. Displays results on the LCD display
 */

#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
#include <ESP8266HTTPClient.h>
#include <ArduinoJson.h>
#include <Wire.h>
#include <LiquidCrystal_I2C.h>

const char* ssid = "vivo X80 Pro";
const char* password = "r2345678";

const char* serverUrl = "http://192.168.1.100:5000/api/verify";

LiquidCrystal_I2C lcd(0x27, 16, 2);

ESP8266WebServer server(80);

void setup() {
  Serial.begin(115200);
  Serial.println("\nSmart Ticket Verification System");
  
  Wire.begin(D2, D1);
  
  lcd.init();
  lcd.backlight();
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("Smart Ticket");
  lcd.setCursor(0, 1);
  lcd.print("Starting...");
  
  Serial.print("Connecting to WiFi: ");
  Serial.println(ssid);
  
  WiFi.mode(WIFI_STA);
  WiFi.begin(ssid, password);
  
  int attempts = 0;
  while (WiFi.status() != WL_CONNECTED && attempts < 30) {
    delay(500);
    Serial.print(".");
    attempts++;
  }
  
  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("\nWiFi Connected!");
    Serial.print("IP Address: ");
    Serial.println(WiFi.localIP());
    
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("WiFi Connected");
    lcd.setCursor(0, 1);
    lcd.print(WiFi.localIP());
    delay(3000);
    
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("Ready to Verify");
    lcd.setCursor(0, 1);
    lcd.print("Waiting...");
  } else {
    Serial.println("\nWiFi Connection Failed!");
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("WiFi Failed!");
    lcd.setCursor(0, 1);
    lcd.print("Check Settings");
  }
  
  server.on("/", handleRoot);
  server.on("/verify", HTTP_POST, handleVerify);
  
  server.begin();
  Serial.println("HTTP server started");
}

void loop() {
  server.handleClient();
}

void handleRoot() {
  String html = "<html><body>";
  html += "<h1>Smart Ticket Verification System</h1>";
  html += "<p>ESP8266 is ready to receive verification requests</p>";
  html += "<p>IP Address: " + WiFi.localIP().toString() + "</p>";
  html += "</body></html>";
  server.send(200, "text/html", html);
}

void handleVerify() {
  if (!server.hasArg("plain")) {
    server.send(400, "text/plain", "Missing request body");
    return;
  }
  
  String body = server.arg("plain");
  Serial.println("Received verification request:");
  Serial.println(body);
  
  DynamicJsonDocument doc(256);
  DeserializationError error = deserializeJson(doc, body);
  
  if (error) {
    Serial.print("JSON parse error: ");
    Serial.println(error.c_str());
    server.send(400, "text/plain", "Invalid JSON");
    return;
  }
  
  String ticketId = doc["ticket_id"] | "";
  String otp = doc["otp"] | "";
  
  if (ticketId.length() != 8 || otp.length() != 8) {
    server.send(400, "text/plain", "Invalid ticket_id or otp");
    return;
  }
  
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("Verifying...");
  lcd.setCursor(0, 1);
  lcd.print("Please Wait");
  
  bool isValid = validateWithServer(ticketId, otp);
  
  if (isValid) {
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("   VERIFIED!   ");
    lcd.setCursor(0, 1);
    lcd.print("   Valid Ticket");
    
    Serial.println("Ticket VERIFIED!");
    server.send(200, "application/json", "{\"status\":\"verified\"}");
  } else {
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("   INVALID!    ");
    lcd.setCursor(0, 1);
    lcd.print("  Fake Ticket  ");
    
    Serial.println("Ticket INVALID!");
    server.send(200, "application/json", "{\"status\":\"invalid\"}");
  }
  
  delay(5000);
  
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("Ready to Verify");
  lcd.setCursor(0, 1);
  lcd.print("Waiting...");
}

bool validateWithServer(String ticketId, String otp) {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("WiFi not connected!");
    return false;
  }
  
  WiFiClient client;
  HTTPClient http;
  
  Serial.print("Validating with server: ");
  Serial.println(serverUrl);
  
  http.begin(client, serverUrl);
  http.addHeader("Content-Type", "application/json");
  
  DynamicJsonDocument doc(256);
  doc["ticket_id"] = ticketId;
  doc["otp"] = otp;
  
  String requestBody;
  serializeJson(doc, requestBody);
  
  Serial.print("Request: ");
  Serial.println(requestBody);
  
  int httpCode = http.POST(requestBody);
  
  Serial.print("HTTP Response code: ");
  Serial.println(httpCode);
  
  bool isValid = false;
  
  if (httpCode == 200) {
    String response = http.getString();
    Serial.print("Response: ");
    Serial.println(response);
    
    DynamicJsonDocument responseDoc(512);
    DeserializationError error = deserializeJson(responseDoc, response);
    
    if (!error) {
      isValid = responseDoc["valid"] | false;
      String message = responseDoc["message"] | "";
      
      Serial.print("Validation result: ");
      Serial.println(isValid ? "VALID" : "INVALID");
      Serial.print("Message: ");
      Serial.println(message);
    }
  } else {
    Serial.println("HTTP request failed!");
  }
  
  http.end();
  return isValid;
}
