package com.example.quickfixai

import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController


@OptIn(UnstableApi::class)
@Composable
fun ExoPlayerVideo(videoResId: Int) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val uri = Uri.parse("android.resource://${context.packageName}/$videoResId")
            val mediaItem = MediaItem.fromUri(uri)
            setMediaItem(mediaItem)
            playWhenReady = true
            prepare()
            repeatMode = ExoPlayer.REPEAT_MODE_OFF // Only play once
        }
    }

    var lastClickTimestamp by remember { mutableStateOf(0L) }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            val frameLayout = android.widget.FrameLayout(ctx).apply {
                setBackgroundColor(android.graphics.Color.WHITE)
            }

            val playerView = PlayerView(ctx).apply {
                player = exoPlayer
                useController = false
                setShutterBackgroundColor(android.graphics.Color.WHITE)
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL

                // Add double-click listener to PlayerView
                setOnClickListener {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastClickTimestamp < 300) {
                        // Detected double tap: restart video
                        exoPlayer.seekTo(0)
                        exoPlayer.playWhenReady = true
                    }
                    lastClickTimestamp = currentTime
                }
            }

            frameLayout.addView(playerView)
            frameLayout
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp)
    )
}


@Composable
fun HomeScreen(navController: NavController? = null) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(252, 252, 253))
            .padding(16.dp)
    ) {
        // Top: Animated Title
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedQuickFixText()
        }

        // Center: Video
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ExoPlayerVideo(videoResId = R.raw.robot_video)
        }

        // Bottom: Description + Button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Unlock the power of AI to boost your productivity and creativity!",
                color = Color(4, 32, 56, 255),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Default,
                modifier = Modifier.padding(horizontal = 24.dp),
                lineHeight = 26.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController?.navigate("tools") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(4, 32, 56, 255)),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .height(48.dp)
            ) {
                Text(
                    text = "Explore Tools >>",
                    color = Color(62, 233, 240, 255),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AnimatedQuickFixText() {
    val text = "Quick Fix AI"
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(bottom = 20.dp)
    ) {
        text.forEachIndexed { index, char ->
            FallingChar(char = char, delayMillis = index * 600)
        }
    }
}

@Composable
fun FallingChar(char: Char, delayMillis: Int) {
    var startAnimation by remember { mutableStateOf(false) }

    val offsetY by animateFloatAsState(
        targetValue = if (startAnimation) 0f else -800f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = delayMillis,
            easing = EaseOutBounce
        ),
        label = "falling"
    )

    val shadow = Shadow(
        color = Color(0xFF001F3F),
        offset = Offset(4f, 4f),
        blurRadius = 8f
    )

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    Text(
        text = char.toString(),
        fontSize = 42.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(4,32,56,255),
        style = TextStyle(shadow = shadow),
        modifier = Modifier.graphicsLayer(translationY = offsetY)
    )
}
