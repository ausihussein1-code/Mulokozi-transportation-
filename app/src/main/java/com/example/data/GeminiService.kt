package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    // OkHttp Client configured with 60s timeouts as mandated for Gemini API
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    /**
     * Sends a request to gemini-3.5-flash to generate smart Swahili transit intelligence reports.
     */
    suspend fun generateIntelligence(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured.")
            return@withContext "API Key haijasanidiwa. Tafadhali weka GEMINI_API_KEY kwenye siri (Secrets) za AI Studio ili kutumia uwezo wa AI ya Mteja (Customer Intelligence)."
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        try {
            // Hand-craft requested JSON strictly and robustly using org.json
            val root = JSONObject()
            val contentsArr = JSONArray()
            val contentObj = JSONObject()
            val partsArr = JSONArray()
            val partObj = JSONObject()
            
            partObj.put("text", prompt)
            partsArr.put(partObj)
            contentObj.put("parts", partsArr)
            contentsArr.put(contentObj)
            root.put("contents", contentsArr)

            // Optional System instructions to force Swahili output and business analytical context
            val systemInstruction = JSONObject()
            val systemParts = JSONArray()
            val systemPart = JSONObject()
            systemPart.put("text", "Wewe ni Mtaalamu wa Uchambuzi wa Wateja (Customer Intelligence Specialist) wa kampuni ya usafirishaji ya MULOKOZI TRANSPORTATION nchini Tanzania. Toa majibu yako kwa lugha ya Kiswahili fasaha, yenye taarifa za kina, ushauri sahihi wa kibiashara, ofa zinazofaa na uchambuzi mzuri wa sifa za msafiri au mzigo.")
            systemParts.put(systemPart)
            systemInstruction.put("parts", systemParts)
            root.put("systemInstruction", systemInstruction)

            val requestBody = root.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Gemini API failure: ${response.code} $errBody")
                    return@withContext "Kosa la mtandao au API (Code ${response.code}). Hakikisha API Key yako ni sahihi."
                }

                val responseBodyStr = response.body?.string()
                if (responseBodyStr.isNullOrEmpty()) {
                    return@withContext "Hakuna majibu yaliyopokelewa kutoka kwa AI."
                }

                try {
                    val responseJson = JSONObject(responseBodyStr)
                    val candidates = responseJson.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        if (content != null) {
                            val parts = content.optJSONArray("parts")
                            if (parts != null && parts.length() > 0) {
                                return@withContext parts.getJSONObject(0).optString("text", "Majaribio hayakutoa jibu lolote la maandishi.")
                            }
                        }
                    }
                    return@withContext "Imeshindwa kusoma maudhui ya majibu ya AI."
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing Gemini response", e)
                    return@withContext "Hitilafu ya uchakataji wa majibu ya AI: ${e.localizedMessage}"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating content from Gemini API", e)
            return@withContext "Hitilafu ya mawasiliano ya mtandao: ${e.localizedMessage}. Hakikisha kifaa chako kina intaneti."
        }
    }
}
