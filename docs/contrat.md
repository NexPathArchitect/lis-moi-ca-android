# Lis-moi ça — Contrat et noms du projet

**Version 1.7 — entité `Prise`, bouton « Pris » et alerte de double dose ; réponses d'Isabelle reprises pour la méthode, l'emplacement de l'appel et le texte vocal, en attente d'approbation finale, révisé le 16 déc.** · Isabelle Easton · Xuefeng Hu
**Référence :** section 3 du [plan de travail S1-S3](plan-travail-s1-s3-lis-moi-ca.md)

Toute modification de ce document passe par une pull request **approuvée par les deux**.
**En cas de différence avec le plan, ce contrat fait foi** pour les noms, les types et les contraintes.

**Périmètre :** DIN → API Santé Canada → résultat identifié → voix → enregistrement d'un médicament, d'une lecture et d'une prise. Le code-barres, les NPN complets, les favoris, les filtres, la table `Rappel` et les rappels WorkManager programmés sont des améliorations futures.

---

## 1. Règles de nommage

| Élément | Règle | Exemple |
|---|---|---|
| Dossiers techniques | Anglais, minuscules | `data/`, `ui/`, `model/`, `camera/` |
| Dossiers de fonctionnalité | Français, minuscules, sans accent | `lecture/`, `voix/`, `accueil/`, `medicaments/` |
| Classes, entités, écrans | Français, `PascalCase`, sans accent | `Medicament`, `LireEcran` |
| Suffixes Android | Anglais | `Dao`, `ViewModel`, `Repository`, `Database` |
| Fonctions et variables | Français, `camelCase`, sans accent | `extraireNumeros()`, `nomAffiche` |
| Constantes | `MAJUSCULES_AVEC_SOULIGNES` | `DELAI_RESEAU_SECONDES` |
| Écrans Compose | Nom + `Ecran` | `HistoriqueEcran` |
| Tests | Classe testée + `Test` | `ExtraireNumerosTest` |
| Branches Git | `feature/…` pour le code, `docs/…` pour la documentation, `fix/…` pour une correction | `feature/camera-ocr` |
| Commits | Français, infinitif | « Ajouter l'entité Medicament » |

**Pas d'accents dans le code** (`Medicament`, pas `Médicament`). Les accents vont seulement dans les textes affichés ou lus à voix haute.

---

## 2. Packages

Racine : **`com.lismoica`**

| Package | Propriétaire | Contenu |
|---|---|---|
| `ui.navigation` | Isabelle | `Routes`, `NavGraph` |
| `ui.theme` | Isabelle | Thème accessible |
| `ui.composants` | Isabelle | Composants communs |
| `ui.accueil` | Isabelle | Écran Accueil |
| `ui.lire` | Isabelle | Écrans Lire, Saisie et Confirmation ; `LireViewModel` |
| `ui.historique` | Isabelle | Écran Historique |
| `ui.medicaments` | Xuefeng | Écran Mes médicaments |
| `camera` | Isabelle | CameraX, analyse ML Kit, luminosité (lampe automatique) |
| `lecture` | Isabelle | Extraction des numéros, vote, saisie manuelle, préparation pour la voix |
| `voix` | Isabelle | TextToSpeech, guidage vocal |
| `model` | **Les deux** | Types communs, `normaliser()` |
| `data.local` | Xuefeng | Entités Room, DAO, base de données |
| `data.remote` | Xuefeng | Retrofit, DTO de l'API |
| `data.repository` | Xuefeng | Repository |
| *(racine)* | Xuefeng | `AppContainer`, `LisMoiApplication` |
| *(racine)* | Isabelle | `MainActivity` |

---

## 3. Écrans, routes et ViewModels

| Écran (Composable) | Route | ViewModel | Propriétaire |
|---|---|---|---|
| `AccueilEcran` | `"accueil"` | `AccueilViewModel` | Isabelle |
| `LireEcran` | `"lire"` | `LireViewModel` | Isabelle |
| `ConfirmationEcran` | `"confirmation"` | `LireViewModel` (partagé avec Lire) | Isabelle |
| `SaisieEcran` | `"saisie"` | `LireViewModel` (partagé avec Lire) | Isabelle |
| `HistoriqueEcran` | `"historique"` | `HistoriqueViewModel` | Isabelle |
| `MesMedicamentsEcran` | `"medicaments"` | `MesMedicamentsViewModel` | Xuefeng |

Les routes sont des constantes dans l'objet `Routes` : `Routes.ACCUEIL`, `Routes.LIRE`, `Routes.SAISIE`, `Routes.CONFIRMATION`, `Routes.HISTORIQUE`, `Routes.MEDICAMENTS`.

`LireViewModel` est créé dans `NavGraph`, à la portée de l'activité, pour être partagé par Lire, Saisie et Confirmation.

### Composants communs (`ui.composants`, Isabelle)

| Composant | Rôle |
|---|---|
| `GrosBouton` | Bouton pleine largeur, gros texte, icône |
| `CarteLecture` | Une lecture de l'historique |
| `CarteMedicament` | Un médicament (utilisé par Mes médicaments) ; reçoit `nom: String` et `posologie: String`, pas l'entité `Medicament` |
| `ListeAccessible` | Liste compatible TalkBack |
| `MessageVide` | Message quand une liste est vide |

---

## 4. Package `model` (commun)

```kotlin
package com.lismoica.model

enum class TypeNumero { DIN, NPN }

data class NumeroTrouve(
    val numero: String,          // 8 chiffres
    val type: TypeNumero
)

fun normaliser(texte: String): String
```

---

## 5. Données distantes (`data.remote`, Xuefeng)

```kotlin
@Serializable
data class ProduitDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("drug_identification_number") val din: String,
    @SerialName("brand_name") val nomMarque: String,
    @SerialName("company_name") val fabricant: String
)
// number_of_ais n'est pas repris : aucune fonction ne l'utilise.
// Les champs de l'API non déclarés sont ignorés grâce à Json { ignoreUnknownKeys = true }.

@Serializable
data class IngredientDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("ingredient_name") val nom: String,
    @SerialName("strength") val concentration: String,
    @SerialName("strength_unit") val unite: String
)

interface SanteCanadaApi {
    @GET("drug/drugproduct/")
    suspend fun chercherParDin(
        @Query("din") din: String,
        @Query("lang") lang: String = "fr",
        @Query("type") type: String = "json"
    ): List<ProduitDpd>

    @GET("drug/activeingredient/")
    suspend fun ingredients(
        @Query("id") drugCode: Int,
        @Query("lang") lang: String = "fr",
        @Query("type") type: String = "json"
    ): List<IngredientDpd>
}

val json = Json { ignoreUnknownKeys = true }
```

| Nom | Valeur |
|---|---|
| `URL_BASE` | `https://health-products.canada.ca/api/` |
| `DELAI_RESEAU_SECONDES` | `10` |

---

## 6. Base de données (`data.local`, Xuefeng)

**Base :** `AppDatabase` · fichier `lismoica.db` · **version 2** (`Migration(1, 2)` crée la table `Prise` sans perdre les données existantes).

Les dates sont des `Long` (millisecondes depuis 1970, `System.currentTimeMillis()`). Un `?` signifie que le champ peut être `null`.

### `Categorie`

| Champ | Type | Contrainte |
|---|---|---|
| `id` | `Long` | Clé primaire, auto-générée |
| `nom` | `String` | Unique |

### `ProduitReference` (cache de Santé Canada)

| Champ | Type | Contrainte |
|---|---|---|
| `id` | `Long` | Clé primaire, auto-générée |
| `numero` | `String` | 8 chiffres (DIN ou NPN) ; **index unique composé avec `type`** |
| `type` | `TypeNumero` | Enregistré en texte (`"DIN"`, `"NPN"`) par un `TypeConverter` ; **index unique composé avec `numero`** |

Index unique composé `(type, numero)` : `@Entity(indices = [Index(value = ["type", "numero"], unique = true)])`. Un DIN et un NPN qui auraient les mêmes 8 chiffres restent deux produits distincts. La recherche dans le cache se fait donc toujours avec le type et le numéro (`NumeroTrouve`).
| `nomOfficiel` | `String` | |
| `fabricant` | `String` | |
| `drugCode` | `Int?` | `null` pour un NPN |
| `dateMaj` | `Long` | |

### `IngredientReference`

| Champ | Type | Contrainte |
|---|---|---|
| `id` | `Long` | Clé primaire, auto-générée |
| `produitId` | `Long` | Clé étrangère → `ProduitReference.id`, **CASCADE** ; index |
| `nom` | `String` | |
| `concentrationTexte` | `String` | Texte brut de l'API, toujours conservé |
| `concentration` | `Double?` | `null` si la conversion échoue |
| `unite` | `String` | Normalisée : `"mg"`, `"UI"`, `"mcg"`… |

### `Medicament` (médicament personnel)

| Champ | Type | Contrainte |
|---|---|---|
| `id` | `Long` | Clé primaire, auto-générée |
| `produitId` | `Long` | Clé étrangère → `ProduitReference.id`, **RESTRICT** ; index |
| `nomAffiche` | `String` | Ex. « Dexilant 30 mg » |
| `posologie` | `String` | Confirmée par l'utilisateur |
| `codeBarres` | `String?` | **Amélioration future** ; champ conservé pour l'index unique, mais ni l'UI ni le repository de démo ne l'utilisent |
| `dateAjout` | `Long` | |
| `actif` | `Boolean` | Par défaut `true` |

### `Lecture` (historique)

| Champ | Type | Contrainte |
|---|---|---|
| `id` | `Long` | Clé primaire, auto-générée |
| `date` | `Long` | |
| `texteLu` | `String` | Texte brut de l'OCR |
| `texteVoix` | `String` | Texte préparé pour la voix |
| `langue` | `String` | `"fr"` ou `"en"` |
| `categorieId` | `Long` | Clé étrangère → `Categorie.id`, **RESTRICT** ; index |
| `medicamentId` | `Long?` | Clé étrangère → `Medicament.id`, **SET_NULL** ; index |
| `favori` | `Boolean` | **Amélioration future** ; absent de l'UI et du repository de démo |

### `Prise` (prise de médicament)

| Champ | Type | Contrainte |
|---|---|---|
| `id` | `Long` | Clé primaire, auto-générée |
| `medicamentId` | `Long` | Clé étrangère → `Medicament.id`, **CASCADE** ; index |
| `date` | `Long` | Date et heure de la prise (`System.currentTimeMillis()`) |

> `Prise` enregistre une prise de médicament ; `Lecture` reste l'historique vocal de lecture. Les deux coexistent, l'un ne remplace pas l'autre.

### Résumé des contraintes

| Relation | À la suppression du parent |
|---|---|
| `ProduitReference` → `IngredientReference` | **CASCADE** : les ingrédients sont supprimés |
| `ProduitReference` → `Medicament` | **RESTRICT** : refusée si un médicament personnel l'utilise |
| `Categorie` → `Lecture` | **RESTRICT** : refusée si des lectures l'utilisent |
| `Medicament` → `Lecture` | **SET_NULL** : la lecture reste dans l'historique |
| `Medicament` → `Prise` | **CASCADE** : la prise est supprimée avec le médicament |

Index uniques : `ProduitReference(type, numero)` (composé), `Categorie.nom` ; `Medicament.codeBarres` est réservé à l'amélioration future du code-barres.

| DAO | Entité |
|---|---|
| `CategorieDao` | `Categorie` |
| `ProduitReferenceDao` | `ProduitReference`, `IngredientReference` |
| `MedicamentDao` | `Medicament` |
| `LectureDao` | `Lecture` |
| `PriseDao` | `Prise` |

**Catégories par défaut :** `Médicament`, `Courrier`, `Menu`, `Autre`.

---

## 7. Repository (`data.repository`, Xuefeng)

**Classe :** `LisMoiRepository`

```kotlin
// Périmètre de la démo du 9 déc.
suspend fun identifier(numero: NumeroTrouve, texteLu: String): ResultatIdentification
fun medicaments(): Flow<List<Medicament>>
suspend fun enregistrerMedicament(medicament: Medicament): Long
fun lectures(): Flow<List<Lecture>>
suspend fun ajouterLecture(lecture: Lecture): Long

// Prise : enregistrement d'une prise + alerte de double dose
suspend fun enregistrerPrise(identifie: MedicamentIdentifie, date: Long): Long
suspend fun dernierePrise(identifie: MedicamentIdentifie, depuis: Long): Prise?

// Améliorations futures : code-barres, favoris et filtres
suspend fun medicamentParCodeBarres(code: String): Medicament?
suspend fun associerCodeBarres(medicamentId: Long, code: String)
fun lecturesFavorites(): Flow<List<Lecture>>
fun lecturesParCategorie(categorieId: Long): Flow<List<Lecture>>
suspend fun basculerFavori(lectureId: Long)
fun categories(): Flow<List<Categorie>>
```

### Prise et alerte de double dose

- `enregistrerPrise(identifie, date)` : réutilise la même logique de déduplication / création de médicament que `enregistrerResultatIdentifie()` (méthode privée partagée, pas de copie en double), puis insère une `Prise`.
- `dernierePrise(identifie, depuis)` : **requête seule, sans créer de médicament** ; renvoie `null` si aucun médicament existant ne correspond. La requête cherche dans l'intervalle `date >= depuis` ; le Repository ne connaît pas la période matin/soir.
- `depuis` (horodatage de début de période) est calculé côté UI/ViewModel et passé au Repository.
- `Prise` et `Lecture` coexistent : la prise est un enregistrement de prise, la lecture reste l'historique vocal.

### Résultat d'identification

```kotlin
data class MedicamentIdentifie(
    val produit: ProduitReference,
    val ingredients: List<IngredientReference>,
    val depuisCache: Boolean
)

sealed class ResultatIdentification {
    data class Identifie(val medicament: MedicamentIdentifie)
    data object NumeroInconnu
    data class NonConcordant(val produit: ProduitReference)
    data object HorsLigneSansCache
    data class ErreurReseau(val message: String)
    data object ProduitNaturelNonPrisEnCharge
}
```

### Numéro saisi à la main

L'écran Saisie permet de taper le numéro quand la caméra n'arrive pas à le lire. `LireViewModel` appelle alors `identifier(numero, texteLu = "")` : sans texte lu, la concordance (nom, ingrédient, concentration) ne peut pas être vérifiée.

**Règle : si `texteLu` est vide, `identifier()` ne vérifie pas la concordance.** Il renvoie `Identifie` si le produit existe, `NumeroInconnu` sinon. L'utilisateur confirme ensuite le produit à l'écran.

### Règle de cache

Le repository vérifie d'abord le cache Room :

- Cache présent et `dateMaj` de moins de **30 jours** : résultat renvoyé avec `depuisCache = true`.
- Cache présent mais plus ancien que 30 jours : on tente l'API ; si l'appel réussit, on met à jour le cache ; en cas d'échec réseau, on retombe sur l'ancien cache s'il existe.
- Aucun cache : on appelle l'API ; hors ligne ou produit jamais vu, on renvoie `HorsLigneSansCache`.

---

## 8. Lecture, caméra et voix (Isabelle)

| Package | Nom | Rôle |
|---|---|---|
| `lecture` | `fun extraireNumeros(texte: String): List<NumeroTrouve>` | DIN/NPN à 8 caractères après corrections ; sans étiquette « DIN »/« NPN », le numéro doit commencer par 0 (DIN) ou 8 (NPN), ce qui écarte les dates (`20270310`) |
| `lecture` | `object CorrectionsOcr` | Table O→0, Q→0, I/l/i/\|/T→1, S→5, B→8, Z→2 |
| `lecture` | `class VoteurNumeros` | Vote sur plusieurs images : `ajouter(numeros)` à chaque image, `numeroConfirme(): NumeroTrouve?` dès qu'un numéro est lu **identique sur 3 images**, `reinitialiser()` |
| `lecture` | `fun numeroSaisi(texte: String): NumeroTrouve?` | Valide un numéro tapé à la main (8 chiffres, espaces et tirets ignorés) |
| `lecture` | `fun preparerPourVoix(texte: String, langue: String): String` | Nombres en lettres, unités (« unités internationales »), sigles épelés (« D. I. N. »), DIN chiffre par chiffre, mots en majuscules en minuscules |
| `lecture` | `fun nombreEnLettres(n: Long): String` | Nombre en lettres, en français (0 à 999 999 999) |
| `camera` | `class AnalyseurEtiquette` | Pour chaque image : mesure la luminosité, puis lit le texte avec ML Kit ; transmet le texte et la luminosité au `LireViewModel`. Le code-barres est une amélioration future |
| `camera` | `fun luminositeMoyenne(plan: ByteBuffer): Double` | Luminosité moyenne (0 à 255) du plan Y de l'image |
| `camera` | `class DetecteurObscurite` | Moyenne glissante des 10 dernières images ; lampe si la moyenne est sous **80** (mesuré : pièce sombre ≈ 60, pièce éclairée ≈ 100) |
| `voix` | `class LecteurVocal` | TextToSpeech : français canadien (repli : français), vitesse 0,85, lecture à la suite (`aLaSuite`) |
| `voix` | `fun rememberLecteurVocal()`, `fun talkBackActif(context)` | Un lecteur par écran, fermé en quittant l'écran ; guidage vocal coupé si TalkBack est actif |
| `ui.lire` | `class LireViewModel` | Reçoit le texte lu, vote, garde le texte lu ; gère la lampe ; `saisirNumero()`, `texteAPrononcer()`, `relire()` |

```kotlin
// ui.lire — état partagé par Lire, Saisie et Confirmation
data class EtatLecture(
    val numeroConfirme: NumeroTrouve? = null,
    val texteLu: String = "",            // fragments lus en tournant le pot (10 derniers) ; passé à identifier()
    val saisieManuelle: Boolean = false  // true : numéro tapé à la main, texteLu vide
)
```

Le vote est dans `LireViewModel`, et non dans `AnalyseurEtiquette` : l'analyseur ne fait que lire, et le ViewModel garde le numéro et le texte lu d'un écran à l'autre. `VoteurNumeros` reste une classe à part, testable sans téléphone.

### Bouton « Pris » et alerte de double dose (Isabelle, UI)

- **Méthode ViewModel :** `LireViewModel.marquerPris()` appelle `repository.enregistrerPrise(...)`.
- **Bouton indépendant :** le bouton « Pris » est séparé de « Oui, l'enregistrer ». `enregistrerPrise()` crée le médicament s'il n'existe pas encore, donc l'enregistrement de la prise ne dépend pas de la confirmation d'enregistrement du médicament.
- **Période :** côté UI/ViewModel, matin = début de journée (`00:00`), soir = midi (`12:00`) ; l'UI calcule `depuis` et le passe au Repository.
- **Emplacement de l'alerte :** juste après une identification réussie (`RésultatIdentification.Identifie`), **avant** que la voix lise le résultat ; l'alerte est dite en premier.
- **Texte vocal de l'alerte** : l'heure passe par `preparerPourVoix()` comme le reste du texte.
  - Matin : « Attention : vous avez déjà pris [nom] ce matin à 8 h 05. »
  - Après-midi (avant 18 h) : « … cet après-midi à 14 h 10. »
  - Soir (après 18 h) : « … ce soir à 19 h 30. »
  - **Information seulement, pas de conseil médical.**
- **Cas limite :** prise à `23 h` puis scan à `1 h` → nouveau matin, pas d'alerte.

---

## 9. Tests

| Classe de test | Propriétaire |
|---|---|
| `ExtraireNumerosTest` | Isabelle |
| `NormaliserTest` | Isabelle |
| `VoteurNumerosTest` | Isabelle |
| `PreparerPourVoixTest` | Isabelle |
| `NombreEnLettresTest` | Isabelle |
| `NumeroSaisiTest` | Isabelle |
| `LuminositeTest` | Isabelle |
| `DpdDtoTest` | Xuefeng |
| `ConcordanceTest` | Xuefeng |
| `LisMoiRepositoryTest` (avec `FauxDao` et `FausseApi`) : déduplication `enregistrerPrise`, `dernierePrise` par période, retour `null` | Xuefeng |
| `MedicamentDaoTest`, `LectureDaoTest`, `PriseDaoTest` (tests instrumentés) | Xuefeng |
| `PeriodePriseTest` : calcul de `depuis`, cas limite 23 h / 1 h | Isabelle |
| `MessagesPriseTest` : texte de l'alerte de double dose | Isabelle |

---

## 10. Branches prévues (S1–S3)

| Branche | Qui | Période |
|---|---|---|
| `docs/contrat`, `docs/maquettes-uml`, `docs/perimetre-demo` | Les deux / Xuefeng | Fusionnées |
| `feature/squelette-compose`, `feature/theme-composants` | Isabelle | Fusionnées (#6, #7) |
| `feature/retrofit-dpd` | Xuefeng | Fusionnée (#9) |
| `feature/model-commun` | Isabelle | Fusionnée (#10) |
| `feature/camera-ocr` | Isabelle | En revue (#11) : caméra, extraction, vote, confirmation, voix, saisie manuelle, lampe automatique, guidage vocal |
| `feature/room-medicaments` | Xuefeng | En revue (#12) : Room, `identifier()`, Repository, `AppContainer`, Mes médicaments |
| `feature/confirmation-identification` | Isabelle | Avant la démo du 9 déc. : Confirmation branchée sur `identifier()`, enregistrement |
| `feature/prise` | Xuefeng / Isabelle | En cours : table `Prise`, migration v2, `enregistrerPrise` / `dernierePrise` et tests (Xuefeng) ; bouton « Pris », période et alerte double dose (Isabelle) |
| `feature/cache-hors-ligne` | Xuefeng | Après la démo |
| `feature/historique` | Isabelle | Après la démo |
| `feature/photo-fixe` | Isabelle | Après la démo (la saisie manuelle est faite dans #11) |
| `feature/code-barres`, favoris et filtres | Xuefeng / Isabelle | Amélioration future |

## 11. Fichiers de documentation (`docs/`)

| Fichier | Contenu |
|---|---|
| `contrat.md` | Ce document |
| `plan-travail-s1-s3-lis-moi-ca.md` | Plan et répartition |
| `journal-defis.md` | Journal des défis, mis à jour chaque semaine |
| `maquettes/` | Maquettes `.drawio` + `.png`, avec aperçu Markdown |
| `uml/` | Diagramme entité-relation et diagrammes de classes UML (`.drawio` + `.png`, avec aperçu Markdown) |
| `tests/compatibilite.md` | Matrice Samsung / Pixel |
