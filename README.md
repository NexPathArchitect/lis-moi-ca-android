<div align="center">

# Lis-moi ça

**A voice-first Android reader for medicine labels.**
Point the camera at the label, hear the product name, ingredients and dose, and keep a local record of what was read.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.12-295000?logo=square&logoColor=white)
![ML Kit](https://img.shields.io/badge/ML%20Kit-OCR-4285F4)

[English](README.md) · [Français](README.fr.md) · [中文](README.zh-CN.md)

</div>

---

## The problem

Medicine labels are small, dense and often wrapped around a round bottle: brand name, active ingredients, strengths and warnings appear on different faces, and older adults or low-vision users struggle to read them. Caregivers are not always around to interpret the label.

## The solution

Lis-moi ça reads the label with the camera, identifies the product through the Health Canada DPD database, speaks the result aloud, and saves the medicine and reading record locally.

| | Feature | Detail |
|---|---|---|
| 📷 | **Camera label reading** | CameraX preview + ML Kit text recognition; automatic lamp in the dark, voice guidance along the flow. |
| 🔢 | **Number voting** | Extracts 8-digit DIN/NPN candidates; keeps the number read identically on 3 images. |
| ⌨️ | **Manual entry** | If the camera can't read the label, type the 8-digit number by hand. |
| 💊 | **DPD lookup** | The Repository queries the Health Canada DPD API for brand, manufacturer, active ingredients and strengths. |
| 🔊 | **Voice read-back** | Text-to-Speech (fr-CA) speaks the product name, ingredients and dose. |
| 🗂️ | **Saved medicines** | Recognized medicines and reading records stored in Room; the same product is not duplicated. |
| 🕘 | **Reading history** | List of saved readings, newest first; tap a card to hear it again. |
| ♿ | **Accessible** | Large Material 3 type, TalkBack-friendly French labels; voice guidance pauses when TalkBack is on. |

## Preview

| Home | Manual entry | Reading result |
|---|---|---|
| ![Home](docs/screenshots/home.png) | ![Manual entry](docs/screenshots/manual-entry.png) | ![Reading result](docs/screenshots/result-reading.png) |

| Saved medicines | Reading history |
|---|---|
| ![Saved medicines](docs/screenshots/medicaments.png) | ![Reading history](docs/screenshots/historique.png) |

## Who it is for

- Older adults with low vision or reading difficulty.
- Family members and caregivers who help manage medication.
- A classroom demo project showing an Android Compose/MVVM app with a clear data layer.

## Demo flow

```text
Camera / manual DIN entry
→ Health Canada DPD API lookup
→ Product, ingredient and strength returned
→ TTS reads the result aloud
→ Save medicine and reading record in Room
```

### Quick app tour

1. Open the app and choose **Lire**.
2. Allow camera permission when the app asks for it.
3. Point the camera at the medicine label, or choose **Taper le numéro** and enter the DIN manually.
4. On the confirmation screen, check the product name, ingredients and dose.
5. Choose **Oui, l'enregistrer** to save the medicine and reading record.
6. Open **Mes médicaments** to see the saved medicines, or **Historique** to replay a reading.

### Sample numbers for testing

| DIN / NPN | Expected result |
|---|---|
| `02354950` | Dexilant / Dexlansoprazole 30 mg |
| `00001783` | Xylocaine with lidocaine hydrochloride and epinephrine |
| `00321772` | Unknown number: no product found in the DPD database |
| `80000000` | NPN-style number: natural health products are not supported yet |

`80000000` is a synthetic number used to trigger the NPN branch. It is not a real natural health product number.

## Technologies

Versions are taken from `gradle/libs.versions.toml` and `app/build.gradle.kts`.

| Component | Version | Purpose |
|---|---|---|
| **Build & language** | | |
| AGP | 9.4.1 | Android build plugin |
| Kotlin | 2.2.10 | Application language; coroutines for async work |
| KSP | 2.2.10-2.0.2 | Room annotation processing |
| JDK | 11 | source/target compatibility Java 11 |
| **UI & navigation** | | |
| Compose BOM · Material 3 | 2026.02.01 | Declarative UI; Material 3 aligned by the BOM |
| Navigation Compose | 2.10.2 | Navigation between screens |
| Lifecycle | 2.11.0 | runtime / viewmodel / runtime-compose / viewmodel-compose |
| Activity Compose | 1.13.0 | `ComponentActivity` integration with Compose |
| core-ktx | 1.19.1 | Android KTX extensions |
| **Camera & OCR** | | |
| CameraX | 1.7.0 | camera2 / lifecycle / view preview and image analysis |
| ML Kit text recognition | 16.0.1 | Text recognition on the label |
| **Network / serialization / local** | | |
| Retrofit | 2.12.0 | HTTP client for the DPD API |
| retrofit2-kotlinx-serialization-converter | 1.0.0 | Retrofit ↔ kotlinx.serialization |
| OkHttp | 4.12.0 | Underlying client, request timeouts |
| kotlinx-serialization-json | 1.11.0 | JSON deserialization |
| Room | 2.8.5 | runtime / ktx / compiler |
| **Tests** | | |
| JUnit | 4.13.2 | JVM unit tests |
| androidx.test.ext junit | 1.3.0 | Instrumented tests |
| Espresso | 3.7.0 | UI tests |
| kotlinx-coroutines-test | 1.9.0 | Coroutine test dispatchers |

App config: `applicationId = com.lismoica`, `versionName 1.0`, `minSdk 26`, `targetSdk` / `compileSdk 37`.

Other built-ins (no external dependency version): Android built-in `TextToSpeech` for voice playback, Kotlin Flow / StateFlow for reactive state, and the public Health Canada DPD API as the data source.

## Getting started

### Requirements

- Android Studio with a recent Kotlin/Compose setup.
- JDK 11.
- Android SDK platform 37.
- Minimum supported Android version: Android 8.0 (API 26).
- An Android emulator or a physical Android 8.0+ device.
- Camera permission for label reading.
- Internet access for the Health Canada DPD lookup.

### How to run

1. Clone the repository:

   ```bash
   git clone https://github.com/NexPathArchitect/lis-moi-ca-android.git
   ```

2. Open the project folder in Android Studio.
3. Let Gradle sync finish.
4. Start an emulator or connect a physical device.
5. Run the `app` configuration.

On a physical device, allow camera permission when the app asks for it.

### Data and deployment

- The app stores its data in a local Room SQLite database (`lismoica.db`) on the device; there is no external database server, and no account or password is required to use it.
- On first launch, the database is created with four default categories: Médicament, Courrier, Menu, Autre.
- The Health Canada DPD lookup uses the public API and needs no API key; the only required network access is that DPD query.
- The release build enables optimization for the `androidx.**`, `kotlin.**` and `kotlinx.**` packages.

### How to test

**Unit tests**

```bash
./gradlew testDebugUnitTest
```

On Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

**Build debug APK**

```bash
./gradlew assembleDebug
```

The debug APK is generated under `app/build/outputs/apk/debug/`.

**Instrumented test APK**

```bash
./gradlew assembleDebugAndroidTest
```

### Troubleshooting

- **Gradle sync fails or dependencies cannot be resolved**：check JDK 11, Android SDK platform 37 and an internet connection for dependency download, then let Gradle sync finish.
- **Unit tests do not run**：on Windows use `.\gradlew.bat testDebugUnitTest`. In unit tests the Room and API layers are replaced by in-memory fakes, so no physical device is required.
- **"No product found"**：the DIN is valid in format but the DPD database returns no match; verify the number against the label.
- **Offline, no cache**：the device has no network and no saved reference for that product; reconnect to the internet and retry.
- **Network timeout or error**：the DPD request timed out (10 s) or returned an HTTP error; check the connection and choose **Réessayer**.
- **Camera does not open or permission is denied**：check the camera permission in the system settings. If the permission was denied twice, Android no longer shows the prompt; open the settings from the in-app button.

## Architecture

```text
UI (Compose screens)
  → ViewModel
  → Repository
  → Remote: Retrofit + Health Canada DPD API
  → Local: Room database
```

Dependencies point one way only: the UI calls the ViewModel, the ViewModel calls the Repository, and the Repository calls the Remote (Retrofit) or Local (Room) layer. The lower layers do not call back into the UI or the ViewModel.

The Repository keeps the UI simple: it translates network and Room failures into clear UI states instead of throwing raw exceptions to the screens.

## Repository structure

```text
app/
  src/main/java/com/lismoica/
    camera/       CameraX preview and ML Kit label analysis
    lecture/      DIN/NPN extraction, number voting, voice preparation
    voix/         Text-to-Speech reader
    model/        Shared DIN/NPN types and text normalization
    data/remote/  Retrofit DTOs and Health Canada API client
    data/local/   Room entities, DAOs and database
    data/repository/ Repository, DPD mapping and label matching
    ui/           Compose screens, navigation and theme
docs/
  Project proposal, feasibility notes, work plan, UML diagrams, wireframes and test reports
```

## Documentation

| File | Description |
|---|---|
| [`docs/proposition-lis-moi-ca.md`](docs/proposition-lis-moi-ca.md) | Project proposal: goal, target users and technologies. |
| [`docs/resume-faisabilite-lis-moi-ca.md`](docs/resume-faisabilite-lis-moi-ca.md) | Feasibility summary: verdict, v1 scope, risks and six-week plan. |
| [`docs/plan-travail-s1-s3-lis-moi-ca.md`](docs/plan-travail-s1-s3-lis-moi-ca.md) | Work plan: role split, layer contract, GitHub rules, test strategy and schedule. |
| [`docs/contrat.md`](docs/contrat.md) | Naming, package, screen and data-layer contract. |
| [`docs/uml/architecture.md`](docs/uml/architecture.md) | Layered/MVVM architecture overview. |
| [`docs/uml/er-diagram.md`](docs/uml/er-diagram.md) | Room tables, deletion constraints and indexes. |
| [`docs/uml/classes-xuefeng.md`](docs/uml/classes-xuefeng.md) | Class diagram: data layer and Mes médicaments screen. |
| [`docs/uml/classes-isabelle.md`](docs/uml/classes-isabelle.md) | Class diagram: screens, camera, reading and voice. |
| [`docs/maquettes/wireframes.md`](docs/maquettes/wireframes.md) | Wireframes for the five screens. |
| [`docs/rapport-faisabilite-lis-moi-ca.md`](docs/rapport-faisabilite-lis-moi-ca.md) | Feasibility report: ML Kit, DPD API, privacy, TTS, challenges and solutions. |
| [`docs/rapport-test-preliminaire-lis-moi-ca.md`](docs/rapport-test-preliminaire-lis-moi-ca.md) | Preliminary test report: label readings, API queries, design constraints and planned measures. |

## Current status and known limits

- The main demo chain works: DIN entry → DPD lookup → recognized product → TTS → save medicine and reading. The "Pris" button records a dose; the app warns if the same medicine was already taken earlier in the same morning/evening period.
- The history screen lists saved readings and replays them on tap.
- Full offline cache fallback is not finished. The DPD lookup needs internet access.
- NPN numbers are intercepted and shown as unsupported; the natural health product database is not integrated yet.
- The medicine list card currently shows the brand name; the ingredient/strength subtitle still needs polishing.
- Timeout handling is covered by JVM unit tests; it has not been reproduced on a physical device during the smoke pass.

## Possible improvements

- Scheduled medication reminders.
- Favorites, filters and barcode scanning.
- Natural health product (NPN) database integration.
- Full offline cache fallback.
- Polished ingredient/strength subtitle in the medicine list.

## Privacy and public data

- The DPD data comes from the public Health Canada Drug Product Database.
- No private patient information is stored by the app.
- Demo DINs are public product numbers used for classroom testing.

## Team

Final project for course **420-DA4 — Programmation d'applications mobiles** (Collège LaSalle), December 2026.

**Team:** Isabelle — @IsadoraEaston · Xuefeng — @NexPathArchitect

<https://github.com/NexPathArchitect/lis-moi-ca-android>
