# VividNews v4.2 (Build 27) — Release Notes

## Highlights
- **Editorial Newsroom & Liquid Glass Redesign**: Replaced legacy gradients with an authoritative editorial newsroom palette, frosted Liquid Glass floating navigation bar, crisp 16:9 `ContentScale.Crop` article imagery, and a custom monochrome editorial mascot icon, boot logo, and SVG favicon.
- **Native Offline Reader & In-App Video**: Articles now open in a clean native Jetpack Compose Reader Mode by default with adjustable font size, serif/sans-serif fonts, Paper/Sepia/Night themes, 1-tap offline HTML caching, TTS read-aloud, and in-app MP4/HLS/embed video playback.
- **Business Live Stock Exchange & Graph**: Added an interactive Apple Stocks-style live market ticker and scrubbing chart (`S&P 500`, `NASDAQ`, `DOW 30`, `FTSE 100`, `AAPL`, `NVDA`, `BTC-USD`) to the Business feed.
- **Sports Match Center**: Added live scorecards with club badges, kickoff countdowns, and `FT` results for Premier League, UCL, and NBA, plus race/individual standings for Formula 1 and ATP Tennis.
- **Dedicated Animated Weather Page**: Added a full Weather tab with city skyline backgrounds, 7-day forecasts, and live animated weather particle effects (rain, thunderstorms/lightning, snow, sunshine, and clouds).
- **TikTok-Style Vertical Live TV**: Upgraded the Watch tab to a full-screen `VerticalPager` with live HLS playback and transparent Liquid Glass controls, alongside Auto-PiP.
- **Podcasts Hub with Offline Downloads**: Added open-source YouTube (Piped) + RSS podcast discovery, streaming, and `.m4a` offline downloads in the Audio tab.
- **Daily Multi-Category Notifications**: Added scheduled daily briefings for Breaking News, Market News, Sports, Politics, Entertainment, and Art & Culture.

## Technical & Play Console Compliance
- `compileSdk = 36`, `targetSdk = 36` (Android 16)
- `versionCode = 27`, `versionName = "4.2"`
- 64-bit ABIs (`arm64-v8a`, `x86_64`) + `extractNativeLibs="false"` for 16 KB memory page-size support
