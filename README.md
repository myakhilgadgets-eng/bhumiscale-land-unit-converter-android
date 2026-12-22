# BhumiScale — Land & Unit Converter (Android)

Native Android (Kotlin + Jetpack Compose) rewrite of **BhumiScale**, an offline-ready state-wise Indian land unit converter and general unit converter.

## Features

- **State-wise Indian Land Converter**: 17 profiles including Standard (All India), Maharashtra, Gujarat, Uttar Pradesh, Rajasthan, Madhya Pradesh, Bihar, West Bengal, Assam, Punjab & Haryana, Karnataka, Tamil Nadu, Andhra & Telangana, Kerala, Odisha, Uttarakhand & Himachal, and Jharkhand.
- **By Area & By L × W Dimensions**: Convert directly between local/metric/imperial units or calculate area and perimeter from plot length and width (feet, meters, yards/gaj, inches).
- **Plot Price Estimator**: Optional INR valuation estimator showing total cost, Indian shorthand (`₹ L` / `₹ Cr`), and cost per sq ft.
- **Plot Scale Visualizer**: Canvas-drawn scale comparison against standard benchmarks (1 Guntha, Tennis court, 1 Acre, Football pitch) with square and metric side equivalents.
- **State-wise Reference Table**: Searchable, region-filterable comparison table; tap any row to load that state into the converter.
- **General Converters**: Area, Length & Survey Distance (including Gaj, Karam, Haath, Gunter's Chain), Weight & Commodity Mass (including Quintal, Tola, Seer, Maund), and Temperature (with thermal scale bar and clickable benchmarks).
- **Offline Saved Entries & CSV Export**: Persistent local storage via Jetpack DataStore (up to 50 entries) with native Android CSV sharing via `FileProvider`.
- **Light & Dark Themes**: Matches the emerald survey aesthetic (`#0F6B4B`) with bundled `Plus Jakarta Sans` and `IBM Plex Mono` fonts.

## Project Structure

- `app/src/main/java/com/example/data/` — Land unit profiles, general converters, and DataStore/CSV repository
- `app/src/main/java/com/example/utils/` — Indian locale formatting, INR formatting, and numeric parsing
- `app/src/main/java/com/example/ui/theme/` — Material 3 theme, light/dark color tokens, and bundled typography
- `app/src/main/java/com/example/ui/screens/` — Land and general converter screens
- `app/src/main/java/com/example/ui/components/` — Reusable inputs, scale visualizer, state table, and saved entries sheet

## Build

Requires JDK 21 and Android SDK 36.

```bash
./gradlew assembleDebug
```

## Release Build (Play Store AAB via GitHub Actions)

The workflow at `.github/workflows/android-release.yml` builds and signs both a Google Play `.aab` bundle and an installable `.apk` without needing Android Studio locally.

1. Generate an upload keystore (once):
   ```bash
   keytool -genkeypair -v -keystore release.jks -alias bhumiscale-upload -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Base64-encode it:
   - Linux/macOS: `base64 -w 0 release.jks` (or `base64 -i release.jks | tr -d '\n'`)
   - Windows PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.jks"))`
3. Add these 4 secrets under **GitHub Repo → Settings → Secrets and variables → Actions**:
   - `RELEASE_KEYSTORE_BASE64`
   - `RELEASE_KEYSTORE_PASSWORD`
   - `RELEASE_KEY_ALIAS`
   - `RELEASE_KEY_PASSWORD`
4. Open the **Actions** tab → **Build & Sign Release AAB / APK** → **Run workflow** (or push a tag like `v1.0`).
5. Download `BhumiScale-release-AAB` and upload `BhumiScale-release.aab` to Google Play Console.

