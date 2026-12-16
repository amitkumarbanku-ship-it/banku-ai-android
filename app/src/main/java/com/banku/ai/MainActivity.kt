package com.banku.ai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var chat: TextView
    private lateinit var input: EditText
    private lateinit var language: Spinner

    private val micRequest = 101
    private val speechRequest = 102

    private val languages = listOf(
        "हिंदी" to Locale("hi", "IN"),
        "English" to Locale("en", "IN"),
        "বাংলা" to Locale("bn", "IN"),
        "தமிழ்" to Locale("ta", "IN"),
        "తెలుగు" to Locale("te", "IN"),
        "मराठी" to Locale("mr", "IN"),
        "ગુજરાતી" to Locale("gu", "IN"),
        "ಕನ್ನಡ" to Locale("kn", "IN"),
        "മലയാളം" to Locale("ml", "IN"),
        "ਪੰਜਾਬੀ" to Locale("pa", "IN"),
        "اردو" to Locale("ur", "IN"),
        "ଓଡ଼ିଆ" to Locale("or", "IN"),
        "অসমীয়া" to Locale("as", "IN"),
        "भोजपुरी" to Locale("hi", "IN")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 35, 24, 24)
            setBackgroundColor(Color.rgb(7, 20, 38))
        }

        val heading = TextView(this).apply {
            text = "🤖 BANKU AI"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }

        val subtitle = TextView(this).apply {
            text = "Your Indian Multilingual Assistant"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        language = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            languages.map { it.first }
        )
        language.adapter = adapter

        chat = TextView(this).apply {
            text = "नमस्कार! मैं BANKU AI हूँ।\nमुझे अपना आदेश दीजिए।"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(16, 20, 16, 20)
            setBackgroundColor(Color.rgb(25, 48, 73))
        }

        input = EditText(this).apply {
            hint = "अपना सवाल या आदेश लिखें..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            textSize = 16f
        }

        val send = Button(this).apply {
            text = "Send Message"
            setOnClickListener { sendMessage() }
        }

        val mic = Button(this).apply {
            text = "🎤 Speak Command"
            setOnClickListener { startListening() }
        }

        val speak = Button(this).apply {
            text = "🔊 Speak Again"
            setOnClickListener {
                speakText(chat.text.toString())
            }
        }

        root.addView(heading)
        root.addView(subtitle)
        root.addView(language)
        root.addView(chat, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(input)
        root.addView(send)
        root.addView(mic)
        root.addView(speak)

        setContentView(root)
    }

    private fun sendMessage() {
        val question = input.text.toString().trim()
        if (question.isEmpty()) return

        handleCommand(question)
        input.text.clear()
    }

    private fun handleCommand(question: String) {
        chat.text = "आप: $question"

        val command = question.lowercase(Locale.ROOT)

        if (
            command.contains("youtube") ||
            command.contains("यूट्यूब") ||
            command.contains("यूटुब")
        ) {
            val reply = "ठीक है! YouTube खोल रहा हूँ।"
            chat.append("\n\nBANKU AI: $reply")
            speakText(reply)
            openYouTube()
        } else {
            val reply =
                "आपका आदेश प्राप्त हुआ। अभी इस काम के लिए AI Brain जोड़ा नहीं गया है।"
            chat.append("\n\nBANKU AI: $reply")
            speakText(reply)
        }
    }

    private fun openYouTube() {
        val youtubeIntent = Intent(
            Intent.ACTION_VIEW,
            android.net.Uri.parse("https://www.youtube.com")
        )

        youtubeIntent.setPackage("com.google.android.youtube")

        try {
            startActivity(youtubeIntent)
        } catch (e: Exception) {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.youtube.com")
            )
            startActivity(browserIntent)
        }
    }

    private fun startListening() {
        if (
            checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                micRequest
            )
            return
        }

        launchSpeechRecognition()
    }

    private fun launchSpeechRecognition() {
        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                languages[language.selectedItemPosition]
                    .second.toLanguageTag()
            )

            intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "BANKU AI को अपना आदेश बोलिए"
            )

            startActivityForResult(intent, speechRequest)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Speech Recognition उपलब्ध नहीं है",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode, permissions, grantResults
        )

        if (
            requestCode == micRequest &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            launchSpeechRecognition()
        } else if (requestCode == micRequest) {
            Toast.makeText(
                this,
                "Microphone permission जरूरी है",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == speechRequest &&
            resultCode == RESULT_OK
        ) {
            val results = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )

            val spokenText = results?.firstOrNull()

            if (!spokenText.isNullOrBlank()) {
                handleCommand(spokenText)
            }
        }
    }

    private fun speakText(text: String) {
        if (::tts.isInitialized) {
            tts.language =
                languages[language.selectedItemPosition].second

            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "BANKU_REPLY"
            )
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Toast.makeText(
                this,
                "BANKU AI Voice Ready",
                Toast.LENGTH_SHORT
            ).show()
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
