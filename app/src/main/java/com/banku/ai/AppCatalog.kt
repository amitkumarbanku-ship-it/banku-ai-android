package com.banku.ai

import android.content.Context
import android.content.Intent

data class AppTarget(
    val name: String,
    val aliases: List<String>,
    val packages: List<String>
)

object AppCatalog {

    val apps = listOf(
        AppTarget("WhatsApp", listOf("whatsapp", "व्हाट्सएप"), listOf("com.whatsapp")),
        AppTarget("Facebook", listOf("facebook", "फेसबुक"), listOf("com.facebook.katana")),
        AppTarget("Instagram", listOf("instagram", "इंस्टाग्राम"), listOf("com.instagram.android")),
        AppTarget("YouTube", listOf("youtube", "यूट्यूब"), listOf("com.google.android.youtube")),
        AppTarget("Telegram", listOf("telegram", "टेलीग्राम"), listOf("org.telegram.messenger")),
        AppTarget("Snapchat", listOf("snapchat", "स्नैपचैट"), listOf("com.snapchat.android")),
        AppTarget("X", listOf("twitter", "ट्विटर", "एक्स"), listOf("com.twitter.android")),
        AppTarget("Chrome", listOf("chrome", "क्रोम"), listOf("com.android.chrome")),
        AppTarget("Gmail", listOf("gmail", "जीमेल"), listOf("com.google.android.gm")),
        AppTarget("Google Maps", listOf("maps", "google maps", "मैप"), listOf("com.google.android.apps.maps")),
        AppTarget("Camera", listOf("camera", "कैमरा"), listOf("com.sec.android.app.camera")),
        AppTarget("Gallery", listOf("gallery", "गैलरी"), listOf("com.sec.android.gallery3d")),
        AppTarget("Settings", listOf("settings", "सेटिंग"), listOf("com.android.settings")),
        AppTarget("Phone", listOf("phone", "dialer", "फोन"), listOf("com.samsung.android.dialer", "com.android.dialer")),
        AppTarget("Messages", listOf("messages", "message", "मैसेज"), listOf("com.samsung.android.messaging", "com.google.android.apps.messaging")),
        AppTarget("Contacts", listOf("contacts", "contact", "कॉन्टैक्ट"), listOf("com.samsung.android.contacts", "com.google.android.contacts"))
    )

    fun findApp(command: String): AppTarget? {
        val text = command.lowercase()
        return apps.firstOrNull { app ->
            app.aliases.any { alias -> text.contains(alias.lowercase()) } ||
            text.contains(app.name.lowercase())
        }
    }

    fun openApp(context: Context, app: AppTarget): Boolean {
        for (packageName in app.packages) {
            try {
                val launchIntent =
                    context.packageManager.getLaunchIntentForPackage(packageName)

                if (launchIntent != null) {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launchIntent)
                    return true
                }
            } catch (_: Exception) {
                // Try the next known package.
            }
        }
        return false
    }
}
