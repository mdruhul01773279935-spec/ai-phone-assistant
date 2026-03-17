package com.aiphoneassistant.actions

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.SmsManager
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles all communication actions:
 * - Phone calls
 * - SMS messages
 * - WhatsApp messages
 * - Email
 * - Telegram
 */
@Singleton
class CommunicationActions @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val TAG = "CommunicationActions"
    }

    // ------------------------------------------------------------------ //
    // Phone Calls
    // ------------------------------------------------------------------ //

    fun makeCall(number: String): ActionResult {
        return try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:${number.trim()}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult(true, "Calling $number")
        } catch (e: SecurityException) {
            // No CALL_PHONE permission — fall back to dialer
            dialNumber(number)
        } catch (e: Exception) {
            Log.e(TAG, "makeCall failed", e)
            ActionResult(false, "Failed to call: ${e.message}")
        }
    }

    fun dialNumber(number: String): ActionResult {
        return try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${number.trim()}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult(true, "Opening dialer for $number")
        } catch (e: Exception) {
            ActionResult(false, "Failed to open dialer: ${e.message}")
        }
    }

    // ------------------------------------------------------------------ //
    // SMS
    // ------------------------------------------------------------------ //

    fun sendSMS(number: String, message: String): ActionResult {
        return try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(number.trim(), null, message, null, null)
            ActionResult(true, "SMS sent to $number")
        } catch (e: SecurityException) {
            // No SMS permission — open SMS app instead
            openSmsApp(number, message)
        } catch (e: Exception) {
            Log.e(TAG, "sendSMS failed", e)
            ActionResult(false, "Failed to send SMS: ${e.message}")
        }
    }

    fun openSmsApp(number: String = "", message: String = ""): ActionResult {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:${number.trim()}")
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult(true, "Opened SMS app for $number")
        } catch (e: Exception) {
            ActionResult(false, "Failed to open SMS app: ${e.message}")
        }
    }

    // ------------------------------------------------------------------ //
    // WhatsApp
    // ------------------------------------------------------------------ //

    fun sendWhatsApp(number: String, message: String = ""): ActionResult {
        return try {
            // Format number: remove spaces/dashes, ensure country code
            val cleanNumber = number.replace(Regex("[\\s\\-()]"), "")

            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = if (message.isNotEmpty()) {
                    Uri.parse("https://wa.me/$cleanNumber?text=${Uri.encode(message)}")
                } else {
                    Uri.parse("https://wa.me/$cleanNumber")
                }
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            // Check if WhatsApp is installed
            if (isAppInstalled("com.whatsapp") || isAppInstalled("com.whatsapp.w4b")) {
                intent.setPackage("com.whatsapp")
            }

            context.startActivity(intent)
            ActionResult(true, "Opening WhatsApp for $number")
        } catch (e: Exception) {
            Log.e(TAG, "sendWhatsApp failed", e)
            ActionResult(false, "Failed to open WhatsApp: ${e.message}")
        }
    }

    fun openWhatsApp(): ActionResult {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
                ?: context.packageManager.getLaunchIntentForPackage("com.whatsapp.w4b")
                ?: return ActionResult(false, "WhatsApp not installed")
            
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            ActionResult(true, "Opened WhatsApp")
        } catch (e: Exception) {
            ActionResult(false, "Failed to open WhatsApp: ${e.message}")
        }
    }

    // ------------------------------------------------------------------ //
    // Email
    // ------------------------------------------------------------------ //

    fun sendEmail(to: String = "", subject: String = "", body: String = ""): ActionResult {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                if (to.isNotEmpty()) putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
                if (subject.isNotEmpty()) putExtra(Intent.EXTRA_SUBJECT, subject)
                if (body.isNotEmpty()) putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult(true, "Opening email${if (to.isNotEmpty()) " to $to" else ""}")
        } catch (e: Exception) {
            ActionResult(false, "Failed to open email: ${e.message}")
        }
    }

    // ------------------------------------------------------------------ //
    // Telegram
    // ------------------------------------------------------------------ //

    fun openTelegram(username: String = ""): ActionResult {
        return try {
            val intent = if (username.isNotEmpty()) {
                Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?domain=${username.removePrefix("@")}")).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                context.packageManager.getLaunchIntentForPackage("org.telegram.messenger")
                    ?: return ActionResult(false, "Telegram not installed")
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            ActionResult(true, "Opened Telegram${if (username.isNotEmpty()) " for $username" else ""}")
        } catch (e: Exception) {
            ActionResult(false, "Failed to open Telegram: ${e.message}")
        }
    }

    // ------------------------------------------------------------------ //
    // Contacts Lookup
    // ------------------------------------------------------------------ //

    fun findContactNumber(name: String): String? {
        return try {
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$name%"),
                null
            )
            cursor?.use {
                if (it.moveToFirst()) {
                    it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                } else null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Contact lookup failed", e)
            null
        }
    }

    fun openContacts(): ActionResult {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = ContactsContract.Contacts.CONTENT_URI
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult(true, "Opened Contacts")
        } catch (e: Exception) {
            ActionResult(false, "Failed to open Contacts: ${e.message}")
        }
    }

    // ------------------------------------------------------------------ //
    // Helpers
    // ------------------------------------------------------------------ //

    private fun isAppInstalled(packageName: String): Boolean {
        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }
}

data class ActionResult(
    val success: Boolean,
    val message: String,
    val details: Map<String, Any> = emptyMap()
)
