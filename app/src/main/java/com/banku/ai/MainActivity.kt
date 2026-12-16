package com.banku.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var statusText: TextView
    private lateinit var resultText: TextView
    private lateinit var tts: TextToSpeech

    private val speechRequest = 101
    private val contactsPermissionRequest = 102
    private var pendingContactName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        val heading = TextView(this).apply {
            text = "BANKU AI"
            textSize = 30f
        }

        statusText = TextView(this).apply {
            text = "Namaste! Main BANKU AI hoon."
            textSize = 18f
            setPadding(0, 24, 0, 16)
        }

        resultText = TextView(this).apply {
            text = "Mic dabakar command boliye."
            textSize = 16f
            setPadding(0, 8, 0, 24)
        }

        val speakButton = Button(this).apply {
            text = "🎤 Speak Command"
            setOnClickListener { startListening() }
        }

        val helpButton = Button(this).apply {
            text = "Voice Commands Help"
            setOnClickListener {
                showReply(
                    "Aap bol sakte hain: WhatsApp kholo, Instagram kholo, YouTube kholo, Rahul ko call karo, samay batao."
                )
            }
        }

        layout.addView(heading)
        layout.addView(statusText)
        layout.addView(speakButton)
        layout.addView(helpButton)
        layout.addView(resultText)

        setContentView(layout)
    }

    private fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "BANKU AI ko command boliye")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }

        try {
            startActivityForResult(intent, speechRequest)
        } catch (_: Exception) {
            showReply("Speech Recognition service available nahi hai.")
        }
    }

    @Deprecated("Uses activity result for speech recognition")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == speechRequest && resultCode == RESULT_OK) {
            val matches = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            val command = matches?.firstOrNull()

            if (!command.isNullOrBlank()) {
                resultText.text = "Aapne kaha: $command"
                handleCommand(command)
            } else {
                showReply("Command samajh nahi aaya. Dobara boliye.")
            }
        }
    }

    private fun handleCommand(rawCommand: String) {
        val command = rawCommand.lowercase(Locale.ROOT)

        // Contact calling
        if (containsAny(command, listOf("call", "कॉल", "फोन लगाओ", "फोन करो", "को फोन"))) {
            val name = extractContactName(command)

            if (name.isBlank()) {
                showReply("Kis contact ko call karna hai? Naam boliye.")
                return
            }

            if (checkSelfPermission(Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                pendingContactName = name
                requestPermissions(
                    arrayOf(Manifest.permission.READ_CONTACTS),
                    contactsPermissionRequest
                )
            } else {
                callContact(name)
            }
            return
        }

        // Open apps
        val app = AppCatalog.findApp(command)
        if (app != null) {
            val opened = AppCatalog.openApp(this, app)
            if (opened) {
                showReply("${app.name} khol raha hoon.")
            } else {
                showReply("${app.name} phone mein install nahi mila.")
            }
            return
        }

        // Simple phone information commands
        if (containsAny(command, listOf("time", "समय", "टाइम", "kitne baje"))) {
            val time = java.text.SimpleDateFormat(
                "hh:mm a",
                Locale.getDefault()
            ).format(java.util.Date())
            showReply("Abhi samay hai $time")
            return
        }

        if (containsAny(command, listOf("date", "तारीख", "आज कौन सा दिन"))) {
            val date = java.text.SimpleDateFormat(
                "EEEE, dd MMMM yyyy",
                Locale("hi", "IN")
            ).format(java.util.Date())
            showReply("Aaj ki tareekh $date hai.")
            return
        }

        if (containsAny(command, listOf("hello", "नमस्ते", "हेलो", "namaste"))) {
            showReply("Namaste! Main BANKU AI hoon. Aap kya karna chahte hain?")
            return
        }

        showReply("Ye command abhi mere system mein nahi hai. Aap app kholne, contact calling, samay ya tareekh pooch sakte hain.")
    }

    private fun extractContactName(command: String): String {
        val phrases = listOf(
            "please call", "call", "phone lagao", "phone karo",
            "ko call karo", "ko call lagao", "ko phone karo",
            "ko फोन लगाओ", "को कॉल करो", "को फोन करो",
            "कॉल लगाओ", "कॉल करो", "फोन लगाओ", "फोन करो",
            "मुझे कॉल लगाओ"
        )

        var name = command
        phrases.forEach { phrase ->
            name = name.replace(phrase, " ")
        }

        return name.replace(Regex("[,?.!।]"), " ")
            .trim()
    }

    private fun callContact(name: String) {
        try {
            val uri = Uri.withAppendedPath(
                ContactsContract.CommonDataKinds.Phone.CONTENT_FILTER_URI,
                Uri.encode(name)
            )

            val cursor = contentResolver.query(
                uri,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    val contactName = it.getString(0)
                    val number = it.getString(1)

                    val dialIntent = Intent(
                        Intent.ACTION_DIAL,
                        Uri.fromParts("tel", number, null)
                    )
                    startActivity(dialIntent)
                    showReply("$contactName ka number Samsung Phone mein khol raha hoon. Call karne se pehle number check kar lijiye.")
                    return
                }
            }

            showReply("$name naam ka contact nahi mila.")
        } catch (_: Exception) {
            showReply("Contact kholne mein dikkat hui.")
        }
    }

    private fun containsAny(text: String, words: List<String>): Boolean {
        return words.any { text.contains(it) }
    }

    private fun showReply(message: String) {
        statusText.text = message
        resultText.text = message
        if (::tts.isInitialized) {
            tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "BANKU_REPLY")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == contactsPermissionRequest) {
            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                pendingContactName?.let { callContact(it) }
            } else {
                showReply("Contact calling ke liye Contacts permission zaroori hai.")
            }
            pendingContactName = null
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
