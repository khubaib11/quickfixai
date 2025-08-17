package com.example.quickfixai

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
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
import java.io.InputStream
import java.net.UnknownHostException
@Composable
fun ResumeCheckScreen() {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var feedback by remember { mutableStateOf("") }
    var isFileUploaded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val getContent = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = uri
            isFileUploaded = true
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top 30% Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.3f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Resume Checker AI",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF042038),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    text = "Upload your resume as an image to get instant analysis!",
                    fontSize = 16.sp,
                    color = Color(4, 32, 56, 200),
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Bottom 70% Scrollable Section
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { getContent.launch("image/*") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF042038),
                        contentColor = Color(0xFF00D1FF)
                    )
                ) {
                    Text("Upload Resume (Image Only)", fontWeight = FontWeight.SemiBold) // ← changed

                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedImageUri != null) {
                    val contentResolver = context.contentResolver
                    val type = contentResolver.getType(selectedImageUri!!)

                    if (type?.startsWith("image/") == true) {
                        val inputStream: InputStream? = contentResolver.openInputStream(selectedImageUri!!)
                        val selectedBitmap = BitmapFactory.decodeStream(inputStream)
                        Image(
                            painter = rememberAsyncImagePainter(selectedBitmap),
                            contentDescription = "Uploaded Resume Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(top = 16.dp)
                        )
                    } else {
                        Text(
                            text = "Uploaded File: ${selectedImageUri?.lastPathSegment}",
                            color = Color(0xFF042038),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isFileUploaded) {
                    Button(
                        onClick = {
                            if (selectedImageUri != null) {
                                isLoading = true
                                coroutineScope.launch {
                                    feedback = evaluateResumeImageWithGitHubAI(selectedImageUri!!, context)
                                    isLoading = false
                                }
                            } else {
                                feedback = "❌ Please upload a resume file before checking."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        enabled = !isLoading // disable the button while loading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Send, contentDescription = "Check Resume", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Check Resume", color = Color.White)
                        }
                    }

                }

                if (feedback.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Feedback", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = feedback,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.DarkGray
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.copy),
                                contentDescription = "Copy Feedback",
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        clipboardManager.setText(AnnotatedString(feedback))
                                        Toast.makeText(context, "Feedback copied", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(start = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp)) // to avoid cutting off content
            }
        }
    }
}

suspend fun evaluateResumeImageWithGitHubAI(fileUri: Uri, context: Context): String = withContext(Dispatchers.IO) {
    val token = BuildConfig.GITHUB_AI_TOKEN
    val endpoint = "https://models.github.ai/inference";
    val model = "openai/gpt-4.1-mini";

    val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    try {
        val inputStream = context.contentResolver.openInputStream(fileUri)
        val fileBytes = inputStream?.readBytes()
        val base64Image = Base64.encodeToString(fileBytes, Base64.NO_WRAP)
        val imageUrl = "data:image/png;base64,$base64Image" // assumes PNG

        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", "You are a professional resume evaluator. Analyze the resume image and give feedback in clear, plain text without using Markdown or special formatting symbols like **, ##, or bullets. Structure the response with clear section titles using uppercase letters and spacing (e.g., SECTION: Content). Include suggestions and a final score out of 10.")
            })
            put(JSONObject().apply {
                put("role", "user")
                put("content", JSONArray().apply {
                    put(JSONObject().apply {
                        put("type", "image_url")
                        put("image_url", JSONObject().apply {
                            put("url", imageUrl)
                        })
                    })
                })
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
    } catch (e: Exception) {
        "Unexpected error: ${e.localizedMessage}"
    }
}
