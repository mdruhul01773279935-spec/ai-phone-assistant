package com.aiphoneassistant.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class IntentResult(
    val action: String,
    val params: Map<String, String> = emptyMap(),
    val reply: String,
    val reply_bn: String? = null,
    val requires_accessibility: Boolean = false,
    val confidence: Float = 1.0f
)

enum class IntentAction(val value: String) {
    OPEN_APP("open_app"),
    MAKE_CALL("make_call"),
    SEND_SMS("send_sms"),
    SEND_WHATSAPP("send_whatsapp"),
    SEARCH_WEB("search_web"),
    PLAY_YOUTUBE("play_youtube"),
    SET_ALARM("set_alarm"),
    SET_REMINDER("set_reminder"),
    SYSTEM_CONTROL("system_control"),
    MEDIA_CONTROL("media_control"),
    TAKE_SCREENSHOT("take_screenshot"),
    READ_SCREEN("read_screen"),
    TAP_ON("tap_on"),
    TYPE_TEXT("type_text"),
    NAVIGATE("navigate"),
    BATTERY_STATUS("battery_status"),
    CONVERSATION("conversation"),
    UNKNOWN("unknown")
}