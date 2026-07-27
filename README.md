# VividNews

![Vivid News](https://raw.githubusercontent.com/mukht/Android/Scrollable-master/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png)

A premium, modern Android news aggregation app demonstrating the absolute latest trends in Mobile Development and UI/UX Design natively built using **Jetpack Compose**.

VividNews curates top headlines from across the globe dynamically using the [NewsAPI](https://newsapi.org/), while immersing users in a stunning "Glassmorphism" interface adorned with micro-animations and seamless gradients.

## 🌟 Key Features

* **Live Global News**: Fetch real-time articles categorized by General, Business, Technology, Entertainment, Health, Science, and Sports.
* **Smart Search**: Dive into topics deeply using the in-built powerful search bar powered by debounce handling.
* **Premium UI/UX**: The application runs completely on a bespoke Dark/Light theme featuring semi-transparent glass cards, blur effects, color gradients, and native Compose animated visibility effects.
* **In-App Reader**: Gone are the days of external browsers snapping users out of your application! Read full news articles securely within the integrated WebView.
* **Personalized Library**: Swipe right or tap the bookmark icon to seamlessly save interesting articles to your localized database, which caches the entire article snippet for instant retrieval.
* **Monetization Engine**: Engineered dynamically with Google Mobile Ads (GMA) SDK. Native Ad banners inject naturally within feeds, App Open Ads trigger logically, and Interstitial/Rewarded models are perfectly hooked into native application state flows.

## 🏗️ Architecture Stack

VividNews is structurally engineered with the gold standard **MVVM (Model-View-ViewModel)** heavily emphasizing best practices:
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) for a declarative, dynamic frontend.
- **Dependency Injection**: [Hilt](https://dagger.dev/hilt/) for robust modular dependency provision.
- **Networking/Data**: [Retrofit](https://square.github.io/retrofit/) & [Moshi](https://github.com/square/moshi) handling API calls.
- **Local Persistence**: [Room Database](https://developer.android.com/training/data-storage/room) mapping real-time models into SQLite flawlessly.
- **Image Caching**: [Coil Compose](https://coil-kt.github.io/coil/compose/) for asynchronous fetching of rich article thumbnails.
- **Coroutines & Flows**: End-to-end reactive concurrency bridging local states with UI recomposition natively.

## 🚀 Getting Started

1. Clone the repository.
2. The project dynamically requires an Android SDK via locally generated `local.properties`. Gradle wrapper 8.11.1 will manage KSP annotation tasks out of the box.
3. **API Key Integration**: To query `NewsAPI.org`, an API key has already been embedded in the Data Layer endpoint.
4. Clean and Rebuild via `Android Studio -> Build -> Make Project`.

## 📸 Screenshots
*(Coming Soon - A beautifully constructed preview collage of the app in action!)*

---
*Developed proudly as a demonstration of modern scalable Android Architecture using Jetpack Compose.*
