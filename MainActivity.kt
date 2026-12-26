package com.example.jarvisai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var statusText: TextView
    private lateinit var conversationText: TextView
    private lateinit var speakButton: Button
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private val requestAudioPermission = 1001
    private val requestSpeech = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        addMessage("Jarvis", "Assalam-o-alaikum! Main Jarvis hoon. Mic button dabakar baat karein.")
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            statusText.text = "Is phone par speech recognition service available nahi hai."
            speakButton.isEnabled = false
        }
    }

    private fun buildScreen() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 40, 24, 24)
            setBackgroundColor(0xFF071525.toInt())
        }

        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 30f
            setTextColor(0xFF00B8FF.toInt())
            gravity = Gravity.CENTER
        }
        outer.addView(heading, LinearLayout.LayoutParams(-1, -2))

        statusText = TextView(this).apply {
            text = "Ready"
            textSize = 15f
            setTextColor(0xFFB8D9EA.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 18)
        }
        outer.addView(statusText)

        val scroll = ScrollView(this)
        conversationText = TextView(this).apply {
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(14, 14, 14, 14)
        }
        scroll.addView(conversationText)
        outer.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        speakButton = Button(this).apply {
            text = "🎙  TAP TO SPEAK"
            textSize = 17f
            setOnClickListener { startListening() }
        }
        outer.addView(speakButton, LinearLayout.LayoutParams(-1, -2))

        val note = TextView(this).apply {
            text = "Note: Abhi Jarvis app khuli hone par mic button se sunta hai."
            textSize = 12f
            setTextColor(0xFF8CA8B8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 0)
        }
        outer.addView(note)
        setContentView(outer)
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudioPermission)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition available nahi hai.", Toast.LENGTH_LONG).show()
            return
        }

        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { statusText.text = "Sun raha hoon..." }
            override fun onBeginningOfSpeech() { statusText.text = "Bolte rahiye..." }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { statusText.text = "Samajh raha hoon..." }
            override fun onError(error: Int) {
                statusText.text = "Awaaz samajh nahi aayi. Dobara try karein."
                speakButton.isEnabled = true
            }
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!text.isNullOrBlank()) handleCommand(text)
                statusText.text = "Ready"
                speakButton.isEnabled = true
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Jarvis ko command dein")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speakButton.isEnabled = false
        try {
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            statusText.text = "Mic start nahi ho saka."
            speakButton.isEnabled = true
        }
    }

    private fun handleCommand(command: String) {
        addMessage("You", command)
        val normalized = command.lowercase(Locale.ROOT)
        val reply = when {
            normalized.contains("hello") || normalized.contains("salam") || normalized.contains("assalam") ->
                "Wa alaikum assalam! Batayein, main kya madad kar sakta hoon?"
            normalized.contains("time") || normalized.contains("waqt") ->
                "Abhi waqt ${java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())} hai."
            normalized.contains("open youtube") || normalized.contains("youtube kholo") ->
                openApp("com.google.android.youtube", "YouTube")
            normalized.contains("open settings") || normalized.contains("settings kholo") ->
                openSettings()
            normalized.contains("who are you") || normalized.contains("tum kon") ->
                "Main Jarvis hoon, aapka basic voice assistant."
            else ->
                "Aap ne kaha: $command. Filhal mere paas basic commands hain. AI chat ke liye secure AI service connect karni hogi."
        }
        addMessage("Jarvis", reply)
        speak(reply)
    }

    private fun openApp(packageName: String, appName: String): String {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        return if (launch != null) {
            startActivity(launch)
            "$appName khol raha hoon."
        } else "$appName app is phone mein nahi mili."
    }

    private fun openSettings(): String {
        startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
        return "Settings khol raha hoon."
    }

    private fun addMessage(who: String, message: String) {
        conversationText.append("$who: $message\n\n")
    }

    private fun speak(message: String) {
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("ur", "PK")) ?: TextToSpeech.LANG_NOT_SUPPORTED
            if (result == TextToSpeech.LANG_NOT_SUPPORTED || result == TextToSpeech.LANG_MISSING_DATA) {
                tts?.setLanguage(Locale.US)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == requestAudioPermission && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else if (requestCode == requestAudioPermission) {
            statusText.text = "Mic permission allow karna zaroori hai."
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
