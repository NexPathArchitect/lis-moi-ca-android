# Lis-moi ça — Voice medication label reader

[English](README.md) · [Français](README.fr.md) · [中文](README.zh-CN.md)

**Lis-moi ça** is an Android app that helps older adults and their caregivers read medicine labels. It reads the label with the camera, extracts the DIN/NPN number, queries the Health Canada Drug Product Database (DPD), speaks the product name, ingredients and dose, and saves the recognized medicine and reading record.

**Team:** Doris Isabelle Easton · Xuefeng Hu

## What the app does

1. The camera preview looks at the medicine label.
2. ML Kit reads the text on the label.
3. The app extracts eight-digit DIN/NPN candidates and keeps the number that appears repeatedly.
4. If the camera cannot read the label, the user can type the number manually.
5. The Repository queries the Health Canada DPD API for the brand, manufacturer, active ingredients and strengths.
6. The confirmation screen speaks the recognized result.
7. The user can save the medicine and the reading record in the local Room database.

## Who it is for

- Older adults with low vision or reading difficulty.
- Family members and caregivers who help manage medication.
- A classroom demo project that demonstrates an Android MVVM/Compose + data-layer architecture.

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
6. Open **Mes médicaments** to see the saved medicines.

### Sample numbers for testing

| DIN / NPN | Expected result |
|---|---|
| `02354950` | Dexilant / Dexlansoprazole 30 mg |
| `00001783` | Xylocaine with lidocaine hydrochloride and epinephrine |
| `00321772` | Unknown number: no product found in the DPD database |
| `80000000` | NPN-style number: natural health products are not supported yet |

`80000000` is a synthetic number used to trigger the NPN branch. It is not a real natural health product number.

## Requirements

- Android Studio with a recent Kotlin/Compose setup.
- JDK 11.
- Android SDK platform 37.
- Minimum supported Android version: Android 8.0 (API 26).
- An Android emulator or a physical Android 8.0+ device.
- Camera permission for label reading.
- Internet access for Health Canada DPD lookup.

## How to run

1. Clone the repository:

   ```bash
   git clone https://github.com/NexPathArchitect/lis-moi-ca-android.git
   ```

2. Open the project folder in Android Studio.
3. Let Gradle sync finish.
4. Start an emulator or connect a physical device.
5. Run the `app` configuration.

On a physical device, allow camera permission when the app asks for it.

## How to test

### Unit tests

```bash
./gradlew testDebugUnitTest
```

On Windows:

```powershell
.\gradlew.bat testDebugUnitTest
```

### Build debug APK

```bash
./gradlew assembleDebug
```

The debug APK is generated under `app/build/outputs/apk/debug/`.

### Instrumented test APK

```bash
./gradlew assembleDebugAndroidTest
```

## Technology stack

- Kotlin 2.2.10
- Jetpack Compose and Material 3
- Navigation Compose
- CameraX
- ML Kit text recognition
- Text-to-Speech
- Retrofit and OkHttp
- kotlinx.serialization
- Room
- Flow / StateFlow
- Health Canada DPD API

## Project architecture

```text
UI (Compose screens)
  → ViewModel
  → Repository
  → Remote: Retrofit + Health Canada DPD API
  → Local: Room database
```

The Repository keeps the UI simple: it translates network and Room failures into clear UI states instead of throwing raw exceptions to the screens.

## Repository structure

```text
app/
  src/main/java/com/lismoica/
    camera/       CameraX preview and ML Kit label analysis
    lecture/      DIN/NPN extraction, number voting, voice preparation
    voix/         Text-to-Speech reader
    model/        Shared DIN/NPN types and text normalization
    data/remote/   Retrofit DTOs and Health Canada API client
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

- The main demo chain works: DIN entry → DPD lookup → recognized product → TTS → save medicine and reading.
- Full offline cache fallback is not finished. The DPD lookup needs internet access.
- NPN numbers are intercepted and shown as unsupported; the natural health product database is not integrated yet.
- The history screen is still a placeholder.
- Medication reminders, double-dose warnings, favorites, filters and barcode scanning are future improvements.
- The medication list card currently shows the brand name; the ingredient/strength subtitle still needs polishing.
- Timeout handling is covered by JVM unit tests; it has not been reproduced on a physical device during the smoke pass.

## Privacy and public data

- The DPD data comes from the public Health Canada Drug Product Database.
- No private patient information is stored by the app.
- Demo DINs are public product numbers used for classroom testing.
