# 🤖 AI Phone Assistant

A personal AI assistant for **unrooted Android phones** that understands **English** and **বাংলা** (Bangla) voice commands and can control your phone.

## ✨ Features

### 🎤 Voice Control
- Speak in **English** or **বাংলা** — auto-detects language
- Floating bubble overlay — tap from anywhere to give commands
- Text input also available via chat interface

### 📱 Phone Control (NO ROOT needed!)
Uses Android **Accessibility Service** to control your phone:

| Action | English Example | Bangla Example |
|--------|----------------|----------------|
| Open apps | "Open WhatsApp" | "হোয়াটসঅ্যাপ খোলো" |
| Make calls | "Call John" | "জনকে কল করো" |
| Send SMS | "Send message to Mom" | "আম্মাকে মেসেজ পাঠাও" |
| WhatsApp | "Send WhatsApp to Ali" | "আলীকে হোয়াটসঅ্যাপ মেসেজ পাঠাও" |
| Web search | "Search for recipes" | "রেসিপি খুঁজো" |
| YouTube | "Play music on YouTube" | "ইউটিউবে গান চালাও" |
| Set alarm | "Set alarm for 7 AM" | "সকাল ৭টায় এলার্ম দাও" |
| Volume | "Turn volume up" | "ভলিউম বাড়াও" |
| Brightness | "Set brightness to 50%" | "ব্রাইটনেস ৫০% করো" |
| Flashlight | "Turn on flashlight" | "ফ্ল্যাশলাইট চালু করো" |
| Screenshot | "Take screenshot" | "স্ক্রিনশট নাও" |
| Navigate | "Go back" / "Go home" | "পিছনে যাও" / "হোমে যাও" |
| Battery | "Battery level?" | "ব্যাটারি কতটুকু আছে?" |
| Media | "Next song" / "Pause" | "পরের গান" / "থামাও" |
| Read screen | "What's on screen?" | "স্ক্রিনে কী আছে?" |
| Type text | "Type hello" | "হ্যালো টাইপ করো" |
| General chat | "Tell me a joke" | "একটা জোক বলো" |

### 🧠 Smart AI
- Powered by **OpenAI GPT** for natural language understanding
- Remembers conversation context (last 50 exchanges)
- Responds in the same language you speak

## 📋 Requirements

- Android **8.0+** (API 26)
- OpenAI API key ([get one here](https://platform.openai.com/api-keys))
- Internet connection (for AI processing)

## 🚀 Installation

### Option 1: Build from source
1. Open project in **Android Studio** (Hedgehog 2023.1.1+)
2. Sync Gradle
3. Build & install on your phone

### Option 2: Install APK
Build the release APK:
```bash
./gradlew assembleRelease
```
Transfer `app/build/outputs/apk/release/app-release.apk` to your phone and install.

## ⚙️ Setup (First Run)

The app will guide you through these steps on first launch:

### Step 1: OpenAI API Key
- Open Settings → Enter your API key
- Get one at: https://platform.openai.com/api-keys

### Step 2: Microphone Permission
- The app will ask for microphone access
- Required for voice commands

### Step 3: Accessibility Service ⭐
This is the **key permission** that lets the assistant control your phone:

1. The app will show a button → "Enable Accessibility Service"
2. It opens **Settings → Accessibility**
3. Find **"AI Phone Assistant"** in the list
4. Toggle it **ON**
5. Confirm the dialog

**Why is this needed?** The Accessibility Service allows the app to:
- Read what's on your screen
- Tap buttons and type text
- Navigate between apps
- Take screenshots

**Is it safe?** Yes — the app only acts when you give a command. All code is open source and runs locally. Only your voice commands are sent to OpenAI for understanding.

### Step 4: Overlay Permission
Allows the floating bubble to appear on top of other apps:

1. Tap "Enable Overlay Permission"
2. Toggle **"Allow display over other apps"** ON

### Step 5: Notification Access (Optional)
For reading notifications aloud.

## 🎯 Usage

### Floating Bubble
- **Tap** the bubble → Start listening for a command
- **Long press** → Open the full app
- **Drag** → Move the bubble anywhere on screen

### Chat Interface
- Type commands in the text field
- Or tap the **mic button** to speak
- See conversation history with your assistant

### Voice Commands
Just speak naturally! Examples:

**English:**
- "Open Chrome and search for weather"
- "Call +880171XXXXXXX"
- "Set a timer for 10 minutes"
- "What's my battery level?"
- "Turn on WiFi"
- "Take a screenshot"

**বাংলা:**
- "ক্রোম খোলো আর আবহাওয়া খুঁজো"
- "আম্মাকে ফোন করো"
- "১০ মিনিটের টাইমার দাও"
- "ব্যাটারি কতটুকু আছে?"
- "ওয়াইফাই চালু করো"
- "স্ক্রিনশট নাও"

## 📁 Project Structure

```
ai-phone-assistant/
├── app/src/main/java/com/aiphoneassistant/
│   ├── service/                    # Android Services
│   │   ├── AssistantAccessibilityService.kt  # Phone control engine
│   │   ├── FloatingBubbleService.kt          # Overlay bubble
│   │   ├── AssistantForegroundService.kt     # Keep-alive service
│   │   └── BootReceiver.kt                   # Auto-start on boot
│   │
│   ├── actions/                    # Action handlers
│   │   ├── ActionDispatcher.kt     # Routes intents → actions
│   │   ├── PhoneActions.kt         # Calls, SMS, alarms, intents
│   │   ├── CommunicationActions.kt # WhatsApp, email, Telegram
│   │   ├── AppLauncher.kt          # App launching (EN + BN names)
│   │   ├── SystemController.kt     # Volume, brightness, WiFi, BT
│   │   └── MediaController.kt      # Play/pause, next/prev
│   │
│   ├── voice/                      # Voice I/O
│   │   ├── VoiceRecognizer.kt      # Android SpeechRecognizer
│   │   ├── TextToSpeechManager.kt  # Android TTS
│   │   └── WakeWordDetector.kt     # Wake word detection
│   │
│   ├── ai/                         # AI/LLM layer
│   │   ├── IntentClassifier.kt     # GPT intent parsing
│   │   └── PromptBuilder.kt        # System prompts (EN + BN)
│   │
│   ├── data/                       # Data layer
│   │   ├── local/                  # Room DB for conversation
│   │   ├── remote/                 # OpenAI API (Retrofit)
│   │   └── repository/
│   │
│   ├── domain/                     # Domain models & use cases
│   ├── di/                         # Hilt DI modules
│   └── presentation/               # UI (Compose + Material 3)
│       ├── ui/chat/                # Chat screen
│       ├── ui/settings/            # Settings screen
│       ├── ui/onboarding/          # Permission setup guide
│       └── ui/components/          # Reusable UI components
│
├── app/src/main/assets/
│   └── app_registry.json           # App names in English + Bangla
│
└── app/src/main/res/
    ├── xml/accessibility_service_config.xml
    ├── layout/floating_bubble.xml
    ├── drawable/                    # Vector icons
    └── values/                     # Themes, colors, strings
```

## 🔧 Customization

### Add Custom Apps
Edit `app/src/main/assets/app_registry.json`:
```json
{
  "my_app": {
    "package": "com.example.myapp",
    "aliases": ["my app", "আমার অ্যাপ"]
  }
}
```

### Change Language
Settings → Language Preference → Choose English, Bangla, or Auto-detect

### Change AI Model
Settings → you can change the OpenAI model (default: gpt-4o-mini)

## 🔒 Privacy

- **Voice data** → Processed locally by Android's SpeechRecognizer
- **Commands** → Sent to OpenAI API for understanding (encrypted HTTPS)
- **Conversation history** → Stored locally in Room database
- **No tracking** → No analytics, no ads, no data collection
- **Open source** → You can verify everything

## ❓ Troubleshooting

**"Accessibility Service keeps turning off"**
- Some phone brands (Xiaomi, Huawei, Samsung) aggressively kill background services
- Go to Settings → Battery → find AI Phone Assistant → Disable battery optimization
- On MIUI: Settings → Apps → AI Phone Assistant → Autostart → Enable

**"Voice recognition not working"**
- Make sure microphone permission is granted
- Check if Google app is installed (provides speech recognition)
- Try switching language in settings

**"Commands not understood correctly"**
- Speak clearly and wait for the listening indicator
- Check your OpenAI API key in settings
- Make sure you have internet connection

**"Floating bubble not showing"**
- Enable "Draw over other apps" permission
- Some launchers block overlays — try from a different app

**"App not controlling phone"**
- Make sure Accessibility Service is enabled
- Re-enable it if it was turned off automatically
- Check Settings → Accessibility → AI Phone Assistant → ON

## 📜 Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| DI | Hilt |
| Database | Room |
| Network | Retrofit + OkHttp |
| AI | OpenAI GPT API |
| Voice In | Android SpeechRecognizer |
| Voice Out | Android TextToSpeech |
| Phone Control | Accessibility Service |

## 📄 License

MIT — use however you like.
