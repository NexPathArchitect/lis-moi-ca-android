# Diagramme de classes — partie Isabelle

Source draw.io : [classes-isabelle.drawio](classes-isabelle.drawio) · aperçu PNG : ![Classes Isabelle](classes-isabelle.png)

Couches : `ui.accueil`, `ui.lire`, `ui.historique`, `ui.navigation`, `ui.theme`, `ui.composants`, `camera`, `lecture`, `voix`.

## Diagramme

```mermaid
classDiagram
    direction TB

    class MainActivity["MainActivity<br/>(racine, Isabelle)"]
    class Routes["Routes<br/>(ui.navigation)"]
    class NavGraph["NavGraph<br/>(ui.navigation)"]
    class ThemeApp["Thème accessible<br/>(ui.theme)"]

    class GrosBouton["GrosBouton<br/>(ui.composants)"]
    class CarteLecture["CarteLecture"]
    class CarteMedicament["CarteMedicament"]
    class ListeAccessible["ListeAccessible"]
    class MessageVide["MessageVide"]

    class AccueilEcran["AccueilEcran<br/>(ui.accueil)"]
    class AccueilViewModel["AccueilViewModel"]
    class LireEcran["LireEcran<br/>(ui.lire)"]
    class ConfirmationEcran["ConfirmationEcran"]
    class LireViewModel["LireViewModel"]
    class HistoriqueEcran["HistoriqueEcran<br/>(ui.historique)"]
    class HistoriqueViewModel["HistoriqueViewModel"]

    class AnalyseurEtiquette["AnalyseurEtiquette<br/>(camera)"]
    class VoteurNumeros["VoteurNumeros<br/>(lecture)"]
    class CorrectionsOcr["CorrectionsOcr (object)"]
    class ExtraireNumeros["extraireNumeros()"]
    class PreparerPourVoix["preparerPourVoix()"]
    class LecteurVocal["LecteurVocal<br/>(voix)"]

    class NumeroTrouve["NumeroTrouve<br/>(model, commun)"]
    class LisMoiRepository["LisMoiRepository<br/>(data.repository, Xuefeng)"]

    MainActivity --> NavGraph

    AccueilEcran --> AccueilViewModel
    LireEcran --> LireViewModel
    ConfirmationEcran --> LireViewModel
    HistoriqueEcran --> HistoriqueViewModel

    LireViewModel --> LisMoiRepository
    HistoriqueViewModel --> LisMoiRepository
    LireViewModel --> LecteurVocal
    HistoriqueViewModel --> LecteurVocal
    LireViewModel --> PreparerPourVoix

    AnalyseurEtiquette --> ExtraireNumeros
    ExtraireNumeros --> CorrectionsOcr
    AnalyseurEtiquette --> VoteurNumeros
    VoteurNumeros --> NumeroTrouve
    ExtraireNumeros --> NumeroTrouve

    LireEcran --> GrosBouton
    HistoriqueEcran --> CarteLecture
    HistoriqueEcran --> ListeAccessible
```

## Membres par package

### Racine

| Type | Rôle |
|---|---|
| `MainActivity` | Activité principale ; héberge le `NavGraph` Compose |

### `ui.navigation`

| Type | Rôle |
|---|---|
| `Routes` | Constantes de routes : `ACCUEIL`, `LIRE`, `CONFIRMATION`, `HISTORIQUE`, `MEDICAMENTS` |
| `NavGraph` | Navigation Compose entre les écrans |

### `ui.theme` et `ui.composants`

| Type | Rôle |
|---|---|
| Thème accessible | Gros boutons, gros texte, contraste élevé |
| `GrosBouton` | Bouton pleine largeur, gros texte, icône |
| `CarteLecture` | Carte d'une lecture dans l'historique |
| `CarteMedicament` | Carte d'un médicament (utilisée aussi par Mes médicaments) |
| `ListeAccessible` | Liste compatible TalkBack |
| `MessageVide` | Message quand une liste est vide |

### `ui.accueil`, `ui.lire`, `ui.historique`

| Écran | ViewModel | Rôle |
|---|---|---|
| `AccueilEcran` | `AccueilViewModel` | Entrée : lire une étiquette, mes médicaments, historique |
| `LireEcran` | `LireViewModel` | Aperçu caméra et analyse du texte ; la photo fixe et la saisie manuelle sont des replis S3 |
| `ConfirmationEcran` | `LireViewModel` | Confirmation du médicament et de la posologie (Oui / Non) |
| `HistoriqueEcran` | `HistoriqueViewModel` | Liste et réécoute d'une lecture ; favoris et filtre par catégorie sont futurs |

### `camera`

| Type | Rôle |
|---|---|
| `AnalyseurEtiquette` | Analyse ML Kit du texte de chaque image ; le code-barres est futur. Transmet les numéros au `VoteurNumeros` |

### `lecture`

| Type | Rôle |
|---|---|
| `CorrectionsOcr` | Table de corrections O→0, T→1, l→1, I→1 |
| `extraireNumeros(texte)` | Extrait les numéros DIN/NPN à 8 chiffres après corrections |
| `VoteurNumeros` | `ajouter(numeros)`, `numeroConfirme()`, `reinitialiser()` : numéro identique sur 3 images |
| `preparerPourVoix(texte, langue)` | Nombres en lettres, unités, sigles, DIN chiffre par chiffre |

### `voix`

| Type | Rôle |
|---|---|
| `LecteurVocal` | TextToSpeech, choix de la langue, vitesse de lecture |

## Liaison avec la couche Xuefeng

- `LireViewModel` et `HistoriqueViewModel` appellent `LisMoiRepository` ; ils ne créent pas DAO ni API eux-mêmes.
- `VoteurNumeros` et `extraireNumeros()` produisent des `NumeroTrouve` du package `model`.
- Les composants communs sont réutilisés par l'écran `MesMedicamentsEcran` (Xuefeng).
