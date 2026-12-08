# PawMood

**PawMood** is a lightweight, offline-first native Android application built to help cat owners decode feline body language, calculate cat-to-human age using veterinary standards, and track routine pet care schedules such as vaccinations and grooming.

Built with **Java 17**, **AndroidX**, and **Material Components**, the app follows a modular architecture that decouples pure-Java business logic for fast, automated **JUnit 4** unit testing.

## Key Features

- **Offline Cat Body Language Guide:** 10 curated feline behavioral signals organized across 3 categories (*Tail*, *Ears & Eyes*, *Voice & Posture*) with mood indicators, explanations, and actionable tips grounded in [International Cat Care](https://icatcare.org/articles/cat-communication) and [Cat Care Society](https://www.catcaresociety.org/decoding-cat-body-language/).
- **Veterinary Cat Age Calculator (AAHA/AAFP 2021):** Converts cat age to human-equivalent years based on the [2021 AAHA/AAFP Feline Life Stage Guidelines](https://catvets.com/resource/aaha-aafp-feline-life-stage-guidelines/), classifying 4 life stages (*Kitten*, *Young Adult*, *Mature Adult*, *Senior*) with tailored vet checkup advice.
- **Pet Care & Schedule Log:** Track vaccinations, grooming, mood, and behavioral signs using `DatePicker`, `TimePicker`, and real-time input validation.
- **External App Integrations (Implicit Intents):** Locate nearby veterinary clinics via Google Maps (`geo:0,0?q=dokter+hewan+terdekat`), dial clinic numbers directly (`ACTION_DIAL`), share care tips or age results (`ACTION_SEND`), and receive shared plain text from other apps.

## Tech Stack & Architecture

- **Language & Platform:** Java 17, XML, Android API 24 (Android 7.0) – API 34 (Android 14)
- **Build System:** Gradle 8.5, Android Gradle Plugin 8.3.2
- **UI & Navigation:** AndroidX (`AppCompat`, `ViewPager2`, `TabLayout`, `RecyclerView`, `DrawerLayout`, `CardView`), Material Components, and lightweight native animations (`XML Tween` & `ViewPropertyAnimator`)
- **Testing:** JUnit 4 (Local Unit Tests)

```text
com.unsia.pawmood
├── model/          # Data models (CatSignal, CareLog)
├── data/           # Offline-first Singleton repository (PawRepository)
├── util/           # Pure-Java business logic (CatAgeCalculator, CareLogValidator)
└── ui/             # Activities, Fragment, Adapters, & Dialog Pickers
```

## Automated Unit Testing

Core age conversion and input validation logic are covered by 5 JUnit 4 test cases in `CatAgeCalculatorTest.java`:
- First and second year conversion accuracy (`1 yr = 15`, `2 yrs = 24`)
- Adult and senior conversion accuracy (`5 yrs = 36`, `10 yrs = 56`, `15 yrs = 76`)
- Fractional age precision (`0.5 yr = 7.5`, `2.5 yrs = 26.0` within `0.001` delta)
- AAHA/AAFP 4 life-stage classification
- Pet name, date format (`dd/MM/yyyy`), and age range (`0–30`) validation

Run all unit tests:
```bash
gradle testDebugUnitTest
```

## Getting Started

### Prerequisites
- JDK 17
- Android SDK (API 34 + `platform-tools`)
- Gradle 8.5 (or Android Studio)

### Setup & Build
1. Clone this repository:
   ```bash
   git clone [https://github.com/](https://github.com/)<your-username>/<repo-name>.git
   cd <repo-name>
   ```
2. Create a `local.properties` file in the project root pointing to your local Android SDK:
   ```properties
   sdk.dir=C\:\\Android
   ```
3. Build and install to a connected Android device (with USB Debugging enabled):
   ```bash
   gradle installDebug
   ```

## Roadmap
- Local data persistence using **Room Database (SQLite)**
- Scheduled vaccination & grooming reminder notifications via **WorkManager**