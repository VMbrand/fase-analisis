#include <WiFi.h>
#include <HTTPClient.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <ArduinoJson.h>
#include "driver/i2s.h"
#include "esp_system.h"
#include <math.h>

// =============================================================================
// PROYECTO MAXIMO / COGNITARIA - Maximo Node Attention Button
// Firmware 0.4.0-attention
//
// Flow:
//   button press -> user.attention_started JSON event
//   ESP32        -> WiFi
//   backend      -> AI Gateway bridge / Event Service
//   Event Service -> MySQL
//
// The ESP32 never calls OpenAI/Ollama directly. It only talks to the local
// backend. Keep WiFi credentials and ESP32_API_KEY in your private build.
// =============================================================================

// ===================== WIFI / BACKEND =====================

#ifndef WIFI_SSID_VALUE
#define WIFI_SSID_VALUE ""
#endif

#ifndef WIFI_PASSWORD_VALUE
#define WIFI_PASSWORD_VALUE ""
#endif

#ifndef ESP32_API_KEY_VALUE
#define ESP32_API_KEY_VALUE ""
#endif

#ifndef BACKEND_BASE_URL_VALUE
#define BACKEND_BASE_URL_VALUE "http://192.168.137.1:8087"
#endif

const char* WIFI_SSID = WIFI_SSID_VALUE;
const char* WIFI_PASSWORD = WIFI_PASSWORD_VALUE;

// Recommended local MVP network:
// Internet/router -> PC Windows by Ethernet -> Windows Hotspot -> ESP32.
// In that mode the ESP32 must call the Windows Hotspot adapter, usually:
// http://192.168.137.1:8087
// Do not use localhost here. Do not use the PC Ethernet IP if the ESP32 is
// connected to the Windows hotspot subnet.
const char* GATEWAY_BASE_URL = BACKEND_BASE_URL_VALUE;
const char* EVENT_POST_PATH = "/api/v1/bridge/esp32/events";

const char* DEVICE_ID = "esp32_01";
const char* ESP32_API_KEY = ESP32_API_KEY_VALUE;
const char* FIRMWARE_VERSION = "0.4.0-attention";
const char* SCHEMA_VERSION = "1.0";

// ===================== PINS =====================

// INMP441 I2S microphone
#define MIC_I2S_PORT I2S_NUM_0
#define MIC_WS_PIN   25
#define MIC_SCK_PIN  26
#define MIC_SD_PIN   32

// MAX98357A I2S amplifier/speaker
#define SPK_I2S_PORT I2S_NUM_1
#define SPK_LRC_PIN  13
#define SPK_BCLK_PIN 14
#define SPK_DIN_PIN  27

// OLED I2C
#define OLED_SDA_PIN 21
#define OLED_SCL_PIN 22
#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 64
#define OLED_RESET -1

// Button and LEDs
#define BUTTON_PIN 33
#define LED_RECORD_PIN 23
#define LED_RESPONSE_PIN 2

// ===================== AUDIO SETTINGS =====================

const uint32_t SAMPLE_RATE = 16000;
const uint16_t BITS_PER_SAMPLE = 16;
const uint16_t CHANNELS = 1;
const uint32_t MAX_RECORDING_MS = 5000;
const uint32_t WAV_HEADER_BYTES = 44;
const uint32_t MAX_PCM_BYTES = SAMPLE_RATE * CHANNELS * (BITS_PER_SAMPLE / 8) * MAX_RECORDING_MS / 1000;
const uint32_t MAX_WAV_BYTES = WAV_HEADER_BYTES + MAX_PCM_BYTES;

// ===================== TIMING / HTTP =====================

const unsigned long HEARTBEAT_INTERVAL_MS = 30000;
const unsigned long DEBOUNCE_MS = 120;
const uint16_t HTTP_TIMEOUT_MS = 60000;
const int MAX_HTTP_RETRIES = 3;

// ===================== OBJECTS / STATE =====================

Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, OLED_RESET);

enum DeviceState {
  BOOT,
  WIFI_CONFIG,
  WIFI_CONNECTING,
  ONLINE,
  OFFLINE_RETRY,
  FACTORY_RESET,
  RECORDING,
  SENDING,
  WAITING_AI,
  SHOWING_RESPONSE,
  ERROR_STATE
};

enum NodeConnectivityState {
  NODE_BOOT,
  NODE_WIFI_CONFIG,
  NODE_WIFI_CONNECTING,
  NODE_ONLINE,
  NODE_OFFLINE_RETRY,
  NODE_FACTORY_RESET
};

DeviceState currentState = BOOT;
NodeConnectivityState nodeConnectivityState = NODE_BOOT;

bool recording = false;
bool lastButtonReading = HIGH;
bool pressHandled = false;
unsigned long lastButtonChangeAt = 0;
unsigned long recordingStartedAt = 0;
unsigned long lastHeartbeatAt = 0;

uint8_t* wavBuffer = nullptr;
uint32_t wavBytesWritten = WAV_HEADER_BYTES;
uint32_t sampleCount = 0;
int16_t minSample = 32767;
int16_t maxSample = -32768;
uint64_t sumAbs = 0;
uint32_t eventSequence = 0;
uint32_t bootNonce = 0;

// ===================== FUNCTION DECLARATIONS =====================

void initDisplay();
void setState(DeviceState state, const String& message);
String stateName();
String nodeStatusName();
void showText(String text);
void connectWiFi();
bool checkGatewayHealth();
void initMicI2S();
void initSpeakerI2S();
void playSuccessBeep();
void handleButton();
bool sendAttentionStartedEvent();
void startRecording();
void readMicSamples();
void stopRecordingAndSend();
bool sendHeartbeat();
bool postJson(String path, String body, bool showResponseOnOled);
bool postAudioWav(uint8_t* wav, uint32_t wavSize, uint32_t durationMs, uint32_t avgAbs, int32_t peakToPeak);
void addAuthHeaders(HTTPClient& http);
void showHttpError(int code);
void showJarvisResponse(const String& json);
void writeWavHeader(uint8_t* buffer, uint32_t pcmBytes);
void writeLE16(uint8_t* p, uint16_t value);
void writeLE32(uint8_t* p, uint32_t value);
String extractJsonString(const String& json, const String& keyName);
void blinkResponseLed();
String createEventId();

// ===================== SETUP / LOOP =====================

void setup() {
  Serial.begin(115200);
  delay(1000);
  bootNonce = esp_random();

  pinMode(BUTTON_PIN, INPUT_PULLUP);
  pinMode(LED_RECORD_PIN, OUTPUT);
  pinMode(LED_RESPONSE_PIN, OUTPUT);
  digitalWrite(LED_RECORD_PIN, LOW);
  digitalWrite(LED_RESPONSE_PIN, LOW);

  initDisplay();
  setState(BOOT, "JARVIS\nIniciando...");

  connectWiFi();
  checkGatewayHealth();
  sendHeartbeat();

  setState(ONLINE, "Maximo Node\nBoton: atencion");
  Serial.println("Ready. Press button to send user.attention_started.");
}

void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    connectWiFi();
  }

  handleButton();

  if (millis() - lastHeartbeatAt > HEARTBEAT_INTERVAL_MS) {
    sendHeartbeat();
  }

  delay(1);
}

// ===================== DISPLAY / STATE =====================

void initDisplay() {
  Wire.begin(OLED_SDA_PIN, OLED_SCL_PIN);
  if (!display.begin(SSD1306_SWITCHCAPVCC, 0x3C)) {
    Serial.println("OLED not detected at 0x3C.");
    return;
  }
  display.clearDisplay();
  display.setTextColor(SSD1306_WHITE);
  display.setTextSize(1);
  display.display();
}

void setState(DeviceState state, const String& message) {
  currentState = state;
  Serial.println(message);
  showText(message);
}

String stateName() {
  switch (currentState) {
    case BOOT: return "BOOT";
    case WIFI_CONFIG: return "WIFI_CONFIG";
    case WIFI_CONNECTING: return "WIFI_CONNECTING";
    case ONLINE: return "ONLINE";
    case OFFLINE_RETRY: return "OFFLINE_RETRY";
    case FACTORY_RESET: return "FACTORY_RESET";
    case RECORDING: return "RECORDING";
    case SENDING: return "SENDING";
    case WAITING_AI: return "WAITING_AI";
    case SHOWING_RESPONSE: return "SHOWING_RESPONSE";
    case ERROR_STATE: return "ERROR";
    default: return "UNKNOWN";
  }
}

void showText(String text) {
  display.clearDisplay();
  display.setCursor(0, 0);
  display.setTextSize(1);

  int lineLen = 0;
  for (int i = 0; i < text.length(); i++) {
    char c = text[i];
    if (c == '\n') {
      lineLen = 0;
      display.print(c);
      continue;
    }
    display.print(c);
    lineLen++;
    if (lineLen >= 20) {
      display.print('\n');
      lineLen = 0;
    }
  }
  display.display();
}

// ===================== WIFI =====================

void connectWiFi() {
  if (WiFi.status() == WL_CONNECTED) {
    return;
  }

  nodeConnectivityState = NODE_WIFI_CONNECTING;
  setState(WIFI_CONNECTING, "Conectando WiFi...");
  Serial.println("WiFi connection requested. SSID configured, password hidden.");

  WiFi.mode(WIFI_STA);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  int attempts = 0;
  while (WiFi.status() != WL_CONNECTED && attempts < 30) {
    delay(500);
    Serial.print(".");
    attempts++;
  }
  Serial.println();

  if (WiFi.status() == WL_CONNECTED) {
    nodeConnectivityState = NODE_ONLINE;
    Serial.println("WiFi connected.");
    Serial.print("ESP32 IP: ");
    Serial.println(WiFi.localIP());
    Serial.print("Gateway base URL: ");
    Serial.println(GATEWAY_BASE_URL);
    showText("WiFi conectado\nIP:\n" + WiFi.localIP().toString());
    delay(1200);
  } else {
    nodeConnectivityState = NODE_OFFLINE_RETRY;
    setState(OFFLINE_RETRY, "Error WiFi\nReintentando...");
  }
}

// ===================== I2S MICROPHONE =====================

void initMicI2S() {
  i2s_config_t config = {
    .mode = (i2s_mode_t)(I2S_MODE_MASTER | I2S_MODE_RX),
    .sample_rate = SAMPLE_RATE,
    .bits_per_sample = I2S_BITS_PER_SAMPLE_32BIT,
    .channel_format = I2S_CHANNEL_FMT_ONLY_LEFT,
    .communication_format = I2S_COMM_FORMAT_STAND_I2S,
    .intr_alloc_flags = ESP_INTR_FLAG_LEVEL1,
    .dma_buf_count = 6,
    .dma_buf_len = 256,
    .use_apll = false,
    .tx_desc_auto_clear = false,
    .fixed_mclk = 0
  };

  i2s_pin_config_t pins = {
    .bck_io_num = MIC_SCK_PIN,
    .ws_io_num = MIC_WS_PIN,
    .data_out_num = I2S_PIN_NO_CHANGE,
    .data_in_num = MIC_SD_PIN
  };

  i2s_driver_install(MIC_I2S_PORT, &config, 0, NULL);
  i2s_set_pin(MIC_I2S_PORT, &pins);
  i2s_zero_dma_buffer(MIC_I2S_PORT);
  Serial.println("INMP441 ready.");
}

// ===================== I2S SPEAKER =====================

void initSpeakerI2S() {
  i2s_config_t config = {
    .mode = (i2s_mode_t)(I2S_MODE_MASTER | I2S_MODE_TX),
    .sample_rate = SAMPLE_RATE,
    .bits_per_sample = I2S_BITS_PER_SAMPLE_16BIT,
    .channel_format = I2S_CHANNEL_FMT_ONLY_LEFT,
    .communication_format = I2S_COMM_FORMAT_STAND_I2S,
    .intr_alloc_flags = ESP_INTR_FLAG_LEVEL1,
    .dma_buf_count = 4,
    .dma_buf_len = 128,
    .use_apll = false,
    .tx_desc_auto_clear = true,
    .fixed_mclk = 0
  };

  i2s_pin_config_t pins = {
    .bck_io_num = SPK_BCLK_PIN,
    .ws_io_num = SPK_LRC_PIN,
    .data_out_num = SPK_DIN_PIN,
    .data_in_num = I2S_PIN_NO_CHANGE
  };

  i2s_driver_install(SPK_I2S_PORT, &config, 0, NULL);
  i2s_set_pin(SPK_I2S_PORT, &pins);
  i2s_zero_dma_buffer(SPK_I2S_PORT);
  Serial.println("MAX98357A ready.");
}

void playSuccessBeep() {
  const int frequency = 880;
  const int durationMs = 120;
  const int samples = SAMPLE_RATE * durationMs / 1000;

  for (int i = 0; i < samples; i++) {
    float t = (float)i / SAMPLE_RATE;
    int16_t sample = (int16_t)(sin(2.0 * PI * frequency * t) * 5000);
    size_t written = 0;
    i2s_write(SPK_I2S_PORT, &sample, sizeof(sample), &written, portMAX_DELAY);
  }
}

// ===================== BUTTON =====================

void handleButton() {
  bool reading = digitalRead(BUTTON_PIN);

  if (reading != lastButtonReading) {
    lastButtonChangeAt = millis();
    lastButtonReading = reading;
  }

  if ((millis() - lastButtonChangeAt) <= DEBOUNCE_MS) {
    return;
  }

  if (reading == LOW && !pressHandled) {
    pressHandled = true;
    sendAttentionStartedEvent();
  }

  if (reading == HIGH) {
    pressHandled = false;
  }
}

bool sendAttentionStartedEvent() {
  if (WiFi.status() != WL_CONNECTED) {
    setState(ERROR_STATE, "WiFi desconectado");
    return false;
  }

  setState(SENDING, "Enviando\nattention...");
  digitalWrite(LED_RESPONSE_PIN, HIGH);

  StaticJsonDocument<1024> document;
  document["schemaVersion"] = SCHEMA_VERSION;
  document["eventId"] = createEventId();
  document["firmwareVersion"] = FIRMWARE_VERSION;
  document["deviceId"] = DEVICE_ID;
  document["deviceType"] = "maximo_node_v1";
  document["eventType"] = "user.attention_started";
  document["source"] = "esp32";

  JsonObject payload = document.createNestedObject("payload");
  payload["action"] = "attention_started";
  payload["input"] = "physical_button";
  payload["buttonPin"] = BUTTON_PIN;
  payload["uptimeMs"] = millis();
  payload["freeHeap"] = ESP.getFreeHeap();
  payload["rssi"] = WiFi.RSSI();
  payload["state"] = stateName();
  payload["sequence"] = eventSequence;

  JsonObject metadata = document.createNestedObject("metadata");
  metadata["transport"] = "http";
  metadata["trigger"] = "physical_button";
  metadata["voiceEnabled"] = false;
  metadata["aiEnabled"] = false;
  metadata["firmwareMode"] = "attention_button_v1";

  String body;
  serializeJson(document, body);

  bool ok = postJson(EVENT_POST_PATH, body, false);
  digitalWrite(LED_RESPONSE_PIN, LOW);

  if (ok) {
    showText("Atencion enviada\nPersistencia OK");
    blinkResponseLed();
    delay(900);
    setState(ONLINE, "Maximo Node\nBoton: atencion");
  } else {
    delay(1200);
    setState(ONLINE, "Maximo Node\nBoton: atencion");
  }

  return ok;
}

// ===================== RECORDING =====================

void startRecording() {
  if (WiFi.status() != WL_CONNECTED) {
    setState(ERROR_STATE, "WiFi desconectado");
    return;
  }

  recording = true;
  recordingStartedAt = millis();
  wavBytesWritten = WAV_HEADER_BYTES;
  sampleCount = 0;
  minSample = 32767;
  maxSample = -32768;
  sumAbs = 0;

  memset(wavBuffer, 0, WAV_HEADER_BYTES);
  digitalWrite(LED_RECORD_PIN, HIGH);
  setState(RECORDING, "Grabando...\nPresiona para\nenviar");
}

void readMicSamples() {
  int32_t input[128];
  size_t bytesRead = 0;

  esp_err_t result = i2s_read(MIC_I2S_PORT, input, sizeof(input), &bytesRead, 10 / portTICK_PERIOD_MS);
  if (result != ESP_OK || bytesRead == 0) {
    return;
  }

  int samples = bytesRead / sizeof(int32_t);
  for (int i = 0; i < samples; i++) {
    if (wavBytesWritten + sizeof(int16_t) > MAX_WAV_BYTES) {
      stopRecordingAndSend();
      return;
    }

    int32_t raw = input[i] >> 14;
    if (raw > 32767) raw = 32767;
    if (raw < -32768) raw = -32768;
    int16_t sample = (int16_t)raw;

    wavBuffer[wavBytesWritten++] = sample & 0xFF;
    wavBuffer[wavBytesWritten++] = (sample >> 8) & 0xFF;

    if (sample < minSample) minSample = sample;
    if (sample > maxSample) maxSample = sample;
    sumAbs += abs(sample);
    sampleCount++;
  }

  digitalWrite(LED_RECORD_PIN, ((millis() / 250) % 2) == 0 ? HIGH : LOW);
}

void stopRecordingAndSend() {
  if (!recording) {
    return;
  }

  recording = false;
  digitalWrite(LED_RECORD_PIN, LOW);

  uint32_t pcmBytes = wavBytesWritten - WAV_HEADER_BYTES;
  writeWavHeader(wavBuffer, pcmBytes);

  uint32_t durationMs = sampleCount == 0 ? 0 : (sampleCount * 1000UL / SAMPLE_RATE);
  int32_t peakToPeak = maxSample - minSample;
  uint32_t avgAbs = sampleCount > 0 ? sumAbs / sampleCount : 0;

  Serial.println("Recording stopped.");
  Serial.print("Duration ms: "); Serial.println(durationMs);
  Serial.print("Samples: "); Serial.println(sampleCount);
  Serial.print("WAV bytes: "); Serial.println(wavBytesWritten);
  Serial.print("AvgAbs: "); Serial.println(avgAbs);
  Serial.print("PeakToPeak: "); Serial.println(peakToPeak);

  if (pcmBytes < 3200) {
    setState(ERROR_STATE, "Audio muy corto");
    delay(1200);
    setState(ONLINE, "JARVIS listo\nBoton: grabar");
    return;
  }

  setState(SENDING, "Enviando audio...");
  bool ok = postAudioWav(wavBuffer, wavBytesWritten, durationMs, avgAbs, peakToPeak);
  if (!ok) {
    delay(1500);
  }
  setState(ONLINE, "JARVIS listo\nBoton: grabar");
}

// ===================== HTTP =====================

bool sendHeartbeat() {
  String heartbeatUrl = String(GATEWAY_BASE_URL) + "/api/v1/bridge/esp32/heartbeat";
  Serial.print("Heartbeat URL: ");
  Serial.println(heartbeatUrl);

  StaticJsonDocument<1024> document;
  document["schemaVersion"] = SCHEMA_VERSION;
  document["eventId"] = createEventId();
  document["firmwareVersion"] = FIRMWARE_VERSION;
  document["deviceId"] = DEVICE_ID;
  document["eventType"] = "device.heartbeat";
  document["source"] = "esp32";

  JsonObject payload = document.createNestedObject("payload");
  payload["uptimeMs"] = millis();
  payload["freeHeap"] = ESP.getFreeHeap();
  payload["rssi"] = WiFi.RSSI();
  payload["state"] = stateName();
  payload["nodeStatus"] = nodeStatusName();
  payload["sequence"] = eventSequence;

  JsonObject metadata = document.createNestedObject("metadata");
  metadata["transport"] = "http";
  metadata["location"] = "local_test";
  metadata["networkMode"] = "windows_hotspot_bridge";
  metadata["audioCapable"] = false;
  metadata["voiceEnabled"] = false;
  metadata["aiEnabled"] = false;
  metadata["firmwareMode"] = "attention_button_v1";

  String body;
  serializeJson(document, body);

  bool ok = postJson("/api/v1/bridge/esp32/heartbeat", body, false);
  if (ok) {
    lastHeartbeatAt = millis();
  }
  return ok;
}

bool checkGatewayHealth() {
  if (WiFi.status() != WL_CONNECTED) {
    setState(ERROR_STATE, "WiFi desconectado");
    return false;
  }

  HTTPClient http;
  String url = String(GATEWAY_BASE_URL) + "/actuator/health";
  Serial.print("GET ");
  Serial.println(url);

  http.begin(url);
  http.setTimeout(8000);
  int code = http.GET();
  String response = http.getString();
  http.end();

  Serial.print("Gateway health HTTP code: ");
  Serial.println(code);
  Serial.println(response);

  if (code >= 200 && code < 300) {
    showText("Gateway online\n" + String(GATEWAY_BASE_URL));
    delay(1200);
    return true;
  }

  showText("Gateway offline\nRevisa IP/firewall");
  Serial.println("Gateway offline. If HTTP code is -1, check Windows hotspot IP, firewall, Docker port 8087 and gateway status.");
  delay(1500);
  return false;
}

bool postJson(String path, String body, bool showResponseOnOled) {
  if (WiFi.status() != WL_CONNECTED) {
    setState(ERROR_STATE, "WiFi desconectado");
    return false;
  }

  for (int attempt = 1; attempt <= MAX_HTTP_RETRIES; attempt++) {
    HTTPClient http;
    String url = String(GATEWAY_BASE_URL) + path;

    Serial.print("POST ");
    Serial.print(url);
    Serial.print(" attempt ");
    Serial.println(attempt);

    http.begin(url);
    http.setTimeout(HTTP_TIMEOUT_MS);
    http.addHeader("Content-Type", "application/json");
    addAuthHeaders(http);

    int code = http.POST(body);
    String response = http.getString();
    http.end();

    Serial.print("HTTP code: ");
    Serial.println(code);
    Serial.println(response);

    if (code >= 200 && code < 300) {
      if (showResponseOnOled) {
        showJarvisResponse(response);
      }
      return true;
    }

    showHttpError(code);
    delay(min(4000, 500 * (1 << (attempt - 1))));
  }

  return false;
}

bool postAudioWav(uint8_t* wav, uint32_t wavSize, uint32_t durationMs, uint32_t avgAbs, int32_t peakToPeak) {
  if (WiFi.status() != WL_CONNECTED) {
    setState(ERROR_STATE, "WiFi desconectado");
    return false;
  }

  const String boundary = "----JarvisEsp32Boundary7MA4YWxkTrZu0gW";
  String meta =
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"schemaVersion\"\r\n\r\n" + String(SCHEMA_VERSION) + "\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"firmwareVersion\"\r\n\r\n" + String(FIRMWARE_VERSION) + "\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"eventType\"\r\n\r\nuser.audio\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"contentFormat\"\r\n\r\nwav\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"durationMs\"\r\n\r\n" + String(durationMs) + "\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"avgAmplitude\"\r\n\r\n" + String(avgAbs) + "\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"peakToPeak\"\r\n\r\n" + String(peakToPeak) + "\r\n" +
    "--" + boundary + "\r\n"
    "Content-Disposition: form-data; name=\"audio\"; filename=\"esp32-audio.wav\"\r\n"
    "Content-Type: audio/wav\r\n\r\n";
  String footer = "\r\n--" + boundary + "--\r\n";

  uint32_t totalSize = meta.length() + wavSize + footer.length();
  uint8_t* body = (uint8_t*)malloc(totalSize);
  if (body == nullptr) {
    setState(ERROR_STATE, "Sin memoria\nmultipart");
    return false;
  }

  memcpy(body, meta.c_str(), meta.length());
  memcpy(body + meta.length(), wav, wavSize);
  memcpy(body + meta.length() + wavSize, footer.c_str(), footer.length());

  bool ok = false;
  for (int attempt = 1; attempt <= MAX_HTTP_RETRIES; attempt++) {
    HTTPClient http;
    String url = String(GATEWAY_BASE_URL) + "/api/v1/bridge/esp32/audio";

    Serial.print("POST audio ");
    Serial.print(url);
    Serial.print(" bytes ");
    Serial.print(totalSize);
    Serial.print(" attempt ");
    Serial.println(attempt);

    setState(WAITING_AI, "Esperando IA...");
    http.begin(url);
    http.setTimeout(HTTP_TIMEOUT_MS);
    http.addHeader("Content-Type", "multipart/form-data; boundary=" + boundary);
    addAuthHeaders(http);

    int code = http.sendRequest("POST", body, totalSize);
    String response = http.getString();
    http.end();

    Serial.print("HTTP code: ");
    Serial.println(code);
    Serial.println(response);

    if (code >= 200 && code < 300) {
      showJarvisResponse(response);
      ok = true;
      break;
    }

    showHttpError(code);
    delay(500);
  }

  free(body);
  return ok;
}

void addAuthHeaders(HTTPClient& http) {
  http.addHeader("X-Device-Id", DEVICE_ID);
  if (String(ESP32_API_KEY).length() > 0) {
    http.addHeader("Authorization", String("Bearer ") + ESP32_API_KEY);
  }
}

void showHttpError(int code) {
  if (code == 401) {
    setState(ERROR_STATE, "Auth fallida\nRevisa API key");
  } else if (code == -1) {
    setState(ERROR_STATE, "Error de red\nIP/firewall");
    Serial.println("HTTP -1 means TCP connection failed. Check:");
    Serial.println("- ESP32 is on Windows hotspot WiFi");
    Serial.println("- Gateway URL is usually http://192.168.137.1:8087");
    Serial.println("- Windows Firewall allows inbound TCP 8087");
    Serial.println("- Docker exposes 0.0.0.0:8087");
    Serial.println("- AI Gateway is running");
  } else {
    setState(ERROR_STATE, "HTTP error:\n" + String(code));
  }
}

void showJarvisResponse(const String& json) {
  String response = extractJsonString(json, "response");
  if (response.length() == 0) {
    response = extractJsonString(json, "error");
  }
  if (response.length() == 0) {
    response = json.substring(0, min(160, (int)json.length()));
  }

  setState(SHOWING_RESPONSE, response);
  blinkResponseLed();
  playSuccessBeep();
}

// ===================== WAV / JSON HELPERS =====================

void writeWavHeader(uint8_t* buffer, uint32_t pcmBytes) {
  memcpy(buffer + 0, "RIFF", 4);
  writeLE32(buffer + 4, 36 + pcmBytes);
  memcpy(buffer + 8, "WAVE", 4);
  memcpy(buffer + 12, "fmt ", 4);
  writeLE32(buffer + 16, 16);
  writeLE16(buffer + 20, 1);
  writeLE16(buffer + 22, CHANNELS);
  writeLE32(buffer + 24, SAMPLE_RATE);
  writeLE32(buffer + 28, SAMPLE_RATE * CHANNELS * (BITS_PER_SAMPLE / 8));
  writeLE16(buffer + 32, CHANNELS * (BITS_PER_SAMPLE / 8));
  writeLE16(buffer + 34, BITS_PER_SAMPLE);
  memcpy(buffer + 36, "data", 4);
  writeLE32(buffer + 40, pcmBytes);
}

void writeLE16(uint8_t* p, uint16_t value) {
  p[0] = value & 0xFF;
  p[1] = (value >> 8) & 0xFF;
}

void writeLE32(uint8_t* p, uint32_t value) {
  p[0] = value & 0xFF;
  p[1] = (value >> 8) & 0xFF;
  p[2] = (value >> 16) & 0xFF;
  p[3] = (value >> 24) & 0xFF;
}

String extractJsonString(const String& json, const String& keyName) {
  String key = "\"" + keyName + "\"";
  int keyIndex = json.indexOf(key);
  if (keyIndex < 0) return "";

  int colon = json.indexOf(":", keyIndex);
  int quote = json.indexOf("\"", colon + 1);
  if (colon < 0 || quote < 0) return "";

  String value = "";
  bool escaping = false;
  for (int i = quote + 1; i < json.length(); i++) {
    char c = json[i];
    if (escaping) {
      if (c == 'n') value += '\n';
      else if (c == 'r') value += '\r';
      else if (c == 't') value += '\t';
      else value += c;
      escaping = false;
      continue;
    }
    if (c == '\\') {
      escaping = true;
      continue;
    }
    if (c == '"') {
      break;
    }
    value += c;
  }
  return value;
}

String nodeStatusName() {
  switch (nodeConnectivityState) {
    case NODE_BOOT: return "BOOT";
    case NODE_WIFI_CONFIG: return "WIFI_CONFIG";
    case NODE_WIFI_CONNECTING: return "WIFI_CONNECTING";
    case NODE_ONLINE: return "ONLINE";
    case NODE_OFFLINE_RETRY: return "OFFLINE_RETRY";
    case NODE_FACTORY_RESET: return "FACTORY_RESET";
    default: return "BOOT";
  }
}

void blinkResponseLed() {
  for (int i = 0; i < 4; i++) {
    digitalWrite(LED_RESPONSE_PIN, HIGH);
    delay(120);
    digitalWrite(LED_RESPONSE_PIN, LOW);
    delay(120);
  }
}

String createEventId() {
  eventSequence++;
  uint32_t chipId = (uint32_t)(ESP.getEfuseMac() & 0xFFFFFFFF);
  return "evt_" + String(chipId, HEX) + "_" + String(bootNonce, HEX) + "_" + String(eventSequence);
}
