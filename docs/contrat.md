# Lis-moi ça — Contrat et noms du projet

**Version 1.4 — périmètre démo du 9 déc., révisé le 2 déc.** · Isabelle Easton · Xuefeng Hu
**Référence :** section 3 du [plan de travail S1-S3](plan-travail-s1-s3-lis-moi-ca.md)

Toute modification de ce document passe par une pull request **approuvée par les deux**.
**En cas de différence avec le plan, ce contrat fait foi** pour les noms, les types et les contraintes.

**Périmètre de la démo du 9 déc. :** DIN → API Santé Canada → résultat identifié → voix → enregistrement d'un médicament et d'une lecture. Le code-barres, les NPN complets, les favoris, les filtres et les rappels/prises sont des améliorations futures.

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
| `ui.lire` | Isabelle | Écrans Lire et Confirmation |
| `ui.historique` | Isabelle | Écran Historique |
| `ui.medicaments` | Xuefeng | Écran Mes médicaments |
| `camera` | Isabelle | CameraX, analyse ML Kit |
| `lecture` | Isabelle | Extraction des numéros, préparation pour la voix |
| `voix` | Isabelle | TextToSpeech |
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
| `HistoriqueEcran` | `"historique"` | `HistoriqueViewModel` | Isabelle |
| `MesMedicamentsEcran` | `"medicaments"` | `MesMedicamentsViewModel` | Xuefeng |

Les routes sont des constantes dans l'objet `Routes` : `Routes.ACCUEIL`, `Routes.LIRE`, `Routes.CONFIRMATION`, `Routes.HISTORIQUE`, `Routes.MEDICAMENTS`.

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

**Base :** `AppDatabase` · fichier `lismoica.db`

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

### Résumé des contraintes

| Relation | À la suppression du parent |
|---|---|
| `ProduitReference` → `IngredientReference` | **CASCADE** : les ingrédients sont supprimés |
| `ProduitReference` → `Medicament` | **RESTRICT** : refusée si un médicament personnel l'utilise |
| `Categorie` → `Lecture` | **RESTRICT** : refusée si des lectures l'utilisent |
| `Medicament` → `Lecture` | **SET_NULL** : la lecture reste dans l'historique |

Index uniques : `ProduitReference(type, numero)` (composé), `Categorie.nom` ; `Medicament.codeBarres` est réservé à l'amélioration future du code-barres.

| DAO | Entité |
|---|---|
| `CategorieDao` | `Categorie` |
| `ProduitReferenceDao` | `ProduitReference`, `IngredientReference` |
| `MedicamentDao` | `Medicament` |
| `LectureDao` | `Lecture` |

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

// Améliorations futures : code-barres, favoris et filtres
suspend fun medicamentParCodeBarres(code: String): Medicament?
suspend fun associerCodeBarres(medicamentId: Long, code: String)
fun lecturesFavorites(): Flow<List<Lecture>>
fun lecturesParCategorie(categorieId: Long): Flow<List<Lecture>>
suspend fun basculerFavori(lectureId: Long)
fun categories(): Flow<List<Categorie>>
```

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

### Règle de cache

Le repository vérifie d'abord le cache Room :

- Cache présent et `dateMaj` de moins de **30 jours** : résultat renvoyé avec `depuisCache = true`.
- Cache présent mais plus ancien que 30 jours : on tente l'API ; si l'appel réussit, on met à jour le cache ; en cas d'échec réseau, on retombe sur l'ancien cache s'il existe.
- Aucun cache : on appelle l'API ; hors ligne ou produit jamais vu, on renvoie `HorsLigneSansCache`.

---

## 8. Lecture, caméra et voix (Isabelle)

| Package | Nom | Rôle |
|---|---|---|
| `lecture` | `fun extraireNumeros(texte: String): List<NumeroTrouve>` | DIN/NPN à 8 chiffres après corrections |
| `lecture` | `fun preparerPourVoix(texte: String, langue: String): String` | Nombres en lettres, unités, sigles |
| `lecture` | `object CorrectionsOcr` | Table O→0, T→1, l→1, I→1 |
| `lecture` | `class VoteurNumeros` | Vote sur plusieurs images : `ajouter(numeros: List<NumeroTrouve>)` à chaque image, `numeroConfirme(): NumeroTrouve?` renvoie un numéro dès qu'il est lu **identique sur 3 images**, `reinitialiser()` |
| `camera` | `class AnalyseurEtiquette` | Analyse ML Kit du texte de chaque image ; le code-barres est reporté en amélioration future. Transmet les numéros trouvés au `VoteurNumeros` |

Le vote est dans une classe à part, et non dans `AnalyseurEtiquette`, parce qu'il ne dépend pas de la caméra : on peut le tester avec de simples listes, sans téléphone.
| `voix` | `class LecteurVocal` | TextToSpeech, choix de la langue, vitesse |

---

## 9. Tests

| Classe de test | Propriétaire |
|---|---|
| `ExtraireNumerosTest` | Isabelle |
| `NormaliserTest` | Isabelle |
| `VoteurNumerosTest` | Isabelle |
| `PreparerPourVoixTest` | Isabelle |
| `ConcordanceTest` | Xuefeng |
| `LisMoiRepositoryTest` (avec `FauxDao` et `FausseApi`) | Xuefeng |
| `MedicamentDaoTest`, `LectureDaoTest` (tests instrumentés) | Xuefeng |

---

## 10. Branches prévues (S1–S3)

| Branche | Qui | Période |
|---|---|---|
| `docs/contrat`, `docs/maquettes-uml` | Les deux / Xuefeng | S1, terminées |
| `feature/squelette-compose`, `feature/theme-composants` | Isabelle | S1, terminées ou en revue |
| `feature/retrofit-dpd` | Xuefeng | Avant la démo du 9 déc. |
| `feature/room-medicaments` | Xuefeng | Avant la démo du 9 déc. |
| `feature/mes-medicaments` | Xuefeng | Avant la démo du 9 déc. |
| `feature/camera-ocr` | Isabelle | Avant la démo du 9 déc. |
| `feature/confirmation-voix` | Isabelle | Avant la démo du 9 déc. |
| `feature/cache-hors-ligne` | Xuefeng | S3, après la démo |
| `feature/historique` | Isabelle | S3, après la démo |
| `feature/photo-saisie-manuelle` | Isabelle | S3, après la démo |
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
