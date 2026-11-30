# VividNews

<p align="left">
  <img src="docs/favicon.svg" alt="VividNews Logo" width="84" />
</p>

**VividNews** is a modern, editorial-grade Android news, live broadcast TV, markets, sports, weather, and podcast application built natively with **Jetpack Compose**, **Material You**, and **Media3 (ExoPlayer)**.

Designed for speed, clarity, and offline reliability, VividNews pairs an authoritative newsroom layout with **Liquid Glass** translucent surfaces, native Compose article reading, live stock & sports trackers, animated city weather, and TikTok-style vertical live TV.

---

## Key Features

### Editorial News & Native Offline Reader
- **Multi-Source Global & Regional Feeds**: Curated RSS & API aggregation across Home, Breaking News, Kenya, Africa, Politics, Business, Technology, Science, Sports, Entertainment, Art, and Health.
- **Native Compose Reader Mode**: Clean, distraction-free reading with adjustable font size, Editorial Serif / Clean Sans typography, and Auto / Paper / Sepia / Night themes (with 1-tap fallback to WebView or browser).
- **Offline Article Downloads**: Save full articles locally to Room (`ArticleEntity.offlineHtml`) for instant offline reading.
- **In-App Article Video Playback**: Automatically detects direct MP4/HLS streams and embedded videos inside articles and plays them directly in-app.

### Live Markets & Sports Match Center
- **Business Stock Exchange & Interactive Chart**: Live quotes and an interactive touch-scrubbing sparkline chart for major global indices and equities (`S&P 500`, `NASDAQ`, `DOW 30`, `FTSE 100`, `AAPL`, `NVDA`, `BTC-USD`).
- **Sports Match Center**: Real-time scorecards with club badges (`Team A vs Team B`), live match clock, kickoff countdowns, and `FT` results for Premier League, UCL, and NBA, plus race/individual standings for **Formula 1** and **ATP Tennis**.

### TikTok-Style Live TV & Auto-PiP
- **Vertical Swipe Live TV**: Full-screen `VerticalPager` over global HLS broadcast streams with transparent **Liquid Glass** region filters, mute/unmute, share, and fullscreen controls.
- **Automatic Picture-in-Picture (PiP)**: Seamlessly enters PiP when leaving the app during active live stream playback.

### Dedicated Animated Weather Page
- **7-Day City Forecasts**: Powered by Open-Meteo and OpenWeather, displaying city skyline backgrounds, feels-like, humidity, wind speed, and weekly temperature ranges.
- **Live Canvas Weather Effects**: Animated rain streaks, thunderstorm lightning flashes, drifting snow, pulsing sunshine beams, and clouds matched to live conditions.

### Live Radio & Open-Source Podcasts (Offline)
- **24/7 Live Radio**: Background-capable Media3 `MediaSessionService` for global and regional radio streams.
- **Podcasts Hub**: Search and stream podcasts via open-source Piped YouTube audio streams and curated RSS feeds, with 1-tap `.m4a` download for offline listening.

### Daily Multi-Category Notifications
- Background `WorkManager` briefings for **Breaking News**, **Market News**, **Sports**, **Politics**, **Entertainment**, and **Art & Culture**.

---

## Tech Stack & Architecture

- **UI**: Jetpack Compose, Material 3, Material You Dynamic Color, Custom Liquid Glass surfaces & Canvas animations
- **Architecture**: MVVM + Repository pattern with Hilt Dependency Injection
- **Concurrency & Paging**: Kotlin Coroutines, StateFlow, Paging 3
- **Storage**: Room Database + Jetpack DataStore + Disk JSON Cache
- **Networking & Parsing**: Retrofit, OkHttp, Moshi, Jsoup
- **Media**: AndroidX Media3 (`ExoPlayer`, `HlsMediaSource`, `MediaSessionService`)
- **Background Work & Push**: WorkManager + Firebase Cloud Messaging (FCM)
- **Target Compliance**: Android 16 (`compileSdk = 36`, `targetSdk = 36`), 64-bit ABIs (`arm64-v8a`, `x86_64`) for 16 KB page-size compatibility

---

## Building Locally

1. Clone the repository:
   ```bash
   git clone https://github.com/gideongeny/VividNews.git
   ```
2. Add your API keys in `local.properties` at the project root (if using optional weather/news APIs):
   ```properties
   OPENWEATHER_API_KEY=your_key_here
   GNEWS_API_KEY=your_key_here
   NEWSDATA_API_KEY=your_key_here
   MEDIASTACK_API_KEY=your_key_here
   NEWSAPI_API_KEY=your_key_here
   ```
3. Build the Release APK & Android App Bundle (AAB):
   ```bash
   ./gradlew assembleRelease bundleRelease
   ```
   Outputs:
   - APK: `app/build/outputs/apk/release/app-release.apk`
   - AAB: `app/build/outputs/bundle/release/app-release.aab`

---

## Privacy Policy
Hosted at: https://vivid-news.web.app/privacy-policy.html
