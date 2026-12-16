# Diagramme de classes — partie Xuefeng

Source draw.io : [classes-xuefeng.drawio](classes-xuefeng.drawio) · aperçu PNG : ![Classes Xuefeng](classes-xuefeng.png)

Couches : `data.local`, `data.remote`, `data.repository`, `ui.medicaments`, plus les types partagés du package `model`.

## Diagramme

```mermaid
classDiagram
    direction TB

    class TypeNumero["TypeNumero<br/>(model, commun)"]
    class NumeroTrouve["NumeroTrouve<br/>(model, commun)"]
    class Normaliser["normaliser()<br/>(model, commun)"]

    class LisMoiApplication["LisMoiApplication<br/>(racine)"]
    class AppContainer["AppContainer<br/>(racine)"]

    class ProduitDpd["ProduitDpd<br/>(data.remote)"]
    class IngredientDpd["IngredientDpd<br/>(data.remote)"]
    class SanteCanadaApi["SanteCanadaApi<br/>(data.remote)"]

    class Categorie["Categorie<br/>(data.local)"]
    class ProduitReference["ProduitReference<br/>(data.local)"]
    class IngredientReference["IngredientReference<br/>(data.local)"]
    class Medicament["Medicament<br/>(data.local)"]
    class Lecture["Lecture<br/>(data.local)"]
    class Prise["Prise<br/>(data.local)"]
    class CategorieDao["CategorieDao"]
    class ProduitReferenceDao["ProduitReferenceDao"]
    class MedicamentDao["MedicamentDao"]
    class LectureDao["LectureDao"]
    class PriseDao["PriseDao"]
    class AppDatabase["AppDatabase"]
    class TypeNumeroConverter["TypeNumeroConverter"]

    class LisMoiRepository["LisMoiRepository<br/>(data.repository)"]
    class MedicamentIdentifie["MedicamentIdentifie"]
    class ResultatIdentification["ResultatIdentification (sealed)"]

    class MesMedicamentsViewModel["MesMedicamentsViewModel<br/>(ui.medicaments)"]
    class MesMedicamentsEcran["MesMedicamentsEcran<br/>(ui.medicaments)"]

    LisMoiApplication --> AppContainer
    AppContainer --> AppDatabase
    AppContainer --> SanteCanadaApi
    AppContainer --> LisMoiRepository
    TypeNumeroConverter --> ProduitReference

    LisMoiRepository --> SanteCanadaApi
    LisMoiRepository --> ProduitReferenceDao
    LisMoiRepository --> MedicamentDao
    LisMoiRepository --> LectureDao
    LisMoiRepository --> PriseDao
    LisMoiRepository --> CategorieDao
    LisMoiRepository --> ResultatIdentification
    ResultatIdentification --> MedicamentIdentifie

    SanteCanadaApi --> ProduitDpd
    SanteCanadaApi --> IngredientDpd

    ProduitReferenceDao --> ProduitReference
    ProduitReferenceDao --> IngredientReference
    MedicamentDao --> Medicament
    LectureDao --> Lecture
    CategorieDao --> Categorie
    AppDatabase --> ProduitReferenceDao
    AppDatabase --> MedicamentDao
    AppDatabase --> LectureDao
    AppDatabase --> CategorieDao
    MesMedicamentsViewModel --> LisMoiRepository
    MesMedicamentsEcran --> MesMedicamentsViewModel
```

## Membres par package

### `model` (commun, modifié par PR approuvée)

| Type | Membres |
|---|---|
| `TypeNumero` | enum : `DIN`, `NPN` |
| `NumeroTrouve` | `numero: String`, `type: TypeNumero` |
| `normaliser()` | `normaliser(texte: String): String` — majuscules, accents, espaces, unités |

### Racine

| Type | Rôle |
|---|---|
| `LisMoiApplication` | Classe `Application` ; crée l'`AppContainer` au démarrage |
| `AppContainer` | Crée et partage la base Room, `SanteCanadaApi` et `LisMoiRepository` (injection manuelle, pas de Hilt) |

### `data.remote`

| Type | Membres |
|---|---|
| `ProduitDpd` | `drugCode: Int`, `din: String`, `nomMarque: String`, `fabricant: String` |
| `IngredientDpd` | `drugCode: Int`, `nom: String`, `concentration: String`, `unite: String` |
| `SanteCanadaApi` | `chercherParDin(din)`, `ingredients(drugCode)` |

### `data.local`

| Type | Rôle |
|---|---|
| `Categorie` | Catégorie par défaut : Médicament, Courrier, Menu, Autre |
| `ProduitReference` | Cache des réponses de Santé Canada ; la démo cible les DIN, le NPN complet est futur |
| `IngredientReference` | Ingrédients d'un produit en cache |
| `Medicament` | Médicament personnel de l'utilisateur ; `codeBarres` reste une amélioration future |
| `Lecture` | Lecture historique ; `favori` reste une amélioration future |
| `Prise` | Prise enregistrée à une date/heure ; liée à un `Medicament` par CASCADE |
| `CategorieDao`, `ProduitReferenceDao`, `MedicamentDao`, `LectureDao`, `PriseDao` | Accès Room |
| `TypeNumeroConverter` | Conversion de `TypeNumero` en texte stocké par Room |
| `AppDatabase` | Base `lismoica.db`, création des catégories par défaut |

### `data.repository`

| Type | Rôle |
|---|---|
| `LisMoiRepository` | Identification et concordance pour la démo ; médicaments et historique de base ; cache après la démo. Les méthodes code-barres, favoris et filtres sont futures. |
| `MedicamentIdentifie` | Produit + ingrédients + `depuisCache` |
| `ResultatIdentification` | `Identifie`, `NumeroInconnu`, `NonConcordant`, `HorsLigneSansCache`, `ErreurReseau`, `ProduitNaturelNonPrisEnCharge` |

### `ui.medicaments`

| Type | Rôle |
|---|---|
| `MesMedicamentsViewModel` | État de l'écran Mes médicaments, appelle le repository |
| `MesMedicamentsEcran` | Liste, détail, désactivation d'un médicament |

## Méthodes du repository

```kotlin
// Périmètre de la démo du 9 déc.
suspend fun identifier(numero: NumeroTrouve, texteLu: String): ResultatIdentification
fun medicaments(): Flow<List<Medicament>>
suspend fun enregistrerMedicament(medicament: Medicament): Long
fun lectures(): Flow<List<Lecture>>
suspend fun ajouterLecture(lecture: Lecture): Long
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
