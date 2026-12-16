package com.banku.ai

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var chat: TextView
    private lateinit var input: EditText
    private lateinit var language: Spinner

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
            text = "नमस्कार! मैं BANKU AI हूँ।\nअपना सवाल लिखिए।"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(16, 20, 16, 20)
            setBackgroundColor(Color.rgb(25, 48, 73))
        }

        input = EditText(this).apply {
            hint = "अपना सवाल यहाँ लिखें..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            textSize = 16f
        }

        val send = Button(this).apply {
            text = "Send Message"
            setOnClickListener { sendMessage() }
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
        root.addView(speak)

        setContentView(root)
    }

    private fun sendMessage() {
        val question = input.text.toString().trim()

        if (question.isEmpty()) {
            Toast.makeText(
                this, "पहले सवाल लिखें", Toast.LENGTH_SHORT
            ).show()
            return
        }

        chat.text = "आप: $question\n\n" +
            "BANKU AI: आपका संदेश प्राप्त हुआ। " +
            "अभी AI Backend जोड़ा नहीं गया है। " +
            "अगले Lesson में AI Brain जोड़ा जाएगा।"

        input.text.clear()
        speakText(chat.text.toString())
    }

    private fun speakText(text: String) {
        if (::tts.isInitialized) {
            tts.language = languages[language.selectedItemPosition].second
            tts.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "BANKU_AI_REPLY"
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
