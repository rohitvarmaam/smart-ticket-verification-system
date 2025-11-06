package com.smartticket.app.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private const val ESP8266_URL = "http://192.168.1.101/verify"

class VerificationManager(private val context: Context) {

    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager =
            context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    fun performVibrationPattern(ticketId: String, otp: String) {
        val pattern = mutableListOf<Long>()
        
        pattern.add(500)
        pattern.add(0)
        
        val combinedBinary = ticketId + otp
        
        for (bit in combinedBinary) {
            if (bit == '1') {
                pattern.add(30)
                pattern.add(30)
            } else {
                pattern.add(0)
                pattern.add(30)
            }
        }
        
        val finalPattern = pattern.toLongArray()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createWaveform(finalPattern, -1)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(finalPattern, -1)
        }
    }

    suspend fun sendVerificationToESP(ticketId: String, otp: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                
                val json = JSONObject().apply {
                    put("ticket_id", ticketId)
                    put("otp", otp)
                }
                
                val requestBody = json.toString()
                    .toRequestBody("application/json".toMediaType())
                
                val request = Request.Builder()
                    .url(ESP8266_URL)
                    .post(requestBody)
                    .build()
                
                val response = client.newCall(request).execute()
                
                Log.d("VerificationManager", "ESP Response: ${response.code}")
                response.isSuccessful
            } catch (e: Exception) {
                Log.e("VerificationManager", "Error sending to ESP: ${e.message}")
                false
            }
        }
    }
}
