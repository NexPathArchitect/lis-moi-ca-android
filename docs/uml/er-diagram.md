# Diagramme entité-relation (Room)

Source draw.io : [er-diagram.drawio](er-diagram.drawio) · aperçu PNG : ![Diagramme ER](er-diagram.png)

Base : `AppDatabase` · fichier `lismoica.db`. Dates en `Long` (millisecondes). Les champs nullables sont indiqués en commentaire.

```mermaid
erDiagram
    CATEGORIE ||--o{ LECTURE : "categorieId · RESTRICT"
    PRODUITREFERENCE ||--o{ INGREDIENTREFERENCE : "produitId · CASCADE"
    PRODUITREFERENCE ||--o{ MEDICAMENT : "produitId · RESTRICT"
    MEDICAMENT ||--o{ LECTURE : "medicamentId · SET_NULL"
    MEDICAMENT ||--o{ PRISE : "medicamentId · CASCADE"

    CATEGORIE {
        Long id PK
        String nom "UK unique"
    }

    PRODUITREFERENCE {
        Long id PK
        String numero "UK composite (type, numero)"
        TypeNumero type "UK composite (type, numero) ; DIN ou NPN"
        String nomOfficiel
        String fabricant
        Int drugCode "null pour NPN"
        Long dateMaj
    }

    INGREDIENTREFERENCE {
        Long id PK
        Long produitId FK
        String nom
        String concentrationTexte "texte brut API"
        Double concentration "null si conversion échoue"
        String unite "mg, UI, mcg…"
    }

    MEDICAMENT {
        Long id PK
        Long produitId FK
        String nomAffiche
        String posologie "confirmée par l'utilisateur"
        String codeBarres "amélioration future, nullable"
        Long dateAjout
        Boolean actif "par défaut true"
    }

    LECTURE {
        Long id PK
        Long date
        String texteLu "OCR brut"
        String texteVoix "préparé pour la voix"
        String langue "fr ou en"
        Long categorieId FK
        Long medicamentId FK "nullable"
        Boolean favori "amélioration future, par défaut false"
    }

    PRISE {
        Long id PK
        Long medicamentId FK
        Long date "prise de médicament"
    }
```

## Règles de suppression

| Relation | Action à la suppression du parent |
|---|---|
| `ProduitReference` → `IngredientReference` | **CASCADE** : les ingrédients suivent le produit |
| `ProduitReference` → `Medicament` | **RESTRICT** : refusée si un médicament personnel l'utilise |
| `Categorie` → `Lecture` | **RESTRICT** : refusée si des lectures l'utilisent |
| `Medicament` → `Lecture` | **SET_NULL** : la lecture reste dans l'historique, référence perdue |
| `Medicament` → `Prise` | **CASCADE** : la prise est supprimée avec le médicament |

## Index uniques

- `ProduitReference(type, numero)` : index composé ; un DIN et un NPN portant les mêmes 8 chiffres restent deux produits distincts.
- `Medicament.codeBarres` : réservé à l'amélioration future du code-barres ; plusieurs `null` autorisés.
- `Categorie.nom`.

## DAO

| DAO | Entité(s) |
|---|---|
| `CategorieDao` | `Categorie` |
| `ProduitReferenceDao` | `ProduitReference`, `IngredientReference` |
| `MedicamentDao` | `Medicament` |
| `LectureDao` | `Lecture` |
| `PriseDao` | `Prise` |

Catégories par défaut créées au premier démarrage par un `RoomDatabase.Callback` : `Médicament`, `Courrier`, `Menu`, `Autre`.

La table `Rappel`, les rappels WorkManager programmés restent une amélioration future ; la table `Prise`, le bouton « Pris » et l'alerte de double dose sont inclus dans la présente remise.
