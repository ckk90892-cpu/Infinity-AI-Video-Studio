package com.example.api

import android.util.Log
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateVideoDirectorNotes(
        prompt: String,
        style: String,
        resolution: String,
        aspectRatio: String,
        frameRate: String,
        length: String,
        motionStrength: Float,
        cameraZoom: Float,
        cameraPan: Float,
        cameraRotate: Float,
        voiceOverText: String,
        backgroundMusic: String,
        soundEffects: String
    ): VideoNotesResult = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("GeminiApi", "API Key is missing or default placeholder, using mock generation.")
            return@withContext generateMockNotes(prompt, style, aspectRatio)
        }

        val promptWithSystem = """
You are "Infinity Rendering Engine", the core video processing intelligence for the Infinity AI Video Studio.
The user wants to generate an AI Video using these specifications:
- Prompt: "$prompt"
- Style: "$style"
- Resolution: "$resolution"
- Aspect Ratio: "$aspectRatio"
- Frame Rate: "$frameRate"
- Video Length: "$length"
- Motion Strength: $motionStrength/10
- Camera Zoom: $cameraZoom (where -5 is zoom out, +5 is zoom in, 0 is static)
- Camera Pan: $cameraPan (where -5 is pan left, +5 is pan right, 0 is static)
- Camera Rotate: $cameraRotate (where -5 is counter-clockwise, +5 is clockwise)
- Audio features desired: Voice over description is "$voiceOverText", Background music description is "$backgroundMusic", Sound effects are "$soundEffects"

Your task is to generate and return a single, valid JSON object with the following schema:
{
  "title": "A short, engaging, highly-polished 3-5 word title for the video project.",
  "directorScript": "A professional 3-sentence director's monologue or studio production narrative describing the camera work, color timing, visual motion, and soundtrack flow. Make it highly cinematic and tailored specifically to the prompt.",
  "storyboardFrames": [
    "Frame 1 (Start): Description of the opening composition. Include specific details of characters, lighting, environment, and initial camera mood.",
    "Frame 2 (Progress): Description of the motion progression around 30% duration. Show movement, dynamics, and cinematic FX.",
    "Frame 3 (Climax): Description of the peaks or dramatic transition around 70% duration. Show camera zoom/pan outcomes and light shifts.",
    "Frame 4 (End): Description of the closing shot. Show final state, camera slowdown, and fading atmosphere."
  ]
}

Only return the raw JSON object. Do not wrap it in markdown codeblocks such as ```json or output any other text annotations.
        """.trimIndent()

        try {
            val systemInstruction = "Ensure the output is valid JSON matching the requested schema. Return ONLY standard direct JSON."
            
            val requestJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", promptWithSystem)
                            })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemInstruction)
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.7)
                })
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toString().toRequestBody(mediaType)
            
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e("GeminiApi", "Unsuccessful API Call: code ${response.code}")
                return@withContext generateMockNotes(prompt, style, aspectRatio)
            }

            val responseBody = response.body?.string() ?: ""
            Log.d("GeminiApi", "Response: $responseBody")
            
            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.getJSONArray("candidates")
            val candidate = candidates.getJSONObject(0)
            val content = candidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val rawText = parts.getJSONObject(0).getString("text").trim()
            
            val cleanJson = if (rawText.startsWith("```")) {
                rawText.substringAfter("```json").substringAfter("```").substringBeforeLast("```").trim()
            } else {
                rawText
            }

            val resultObj = JSONObject(cleanJson)
            val title = resultObj.getString("title")
            val directorScript = resultObj.getString("directorScript")
            val storyboardArr = resultObj.getJSONArray("storyboardFrames")
            val storyboardList = ArrayList<String>()
            for (i in 0 until storyboardArr.length()) {
                storyboardList.add(storyboardArr.getString(i))
            }

            return@withContext VideoNotesResult(
                title = title,
                directorScript = directorScript,
                storyboardFrames = storyboardList
            )
        } catch (e: Exception) {
            Log.e("GeminiApi", "Exception in GeminiApi call: ${e.message}", e)
            return@withContext generateMockNotes(prompt, style, aspectRatio)
        }
    }

    fun generateMockNotes(prompt: String, style: String, aspectRatio: String): VideoNotesResult {
        val cleanPrompt = prompt.ifEmpty { "A breathtaking cinematic masterpiece" }
        val baseTitle = if (cleanPrompt.length > 22) cleanPrompt.take(20) + "..." else cleanPrompt
        val title = baseTitle.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        
        val script = "A beautifully stylized $style sequence starting with an immersive, slow camera glide across a twilight canopy. The scene unfolds in a fluid $aspectRatio aspect ratio, building substantial cinematic depth as ambient detail particles emerge dynamically. Precise atmospheric tracking brings the custom layout to life: '$cleanPrompt'."
        
        val frames = listOf(
            "Frame 1 (Start): Beautiful high-contrast panoramic shot capturing '$$cleanPrompt'. Gentle camera pan introduces the local ambient sunset lighting.",
            "Frame 2 (Progress): Cinematic fluid flows begin to cascade across the frame. Advanced light-leak highlights accentuate details of the scene's focal subjects.",
            "Frame 3 (Climax): A majestic sweeping movement sweeps back to reveal a staggering landscape of grand visual scale, backed by subtle cinematic elements.",
            "Frame 4 (End): Soft focus falloff as the scene comes to a peaceful rest. Fading volumetric sunset rays establish a lasting, professional-grade atmosphere."
        )
        
        return VideoNotesResult(
            title = title,
            directorScript = script,
            storyboardFrames = frames
        )
    }
}

data class VideoNotesResult(
    val title: String,
    val directorScript: String,
    val storyboardFrames: List<String>
)
