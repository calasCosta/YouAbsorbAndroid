package com.youabsorb.mobile.assistant

import android.content.Intent
import android.speech.RecognitionService
import android.speech.SpeechRecognizer

/**
 * Role-qualification placeholder for Android versions that require a RecognitionService.
 * YouAbsorb does not implement microphone or voice recognition yet.
 * It reports unsupported input rather than recording audio or pretending recognition works.
 */
class YouAbsorbRecognitionService : RecognitionService() {
    override fun onStartListening(recognizerIntent: Intent?, listener: Callback?) {
        listener?.error(SpeechRecognizer.ERROR_CLIENT)
    }

    override fun onStopListening(listener: Callback?) = Unit

    override fun onCancel(listener: Callback?) = Unit
}
