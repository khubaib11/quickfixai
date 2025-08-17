package com.example.quickfixai

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.UnknownHostException
import java.util.*

@Composable
fun ShortStoriesScreen() {
    val context = LocalContext.current
    var selectedGenre by remember { mutableStateOf<String?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }


    // Genre to GIF mapping
    val genreToGif = mapOf(
        "Adventure" to "adventure.gif",
        "Fantasy" to "fantacy.gif",
        "Horror" to "horror.gif",
        "Thrill" to "thriler.gif"
    )

    // Initialize TTS
    LaunchedEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    if (selectedGenre == null) {
        // Initial Genre Selection Screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Heading Section
            Column(
                modifier = Modifier
                    .fillMaxHeight(0.3f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Short Story Generator",
                    fontSize = 24.sp,
                    maxLines = 1,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(4, 32, 56, 255),
                    modifier = Modifier.padding(bottom = 18.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Choose a genre to start listening to an AI-generated short story.",
                    fontSize = 16.sp,
                    color = Color(4, 32, 56, 200),
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Genre Buttons
            val genres = listOf("Adventure", "Fantasy", "Horror", "Thrill")
            genres.forEach { genre ->
                Button(
                    onClick = {
                        isLoading = true
                        coroutineScope.launch {
                            val storyPrompt = "Generate a vivid, imaginative short story in the $genre genre. Make it engaging and inspired by popular movies or anime."
                            val story = generateFakeStory(storyPrompt, context)

                            // If story is successful and not an error
                            if (!story.startsWith("Error") && !story.startsWith("Network error")) {
                                saveStoryLocally(context, genre, story)
                            }

                            val finalStory = if (story.startsWith("Error") || story.startsWith("Network error")) {
                                loadStoryLocally(context, genre) ?: "Sorry, no internet and no saved story for $genre."
                            } else {
                                story
                            }

                            isLoading = false
                            selectedGenre = genre
                            tts?.speak(finalStory, TextToSpeech.QUEUE_FLUSH, null, null)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF042038)),
                    shape = RoundedCornerShape(10.dp),
                    enabled = !isLoading
                ) {
                    Text(genre, color = Color(0xFF00D1FF), fontSize = 20.sp)
                }
            }
        }
    } else {
        // Fullscreen GIF with Stop Button (No Story Text)
        val gifFile = genreToGif[selectedGenre ?: ""] ?: "robot_video-unscreen.gif"

        Box(
            modifier = Modifier
                .fillMaxSize() // Make sure the Box fills the screen
        ) {
            // Fullscreen GIF
            FullscreenGifFromAssets(gifFile)

            // Stop Button over the GIF
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.BottomCenter // Align button to the bottom
            ) {
                Button(
                    onClick = {
                        tts?.stop()
                        selectedGenre = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF042038)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Stop", color =  Color(0xFF00D1FF), fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
fun FullscreenGifFromAssets(assetFileName: String) {
    val context = LocalContext.current
    val imageUri = "file:///android_asset/$assetFileName".toUri()

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(imageUri)
            .decoderFactory(ImageDecoderDecoder.Factory())
            .crossfade(true)
            .build(),
        contentDescription = null,
        modifier = Modifier.fillMaxSize(), // Ensure the image fills the entire screen
        contentScale = ContentScale.Crop // Stretch the GIF to fill the screen
    )
}


suspend fun generateFakeStory(inputText: String, context: Context): String = withContext(
    Dispatchers.IO) {
    val client = OkHttpClient()
    val token = BuildConfig.GITHUB_AI_TOKEN // Replace with your actual token
    val endpoint = "https://models.github.ai/inference"
    val model = "openai/gpt-5"

    try {
        // Create the request body according to GitHub AI's expected format
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", "You are a creative storytelling AI specialized in generating immersive and vivid short stories. Each story should match the requested genre, have a strong narrative arc (beginning, middle, and end), and be inspired by popular movies or anime. Use descriptive language, include character names, and create a captivating setting. Keep the story concise but emotionally engaging, suitable for reading aloud.\n")
            })
            put(JSONObject().apply {
                put("role", "user")
                put("content", inputText)
            })
        }

        val jsonBody = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("temperature", 1)
            put("top_p", 1)
        }

        val requestBody = RequestBody.create(
            "application/json; charset=utf-8".toMediaType(),
            jsonBody.toString()
        )

        val request = Request.Builder()
            .url("$endpoint/chat/completions")
            .post(requestBody)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Content-Type", "application/json")
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            val errorBody = response.body?.string() ?: "No error details"
            return@withContext "Error ${response.code}: $errorBody"
        }

        return@withContext try {
            val responseJson = JSONObject(response.body?.string() ?: "")
            responseJson.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()
        } catch (e: Exception) {
            "Error parsing response: ${e.localizedMessage}"
        }
    } catch (e: UnknownHostException) {
        "Network error: Could not connect to GitHub AI service. Please check:\n" +
                "1. Your internet connection\n" +
                "2. The service availability\n" +
                "3. Your endpoint URL"
    } catch (e: IOException) {
        "Network error: ${e.localizedMessage}"
    } catch (e: Exception) {
        "Unexpected error: ${e.localizedMessage}"
    }
}

fun saveStoryLocally(context: Context, genre: String, story: String) {
    val sharedPreferences = context.getSharedPreferences("story_cache", Context.MODE_PRIVATE)
    sharedPreferences.edit().putString(genre, story).apply()
}

fun loadStoryLocally(context: Context, genre: String): String? {
    val sharedPreferences = context.getSharedPreferences("story_cache", Context.MODE_PRIVATE)
    return sharedPreferences.getString(genre, null)
}
