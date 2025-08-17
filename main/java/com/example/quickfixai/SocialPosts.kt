package com.example.quickfixai

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.UnknownHostException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
fun SocialPostsScreen() {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var inputPrompt by remember { mutableStateOf("") }
    var generatedPost by remember { mutableStateOf("") }
    var isCopied by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .padding(16.dp)
    ) {
        // Top 30% Header
        Column(
            modifier = Modifier
                .fillMaxHeight(0.3f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Social Media Post Generator",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF042038),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = "Enter a prompt below to generate an engaging post!",
                fontSize = 16.sp,
                color = Color(0xFF042038),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        // Bottom 70% Functional Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Copy/Paste & Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row {
                    IconButton(onClick = {
                        clipboardManager.getText()?.let { inputPrompt = it.text }
                    }) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Paste",
                            tint = Color(0xFF00D1FF),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(inputPrompt))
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
                            delay(1000)
                            isCopied = false
                        }
                    }
                }


            }

            Spacer(modifier = Modifier.height(12.dp))

            // Prompt Field
            OutlinedTextField(
                value = inputPrompt,
                onValueChange = { inputPrompt = it },
                placeholder = {
                    Text(
                        "e.g. Launching new product, announcing event...",
                        color = Color(0xFF042038)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                maxLines = 10,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00D1FF),
                    unfocusedBorderColor = Color(4, 32, 56, 255),
                    cursorColor = Color(0xFF00D1FF),
                    focusedTextColor = Color(4, 32, 56, 255),     // ✅ Text color when focused
                    unfocusedTextColor = Color(4, 32, 56, 255)    // ✅ Text color when not focused
                )

            )

            Spacer(modifier = Modifier.height(20.dp))

            // Generate Button
            Button(
                onClick = {
                    if (inputPrompt.isBlank()) {
                        Toast.makeText(context, "Please enter a prompt", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true
                    errorMessage = null

                    coroutineScope.launch {
                        try {
                            val result = callGitHubAIModel2(inputPrompt, context)
                            if (result.startsWith("Error")) {
                                errorMessage = result
                                generatedPost = ""
                            } else {
                                generatedPost = result

                            }
                        } finally {
                            isLoading = false
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF042038)),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(48.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Post", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Show error message if there was an error
            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = Color.Red,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }

            // Result Card
            if (generatedPost.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF042038)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = generatedPost,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f),
                            color = Color.White
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.copy),
                            contentDescription = "Copy",
                            modifier = Modifier
                                .size(30.dp)
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(generatedPost))
                                    Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                }
                                .padding(start = 8.dp),
                            tint = Color(0xFF00D1FF)
                        )
                    }
                }
            }
        }
    }
}

    suspend fun callGitHubAIModel2(inputText: String, context: Context): String = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val token = BuildConfig.GITHUB_AI_TOKEN // Replace with your actual token
        val endpoint = "https://models.github.ai/inference/chat/completions"
        val model = "openai/gpt-4o-mini" // pick a valid model from GitHub Models Marketplace

        try {
        // Create the request body according to GitHub AI's expected format
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", "Generate a friendly and engaging social media post based on this user prompt")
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
