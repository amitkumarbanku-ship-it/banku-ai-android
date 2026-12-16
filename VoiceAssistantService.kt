package com.banku.ai

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Build
import android.os.IBinder
import android.provider.ContactsContract
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.telephony.PhoneNumberUtils
import android.net.Uri
import android.widget.Toast
import java.util.Locale

class VoiceAssistantService : Service(), TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ready = false
    private var waitingForCallConfirm: String? = null
    private val channelId = "banku_voice"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(10, notification())
        tts = TextToSpeech(this, this)
        startRecognition()
    }

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) tts?.language = Locale("hi", "IN")
    }

    private fun say(message: String) {
        if (ready) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "banku")
    }

    private fun startRecognition() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Is phone par speech recognition available nahi hai.")
            stopSelf()
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: android.os.Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) { restartListening() }
            override fun onResults(results: android.os.Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) handleCommand(text.lowercase(Locale.ROOT))
                restartListening()
            }
            override fun onPartialResults(partialResults: android.os.Bundle?) {}
            override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
        })
        restartListening()
    }

    private fun restartListening() {
        android.os.Handler(mainLooper).postDelayed({
            if (recognizer != null) {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                try { recognizer?.startListening(intent) } catch (_: Exception) {}
            }
        }, 700)
    }

    private fun handleCommand(command: String) {
        if (command.contains("hey banku") || command.contains("हे बैंकू") || command.contains("है बैंकू")) {
            say("जी, बताइए।")
            return
        }
        val pending = waitingForCallConfirm
        if (pending != null) {
            if (command.contains("हाँ") || command.contains("yes") || command.contains("ha")) {
                waitingForCallConfirm = null
                openDialer(pending)
            } else if (command.contains("नहीं") || command.contains("no") || command.contains("cancel")) {
                waitingForCallConfirm = null
                say("कॉल रद्द कर दी गई।")
            }
            return
        }
        when {
            command.contains("फोन लॉक") || command.contains("lock phone") || command.contains("मोबाइल लॉक") -> lockPhone()
            command.contains("call") || command.contains("कॉल") || command.contains("फोन लगाओ") -> {
                val query = command.replace("hey banku", "").replace("call", "")
                    .replace("कॉल", "").replace("लगाओ", "").replace("करो", "")
                    .replace("फोन", "").trim()
                val number = findContactNumber(query)
                if (number == null) say("यह नाम contacts में नहीं मिला।")
                else {
                    waitingForCallConfirm = number
                    say("क्या मैं इस नंबर पर कॉल करने के लिए डायलर खोलूँ? हाँ या नहीं बोलें।")
                }
            }
            command.contains("whatsapp") || command.contains("व्हाट्सएप") -> launchPackage("com.whatsapp", "WhatsApp")
            command.contains("facebook") || command.contains("फेसबुक") -> launchPackage("com.facebook.katana", "Facebook")
            command.contains("instagram") || command.contains("इंस्टाग्राम") -> launchPackage("com.instagram.android", "Instagram")
            command.contains("youtube") || command.contains("यूट्यूब") -> launchPackage("com.google.android.youtube", "YouTube")
            command.contains("chrome") || command.contains("क्रोम") -> launchPackage("com.android.chrome", "Chrome")
            command.contains("settings") || command.contains("सेटिंग") -> launchPackage("com.android.settings", "Settings")
            command.contains("समय") || command.contains("time") -> say("अभी " + java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date()) + " बजे हैं।")
            else -> say("मैंने सुना: $command. इस command का support अभी जोड़ा नहीं गया है।")
        }
    }

    private fun findContactNumber(query: String): String? {
        if (query.isBlank() || checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return null
        var cursor: Cursor? = null
        try {
            cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$query%"),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )
            if (cursor != null && cursor.moveToFirst()) return cursor.getString(0)
        } catch (_: Exception) {
        } finally { cursor?.close() }
        return null
    }

    private fun openDialer(number: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
            say("Samsung Phone dialer khol raha hoon.")
        } catch (_: Exception) { say("Dialer open nahi ho paya.") }
    }

    private fun lockPhone() {
        val component = ComponentName(this, BankuDeviceAdminReceiver::class.java)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (dpm.isAdminActive(component)) {
            dpm.lockNow()
            say("फोन लॉक कर रहा हूँ।")
        } else {
            say("पहले BANKU AI को Device Admin permission दें।")
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            startActivity(intent)
        }
    }

    private fun launchPackage(packageName: String, label: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            say("$label खोल रहा हूँ।")
        } else say("$label install नहीं है।")
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(channelId, "BANKU AI Voice", NotificationManager.IMPORTANCE_LOW))
        }
    }

    private fun notification(): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId).setContentTitle("BANKU AI active")
                .setContentText("Voice listening active — tap to open").setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .setContentIntent(open).setOngoing(true).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setContentTitle("BANKU AI active").setContentText("Voice listening active")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now).setOngoing(true).build()
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        recognizer = null
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
