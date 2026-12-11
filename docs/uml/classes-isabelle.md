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
    class SaisieEcran["SaisieEcran"]
    class LireViewModel["LireViewModel"]
    class HistoriqueEcran["HistoriqueEcran<br/>(ui.historique)"]
    class HistoriqueViewModel["HistoriqueViewModel"]

    class AnalyseurEtiquette["AnalyseurEtiquette<br/>(camera)"]
    class DetecteurObscurite["DetecteurObscurite<br/>(camera)"]
    class NumeroSaisi["numeroSaisi()"]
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
    SaisieEcran --> LireViewModel
    SaisieEcran --> NumeroSaisi
    HistoriqueEcran --> HistoriqueViewModel

    LireViewModel --> LisMoiRepository
    HistoriqueViewModel --> LisMoiRepository
    LireEcran --> LecteurVocal
    ConfirmationEcran --> LecteurVocal
    HistoriqueEcran --> LecteurVocal
    LireViewModel --> PreparerPourVoix

    LireEcran --> AnalyseurEtiquette
    AnalyseurEtiquette --> LireViewModel
    LireViewModel --> ExtraireNumeros
    LireViewModel --> VoteurNumeros
    LireViewModel --> DetecteurObscurite
    ExtraireNumeros --> CorrectionsOcr
    VoteurNumeros --> NumeroTrouve
    ExtraireNumeros --> NumeroTrouve
    NumeroSaisi --> NumeroTrouve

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
| `Routes` | Constantes de routes : `ACCUEIL`, `LIRE`, `SAISIE`, `CONFIRMATION`, `HISTORIQUE`, `MEDICAMENTS` |
| `NavGraph` | Navigation Compose entre les écrans ; crée `LireViewModel`, partagé par Lire, Saisie et Confirmation |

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
| `LireEcran` | `LireViewModel` | Aperçu caméra et analyse du texte, lampe (automatique ou bouton), guidage vocal, bouton « Ouvrir les réglages » si la caméra est bloquée ; la photo fixe vient après la démo |
| `SaisieEcran` | `LireViewModel` | Saisie manuelle des 8 chiffres, en repli de la caméra |
| `ConfirmationEcran` | `LireViewModel` | Affiche le numéro et le lit à voix haute ; confirmation du médicament et de la posologie quand `identifier()` sera branché |
| `HistoriqueEcran` | `HistoriqueViewModel` | Liste et réécoute d'une lecture ; favoris et filtre par catégorie sont futurs |

### `camera`

| Type | Rôle |
|---|---|
| `AnalyseurEtiquette` | Pour chaque image : luminosité, puis texte ML Kit ; transmet les deux au `LireViewModel`. Le code-barres est futur |
| `luminositeMoyenne()` | Luminosité moyenne (0 à 255) du plan Y de l'image |
| `DetecteurObscurite` | Moyenne glissante des 10 dernières images ; lampe sous le seuil 80 |

### `lecture`

| Type | Rôle |
|---|---|
| `CorrectionsOcr` | Table de corrections O→0, T→1, l→1, I→1 |
| `extraireNumeros(texte)` | Extrait les numéros DIN/NPN à 8 chiffres après corrections |
| `VoteurNumeros` | `ajouter(numeros)`, `numeroConfirme()`, `reinitialiser()` : numéro identique sur 3 images ; utilisé par `LireViewModel` |
| `numeroSaisi(texte)` | Valide un numéro tapé à la main |
| `nombreEnLettres(n)` | Nombre en lettres, en français |
| `preparerPourVoix(texte, langue)` | Nombres en lettres, unités, sigles, DIN chiffre par chiffre |

### `voix`

| Type | Rôle |
|---|---|
| `LecteurVocal` | TextToSpeech, choix de la langue, vitesse de lecture, lecture à la suite |
| `rememberLecteurVocal()`, `talkBackActif()` | Un lecteur par écran ; guidage vocal coupé si TalkBack est actif |

## Liaison avec la couche Xuefeng

- `LireViewModel` et `HistoriqueViewModel` appellent `LisMoiRepository` ; ils ne créent pas DAO ni API eux-mêmes.
- `VoteurNumeros`, `extraireNumeros()` et `numeroSaisi()` produisent des `NumeroTrouve` du package `model`.
- `LireViewModel` passe à `identifier()` le numéro confirmé et le texte lu (`EtatLecture.texteLu`) ; pour une saisie manuelle, le texte lu est vide.
- Les composants communs sont réutilisés par l'écran `MesMedicamentsEcran` (Xuefeng).
