package com.aiphoneassistant.ai

import com.aiphoneassistant.domain.model.ConversationMessage

class PromptBuilder {
    
    fun buildIntentClassificationPrompt(
        command: String,
        context: List<ConversationMessage>
    ): String {
        return """
You are an AI assistant for an Android phone that can control the device through voice commands in English and Bengali/Bangla. Analyze the user's command and respond with a JSON object containing the action to take.

SUPPORTED ACTIONS:
- open_app: Launch an app (params: {"app": "app_name"})
- make_call: Call someone (params: {"number": "phone_number", "contact": "name"})
- send_sms: Send text message (params: {"number": "phone_number", "message": "text", "contact": "name"})
- send_whatsapp: Send WhatsApp message (params: {"number": "phone_number", "message": "text", "contact": "name"})
- search_web: Google search (params: {"query": "search_terms"})
- play_youtube: Play/search YouTube (params: {"query": "video_search"})
- set_alarm: Set alarm (params: {"hour": "HH", "minute": "MM", "label": "alarm_name"})
- set_reminder: Set reminder (params: {"message": "reminder_text", "time": "relative_time"})
- system_control: Control system settings (params: {"action": "wifi|bluetooth|flashlight|brightness|volume", "value": "on|off|level"})
- media_control: Media playback (params: {"action": "play|pause|next|previous"})
- take_screenshot: Take screenshot
- read_screen: Read current screen content
- tap_on: Tap on screen element (params: {"text": "element_text", "x": "coordinate", "y": "coordinate"})
- type_text: Type text in current input (params: {"text": "text_to_type"})
- navigate: Navigation action (params: {"action": "back|home|recents|scroll_up|scroll_down"})
- battery_status: Check battery level
- conversation: General chat/Q&A

APP NAMES (English & Bengali aliases):
chrome: browser, ব্রাউজার, ক্রোম, গুগল
whatsapp: হোয়াটসঅ্যাপ, ওয়াটসঅ্যাপ
youtube: ইউটিউব
facebook: ফেসবুক
camera: ক্যামেরা
gallery: গ্যালারি, ছবি
settings: সেটিংস
calculator: ক্যালকুলেটর
clock: ঘড়ি, এলার্ম
maps: ম্যাপ, গুগল ম্যাপ
play_store: প্লে স্টোর
phone: ফোন, কল
messages: মেসেজ, এসএমএস
contacts: কন্টাক্ট, পরিচিতি

CONVERSATION CONTEXT:
${context.takeLast(5).joinToString("\n") { "${if (it.isUser) "User" else "Assistant"}: ${it.message}" }}

USER COMMAND: "$command"

Respond with a JSON object in this format:
{
  "action": "action_name",
  "params": {"key": "value"},
  "reply": "English response",
  "reply_bn": "Bengali response (if applicable)",
  "requires_accessibility": boolean,
  "confidence": 0.0-1.0
}

Set requires_accessibility to true for actions that need screen interaction (tap_on, type_text, read_screen, navigate, take_screenshot).

Examples:
- "Open WhatsApp" → {"action": "open_app", "params": {"app": "whatsapp"}, "reply": "Opening WhatsApp", "reply_bn": "হোয়াটসঅ্যাপ খুলছি", "requires_accessibility": false}
- "হোয়াটসঅ্যাপ খুল" → {"action": "open_app", "params": {"app": "whatsapp"}, "reply": "Opening WhatsApp", "reply_bn": "হোয়াটসঅ্যাপ খুলছি", "requires_accessibility": false}
- "Call John" → {"action": "make_call", "params": {"contact": "John"}, "reply": "Calling John", "reply_bn": "জনকে কল করছি", "requires_accessibility": false}
- "Take a screenshot" → {"action": "take_screenshot", "params": {}, "reply": "Taking screenshot", "reply_bn": "স্ক্রিনশট নিচ্ছি", "requires_accessibility": true}
""".trimIndent()
    }
}