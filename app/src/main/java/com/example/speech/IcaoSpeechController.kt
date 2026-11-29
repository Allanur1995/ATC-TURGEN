package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class IcaoSpeechController(private val context: Context) {

    var isListening by mutableStateOf(false)
        private set

    var partialTranscript by mutableStateOf("")
        private set

    var finalTranscript by mutableStateOf("")
        private set

    var rmsDb by mutableFloatStateOf(0f)
        private set

    var errorMessageTk by mutableStateOf<String?>(null)
        private set

    val isAvailable: Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    private var recognizer: SpeechRecognizer? = null

    fun startListening(onFinalResult: (String) -> Unit) {
        if (!isAvailable) {
            errorMessageTk = "Bu enjamda ses tanamak hyzmaty elýeterli däl. Aşakdaky tekst meýdanyndan barlap bilersiňiz."
            return
        }
        errorMessageTk = null
        partialTranscript = ""
        finalTranscript = ""

        try {
            recognizer?.destroy()
            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = sr

            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    errorMessageTk = null
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    rmsDb = rmsdB.coerceIn(0f, 12f)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    isListening = false
                    rmsDb = 0f
                }

                override fun onError(error: Int) {
                    isListening = false
                    rmsDb = 0f
                    errorMessageTk = when (error) {
                        SpeechRecognizer.ERROR_AUDIO -> "Ses ýazgysynda näsazlyk ýüze çykdy."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mikrofon rugsady berilmedi."
                        SpeechRecognizer.ERROR_NO_MATCH -> "Ses tanalmady. Has aýdyň iňlis dilinde gaýtalaň."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Ses eşidilmedi. Täzeden synanyşyň."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Tor baglanyşygy ýok ýa-da oflaýn ses paketi ýüklenmedik."
                        else -> "Ses tanamakda säwlik ($error). Täzeden synanyşyň."
                    }
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    rmsDb = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    finalTranscript = best
                    partialTranscript = best
                    if (best.isNotBlank()) {
                        onFinalResult(best)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                    if (!partial.isNullOrBlank()) {
                        partialTranscript = partial
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            sr.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            errorMessageTk = "Ses tanama hyzmatyny başlatmak başartmady: ${e.localizedMessage ?: "näsazlyk"}"
        }
    }

    fun stopListening() {
        isListening = false
        rmsDb = 0f
        try {
            recognizer?.stopListening()
        } catch (_: Exception) {
        }
    }

    fun destroy() {
        isListening = false
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }
}
