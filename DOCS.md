# Nutrition Tracker - Technical Documentation

## 1. Project Architecture & Folder Structure

This project follows a **Traditional Layered Architecture** pattern (Clean Architecture principles tailored for Android applications built with Jetpack Compose). The codebase is divided into three primary layers: **UI Layer**, **Domain Layer**, and **Data Layer**, supported by shared **Utils** and **Dependency Injection (DI)** modules.

```text
com.example.nutritiontracker
├── data                    # Data Layer (Data sources, Repositories, DTOs, Mappers)
│   ├── di                  # Hilt DI bindings for data sources & repositories
│   ├── local               # Local storage (DataStore, Preferences, Encrypted Storage)
│   ├── mocks               # Mock data for previews and local testing
│   ├── model               # Data Transfer Objects (DTOs) & request/response mappers
│   ├── remote              # Retrofit API interfaces & Remote Data Sources
│   └── repository          # Implementations of Domain Repository interfaces
├── domain                  # Domain Layer (Business Rules & Domain Entities)
│   ├── di                  # UseCase DI modules
│   ├── model               # Pure Kotlin Domain Models (Food, ConsumeLog, MealType, etc.)
│   ├── repository          # Abstract Repository Interfaces
│   └── usecase             # Single-responsibility Use Cases
├── ui                      # Presentation / UI Layer (Jetpack Compose UI & ViewModels)
│   ├── authentication      # Auth screens & ViewModels
│   ├── components          # Reusable Jetpack Compose UI components (Chips, Pickers, TextFields)
│   ├── consumelog          # Consume Log feature (Detail page, Card components, ViewModel)
│   ├── food                # Food catalog & search screens
│   ├── home                # Dashboard / Home page & ViewModels
│   ├── profile             # User profile, demographic & preference sections
│   ├── theme               # Material 3 Design System (Color, Type, Spacing)
│   └── utils               # Compose-specific utilities & state helpers
└── utils                   # Cross-cutting utilities (Network configuration, Formatters)
```

---

### Layer-by-Layer Detailed Explanation with Examples

#### A. Domain Layer (`domain/`)
The **Domain Layer** contains the core business rules and domain entities. It has **zero dependencies** on Android frameworks, Retrofit, or UI components, ensuring pure, testable Kotlin code.

- **Domain Models (`domain/model/`)**: Pure, immutable Kotlin data classes representing core business concepts.
  - *Example*: `Food.kt`, `ConsumeLog.kt`, `MealType.kt`, `MacroNutrients.kt`.
- **Repository Interfaces (`domain/repository/`)**: Abstract contracts defining data operations required by business logic.
  - *Example*: `ConsumeLogRepository.kt`.
- **Use Cases (`domain/usecase/`)**: Encapsulate distinct business actions or operations.
  - *Example*: `GetPersonalConsumeLogListUseCase.kt`, `AddFoodsToConsumeLogUseCase.kt`.

**Example Repository Interface (`domain/repository/ConsumeLogRepository.kt`):**
```kotlin
interface ConsumeLogRepository {
    suspend fun getPersonalConsumeLogList(
        mealType: MealType,
        date: String
    ): QueryState<List<ConsumeLog>>
}
```

---

#### B. Data Layer (`data/`)
The **Data Layer** handles data persistence, network communication, and data transformations. It implements the repository interfaces declared in the Domain Layer.

- **Remote Data Source (`data/remote/`)**: Retrofit API interfaces and remote data handlers.
- **DTOs (`data/model/`)**: Data Transfer Objects structured to match backend JSON APIs.
- **Mappers (`data/model/ConsumeLogMapper.kt`)**: Extension functions converting DTO objects into pure Domain Models.
- **Repositories (`data/repository/`)**: Coordinates remote/local data sources and handles exception mapping.

**Example Repository Implementation (`data/repository/ConsumeLogRepositoryImpl.kt`):**
```kotlin
class ConsumeLogRepositoryImpl @Inject constructor(
    private val remoteDataSource: ConsumeLogsRemoteDataSource
) : ConsumeLogRepository {
    override suspend fun getPersonalConsumeLogList(
        mealType: MealType,
        date: String
    ): QueryState<List<ConsumeLog>> {
        return try {
            val response = remoteDataSource.getPersonalConsumeLogList(mealType.name, date)
            QueryState.Success(response.map { it.toDomainModel() })
        } catch (e: Exception) {
            QueryState.Error(e)
        }
    }
}
```

---

#### C. Presentation / UI Layer (`ui/`)
The **UI Layer** renders user interface screens using Jetpack Compose and manages state via Hilt-injected ViewModels following the Unidirectional Data Flow (UDF) pattern.

- **Pages / Screens (`ui/<feature>/page/`)**: Declarative Compose screens.
- **ViewModels (`ui/<feature>/viewmodel/`)**: State holders that invoke Use Cases and expose `StateFlow` / `UiState` to Composable screens.
- **Components (`ui/components/`)**: Reusable design system widgets (e.g., `MealTypeSelectionChip`, `NumberPickerField`, `FoodCard`).
- **Theme (`ui/theme/`)**: Material 3 Design System definitions (Color schemes, Typography, Spacing).

**Example ViewModel (`ui/consumelog/viewmodel/ConsumeLogDetailViewModel.kt`):**
```kotlin
@HiltViewModel
class ConsumeLogDetailViewModel @Inject constructor(
    private val getConsumeLogUseCase: GetConsumeLogUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<ConsumeLogUiState>(ConsumeLogUiState.Loading)
    val uiState: StateFlow<ConsumeLogUiState> = _uiState.asStateFlow()

    fun loadConsumeLogs() {
        viewModelScope.launch {
            _uiState.value = getConsumeLogUseCase()
        }
    }
}
```

---

## 2. Separation of Concerns

A clear separation of concerns ensures that components remain modular, maintainable, and independently testable:

- **UI (`ui/`)**: Renders screens, captures user actions, and holds UI state (Jetpack Compose, Material 3, ViewModel, StateFlow).
- **Domain (`domain/`)**: Handles business logic, application rules, and domain entities (Pure Kotlin, Coroutines, Flow).
- **Data (`data/`)**: Manages API integration, local DataStore, and DTO mapping (Retrofit, Gson, DataStore, Hilt).
- **Utils (`utils/` & `ui/utils/`)**: Provides network interceptors, date formatting, and Compose helpers (OkHttp, kotlinx-datetime, Compose Modifiers).

### Breakdown of Utilities

1. **Network Utilities (`NetworkModule.kt`, `data/utils/`)**:
   - Manages base URLs, OkHttp logging, authentication token interceptors, and Retrofit client instantiation via Hilt dependency injection.
2. **Compose Utilities (`ui/utils/`)**:
   - Contains custom Composable layout helpers (`ListPagingSection`), date utilities (`currentLocalDate()`, `daysUntil()`), and state wrapper objects (`QueryState`, `SelectableState`).

---

## 3. How to Pull, Build, and Run the Project

Follow these steps to pull the repository and build it on your local development machine.

### Prerequisites
- **Android Studio**: Android Studio Ladybug (2024.2+) or newer.
- **Java Development Kit (JDK)**: JDK 17 or JDK 11+.
- **Android SDK**: SDK Platform API Level 35 / 37 installed via Android Studio SDK Manager.
- **Git**: Installed on your system CLI.

---

### Step 1: Clone the Repository to Local Machine
Open your terminal and run:
```bash
git clone <repository-url>
cd NutritionTracker
```

---

### Step 2: Configure Local Environment (`local.properties`)
Create or edit `local.properties` in the root directory of the project to specify your Android SDK path and development API URL:

```properties
sdk.dir=/Users/<your-username>/Library/Android/sdk
dev.base.url=https://api.your-nutrition-backend.com/
```

---

### Step 3: Build the Project

#### Option A: Using Command Line (Gradle Wrapper)
Make the gradle wrapper executable (macOS/Linux) and assemble the `devDebug` build variant:

```bash
# Grant execution permissions (if needed)
chmod +x gradlew

# Build debug APK for the dev flavor
./gradlew assembleDevDebug
```

To run unit tests across all modules:
```bash
./gradlew test
```

#### Option B: Using Android Studio
1. Launch **Android Studio**.
2. Select **File > Open...** and choose the `NutritionTracker` project root directory.
3. Wait for Gradle Sync to finish automatically.
4. Open the **Build Variants** panel (bottom left) and select `devDebug`.

---

### Step 4: Deploy and Run
1. Start an Android Emulator or connect a physical Android device via USB (Minimum API 24 / Android 7.0+).
2. Click **Run 'app'** (or press `Shift + F10`) in Android Studio.
3. Alternatively, install the APK via terminal:
   ```bash
   ./gradlew installDevDebug
   ```
