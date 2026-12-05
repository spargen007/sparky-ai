# Sparky AI

An Android chat app that talks to Gemini. I build it day by day in the
[31 Days of Android AI](https://www.androidengineers.in/31-days-android-ai) challenge.

The app shows how a large language model reads text as tokens. It counts the tokens of each
prompt, and it can compare the token count of the same text in two languages.

## Features

- **Chat with Gemini.** Type a prompt and get a reply. The app uses Firebase AI Logic, so no
  API key is in the app.
- **Journey.** The home screen lists the 31 days of the challenge. Each day has its own page
  with its tools, your notes and its chats. New chats are saved under the active day.
- **Streaming replies.** The reply shows chunk by chunk while Gemini writes it. A stop button
  cancels the reply.
- **Reply timing.** Each reply shows the time to first token (TTFT) and the total time.
- **Sampling playground.** Sliders for temperature, Top-K and Top-P show how a model picks
  the next word. This screen uses made-up scores and calls no AI model.
- **Roast My Code.** Paste Kotlin code and get a roast, a fix and a score. A system
  instruction sets the persona, and two examples set the format. Share the result as an
  image card.
- **Mock Interviewer.** An AI interviewer asks 5 questions and builds on your answers. A
  meter shows the tokens and the cost of each request. The scorecard compares full memory
  with a memory of the last 3 turns.
- **Prompt token count.** Each message shows how many tokens the prompt uses.
- **Token comparison.** Select a second language before you send. The app translates the
  prompt, counts the tokens of both versions, and shows which one uses more.
- **Model picker.** Change the Gemini model from the top bar. The app remembers the last
  model and the last comparison language.
- **Chat history.** The app saves each chat on the device. Open, rename or delete chats from
  the side drawer.
- **Model memory.** Gemini gets the earlier messages of the open chat with each new prompt.

## How a message flows

```
Prompt
  │
  ├─ countTokens(prompt)
  ├─ (optional) translate → countTokens(translation) → comparison card
  └─ earlier messages + prompt → Gemini stream → reply chunks → TTFT and total time
```

## Tech stack

- Kotlin and Jetpack Compose with Material 3
- Firebase AI Logic (`firebase-ai`) with the Gemini Developer API
- Firebase App Check (debug provider in debug builds)
- ViewModel and StateFlow
- Chat history in a JSON file in app storage

## Setup

The Firebase configuration file is not in this repository. Use your own Firebase project.

1. Create a Firebase project and add an Android app with the package name
   `com.sparky.androidai`.
2. Download `google-services.json` and put it in the `app/` folder.
3. In the Firebase console, open **AI Logic** and select **Get started with the Gemini
   Developer API**.
4. Open the project in Android Studio and run a debug build.
5. If App Check is enforced for AI Logic, copy the debug token from Logcat (filter by
   `DebugAppCheckProvider`). Then add it in **App Check → Apps → Manage debug tokens**.

## Project structure

| File | Purpose |
|---|---|
| `ChatScreen.kt` | Top bar, drawer, message list and composer |
| `ChatViewModel.kt` | Chat state, Gemini calls, token counts and history actions |
| `ChatMessages.kt` | Message bubbles, reply text and the token comparison card |
| `ChatComposer.kt` | Prompt field, comparison language chip and send/stop button |
| `ChatHistoryDrawer.kt` | Chat list with rename and delete |
| `ChatHistoryStore.kt` | Reads and writes the chat history file |
| `ChatSettings.kt` | Saved model and comparison language |
| `JourneyScreen.kt` | List of the 31 days with their status |
| `DayScreen.kt` | One day: tools, notes and chats |
| `GeminiModelFactory.kt` | Creates the Gemini model from a model name |
| `Prompts.kt` | Persona and few-shot examples for the roast reviewer |
| `RoastModels.kt` | One Gemini model for each prompt style |
| `RoastParser.kt` | Reads the Roast, Fix and Score lines of a reply |
| `RoastScreen.kt` | Code field, style chips, roast button and share button |
| `RoastCard.kt` | The dark share card with the score counter |
| `RoastCardSharing.kt` | Saves the card as an image and opens the share sheet |
| `Interview.kt` | Interviewer prompt, chat history with a memory mode, and token usage |
| `InterviewViewModel.kt` | Interview state, the 5 answers and the two final scorecards |
| `InterviewSetupScreen.kt`, `InterviewChatScreen.kt`, `InterviewScorecardScreen.kt` | The three interview screens |
| `ScorecardParser.kt` | Reads the Score, Strongest, Weakest and Study next lines |
| `Sampler.kt` | Softmax with temperature, Top-K and Top-P cut, and the weighted pick |
| `SamplingPlaygroundScreen.kt` | Sliders, word bars and the pick button |
| `SamplingPlaygroundViewModel.kt` | Slider values and pick counts |

## Limits

- Replies show as plain text. Markdown is not rendered.
- The app sends the full chat as history. It does not trim long chats.
- Release builds have no App Check provider yet.

#31DaysOfAndroidAI
