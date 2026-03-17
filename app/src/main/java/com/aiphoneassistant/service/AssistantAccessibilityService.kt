package com.aiphoneassistant.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import java.util.*
import kotlin.collections.ArrayDeque

class AssistantAccessibilityService : AccessibilityService() {
    
    companion object {
        private const val TAG = "AssistantAccessibility"
        @Volatile
        var instance: AssistantAccessibilityService? = null
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        Log.d(TAG, "Accessibility service created")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Log.d(TAG, "Accessibility service destroyed")
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "Accessibility service connected")
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // We can use this to monitor app changes, but for basic functionality, we don't need to handle events
        event?.let {
            Log.v(TAG, "Accessibility event: ${it.eventType} in ${it.packageName}")
        }
    }
    
    override fun onInterrupt() {
        Log.d(TAG, "Accessibility service interrupted")
    }
    
    // SCREEN READING FUNCTIONS
    
    fun getScreenContent(): String {
        val rootNode = rootInActiveWindow ?: return "Could not access screen content"
        return extractTextFromNode(rootNode).trim()
    }
    
    private fun extractTextFromNode(node: AccessibilityNodeInfo): String {
        val result = StringBuilder()
        
        // Add current node text if available
        node.text?.let { text ->
            if (text.isNotBlank()) {
                result.append(text.toString().trim()).append(" ")
            }
        }
        
        // Add content description if available and different from text
        node.contentDescription?.let { desc ->
            val descStr = desc.toString().trim()
            if (descStr.isNotBlank() && descStr != node.text?.toString()?.trim()) {
                result.append(descStr).append(" ")
            }
        }
        
        // Recursively process children
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                result.append(extractTextFromNode(child))
                child.recycle()
            }
        }
        
        return result.toString()
    }
    
    fun findElementByText(searchText: String, exactMatch: Boolean = false): AccessibilityNodeInfo? {
        val rootNode = rootInActiveWindow ?: return null
        return findNodeByText(rootNode, searchText, exactMatch)
    }
    
    private fun findNodeByText(
        node: AccessibilityNodeInfo,
        searchText: String,
        exactMatch: Boolean
    ): AccessibilityNodeInfo? {
        val nodeText = node.text?.toString()?.lowercase(Locale.getDefault())
        val nodeDesc = node.contentDescription?.toString()?.lowercase(Locale.getDefault())
        val search = searchText.lowercase(Locale.getDefault())
        
        val matches = if (exactMatch) {
            nodeText == search || nodeDesc == search
        } else {
            nodeText?.contains(search) == true || nodeDesc?.contains(search) == true
        }
        
        if (matches && (node.isClickable || node.isFocusable || node.isCheckable)) {
            return node
        }
        
        // Search children
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                val result = findNodeByText(child, searchText, exactMatch)
                if (result != null) {
                    child.recycle()
                    return result
                }
                child.recycle()
            }
        }
        
        return null
    }
    
    // ACTION FUNCTIONS
    
    fun tapElement(nodeInfo: AccessibilityNodeInfo): Boolean {
        return nodeInfo.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }
    
    fun tapAtPosition(x: Int, y: Int): Boolean {
        val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 100))
            .build()
        
        return dispatchGesture(gesture, null, null)
    }
    
    fun typeText(text: String): Boolean {
        val rootNode = rootInActiveWindow ?: return false
        val focusedNode = findFocusedNode(rootNode) ?: return false
        
        return focusedNode.performAction(
            AccessibilityNodeInfo.ACTION_SET_TEXT,
            android.os.Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
            }
        )
    }
    
    private fun findFocusedNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isFocused && node.isEditable) {
            return node
        }
        
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                val result = findFocusedNode(child)
                if (result != null) {
                    child.recycle()
                    return result
                }
                child.recycle()
            }
        }
        
        return null
    }
    
    fun swipe(startX: Int, startY: Int, endX: Int, endY: Int, duration: Long = 300): Boolean {
        val path = Path().apply {
            moveTo(startX.toFloat(), startY.toFloat())
            lineTo(endX.toFloat(), endY.toFloat())
        }
        
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()
        
        return dispatchGesture(gesture, null, null)
    }
    
    fun scrollDown(): Boolean {
        val rootNode = rootInActiveWindow ?: return false
        return rootNode.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) ||
                performSwipeGesture(0.5f, 0.7f, 0.5f, 0.3f)
    }
    
    fun scrollUp(): Boolean {
        val rootNode = rootInActiveWindow ?: return false
        return rootNode.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) ||
                performSwipeGesture(0.5f, 0.3f, 0.5f, 0.7f)
    }
    
    private fun performSwipeGesture(
        startXRatio: Float, startYRatio: Float,
        endXRatio: Float, endYRatio: Float
    ): Boolean {
        val displayMetrics = resources.displayMetrics
        val startX = (displayMetrics.widthPixels * startXRatio).toInt()
        val startY = (displayMetrics.heightPixels * startYRatio).toInt()
        val endX = (displayMetrics.widthPixels * endXRatio).toInt()
        val endY = (displayMetrics.heightPixels * endYRatio).toInt()
        
        return swipe(startX, startY, endX, endY)
    }
    
    // NAVIGATION FUNCTIONS
    
    fun pressBack(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_BACK)
    }
    
    fun pressHome(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_HOME)
    }
    
    fun pressRecents(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_RECENTS)
    }
    
    fun openNotificationShade(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
    }
    
    fun openQuickSettings(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)
    }
    
    // SMART ACTIONS
    
    fun openApp(packageName: String): Boolean {
        try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open app: $packageName", e)
        }
        return false
    }
    
    fun findAndClick(text: String): Boolean {
        val node = findElementByText(text)
        return if (node != null) {
            val result = tapElement(node)
            node.recycle()
            result
        } else {
            false
        }
    }
    
    fun takeScreenshot(): Boolean {
        return performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
    }
    
    // UTILITY FUNCTIONS
    
    fun isAccessibilityEnabled(): Boolean {
        return instance != null
    }
    
    fun getAvailableActions(): List<String> {
        val rootNode = rootInActiveWindow ?: return emptyList()
        return getNodeActions(rootNode)
    }
    
    private fun getNodeActions(node: AccessibilityNodeInfo): List<String> {
        val actions = mutableSetOf<String>()
        
        node.actionList.forEach { action ->
            when (action.id) {
                AccessibilityNodeInfo.ACTION_CLICK -> actions.add("click")
                AccessibilityNodeInfo.ACTION_LONG_CLICK -> actions.add("long_click")
                AccessibilityNodeInfo.ACTION_SCROLL_FORWARD -> actions.add("scroll_down")
                AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD -> actions.add("scroll_up")
                AccessibilityNodeInfo.ACTION_SET_TEXT -> actions.add("type_text")
            }
        }
        
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                actions.addAll(getNodeActions(child))
                child.recycle()
            }
        }
        
        return actions.toList()
    }
}