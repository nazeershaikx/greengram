# GreenGram

A smart waste management ecosystem built for Android using Kotlin and Jetpack Compose, powered by Google's Gemini AI.

## Overview

GreenGram is an intelligent waste management application that combines IoT technology, AI-driven insights, and community engagement to promote sustainable waste segregation and recycling practices. The app provides users with real-time waste management features, personalized guidance, and incentivized green rewards through a community leaderboard system.

## Key Features

- **IoT Bin Integration** - Connect and monitor smart waste bins with real-time status updates
- **AI-Powered Segregation Guides** - Get intelligent recommendations for proper waste classification using Gemini AI
- **Waste Collection Schedules** - Track pickup schedules and receive timely notifications
- **Pick-up Request System** - Request waste collection services on-demand
- **Community Leaderboards** - Compete and collaborate with other users to achieve green milestones
- **Green Rewards Program** - Earn incentives for sustainable waste management practices
- **Multi-User Roles** - Support for different user types and permission levels

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Database**: Android Room
- **API Client**: Retrofit + OkHttp
- **Serialization**: Moshi
- **Image Loading**: Coil
- **Navigation**: Jetpack Navigation Compose
- **AI Integration**: Google Gemini API
- **Architecture**: MVVM with Jetpack components

## Prerequisites

- [Android Studio](https://developer.android.com/studio) (Latest version recommended)
- Android SDK 24+ (API level 24)
- Java 11 or higher
- Gemini API Key from [Google AI Studio](https://ai.google.dev)

## Getting Started

### Local Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/nazeershaikx/greengram.git
   cd greengram
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select **File** → **Open** and navigate to the project directory
   - Allow Android Studio to sync and resolve any dependency issues

3. **Configure API Key**
   - Create a `.env` file in the project root directory
   - Add your Gemini API key:
     ```
     GEMINI_API_KEY=your_api_key_here
     ```
   - Refer to `.env.example` for the expected format

4. **Update Build Configuration**
   - Open `app/build.gradle.kts`
   - Remove the following line from the `debug` build type:
     ```
     signingConfig = signingConfigs.getByName("debugConfig")
     ```

5. **Run the Application**
   - Connect an Android device (API 24+) or start an emulator
   - Press **Run** (Shift + F10) to build and deploy the app

## Project Structure

```
greengram/
├── app/                          # Android application module
│   ├── src/main/kotlin/         # Kotlin source code
│   ├── src/test/                # Unit tests
│   └── src/androidTest/         # Instrumented tests
├── gradle/                       # Gradle wrapper and configuration
├── build.gradle.kts             # Root build configuration
├── settings.gradle.kts          # Project settings
├── gradle.properties            # Gradle properties
├── .env.example                 # API key template
└── README.md                    # This file
```

## Building for Release

To build a release version, configure the signing credentials:

1. Set the following environment variables:
   ```bash
   export KEYSTORE_PATH=/path/to/keystore.jks
   export STORE_PASSWORD=your_store_password
   export KEY_PASSWORD=your_key_password
   ```

2. Build the release APK:
   ```bash
   ./gradlew assembleRelease
   ```

## Testing

The project includes comprehensive testing setup:

- **Unit Tests**: Run with `./gradlew test`
- **Instrumented Tests**: Run with `./gradlew connectedAndroidTest`
- **UI Tests**: Uses Robolectric and Roborazzi for snapshot testing

## Contributing

Contributions are welcome! Please feel free to submit issues or pull requests to improve the project.

## License

This project is open source and available under an open license. See the repository for more details.

## Support

For issues, questions, or suggestions, please open an issue on the [GitHub repository](https://github.com/nazeershaikx/greengram).

---

**Built with** ♻️ **Kotlin** • **Jetpack Compose** • **Google Gemini AI**
