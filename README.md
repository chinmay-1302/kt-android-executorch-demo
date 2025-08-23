# Executorch Android Demo

A proof-of-concept Android application demonstrating how to run pre-trained neural network models (AlexNet/MobileNet) using Executorch in a Kotlin Android environment.

## 🚀 Features

- **Model Loading**: Load pre-trained neural network models from app assets
- **Inference Execution**: Run inference with dummy input data
- **Real-time Results**: Display top predictions with confidence scores
- **Modern UI**: Built with Jetpack Compose and Material Design 3
- **Error Handling**: Comprehensive error handling and user feedback
- **Resource Management**: Proper cleanup of model resources

## 🏗️ Architecture

This project demonstrates:

- **Executorch Integration**: Using PyTorch Executorch for model inference
- **MVVM Pattern**: Clean separation of concerns with state management
- **Coroutines**: Asynchronous operations for model loading and inference
- **Jetpack Compose**: Modern declarative UI framework

## 📱 Screenshots

The app features a clean, intuitive interface with:

- Model status indicator
- Load Model button
- Run Inference button with progress indicator
- Real-time inference results display
- Error handling and user feedback

## 🛠️ Technical Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with State management
- **ML Framework**: PyTorch Executorch 0.7.0
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 35 (Android 15)
- **Build System**: Gradle with Kotlin DSL

## 📋 Prerequisites

- Android Studio Hedgehog or later
- Android SDK 24+
- Kotlin 1.9+
- JDK 11+

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd demotut
```

### 2. Open in Android Studio

- Launch Android Studio
- Open the project folder
- Wait for Gradle sync to complete

### 3. Add Model Files

Place your `.pte` model files in the `app/src/main/assets/` directory:

- `alexnet.pte` (comented out in code)
- `mobilenet_v2.pte` (currently configured)

### 4. Build and Run

- Connect an Android device or start an emulator
- Click the "Run" button or press `Shift + F10`
- Select your target device and install the app

## 📁 Project Structure

```
app/
├── src/main/
│   ├── java/com/example/demo_tut/
│   │   ├── MainActivity.kt          # Main UI and app logic
│   │   ├── ExecutorchModelRunner.kt # Model loading and inference
│   │   └── ui/theme/               # UI theming
│   ├── assets/
│   │   └── mobilenet_v2.pte       # Pre-trained model
│   └── res/                        # Resources and layouts
├── build.gradle.kts                # App-level build configuration
└── proguard-rules.pro             # ProGuard rules
```

## 🔧 Configuration

### Model Configuration

The app is currently configured to use MobileNet. To switch to AlexNet:

1. Update `ExecutorchModelRunner.kt`:

```kotlin
// Change from:
private val modelFileName = "mobilenet_v2.pte"
// To:
private val modelFileName = "alexnet.pte"
```

2. Ensure the corresponding `.pte` file is in the assets folder.

### Build Configuration

Key build settings in `app/build.gradle.kts`:

- Minimum SDK: 24
- Target SDK: 35
- Compose enabled
- Executorch dependency: `org.pytorch:executorch-android:0.7.0`

## 📊 How It Works

### 1. Model Loading

- App starts and initializes `ExecutorchModelRunner`
- User taps "Load Model" to load the `.pte` file from assets
- Model is loaded into memory using Executorch Module

### 2. Inference Execution

- User taps "Run Inference" to execute the model
- Dummy input data (3×224×224 RGB image) is generated
- Model processes input and returns classification results
- Top prediction with confidence score is displayed

### 3. Resource Management

- Model resources are properly cleaned up when the app is closed
- Memory management follows Android best practices

## 🧪 Testing

### Unit Tests

```bash
./gradlew test
```

### Instrumented Tests

```bash
./gradlew connectedAndroidTest
```

## 🐛 Troubleshooting

### Common Issues

1. **Model Loading Fails**
   - Ensure `.pte` file is in the correct assets folder
   - Check file permissions and size
   - Verify model compatibility with Executorch version

2. **Inference Errors**
   - Check input tensor dimensions (should be 3×224×224)
   - Verify model is properly loaded before inference
   - Check device compatibility and memory constraints

3. **Build Errors**
   - Sync Gradle files
   - Clean and rebuild project
   - Check Android SDK and build tools versions

### Debug Information

The app includes comprehensive logging:

- Model loading status
- Inference execution details
- Error messages and stack traces
- Runtime information for debugging

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [PyTorch Executorch](https://pytorch.org/executorch/) for the ML framework
- [Jetpack Compose](https://developer.android.com/jetpack/compose) for the UI framework
- [Material Design 3](https://m3.material.io/) for design guidelines

## 📞 Support

For questions or issues:

- Create an issue in the repository
- Check the troubleshooting section above
- Review the Executorch documentation

---

**Note**: This is a proof-of-concept application. For production use, consider implementing proper input validation, model versioning, and performance optimization.
