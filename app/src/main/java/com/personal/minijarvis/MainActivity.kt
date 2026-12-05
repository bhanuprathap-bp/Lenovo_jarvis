package com.personal.minijarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var conversation: TextView
    private lateinit var speakButton: Button
    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private val requestAudio = 1001
    private var ttsReady = false
    private var tamilMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition service is not available on this phone."
            speakButton.isEnabled = false
        }
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 34, 24, 24)
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFF071426.toInt())
        }

        val title = TextView(this).apply {
            text = "MINI JARVIS"
            textSize = 27f
            setTextColor(0xFF75D7FF.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Your personal voice assistant • Prototype 0.1"
            textSize = 13f
            setTextColor(0xFFB7C9D9.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        root.addView(subtitle, matchWrap())

        status = TextView(this).apply {
            text = "Ready. Tap the microphone and speak."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(12, 18, 12, 18)
        }
        root.addView(status, matchWrap())

        val scroll = ScrollView(this)
        conversation = TextView(this).apply {
            text = "JARVIS: Hello. I am Mini JARVIS. I can answer basic questions and run simple phone commands while offline."
            textSize = 16f
            setTextColor(0xFFE2EDF7.toInt())
            setPadding(14, 14, 14, 14)
        }
        scroll.addView(conversation)
        val scrollParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )
        scrollParams.setMargins(0, 12, 0, 18)
        root.addView(scroll, scrollParams)

        speakButton = Button(this).apply {
            text = "🎙  TAP TO TALK"
            textSize = 18f
            setOnClickListener { startListening() }
        }
        root.addView(speakButton, matchWrap())

        val languageButton = Button(this).apply {
            text = "Language: English (tap to switch Tamil)"
            setOnClickListener {
                tamilMode = !tamilMode
                text = if (tamilMode) "Language: Tamil (tap to switch English)"
                       else "Language: English (tap to switch Tamil)"
                status.text = if (tamilMode) "தமிழ் பயன்முறை தேர்ந்தெடுக்கப்பட்டது"
                              else "English mode selected"
            }
        }
        root.addView(languageButton, matchWrap())

        val note = TextView(this).apply {
            text = "Prototype: speech recognition may require Google's speech service and internet. Offline commands work without an AI connection."
            textSize = 12f
            setTextColor(0xFF91A8BC.toInt())
            setPadding(4, 18, 4, 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "No speech recognition service found."
            return
        }
        try {
            recognizer?.destroy()
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status.text = "Listening..." }
                override fun onBeginningOfSpeech() { status.text = "I am listening." }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { status.text = "Processing..." }
                override fun onError(error: Int) { status.text = "Didn't catch that. Please try again." }
                override fun onResults(results: Bundle?) {
                    val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) handleCommand(text)
                    else status.text = "I didn't hear any words."
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (tamilMode) "ta-IN" else "en-IN")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            status.text = "Could not start microphone: ${e.localizedMessage}"
        }
    }

    private fun handleCommand(input: String) {
        conversation.append("\n\nYOU: $input")
        val q = input.lowercase(Locale.ROOT)
        val answer = when {
            q.contains("hello") || q.contains("வணக்கம்") ->
                if (tamilMode) "வணக்கம்! நான் உங்கள் மினி ஜார்விஸ்." else "Hello! I am your Mini JARVIS assistant."
            q.contains("time") || q.contains("நேரம்") ->
                "The time is " + java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())
            q.contains("date") || q.contains("today") || q.contains("தேதி") ->
                "Today is " + java.text.SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(java.util.Date())
            q.contains("open youtube") || q.contains("யூடியூப்") -> {
                openApp("com.google.android.youtube")
                if (tamilMode) "யூடியூப் திறக்க முயற்சிக்கிறேன்." else "Trying to open YouTube."
            }
            q.contains("open settings") || q.contains("அமைப்புகள்") -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                if (tamilMode) "அமைப்புகளைத் திறக்கிறேன்." else "Opening Settings."
            }
            q.contains("who are you") || q.contains("உன் பெயர்") ->
                if (tamilMode) "நான் மினி ஜார்விஸ், உங்கள் தனிப்பட்ட உதவியாளர்." else "I am Mini JARVIS, your personal assistant."
            else ->
                if (tamilMode) "இது இன்னும் ஆரம்பநிலை பதிப்பு. இணைய AI வசதியை அடுத்த கட்டத்தில் இணைப்போம்."
                else "I am still a starter prototype. We will connect the online AI brain in the next phase."
        }
        conversation.append("\n\nJARVIS: $answer")
        status.text = "Ready"
        say(answer)
    }

    private fun openApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) startActivity(launch)
        else status.text = "That app is not installed."
    }

    private fun say(text: String) {
        if (!ttsReady) return
        val desiredLocale = if (tamilMode) Locale("ta", "IN") else Locale("en", "IN")
        val languageResult = tts?.setLanguage(desiredLocale)
        if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
            languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            status.text = if (tamilMode) "Tamil voice is not installed; showing text instead." else "Voice is unavailable."
            return
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        if (ttsReady) tts?.language = Locale("en", "IN")
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == requestAudio && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) startListening()
        else status.text = "Microphone permission is required."
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
