<div align="center">

# Lis-moi ça

**Un lecteur vocal d'étiquettes de médicaments sur Android.**
Pointez la caméra vers l'étiquette, écoutez le nom du produit, les ingrédients et la dose, et gardez une trace locale de ce qui a été lu.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?logo=sqlite&logoColor=white)
![Retrofit](https://img.shields.io/badge/Retrofit-2.12-295000?logo=square&logoColor=white)
![ML Kit](https://img.shields.io/badge/ML%20Kit-OCR-4285F4)

[English](README.md) · [Français](README.fr.md) · [中文](README.zh-CN.md)

</div>

---

## Le problème

Les étiquettes de médicaments sont petites, denses et souvent enroulées autour d'un pot rond : nom de marque, ingrédients actifs, doses et mises en garde se trouvent sur des faces différentes, et les aînés ou les personnes malvoyantes ont du mal à les lire. Les aidants ne sont pas toujours présents pour interpréter l'étiquette.

## La solution

Lis-moi ça lit l'étiquette avec la caméra, identifie le produit via la base DPD de Santé Canada, annonce le résultat à voix haute et enregistre localement le médicament et la lecture.

| | Fonctionnalité | Détail |
|---|---|---|
| 📷 | **Lecture de l'étiquette par caméra** | Aperçu CameraX + reconnaissance de texte ML Kit ; lampe automatique dans le noir, guidage vocal tout au long du parcours. |
| 🔢 | **Vote du numéro** | Extrait les candidats DIN/NPN à 8 chiffres ; garde le numéro lu identiquement sur 3 images. |
| ⌨️ | **Saisie manuelle** | Si la caméra n'arrive pas à lire l'étiquette, taper le numéro à 8 chiffres à la main. |
| 💊 | **Recherche DPD** | Le Repository interroge l'API DPD de Santé Canada pour la marque, le fabricant, les ingrédients actifs et les doses. |
| 🔊 | **Lecture vocale** | Synthèse vocale (fr-CA) du nom du produit, des ingrédients et de la dose. |
| 🗂️ | **Médicaments enregistrés** | Médicaments et lectures enregistrés dans Room ; le même produit n'est pas dupliqué. |
| 🕘 | **Historique des lectures** | Liste des lectures enregistrées, la plus récente en premier ; toucher une carte pour la réentendre. |
| ♿ | **Accessible** | Gros caractères Material 3, étiquettes françaises lisibles par TalkBack ; le guidage vocal se coupe si TalkBack est actif. |

## Aperçu

| Accueil | Saisie manuelle | Résultat de lecture |
|---|---|---|
| ![Accueil](docs/screenshots/home.png) | ![Saisie manuelle](docs/screenshots/manual-entry.png) | ![Résultat de lecture](docs/screenshots/result-reading.png) |

| Médicaments enregistrés | Historique des lectures |
|---|---|
| ![Médicaments enregistrés](docs/screenshots/medicaments.png) | ![Historique des lectures](docs/screenshots/historique.png) |

## Public cible

- Aînés malvoyants ou ayant des difficultés de lecture.
- Familles et aidants qui aident à gérer la médication.
- Projet de démonstration de cours montrant une application Android Compose/MVVM avec une couche données claire.

## Parcours de démonstration

```text
Caméra / saisie manuelle du DIN
→ Recherche dans l'API DPD de Santé Canada
→ Produit, ingrédients et dose retournés
→ Synthèse vocale lit le résultat
→ Enregistrement du médicament et de la lecture dans Room
```

### Parcours rapide dans l'application

1. Ouvrir l'application et choisir **Lire**.
2. Autoriser la permission caméra quand l'application la demande.
3. Pointer la caméra vers l'étiquette du médicament, ou choisir **Taper le numéro** et saisir le DIN à la main.
4. Sur l'écran de confirmation, vérifier le nom du produit, les ingrédients et la dose.
5. Choisir **Oui, l'enregistrer** pour enregistrer le médicament et la lecture.
6. Ouvrir **Mes médicaments** pour voir les médicaments enregistrés, ou **Historique** pour réécouter une lecture.

### Numéros de test

| DIN / NPN | Résultat attendu |
|---|---|
| `02354950` | Dexilant / Dexlansoprazole 30 mg |
| `00001783` | Xylocaine avec chlorhydrate de lidocaïne et épinéphrine |
| `00321772` | Numéro inconnu : aucun produit trouvé dans la base DPD |
| `80000000` | Numéro de type NPN : les produits naturels ne sont pas encore pris en charge |

`80000000` est un numéro synthétique utilisé pour déclencher la branche NPN. Ce n'est pas un vrai numéro de produit de santé naturel.

## Technologies

Versions issues de `gradle/libs.versions.toml` et `app/build.gradle.kts`.

| Composant | Version | Rôle |
|---|---|---|
| **Build & langage** | | |
| AGP | 9.4.1 | Plugin de compilation Android |
| Kotlin | 2.2.10 | Langage de l'application ; coroutines pour l'asynchrone |
| KSP | 2.2.10-2.0.2 | Traitement des annotations Room |
| JDK | 11 | Compatibilité source/target Java 11 |
| **UI & navigation** | | |
| Compose BOM · Material 3 | 2026.02.01 | UI déclarative ; Material 3 aligné par le BOM |
| Navigation Compose | 2.10.2 | Navigation entre les écrans |
| Lifecycle | 2.11.0 | runtime / viewmodel / runtime-compose / viewmodel-compose |
| Activity Compose | 1.13.0 | Intégration `ComponentActivity` à Compose |
| core-ktx | 1.19.1 | Extensions Android KTX |
| **Caméra & OCR** | | |
| CameraX | 1.7.0 | Aperçu camera2 / lifecycle / view et analyse d'images |
| Reconnaissance de texte ML Kit | 16.0.1 | Reconnaissance du texte sur l'étiquette |
| **Réseau / sérialisation / local** | | |
| Retrofit | 2.12.0 | Client HTTP pour l'API DPD |
| retrofit2-kotlinx-serialization-converter | 1.0.0 | Retrofit ↔ kotlinx.serialization |
| OkHttp | 4.12.0 | Client sous-jacent, délais de requête |
| kotlinx-serialization-json | 1.11.0 | Désérialisation JSON |
| Room | 2.8.5 | runtime / ktx / compiler |
| **Tests** | | |
| JUnit | 4.13.2 | Tests unitaires JVM |
| androidx.test.ext junit | 1.3.0 | Tests instrumentés |
| Espresso | 3.7.0 | Tests UI |
| kotlinx-coroutines-test | 1.9.0 | Dispatchers de test des coroutines |

Configuration : `applicationId = com.lismoica`, `versionName 1.0`, `minSdk 26`, `targetSdk` / `compileSdk 37`.

Autres éléments intégrés (aucune dépendance externe) : `TextToSpeech` Android pour la lecture vocale, Flow / StateFlow Kotlin pour l'état réactif, et l'API publique DPD de Santé Canada comme source de données.

## Démarrer

### Prérequis

- Android Studio avec une configuration Kotlin/Compose récente.
- JDK 11.
- Plateforme Android SDK 37.
- Version Android minimale : Android 8.0 (API 26).
- Émulateur Android ou appareil physique Android 8.0+.
- Permission caméra pour lire l'étiquette.
- Accès Internet pour la recherche DPD de Santé Canada.

### Comment lancer l'application

1. Cloner le dépôt :

   ```bash
   git clone https://github.com/NexPathArchitect/lis-moi-ca-android.git
   ```

2. Ouvrir le dossier du projet dans Android Studio.
3. Laisser la synchronisation Gradle se terminer.
4. Démarrer un émulateur ou connecter un appareil physique.
5. Lancer la configuration `app`.

Sur un appareil physique, autoriser la permission caméra quand l'application la demande.

### Données et déploiement

- L'application stocke ses données dans une base SQLite Room locale (`lismoica.db`) sur l'appareil ; il n'y a pas de serveur de base de données externe, et aucun compte ni mot de passe n'est requis pour l'utiliser.
- Au premier démarrage, la base est créée avec quatre catégories par défaut : Médicament, Courrier, Menu, Autre.
- La recherche DPD de Santé Canada utilise l'API publique et ne nécessite aucune clé API ; le seul accès réseau requis est cette requête DPD.
- La compilation release active l'optimisation pour les packages `androidx.**`, `kotlin.**` et `kotlinx.**`.

### Comment tester

**Tests unitaires**

```bash
./gradlew testDebugUnitTest
```

Sur Windows :

```powershell
.\gradlew.bat testDebugUnitTest
```

**Compiler l'APK debug**

```bash
./gradlew assembleDebug
```

L'APK debug se trouve dans `app/build/outputs/apk/debug/`.

**APK de tests instrumentés**

```bash
./gradlew assembleDebugAndroidTest
```

### Dépannage

- **Échec de la synchronisation Gradle ou dépendances introuvables** : vérifier le JDK 11, la plateforme SDK Android 37 et la connexion Internet pour le téléchargement des dépendances, puis laisser la synchronisation se terminer.
- **Les tests unitaires ne se lancent pas** : sous Windows utiliser `.\gradlew.bat testDebugUnitTest`. Dans les tests unitaires, les couches Room et API sont remplacées par des simulacres en mémoire ; aucun appareil physique n'est requis.
- **« Aucun produit trouvé »** : le DIN est valide en format mais la base DPD ne renvoie aucun résultat ; vérifier le numéro sur l'étiquette.
- **Hors ligne, sans cache** : l'appareil n'a pas de réseau et aucune référence sauvegardée pour ce produit ; se reconnecter à Internet et réessayer.
- **Délai dépassé ou erreur réseau** : la requête DPD a dépassé le délai (10 s) ou renvoyé une erreur HTTP ; vérifier la connexion et choisir **Réessayer**.
- **Caméra qui ne s'ouvre pas ou permission refusée** : vérifier la permission caméra dans les réglages système. Si la permission a été refusée deux fois, Android n'affiche plus la fenêtre ; ouvrir les réglages depuis le bouton de l'application.

## Architecture

```text
UI (écrans Compose)
  → ViewModel
  → Repository
  → Remote : Retrofit + API DPD de Santé Canada
  → Local : base Room
```

Les dépendances vont dans un seul sens : l'UI appelle le ViewModel, le ViewModel appelle le Repository, qui appelle la couche Remote (Retrofit) ou Local (Room). Les couches inférieures ne rappellent pas l'UI ni le ViewModel.

Le Repository simplifie l'UI : il traduit les erreurs réseau et Room en états clairs pour l'écran, au lieu de laisser des exceptions brutes remonter vers les écrans.

## Structure du dépôt

```text
app/
  src/main/java/com/lismoica/
    camera/       Aperçu CameraX et analyse ML Kit de l'étiquette
    lecture/      Extraction DIN/NPN, vote du numéro, préparation voix
    voix/         Lecteur Text-to-Speech
    model/        Types communs DIN/NPN et normalisation du texte
    data/remote/  DTO Retrofit et client API Santé Canada
    data/local/   Entités Room, DAO et base de données
    data/repository/ Repository, mapping DPD et concordance des étiquettes
    ui/           Écrans Compose, navigation et thème
docs/
  Proposition, notes de faisabilité, plan de travail, diagrammes UML, maquettes et rapports de test
```

## Documentation

| Fichier | Description |
|---|---|
| [`docs/proposition-lis-moi-ca.md`](docs/proposition-lis-moi-ca.md) | Proposition de projet : objectif, public cible et technologies. |
| [`docs/resume-faisabilite-lis-moi-ca.md`](docs/resume-faisabilite-lis-moi-ca.md) | Résumé de faisabilité : verdict, périmètre v1, risques et plan de six semaines. |
| [`docs/plan-travail-s1-s3-lis-moi-ca.md`](docs/plan-travail-s1-s3-lis-moi-ca.md) | Plan de travail : répartition des rôles, contrat entre couches, règles GitHub, stratégie de tests et calendrier. |
| [`docs/contrat.md`](docs/contrat.md) | Contrat de nommage, packages, écrans et couche données. |
| [`docs/uml/architecture.md`](docs/uml/architecture.md) | Vue d'ensemble de l'architecture en couches/MVVM. |
| [`docs/uml/er-diagram.md`](docs/uml/er-diagram.md) | Tables Room, contraintes de suppression et index. |
| [`docs/uml/classes-xuefeng.md`](docs/uml/classes-xuefeng.md) | Diagramme de classes : couche données et écran Mes médicaments. |
| [`docs/uml/classes-isabelle.md`](docs/uml/classes-isabelle.md) | Diagramme de classes : écrans, caméra, lecture et voix. |
| [`docs/maquettes/wireframes.md`](docs/maquettes/wireframes.md) | Maquettes fil de fer des cinq écrans. |
| [`docs/rapport-faisabilite-lis-moi-ca.md`](docs/rapport-faisabilite-lis-moi-ca.md) | Rapport de faisabilité : ML Kit, API DPD, confidentialité, synthèse vocale, défis et solutions. |
| [`docs/rapport-test-preliminaire-lis-moi-ca.md`](docs/rapport-test-preliminaire-lis-moi-ca.md) | Rapport de test préliminaire : lectures d'étiquettes, requêtes API, contraintes de conception et mesures prévues. |

## État actuel et limites connues

- Le parcours principal de démonstration fonctionne : saisie DIN → recherche DPD → produit reconnu → voix → enregistrement du médicament et de la lecture. Le bouton « Pris » enregistre une prise ; l'application avertit si le même médicament a déjà été pris plus tôt dans la même période (matin / soir).
- L'écran Historique liste les lectures enregistrées et les réécoute au toucher.
- Le repli complet hors ligne n'est pas terminé. La recherche DPD nécessite Internet.
- Les numéros NPN sont interceptés et affichés comme non pris en charge ; la base des produits de santé naturels n'est pas encore intégrée.
- La liste des médicaments affiche actuellement la marque ; le sous-titre avec ingrédients/dose reste à polir.
- La gestion des délais dépassés est couverte par les tests unitaires JVM ; elle n'a pas été reproduite sur appareil réel pendant la session de fumée.

## Évolutions possibles

- Rappels de prise programmés.
- Favoris, filtres et lecture de code-barres.
- Intégration de la base des produits de santé naturels (NPN).
- Repli complet hors ligne.
- Sous-titre ingrédients/dose amélioré dans la liste des médicaments.

## Confidentialité et données publiques

- Les données DPD proviennent de la Base de données publique sur les produits pharmaceutiques de Santé Canada.
- L'application n'enregistre aucune information privée de patient.
- Les DIN de démonstration sont des numéros de produits publics utilisés pour les tests de cours.

## Équipe

Projet final du cours **420-DA4 — Programmation d'applications mobiles** (Collège LaSalle), décembre 2026.

**Équipe :** Isabelle — @IsadoraEaston · Xuefeng — @NexPathArchitect

<https://github.com/NexPathArchitect/lis-moi-ca-android>
