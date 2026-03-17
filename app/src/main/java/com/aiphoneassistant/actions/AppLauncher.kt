package com.aiphoneassistant.actions

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import com.aiphoneassistant.domain.model.AppInfo
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLauncher @Inject constructor(
    private val context: Context,
    private val gson: Gson
) {
    
    companion object {
        private const val TAG = "AppLauncher"
    }
    
    private val appRegistry: Map<String, Map<String, Any>> by lazy {
        loadAppRegistry()
    }
    
    fun openApp(appName: String): Boolean {
        val packageName = findPackageNameForApp(appName.lowercase())
        return if (packageName != null) {
            launchApp(packageName)
        } else {
            Log.w(TAG, "App not found: $appName")
            false
        }
    }
    
    fun launchApp(packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
                Log.d(TAG, "Launched app: $packageName")
                true
            } else {
                Log.e(TAG, "Launch intent not found for: $packageName")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch app: $packageName", e)
            false
        }
    }
    
    fun getInstalledApps(): List<AppInfo> {
        return try {
            val packageManager = context.packageManager
            val packages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            
            packages.mapNotNull { appInfo ->
                try {
                    val appName = packageManager.getApplicationLabel(appInfo).toString()
                    val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    
                    AppInfo(
                        name = appName,
                        packageName = appInfo.packageName,
                        aliases = getAliasesForPackage(appInfo.packageName),
                        isSystemApp = isSystemApp
                    )
                } catch (e: Exception) {
                    null
                }
            }.sortedBy { it.name }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get installed apps", e)
            emptyList()
        }
    }
    
    private fun findPackageNameForApp(searchTerm: String): String? {
        // First check our registry
        appRegistry.forEach { (appKey, appData) ->
            val packageName = appData["package"] as? String ?: return@forEach
            val aliases = (appData["aliases"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            
            if (appKey.equals(searchTerm, ignoreCase = true) ||
                aliases.any { it.equals(searchTerm, ignoreCase = true) }
            ) {
                return packageName
            }
        }
        
        // Then search installed apps by name
        val installedApps = getInstalledApps()
        installedApps.forEach { app ->
            if (app.name.lowercase().contains(searchTerm) ||
                app.packageName.lowercase().contains(searchTerm) ||
                app.aliases.any { it.lowercase().contains(searchTerm) }
            ) {
                return app.packageName
            }
        }
        
        return null
    }
    
    private fun getAliasesForPackage(packageName: String): List<String> {
        appRegistry.values.forEach { appData ->
            if ((appData["package"] as? String) == packageName) {
                return (appData["aliases"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            }
        }
        return emptyList()
    }
    
    private fun loadAppRegistry(): Map<String, Map<String, Any>> {
        return try {
            val inputStream = context.assets.open("app_registry.json")
            val json = inputStream.bufferedReader().use { it.readText() }
            
            val type = object : TypeToken<Map<String, Map<String, Any>>>() {}.type
            gson.fromJson(json, type) ?: emptyMap()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load app registry", e)
            getDefaultRegistry()
        }
    }
    
    private fun getDefaultRegistry(): Map<String, Map<String, Any>> {
        return mapOf(
            "chrome" to mapOf(
                "package" to "com.android.chrome",
                "aliases" to listOf("browser", "ব্রাউজার", "ক্রোম", "গুগল")
            ),
            "whatsapp" to mapOf(
                "package" to "com.whatsapp",
                "aliases" to listOf("হোয়াটসঅ্যাপ", "ওয়াটসঅ্যাপ")
            ),
            "youtube" to mapOf(
                "package" to "com.google.android.youtube",
                "aliases" to listOf("ইউটিউব")
            ),
            "facebook" to mapOf(
                "package" to "com.facebook.katana",
                "aliases" to listOf("ফেসবুক")
            ),
            "camera" to mapOf(
                "package" to "com.android.camera",
                "aliases" to listOf("ক্যামেরা")
            ),
            "gallery" to mapOf(
                "package" to "com.google.android.apps.photos",
                "aliases" to listOf("গ্যালারি", "ছবি")
            ),
            "settings" to mapOf(
                "package" to "com.android.settings",
                "aliases" to listOf("সেটিংস")
            ),
            "calculator" to mapOf(
                "package" to "com.google.android.calculator",
                "aliases" to listOf("ক্যালকুলেটর")
            ),
            "clock" to mapOf(
                "package" to "com.google.android.deskclock",
                "aliases" to listOf("ঘড়ি", "এলার্ম")
            ),
            "maps" to mapOf(
                "package" to "com.google.android.apps.maps",
                "aliases" to listOf("ম্যাপ", "গুগল ম্যাপ")
            ),
            "play_store" to mapOf(
                "package" to "com.android.vending",
                "aliases" to listOf("প্লে স্টোর")
            ),
            "phone" to mapOf(
                "package" to "com.android.dialer",
                "aliases" to listOf("ফোন", "কল")
            ),
            "messages" to mapOf(
                "package" to "com.google.android.apps.messaging",
                "aliases" to listOf("মেসেজ", "এসএমএস")
            ),
            "contacts" to mapOf(
                "package" to "com.android.contacts",
                "aliases" to listOf("কন্টাক্ট", "পরিচিতি")
            )
        )
    }
}