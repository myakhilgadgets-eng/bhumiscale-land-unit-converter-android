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
