# Architecture générale — Lis-moi ça

Source draw.io : [architecture.drawio](architecture.drawio) · aperçu PNG : ![Architecture générale](architecture.png)

## 1. Type d'architecture

L'application suit une **architecture en couches avec MVVM** — ce n'est pas du MVC.

- **Couche UI** (`ui/`) : écrans Compose + ViewModels. Le ViewModel détient l'état de l'écran et appelle le repository ; il ne fait ni requête API ni SQL directement.
- **Couche données** : `data.repository` est la source unique que l'UI interroge ; il répartit vers `data.local` (Room) ou `data.remote` (Retrofit).
- **`model/`** : types et fonctions communs aux deux couches.
- **Sens unique des dépendances** : l'appel descend UI → ViewModel → Repository → Remote/Local ; les couches inférieures (Repository, Remote, Local) ne rappellent pas l'UI ni le ViewModel.

Différence avec le MVC : en MVC, la Vue est un layout XML, le Contrôleur est l'Activity, le Modèle est la donnée. Ici, Compose est la vue, le ViewModel joue le rôle de détenteur d'état / présentateur, et le repository est le médiateur qui choisit entre cache local et API.

## 2. Carte des responsabilités (qui fait quoi)

```mermaid
flowchart TB
    subgraph ISA["Isabelle — la face visible"]
        UI["Écrans : Accueil, Lire, Confirmation, Historique<br/>+ leurs ViewModels"]
        CAM["Caméra + ML Kit : lecture de l'étiquette, vote du numéro"]
        VOIX["Synthèse vocale : lecture du résultat"]
    end
    subgraph XUE["Xuefeng — la couche données"]
        REPO["Repository : identifie le produit, vérifie nom / ingrédient / dose, gère le cache"]
        DB[("Room : médicaments, lectures, prises, catégories, cache")]
        API["Retrofit : requête API Santé Canada (DPD)"]
        MED["Écran Mes médicaments + ViewModel"]
    end
    subgraph COM["Commun — model"]
        MODEL["TypeNumero, NumeroTrouve, normaliser()"]
    end

    UI --> REPO
    UI --> VOIX
    CAM --> UI
    MED --> REPO
    REPO --> DB
    REPO --> API
    DB --> MODEL
    API --> MODEL
    REPO --> MODEL
```

Une flèche veut dire « appelle / utilise ». Isabelle construit ce que l'utilisateur voit et entend ; Xuefeng construit la couche derrière ; le `LisMoiRepository` est le point de rencontre entre les deux.

## 3. Répartition

| Package | Propriétaire | Contenu |
|---|---|---|
| `ui.navigation`, `ui.theme`, `ui.composants` | Isabelle | Routes, navigation, thème, composants communs |
| `ui.accueil`, `ui.lire`, `ui.historique` | Isabelle | Accueil, Lire, Confirmation, Historique + ViewModels |
| `ui.medicaments` | Xuefeng | `MesMedicamentsEcran`, `MesMedicamentsViewModel` |
| `camera`, `lecture`, `voix` | Isabelle | CameraX, ML Kit, vote des numéros, extraction, préparation voix, TTS |
| `data.local` | Xuefeng | Entités Room, DAO, `AppDatabase`, `TypeNumeroConverter`, catégories par défaut |
| `data.remote` | Xuefeng | `SanteCanadaApi`, DTO, configuration JSON, constantes réseau |
| `data.repository` | Xuefeng | `LisMoiRepository`, règle de concordance, cache, `ResultatIdentification` |
| `model` | Les deux | `TypeNumero`, `NumeroTrouve`, `normaliser()` ; modification par PR approuvée |

Diagrammes détaillés par personne :
- [classes-xuefeng.md](classes-xuefeng.md)
- [classes-isabelle.md](classes-isabelle.md)

## 4. Diagramme de classes (détail technique)

> La carte de la section 2 suffit pour comprendre la répartition. Ce diagramme liste toutes les classes et leurs relations directes, utile au moment du codage.

```mermaid
classDiagram
    direction TB

    class TypeNumero["TypeNumero (model)"]
    class NumeroTrouve["NumeroTrouve (model)"]
    class Normaliser["normaliser() (model)"]

    class MainActivity["MainActivity (racine, Isabelle)"]
    class LisMoiApplication["LisMoiApplication (racine, Xuefeng)"]
    class AppContainer["AppContainer (racine, Xuefeng)"]
    class TypeNumeroConverter["TypeNumeroConverter (data.local)"]

    class ProduitDpd["ProduitDpd (remote)"]
    class IngredientDpd["IngredientDpd (remote)"]
    class SanteCanadaApi["SanteCanadaApi"]
    class Categorie["Categorie (local)"]
    class ProduitReference["ProduitReference (local)"]
    class IngredientReference["IngredientReference (local)"]
    class Medicament["Medicament (local)"]
    class Lecture["Lecture (local)"]
    class Prise["Prise (local)"]
    class CategorieDao["CategorieDao"]
    class ProduitReferenceDao["ProduitReferenceDao"]
    class MedicamentDao["MedicamentDao"]
    class LectureDao["LectureDao"]
    class PriseDao["PriseDao"]
    class AppDatabase["AppDatabase"]
    class LisMoiRepository["LisMoiRepository"]
    class MedicamentIdentifie["MedicamentIdentifie"]
    class ResultatIdentification["ResultatIdentification (sealed)"]

    class Routes["Routes"]
    class NavGraph["NavGraph"]
    class AccueilEcran["AccueilEcran"]
    class AccueilViewModel["AccueilViewModel"]
    class LireEcran["LireEcran"]
    class ConfirmationEcran["ConfirmationEcran"]
    class SaisieEcran["SaisieEcran"]
    class LireViewModel["LireViewModel"]
    class HistoriqueEcran["HistoriqueEcran"]
    class HistoriqueViewModel["HistoriqueViewModel"]
    class MesMedicamentsEcran["MesMedicamentsEcran"]
    class MesMedicamentsViewModel["MesMedicamentsViewModel"]
    class AnalyseurEtiquette["AnalyseurEtiquette (camera)"]
    class VoteurNumeros["VoteurNumeros (lecture)"]
    class ExtraireNumeros["extraireNumeros()"]
    class CorrectionsOcr["CorrectionsOcr (lecture)"]
    class PreparerPourVoix["preparerPourVoix()"]
    class LecteurVocal["LecteurVocal (voix)"]

    MainActivity --> NavGraph

    LisMoiApplication --> AppContainer
    AppContainer --> AppDatabase
    AppContainer --> SanteCanadaApi
    AppContainer --> LisMoiRepository
    TypeNumeroConverter --> ProduitReference

    AccueilEcran --> AccueilViewModel
    LireEcran --> LireViewModel
    ConfirmationEcran --> LireViewModel
    SaisieEcran --> LireViewModel
    HistoriqueEcran --> HistoriqueViewModel
    MesMedicamentsEcran --> MesMedicamentsViewModel

    LireViewModel --> LisMoiRepository
    HistoriqueViewModel --> LisMoiRepository
    MesMedicamentsViewModel --> LisMoiRepository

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

    LireEcran --> AnalyseurEtiquette
    AnalyseurEtiquette --> LireViewModel
    LireViewModel --> ExtraireNumeros
    ExtraireNumeros --> CorrectionsOcr
    ExtraireNumeros --> NumeroTrouve
    LireViewModel --> VoteurNumeros
    VoteurNumeros --> NumeroTrouve
    LireViewModel --> PreparerPourVoix
    LireEcran --> LecteurVocal
    ConfirmationEcran --> LecteurVocal
    HistoriqueEcran --> LecteurVocal
```

`ResultatIdentification` : `Identifie`, `NumeroInconnu`, `NonConcordant`, `HorsLigneSansCache`, `ErreurReseau`, `ProduitNaturelNonPrisEnCharge`.

## 5. Flux d'appel typique

1. `LireEcran` affiche l'aperçu caméra ; `AnalyseurEtiquette` transmet le texte lu et la luminosité au `LireViewModel`, qui appelle `extraireNumeros()` et le `VoteurNumeros` (et allume la lampe s'il fait sombre). Si la caméra ne lit pas, `SaisieEcran` permet de taper le numéro.
2. Le numéro confirmé (identique sur 3 images) et le texte lu restent dans le `LireViewModel`, qui appelle `LisMoiRepository.identifier(numero, texteLu)`. Pour une saisie manuelle, `texteLu` est vide et la concordance n'est pas vérifiée.
3. Le repository vérifie d'abord le cache Room : s'il existe et que `dateMaj` a moins de 30 jours, il l'utilise ; sinon il appelle `SanteCanadaApi` (DPD), puis vérifie nom / ingrédient / concentration avec `normaliser()`. En cas d'échec réseau, il retombe sur l'ancien cache s'il existe.
4. Il renvoie un `ResultatIdentification` ; le ViewModel traduit chaque cas en message écran et vocal, puis appelle `preparerPourVoix()` ; l'écran le lit avec `LecteurVocal`.
5. Après confirmation utilisateur, le repository écrit `Medicament` et `Lecture` en Room ; les `Flow` mettent à jour l'historique et la liste « Mes médicaments ».
