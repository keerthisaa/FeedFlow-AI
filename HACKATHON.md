# FEEDFLOW — HACKATHON SUBMISSION & PRODUCT BRIEF
> Personalizing Instagram recommendation streams through intelligent, local edge automation.

Welcome to the official hackathon submission package for **FeedFlow**, a luxury-themed, premium Android application designed to give users granular, stateful control over their social feeds. Built during the startup sprint, FeedFlow combines Jetpack Compose, state-of-the-art Material Design 3, real-time telemetry pipelines, local Room DB caching, and server-side Gemini AI models.

---

## 🚀 The Problem & The FeedFlow Solution

### The Friction
Modern content recommendations are controlled by monolithic recommendation algorithms designed to maximize screen time rather than user intent. If you click on one viral comedy clip, your feed is flooded with similar content, diluting educational, career-specific, or professional topics you actively want to cultivate.

### The Innovation
**FeedFlow** provides a localized automation middleware wrapper. Instead of relying on static Instagram filters, FeedFlow introduces:
1. **Dynamic Interest Weighting**: Users assign precise weight coefficients (sliders) to sub-topics, establishing a real-time interest matrix.
2. **AI Intent Alignment**: Users express their custom feed goals in standard, conversational English (e.g., *"I want to focus on clean tech startups and high-intensity interval training"*). Gemini analyzes the prompt, compiles corresponding focus categories, and injects stateful objects into the local Room database automatically.
3. **Edge Simulation Loop**: Runs a background simulation that polls recommendations, matches hashtags/captions against database weights, records telemetry logs, and increments live personalization health scores.

---

## 🛠️ System Architecture

FeedFlow is built on clean, modern Android architectural patterns:

```
                            [ Compose UI View Layer ]
                 (Dashboard, Telemetry, Analytics, Tuning, Settings)
                                        │
                                        ▼ (Collect State / Trigger Actions)
                              [ FeedFlowViewModel ]
                       (Simulation Loop & Gemini Rest Calls)
                                        │
                                        ▼ (Abstract Data Flow)
                             [ FeedFlowRepository ]
                                        │
                 ┌──────────────────────┴──────────────────────┐
                 ▼                                             ▼
       [ Room SQLite Database ]                      [ HTTP REST Client ]
   (Interests, Logs, Analytics)                      (Gemini 3.5 Flash)
```

### 1. Data Persistence (Room DB)
We use a structured SQLite schema with three core tables, maintaining full relational reactive updates via Kotlin Flows:
*   **`interests`**: Tracks dynamic topic configurations, activation statuses, selection weights, and metadata.
*   **`activity_logs`**: Capture real-time system executions, tag swarms, and background filter metrics. Redefined to support quick purging.
*   **`analytics_metrics`**: Chronologically tracks live personalization progress (health score, content volume parsed, noise ratio).

### 2. State Engine (ViewModel + Lifecycle)
State is exposed using cold Flow streams transformed into hot `StateFlow` holders inside `FeedFlowViewModel`. This prevents memory leaks and guarantees lifecycle-aware screen rendering via Compose's `collectAsStateWithLifecycle()`:
*   Onboarding and platform navigation states are preserved safely.
*   Background simulation is handled via unified Coroutine `simulationJob` loops that execute clean interval tasks.

### 3. Gemini REST API Alignment
The AI translation card utilizes the standard **Gemini 3.5 Flash** REST model (`generativelanguage.googleapis.com`) to evaluate free-text strings and build structured, database-compatible JSON items with semantic emojis on-the-fly.

---

## 📈 Visual Aesthetics & Styling (Material 3)

Adhering strictly to modern design guidelines (similar to Stripe, Linear, and Tesla):
*   **Cosmic Charcoal Aesthetics**: A deep dark graphite backdrop (`0xFF0A0F1D`) decorated with vibrant purple gradients (`0xFF6E00FF`), emerald active cues (`0xFF39FF14`), and warm warning indicators.
*   **Custom Graphics**: The Analytics screen implements an original, high-fidelity Area Chart using Jetpack Compose's **Canvas API**. No messy web wrappers — just raw math rendering bezier curves and smooth gradient fills.
*   **Edge-to-Edge Fluidity**: Full compatibility with standard Android `enableEdgeToEdge()` on all devices.

---

## 🎯 Pitch & Demo Guide (Judges Walk-through)

Prepare a compelling live presentation following this structural timeline:

1.  **The Hook (0:00 - 0:30)**: "Have you ever found yourself doom-scrolling, wondering why your feed is filled with junk instead of the industry insights you actually need? That ends today."
2.  **Onboarding Setup (0:30 - 1:15)**: Show the onboarding screen. Complete step-by-step Interest definitions, and demonstrate the activation of the Edge Automation engine.
3.  **Active Dashboard Console (1:15 - 2:00)**: Transition to the console. Show the live telemetry feed updating in real time, simulating filters and active tag optimizations.
4.  **Interactive Alignment (2:00 - 3:00)**: Navigate to **Tuning**. Enter a custom intent like: *"Design elegant dark-themed micro-interactions"*. Watch the AI-intent processing loader trigger, contact Gemini, and inject the tailored categories onto your preference screen.
5.  **Analytics Highlights (3:00 - 4:00)**: Transition to the custom charts. Tap and scrub through graphs to see your Personalization Score rise as your feeds align with your custom weights.
6.  **The Wrap (4:00 - End)**: Summarize how the system operates offline, values user privacy through local Edge storage, and puts agency back in the hands of the individual.
