package com.example.quickfixai

import android.app.VoiceInteractor
import android.net.Uri
import android.print.PrintAttributes.Margins
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quickfixai.BuildConfig  // Make sure this import exists
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import android.content.Context
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import java.io.InputStream


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartReplyScreen() {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var userInput by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var responses by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var isCopied by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(Color(0xFFF9F9F9))
            .padding(16.dp)
    ) {
        // Heading
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(top=30.dp)
        ) {
            Text(
                text = "Smart Reply Generator",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF042038),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Text(
                text = "Type a message or upload an image to generate smart replies.",
                fontSize = 16.sp,
                color = Color(4, 32, 56, 200),
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(86.dp))

        // Clipboard & Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                IconButton(onClick = {
                    clipboardManager.getText()?.let { userInput = it.text }
                }) {
                    Icon(Icons.Default.AddCircle, contentDescription = "Paste", tint = Color(0xFF00D1FF), modifier = Modifier.size(24.dp))
                }

                IconButton(onClick = {
                    clipboardManager.setText(AnnotatedString(userInput))
                    isCopied = true
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.copy),
                        contentDescription = "Copy",
                        tint = if (isCopied) Color(0xFF00C853) else Color(0xFF00D1FF),
                        modifier = Modifier.size(24.dp)
                    )
                }

                LaunchedEffect(isCopied) {
                    if (isCopied) {
                        kotlinx.coroutines.delay(1000)
                        isCopied = false
                    }
                }
            }


        }

        Spacer(modifier = Modifier.height(12.dp))

        // Text Field
        OutlinedTextField(
            value = userInput,
            onValueChange = { userInput = it },
            placeholder = { Text("Type or paste your message...", color = Color(0xFF042038)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = RoundedCornerShape(14.dp),
            maxLines = 6,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00D1FF),
                unfocusedBorderColor = Color(4, 32, 56, 255),
                cursorColor = Color(0xFF00D1FF),
                focusedTextColor = Color(4, 32, 56, 255),     // ✅ Text color when focused
                unfocusedTextColor = Color(4, 32, 56, 255)    // ✅ Text color when not focused
            )

        )

        Spacer(modifier = Modifier.height(12.dp))

        // Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.AddCircle, contentDescription = "Upload", tint = Color(0xFF00D1FF), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Upload Image")
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        responses = generateSmartReplies(selectedImageUri,userInput,context)
                        isLoading = false
                    }

                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF042038)),
                shape = RoundedCornerShape(10.dp)
            ) {

                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(Icons.Default.Send, contentDescription = "Generate", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate", color = Color.White)
                }
            }
        }

        // Image File Name (if selected)
        selectedImageUri?.let { uri ->
            val fileName = uri.lastPathSegment?.split("/")?.lastOrNull() ?: "Selected Image"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = fileName, color = Color(0xFF042038), fontSize = 14.sp)
                IconButton(onClick = { selectedImageUri = null }) {
                    Icon(
                        painter = painterResource(id = R.drawable.dustbin),
                        contentDescription = "Remove Image",
                        tint = Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(24.dp))

        // AI Suggestions
        // AI Suggestions
        responses.forEachIndexed { index, reply ->
            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = reply,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f),
                        color = Color.White
                    )
                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(reply))
                    }) {
                        Icon(
                            painter = painterResource(id = R.drawable.copy), // Replace with your tick icon
                            contentDescription = "Copy",
                            tint = Color(0xFF00D1FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

    }
}
suspend fun generateSmartReplies(fileUri: Uri?, inputText: String, context: Context): List<String> = withContext(Dispatchers.IO) {
    val token = BuildConfig.GITHUB_AI_TOKEN
    val endpoint = "https://models.github.ai/inference/chat/completions"
    val model = "openai/gpt-4o-mini" // ✅ valid GitHub model
    val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    try {
        val replies = mutableListOf<String>()
        val tones = listOf("happy", "sarcastic", "sad", "excited", "calm")

        for (tone in tones) {
            val messages = JSONArray()

            // Base system instruction per tone
            messages.put(JSONObject().apply {
                put("role", "system")
                put("content", """
                    You are an AI-powered Smart Reply Generator. 
                    Generate exactly one short reply in a $tone tone. 
                    Respond naturally and briefly.
                """.trimIndent())
            })

            // User input (with optional image)
            val userContent = JSONArray()
            if (fileUri != null) {
                val inputStream = context.contentResolver.openInputStream(fileUri)
                val fileBytes = inputStream?.readBytes()
                val base64Image = Base64.encodeToString(fileBytes, Base64.NO_WRAP)
                val imageUrl = "data:image/png;base64,$base64Image" // assumes PNG

                userContent.put(JSONObject().apply {
                    put("type", "image_url")
                    put("image_url", JSONObject().apply { put("url", imageUrl) })
                })
            }
            if (inputText.isNotBlank()) {
                userContent.put(JSONObject().apply {
                    put("type", "text")
                    put("text", inputText)
                })
            }

            messages.put(JSONObject().apply {
                put("role", "user")
                put("content", userContent)
            })

            // JSON body
            val jsonBody = JSONObject().apply {
                put("model", model)
                put("messages", messages)
                put("temperature", 0.7)
                put("top_p", 1)
                put("n", 1)
            }

            val requestBody = RequestBody.create(
                "application/json; charset=utf-8".toMediaType(),
                jsonBody.toString()
            )

            val request = Request.Builder()
                .url(endpoint) // ✅ already includes /chat/completions
                .post(requestBody)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Accept", "application/vnd.github+json") // ✅ required
                .addHeader("X-GitHub-Api-Version", "2022-11-28")     // ✅ required
                .addHeader("Content-Type", "application/json")
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                throw Exception("Request failed: ${response.code} ${response.message}")
            }

            val responseBody = response.body?.string() ?: throw Exception("Empty response body")
            val responseJson = JSONObject(responseBody)
            val reply = responseJson
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim()

            replies.add(reply)
        }

        // Ensure exactly 5 replies
        while (replies.size < 5) {
            replies.add("⚠️ No more responses available.")
        }

        return@withContext replies
    } catch (e: Exception) {
        e.printStackTrace()
        return@withContext listOf("⚠️ Failed to generate replies: ${e.message}")
    }
}
