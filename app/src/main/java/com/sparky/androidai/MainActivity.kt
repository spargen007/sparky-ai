package com.sparky.androidai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.sparky.androidai.ui.theme.AndroidAiTheme

private enum class AppScreen { Journey, Day, Chat, SamplingPlayground, Roast, MockInterviewer }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidAiTheme {
                var screen by rememberSaveable { mutableStateOf(AppScreen.Journey) }
                var viewedDay by rememberSaveable { mutableIntStateOf(1) }
                val openDay = { day: Int ->
                    viewedDay = day
                    screen = AppScreen.Day
                }
                when (screen) {
                    AppScreen.Journey -> JourneyScreen(onOpenDay = openDay)
                    AppScreen.Day -> DayScreen(
                        day = viewedDay,
                        onBack = { screen = AppScreen.Journey },
                        onOpenChat = { screen = AppScreen.Chat },
                        onOpenTool = { tool ->
                            screen = when (tool) {
                                DayTool.SamplingPlayground -> AppScreen.SamplingPlayground
                                DayTool.RoastMyCode -> AppScreen.Roast
                                DayTool.MockInterviewer -> AppScreen.MockInterviewer
                            }
                        }
                    )
                    AppScreen.Chat -> ChatScreen(
                        onOpenJourney = { screen = AppScreen.Journey },
                        onOpenDay = openDay
                    )
                    AppScreen.SamplingPlayground -> SamplingPlaygroundScreen(onBack = { screen = AppScreen.Day })
                    AppScreen.Roast -> RoastScreen(onBack = { screen = AppScreen.Day })
                    AppScreen.MockInterviewer -> MockInterviewerScreen(onBack = { screen = AppScreen.Day })
                }
            }
        }
    }
}
