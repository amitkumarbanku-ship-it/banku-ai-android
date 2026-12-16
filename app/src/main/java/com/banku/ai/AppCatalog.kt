package com.banku.ai

import android.content.Context
import android.content.Intent

data class AppTarget(
    val name: String,
    val aliases: List<String>,
    val packageName: String
)

object AppCatalog {

    private val knownApps = listOf(
        AppTarget("WhatsApp", listOf("whatsapp", "व्हाट्सएप"), "com.whatsapp"),
        AppTarget("Facebook", listOf("facebook", "फेसबुक"), "com.facebook.katana"),
        AppTarget("Instagram", listOf("instagram", "इंस्टाग्राम"), "com.instagram.android"),
        AppTarget("YouTube", listOf("youtube", "यूट्यूब"), "com.google.android.youtube"),
        AppTarget("Telegram", listOf("telegram", "टेलीग्राम"), "org.telegram.messenger"),
        AppTarget("Snapchat", listOf("snapchat", "स्नैपचैट"), "com.snapchat.android"),
        AppTarget("X", listOf("twitter", "ट्विटर"), "com.twitter.android"),
        AppTarget("Chrome", listOf("chrome", "क्रोम"), "com.android.chrome"),
        AppTarget("Gmail", listOf("gmail", "जीमेल"), "com.google.android.gm"),
        AppTarget("Google Maps", listOf("google maps", "maps", "मैप"), "com.google.android.apps.maps"),
        AppTarget("Camera", listOf("camera", "कैमरा"), "com.sec.android.app.camera"),
        AppTarget("Gallery", listOf("gallery", "गैलरी"), "com.sec.android.gallery3d"),
        AppTarget("Settings", listOf("settings", "सेटिंग"), "com.android.settings"),
        AppTarget("Phone", listOf("phone", "dialer", "फोन"), "com.samsung.android.dialer"),
        AppTarget("Messages", listOf("messages", "message", "मैसेज"), "com.samsung.android.messaging"),
        AppTarget("Contacts", listOf("contacts", "contact", "कॉन्टैक्ट"), "com.samsung.android.contacts")
    )

    fun findApp(command: String): AppTarget? {
        val text = command.lowercase().trim()

        return knownApps.firstOrNull { app ->
            app.aliases.any { alias ->
                text.contains(alias.lowercase())
            } || text.contains(app.name.lowercase())
        }
    }

    fun openApp(context: Context, app: AppTarget): Boolean {
        return try {
            val intent = context.packageManager
                .getLaunchIntentForPackage(app.packageName)

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun findInstalledApp(context: Context, command: String): Boolean {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val apps = pm.queryIntentActivities(intent, 0)
        val search = command.lowercase().trim()

        val match = apps.firstOrNull { item ->
            val label = item.loadLabel(pm).toString().lowercase()
            search.contains(label) || label.contains(search)
        }

        if (match != null) {
            val launchIntent = pm.getLaunchIntentForPackage(
                match.activityInfo.packageName
            )

            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                return true
            }
        }

        return false
    }
}
