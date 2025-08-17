package com.example.quickfixai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONObject
import java.io.IOException
import android.content.Context
import android.widget.Toast
import com.example.quickfixai.BuildConfig  // Make sure this import exists
import org.json.JSONArray
import java.net.UnknownHostException


@Composable
fun EnglishGrammarScreen() {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var aiResult by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isCopied by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.3f)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "English Grammar Enhancer",
                fontSize = 24.sp,
                maxLines = 1,
                fontWeight = FontWeight.SemiBold,
                color = Color(4, 32, 56, 255),
                modifier = Modifier.padding(bottom = 18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Improve grammar and formatting by typing or pasting your text below.",
                fontSize = 16.sp,
                color = Color(4, 32, 56, 200),
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            clipboardManager.getText()?.let {
                                inputText = it.text
                            }
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Paste",
                            tint = Color(0xFF00D1FF),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(inputText))
                            isCopied = true
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isCopied) R.drawable.tick else R.drawable.copy
                            ),
                            contentDescription = if (isCopied) "Copied" else "Copy",
                            tint = if (isCopied) Color(0xFF00C853) else Color(0xFF00D1FF),
                            modifier = Modifier.size(22.dp)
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

            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        "Type or paste your text here...",
                        color = Color(4, 32, 56, 255)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(14.dp),
                maxLines = 10,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00D1FF),
                    unfocusedBorderColor = Color(4, 32, 56, 255),
                    cursorColor = Color(0xFF00D1FF),
                    focusedTextColor = Color(4, 32, 56, 255),
                    unfocusedTextColor = Color(4, 32, 56, 255)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    coroutineScope.launch {
                        isLoading = true
                        try {
                            aiResult = callGitHubAIModel(inputText, context)
                        } catch (e: Exception) {
                            aiResult = "Error: ${e.localizedMessage}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF042038)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(48.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Check Grammar",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Fix My Writing", color = Color.White)
                }
            }

            if (aiResult.isNotBlank()) {
                Spacer(modifier = Modifier.height(24.dp))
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
                            text = aiResult,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f),
                            color = Color.White
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.copy),
                            contentDescription = "Copy Result",
                            modifier = Modifier
                                .size(30.dp)
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(aiResult))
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
suspend fun callGitHubAIModel(inputText: String, context: Context): String = withContext(Dispatchers.IO) {
    val client = OkHttpClient()
    val token = BuildConfig.GITHUB_AI_TOKEN // Your GitHub PAT with `models:read` scope
    val endpoint = "https://models.github.ai/inference/chat/completions"
    val model = "openai/gpt-4o-mini" // pick a valid model from GitHub Models Marketplace

    try {
        // Build messages array
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", "You are a helpful English grammar assistant. Correct any grammatical errors while preserving the original meaning. Return only the corrected text.")
            })
            put(JSONObject().apply {
                put("role", "user")
                put("content", inputText)
            })
        }

        // Build JSON body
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

        // Build request with required headers
        val request = Request.Builder()
            .url(endpoint)
            .post(requestBody)
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/vnd.github+json")
            .addHeader("X-GitHub-Api-Version", "2022-11-28")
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
        "Network error: Could not connect to GitHub Models API. Please check your internet connection."
    } catch (e: IOException) {
        "Network error: ${e.localizedMessage}"
    } catch (e: Exception) {
        "Unexpected error: ${e.localizedMessage}"
    }
}
