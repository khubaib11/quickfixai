package com.example.quickfixai

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@Composable
fun ToolsScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Text section (40% height)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Start Exploring AI Tools",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(4, 32, 56, 255),
                modifier = Modifier.padding(bottom = 18.dp)
            )

            Text(
                text = "Empower your tasks with intelligent AI – select a tool to begin.",
                fontSize = 16.sp,
                color = Color(4, 32, 56, 200),
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // Tools grid section (60% height)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ToolsGrid(navController)
        }
    }
}

@Composable
fun ToolsGrid(navController: NavHostController) {
    val tools = listOf(
        "English Grammar",
        "Smart Reply",
        "Social Posts",
        "Resume Check",
        "Short Stories"
    )

    val descriptions = listOf(
        "Fix errors in your text",
        "Message suggestions",
        "Write engaging content",
        "Improve your CV",
        "Text-to-speech stories"
    )

    val icons = listOf(
        R.drawable.pencil,
        R.drawable.sms,
        R.drawable.megaphone,
        R.drawable.resume,
        R.drawable.thinking
    )

    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        for (i in tools.indices step 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                ToolCard(
                    title = tools[i],
                    description = descriptions[i],
                    iconResId = icons[i],
                    modifier = Modifier.weight(1f),
                    onClick = {
                        when (tools[i]) {
                            "English Grammar" -> navController.navigate("englishGrammar")
                            "Smart Reply" -> navController.navigate("smartReply")
                            "Social Posts" -> navController.navigate("socialPosts")
                            "Resume Check" -> navController.navigate("resumeCheck")
                            "Short Stories" -> navController.navigate("shortStories")
                        }
                    }
                )
                if (i + 1 < tools.size) {
                    ToolCard(
                        title = tools[i + 1],
                        description = descriptions[i + 1],
                        iconResId = icons[i + 1],
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (tools[i + 1]) {
                                "English Grammar" -> navController.navigate("englishGrammar")
                                "Smart Reply" -> navController.navigate("smartReply")
                                "Social Posts" -> navController.navigate("socialPosts")
                                "Resume Check" -> navController.navigate("resumeCheck")
                                "Short Stories" -> navController.navigate("shortStories")
                            }
                        }
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
@Composable
fun ToolCard(
    title: String,
    description: String,
    iconResId: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(140.dp) // Fixed height for uniformity
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A))
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = iconResId),
                contentDescription = title,
                modifier = Modifier.size(36.dp),
                colorFilter = ColorFilter.tint(Color(0xFFEAF2F5))
            )

            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = Color(0xFF78D0DC),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Text(
                text = description,
                fontSize = 11.sp,
                color = Color(0xFFE3E7E7),
                textAlign = TextAlign.Center,
                maxLines = 2, // Prevent text from pushing height
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
