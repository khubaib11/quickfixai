package com.example.quickfixai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.example.quickfixai.ui.theme.QuickFixAiTheme
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialogDefaults.containerColor
import com.google.accompanist.navigation.animation.rememberAnimatedNavController



@OptIn(ExperimentalAnimationApi::class)
@Composable
fun QuickFixAIApp() {

    val navController = rememberAnimatedNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    Scaffold(

    ) { innerPadding ->
        AnimatedNavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding).background(Color(252, 252, 252))
        ) {
            composable(
                "home",
                enterTransition = { fadeIn(animationSpec = tween(1)) },
                exitTransition = { fadeOut(animationSpec = tween(200)) }
            ) { HomeScreen(navController) }

            composable(
                "tools",
                enterTransition = { fadeIn(animationSpec = tween(200)) },
                exitTransition = { fadeOut(animationSpec = tween(200)) }
            ) { ToolsScreen(navController) }

            composable("englishGrammar") { EnglishGrammarScreen() }
            composable("SmartReply") { SmartReplyScreen() }
            composable("SocialPosts") { SocialPostsScreen() }
            composable("ResumeCheck") { ResumeCheckScreen() }
            composable("ShortStories") { ShortStoriesScreen() }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            QuickFixAiTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuickFixAIApp()
                }
            }
        }
    }
}
