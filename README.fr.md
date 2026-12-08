# Lis-moi ça — Lecteur vocal d'étiquettes de médicaments

[English](README.md) · [Français](README.fr.md) · [中文](README.zh-CN.md)

**Lis-moi ça** est une application Android qui aide les aînés et leurs aidants à lire les étiquettes de médicaments. Elle lit l'étiquette avec la caméra, extrait le numéro DIN/NPN, interroge l'API de la Base de données sur les produits pharmaceutiques (DPD) de Santé Canada, annonce le nom du produit, les ingrédients et la dose, puis enregistre le médicament et la lecture dans la base locale Room.

**Équipe :** Doris Isabelle Easton · Xuefeng Hu

## Ce que fait l'application

1. L'aperçu caméra observe l'étiquette du médicament.
2. ML Kit lit le texte de l'étiquette.
3. L'application extrait les candidats DIN/NPN à huit chiffres et garde le numéro qui revient le plus souvent.
4. Si la caméra n'arrive pas à lire l'étiquette, l'utilisateur peut taper le numéro à la main.
5. Le Repository interroge l'API DPD de Santé Canada pour obtenir la marque, le fabricant, les ingrédients actifs et les doses.
6. L'écran de confirmation lit le résultat reconnu à voix haute.
7. L'utilisateur peut enregistrer le médicament et la lecture dans la base Room locale.

## Public cible

- Aînés malvoyants ou ayant des difficultés de lecture.
- Familles et aidants qui aident à gérer la médication.
- Projet de démonstration de cours montrant une architecture Android Compose + MVVM avec une couche données claire.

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
6. Ouvrir **Mes médicaments** pour voir les médicaments enregistrés.

### Numéros de test

| DIN / NPN | Résultat attendu |
|---|---|
| `02354950` | Dexilant / Dexlansoprazole 30 mg |
| `00001783` | Xylocaine avec chlorhydrate de lidocaïne et épinéphrine |
| `00321772` | Numéro inconnu : aucun produit trouvé dans la base DPD |
| `80000000` | Numéro de type NPN : les produits naturels ne sont pas encore pris en charge |

`80000000` est un numéro synthétique utilisé pour déclencher la branche NPN. Ce n'est pas un vrai numéro de produit de santé naturel.

## Prérequis

- Android Studio avec une configuration Kotlin/Compose récente.
- JDK 11.
- Plateforme Android SDK 37.
- Version Android minimale : Android 8.0 (API 26).
- Émulateur Android ou appareil physique Android 8.0+.
- Permission caméra pour lire l'étiquette.
- Accès Internet pour la recherche DPD de Santé Canada.

## Comment lancer l'application

1. Cloner le dépôt :

   ```bash
   git clone https://github.com/NexPathArchitect/lis-moi-ca-android.git
   ```

2. Ouvrir le dossier du projet dans Android Studio.
3. Laisser la synchronisation Gradle se terminer.
4. Démarrer un émulateur ou connecter un appareil physique.
5. Lancer la configuration `app`.

Sur un appareil physique, autoriser la permission caméra quand l'application la demande.

## Comment tester

### Tests unitaires

```bash
./gradlew testDebugUnitTest
```

Sur Windows :

```powershell
.\gradlew.bat testDebugUnitTest
```

### Compiler l'APK debug

```bash
./gradlew assembleDebug
```

L'APK debug se trouve dans `app/build/outputs/apk/debug/`.

### APK de tests instrumentés

```bash
./gradlew assembleDebugAndroidTest
```

## Technologies

- Kotlin 2.2.10
- Jetpack Compose et Material 3
- Navigation Compose
- CameraX
- Reconnaissance de texte ML Kit
- Synthèse vocale Text-to-Speech
- Retrofit et OkHttp
- kotlinx.serialization
- Room
- Flow / StateFlow
- API DPD de Santé Canada

## Architecture

```text
UI (écrans Compose)
  → ViewModel
  → Repository
  → Remote : Retrofit + API DPD de Santé Canada
  → Local : base Room
```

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

- Le parcours principal de démonstration fonctionne : saisie DIN → recherche DPD → produit reconnu → voix → enregistrement du médicament et de la lecture.
- Le repli complet hors ligne n'est pas terminé. La recherche DPD nécessite Internet.
- Les numéros NPN sont interceptés et affichés comme non pris en charge ; la base des produits de santé naturels n'est pas encore intégrée.
- L'écran Historique est encore un écran temporaire.
- Les rappels de prise, les avertissements de double dose, les favoris, les filtres et la lecture de code-barres sont des améliorations futures.
- La liste des médicaments affiche actuellement la marque ; le sous-titre avec ingrédients/dose reste à polir.
- La gestion des délais dépassés est couverte par les tests unitaires JVM ; elle n'a pas été reproduite sur appareil réel pendant la session de fumée.

## Confidentialité et données publiques

- Les données DPD proviennent de la Base de données publique sur les produits pharmaceutiques de Santé Canada.
- L'application n'enregistre aucune information privée de patient.
- Les DIN de démonstration sont des numéros de produits publics utilisés pour les tests de cours.
