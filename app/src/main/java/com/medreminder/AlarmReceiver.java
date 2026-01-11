package com.medreminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import java.util.Locale;

public class AlarmReceiver extends BroadcastReceiver {
    private static final String TAG = "AlarmReceiver";
    private static TextToSpeech tts = null;

    @Override
    public void onReceive(final Context context, Intent intent) {
        Log.d(TAG, "Alarm received!");

        try {
            String medicineName = intent.getStringExtra("medicineName");
            String dosage = intent.getStringExtra("dosage");
            String beforeAfter = intent.getStringExtra("beforeAfter");

            if (medicineName == null) medicineName = "your medicine";
            if (dosage == null) dosage = "";
            if (beforeAfter == null) beforeAfter = "";

            Log.d(TAG, "Medicine: " + medicineName + " " + dosage + " " + beforeAfter);

            // Show notification
            NotificationHelper.showNotification(context, medicineName, dosage, beforeAfter);

            // Speak the reminder
            speakReminder(context, medicineName, dosage, beforeAfter);

        } catch (Exception e) {
            Log.e(TAG, "Error: " + e.getMessage());
        }
    }

    private void speakReminder(final Context context, final String medicineName,
                               final String dosage, final String beforeAfter) {

        // Initialize TTS
        tts = new TextToSpeech(context.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                // Set language
                int langResult = tts.setLanguage(Locale.US);
                if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                        langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }

                // Set speech parameters
                tts.setSpeechRate(0.9f);
                tts.setPitch(1.0f);

                // Increase volume
                try {
                    AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
                    if (audioManager != null) {
                        int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                        int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                        if (currentVolume < maxVolume / 2) {
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume / 2, 0);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Volume error: " + e.getMessage());
                }

                // Create message
                String message = "Medicine reminder. It's time to take your medicine. Please take " +
                        medicineName + " " + dosage + " " + beforeAfter + ". Thank you.";

                Log.d(TAG, "Speaking: " + message);

                // Speak the message
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "medicineReminder");
                } else {
                    tts.speak(message, TextToSpeech.QUEUE_FLUSH, null);
                }

                // Cleanup after 15 seconds
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (tts != null) {
                        tts.stop();
                        tts.shutdown();
                        tts = null;
                    }
                }, 15000);

            } else {
                Log.e(TAG, "TTS initialization failed");
            }
        });
    }
}