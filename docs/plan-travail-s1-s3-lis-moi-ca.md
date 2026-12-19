# Lis-moi ça — Répartition des tâches et plan de travail (semaines 1 à 3)

**Équipe :** Isabelle Easton · Xuefeng Hu
**Période :** 26 novembre au 16 décembre 2026
**Version :** 2.3 — périmètre révisé pour la démo du 9 déc. ; les fonctionnalités non critiques sont reportées en améliorations futures.
**Référence :** plan de 6 semaines du [résumé de faisabilité](resume-faisabilite-lis-moi-ca.md)

---

## 1. Répartition des rôles

**Isabelle : écrans, caméra, lecture et voix. Xuefeng : couche de données et écran « Mes médicaments ».** Chacune relit les pull requests de l'autre.

| | Isabelle | Xuefeng |
|---|---|---|
| **Écrans** | Accueil, Lire (caméra), Confirmation ; Historique après la démo du 9 déc. | **Mes médicaments** (liste des médicaments enregistrés, reliée à la base) |
| **ViewModels** | `AccueilViewModel`, `LireViewModel`, `HistoriqueViewModel` | `MesMedicamentsViewModel` |
| **Caméra et lecture** | CameraX, ML Kit texte, extraction et vote du DIN ; code-barres et NPN reportés | Jeu de photos de test et résultats attendus |
| **Données** | Utilise le repository | Entités Room, DAO, `AppDatabase`, client Retrofit DPD, repository, règle de concordance ; cache hors ligne après la démo |
| **Voix** | TextToSpeech, `preparerPourVoix()`, choix de la langue | Cas de test vocaux |
| **Conception** | Fournit les noms exacts des classes et méthodes | Maquettes, diagramme entité-relation, diagramme de classes UML |
| **Documentation** | Notes techniques dans les PR | README, journal des défis, rapports |
| **Tests sur appareil** | **Samsung Galaxy S25 Ultra (One UI)** | **Google Pixel 10 (Android natif)** |

Si Xuefeng manque de temps, l'écran « Mes médicaments » revient à Isabelle.

### Périmètre révisé autour de la démo du 9 déc.

La démo doit montrer le parcours minimal complet :

```text
Pointer un pot → trouver le DIN → identifier le produit via l'API Santé Canada
→ lire le résultat à voix haute → enregistrer dans « Mes médicaments »
```

| Période | Priorité |
|---|---|
| Avant le 9 déc. | D'abord le chemin cœur : caméra/DIN, `identifier()`, enregistrement d'un médicament et d'une lecture, confirmation et voix. La répétition a lieu le 8 déc. |
| Entre le 10 et le 15 déc. | Cache hors ligne, Historique, photo fixe, saisie manuelle du numéro, tests complémentaires, diagrammes PNG, journal des défis, rapport et vidéo. |

**Reporté en amélioration future :** rappels programmés (`WorkManager`) et table `Rappel`, code-barres, produits naturels NPN, favoris et filtres de l'historique. La table `Prise`, le bouton « Pris » et l'alerte de double dose sont traités dans la présente remise. Ces éléments reportés pourront être présentés dans le rapport comme évolutions possibles.

---

## 2. Fichiers partagés : qui les modifie

| Fichier ou dossier | Propriétaire | Règle pour l'autre |
|---|---|---|
| Navigation (`ui/navigation/`) | Isabelle | Xuefeng demande l'ajout d'une route dans sa PR ou par un message |
| Thème Compose (`ui/theme/`) | Isabelle | Lecture seule |
| Composants communs (`ui/composants/` : gros bouton, carte, liste accessible) | Isabelle | Xuefeng les **utilise** dans « Mes médicaments » ; les cartes reçoivent des textes simples (`nom`, `posologie`), et la conversion depuis l'entité `Medicament` reste dans l'écran ou le ViewModel de Xuefeng ; pour un nouveau composant, elle le demande |
| `AppDatabase`, migrations | Xuefeng | Lecture seule |
| `AppContainer` (création du repository et de l'API) | Xuefeng | Lecture seule |
| `docs/contrat.md` (section 3 ci-dessous) | Les deux | Toute modification passe par une PR **approuvée par l'autre** |
| `build.gradle.kts`, `libs.versions.toml` | Les deux | On ajoute une dépendance seulement dans la PR qui en a besoin ; l'autre la relit |

Pas d'outil d'injection de dépendances (Hilt) : un simple `AppContainer` créé dans la classe `Application` suffit pour ce projet.

---

## 3. Le contrat entre les deux couches (à valider jour 1)

### 3.1 Réponses de l'API DPD (data/remote — Xuefeng)

Champs vérifiés pendant les tests de faisabilité.

```kotlin
@Serializable
data class ProduitDpd(
    @SerialName("drug_code") val drugCode: Int,            // ex. 84014, 5571 : Int suffit
    @SerialName("drug_identification_number") val din: String,
    @SerialName("brand_name") val nomMarque: String,
    @SerialName("company_name") val fabricant: String,
    @SerialName("number_of_ais") val nbIngredients: String
)

@Serializable
data class IngredientDpd(
    @SerialName("drug_code") val drugCode: Int,
    @SerialName("ingredient_name") val nom: String,
    @SerialName("strength") val concentration: String,      // texte : "10000", "500"
    @SerialName("strength_unit") val unite: String          // "Unité", "MG"…
)
```

### 3.2 Entités Room (data/local — Xuefeng)

`TypeNumero` est défini dans `model/` (section 3.4).

**Catégories par défaut :** créées au premier démarrage de la base par un `RoomDatabase.Callback` (`onCreate`) : Médicament, Courrier, Menu, Autre.

```kotlin
@Entity
data class Categorie(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String                                          // Médicament, Courrier, Menu, Autre
)

@Entity(indices = [Index(value = ["type", "numero"], unique = true)])
data class ProduitReference(                                 // cache des réponses de Santé Canada
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val numero: String,                                      // DIN ou NPN, 8 chiffres
    val type: TypeNumero,
    val nomOfficiel: String,
    val fabricant: String,
    val drugCode: Int?,                                      // null pour un NPN
    val dateMaj: Long
)

@Entity(foreignKeys = [ForeignKey(entity = ProduitReference::class,
        parentColumns = ["id"], childColumns = ["produitId"], onDelete = ForeignKey.CASCADE)])
data class IngredientReference(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val produitId: Long,
    val nom: String,
    val concentrationTexte: String,                          // texte brut de l'API, toujours conservé ("10000", "1,25")
    val concentration: Double?,                              // converti ("1,25" ou "1.25" → 1.25) ; null si non convertible
    val unite: String                                        // normalisée : "mg", "UI", "mcg"
)

@Entity(
    foreignKeys = [ForeignKey(entity = ProduitReference::class,
        parentColumns = ["id"], childColumns = ["produitId"],
        onDelete = ForeignKey.RESTRICT)],                   // PAS de cascade : effacer le cache ne doit jamais
    indices = [Index("produitId")]   // index codeBarres réservé à l'amélioration future
)
data class Medicament(                                       // le médicament PERSONNEL de l'utilisateur
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val produitId: Long,
    val nomAffiche: String,                                  // "Dexilant 30 mg"
    val posologie: String,                                   // confirmée par l'utilisateur
    val codeBarres: String?,                                 // amélioration future : association code-barres hors périmètre de la démo
    val dateAjout: Long,
    val actif: Boolean = true
)

@Entity(foreignKeys = [
    ForeignKey(entity = Categorie::class, parentColumns = ["id"], childColumns = ["categorieId"]),
    ForeignKey(entity = Medicament::class, parentColumns = ["id"], childColumns = ["medicamentId"],
               onDelete = ForeignKey.SET_NULL)])
data class Lecture(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val texteLu: String,                                     // texte brut de l'OCR
    val texteVoix: String,                                   // texte préparé pour la voix
    val langue: String,                                      // "fr" ou "en"
    val categorieId: Long,
    val medicamentId: Long?,                                 // null si ce n'est pas un médicament reconnu
    val favori: Boolean = false                              // amélioration future : favoris hors périmètre de la démo
)
```

**Règles de suppression :**
- `ProduitReference` → `IngredientReference` : cascade (les ingrédients n'existent que pour leur produit).
- `ProduitReference` → `Medicament` : **RESTRICT**. Un nettoyage du cache ne supprime que les produits qui ne sont liés à aucun médicament.
- `Medicament` → `Lecture` : `SET_NULL` (la lecture reste dans l'historique).

La table `Rappel` et les rappels WorkManager programmés restent une amélioration future. La table `Prise` (FK `medicamentId` → `Medicament`, CASCADE, champ `date` `Long`), l'enregistrement d'une prise et la migration Room v2 sont inclus dans la présente remise.

### 3.3 Résultat d'identification et gestion des erreurs

**Règle : le repository ne lance jamais d'exception vers l'interface.** Il renvoie toujours un `ResultatIdentification`, et le `LireViewModel` (Isabelle) transforme chaque cas en message à l'écran et à voix haute.

```kotlin
data class MedicamentIdentifie(
    val produit: ProduitReference,
    val ingredients: List<IngredientReference>,
    val depuisCache: Boolean
)

sealed class ResultatIdentification {
    data class Identifie(val medicament: MedicamentIdentifie) : ResultatIdentification()
    data object NumeroInconnu : ResultatIdentification()                       // liste vide de l'API
    data class NonConcordant(val produit: ProduitReference) : ResultatIdentification()
    data object HorsLigneSansCache : ResultatIdentification()                  // pas d'Internet, jamais vu
    data class ErreurReseau(val message: String) : ResultatIdentification()    // délai dépassé, HTTP 500…
    data object ProduitNaturelNonPrisEnCharge : ResultatIdentification()       // NPN : repli conservé, parcours complet futur
}
```

| Cas | Message vocal (Isabelle) |
|---|---|
| `Identifie` | « C'est Dexilant, dexlansoprazole 30 milligrammes. Est-ce correct ? » |
| `NumeroInconnu` | « Je n'ai pas reconnu ce numéro. Tourne lentement le pot. » |
| `NonConcordant` | « Je ne suis pas certaine. Tourne lentement le pot. » |
| `HorsLigneSansCache` | « Pas d'Internet. Je lis seulement l'étiquette. » puis lecture du texte brut |
| `ErreurReseau` | « Le service ne répond pas. Je lis seulement l'étiquette. » |
| `ProduitNaturelNonPrisEnCharge` | « Produit naturel détecté. Je lis l'étiquette. » |

Délai réseau maximal : **10 secondes** (réglé dans le client OkHttp).

**Correspondance de chaque situation technique avec un cas :**

| Situation | Cas renvoyé |
|---|---|
| Cache trouvé, `dateMaj` de moins de 30 jours | `Identifie(depuisCache = true)` sans appel API |
| Cache trouvé, plus ancien que 30 jours | Tente l'API ; succès : met à jour le cache ; échec : retombe sur l'ancien cache |
| Réponse vide de l'API (`[]`) | `NumeroInconnu` |
| Délai dépassé (timeout, 10 s) | `ErreurReseau("délai dépassé")`, ou `Identifie(depuisCache = true)` si un cache existe |
| Erreur HTTP (4xx, 5xx) ou JSON illisible | `ErreurReseau(message)`, ou le cache s'il existe |
| Pas d'Internet, produit en cache | `Identifie(depuisCache = true)` |
| Pas d'Internet, produit jamais vu | `HorsLigneSansCache` |
| Produit trouvé, mais **ingrédients introuvables** (liste vide de `activeingredient`) | Concordance vérifiée sur le **nom de marque seulement** : `Identifie` si le nom concorde, sinon `NonConcordant` |
| Produit trouvé, nom et ingrédient absents du texte lu | `NonConcordant` |
| Concentration lue différente de celle de l'API | `NonConcordant` |
| Numéro de type NPN | `ProduitNaturelNonPrisEnCharge` (« non pris en charge en v1 ») ; le parcours NPN complet est reporté en amélioration future, hors démo du 9 déc. |

### 3.4 Signatures

```kotlin
// data/remote — Xuefeng
interface SanteCanadaApi {
    @GET("drug/drugproduct/")
    suspend fun chercherParDin(@Query("din") din: String,
        @Query("lang") lang: String = "fr", @Query("type") type: String = "json"): List<ProduitDpd>
    @GET("drug/activeingredient/")
    suspend fun ingredients(@Query("id") drugCode: Int,
        @Query("lang") lang: String = "fr", @Query("type") type: String = "json"): List<IngredientDpd>
}

// data/repository — Xuefeng
class LisMoiRepository {
    // Périmètre de la démo du 9 déc.
    // Identification : le texte lu sert à vérifier la concordance (nom, ingrédient, concentration)
    suspend fun identifier(numero: NumeroTrouve, texteLu: String): ResultatIdentification
    fun medicaments(): Flow<List<Medicament>>
    suspend fun enregistrerMedicament(medicament: Medicament): Long
    fun lectures(): Flow<List<Lecture>>
    suspend fun ajouterLecture(lecture: Lecture): Long

    // Améliorations futures : code-barres, favoris et filtres de l'historique
    suspend fun medicamentParCodeBarres(code: String): Medicament?
    suspend fun associerCodeBarres(medicamentId: Long, code: String)
    fun lecturesFavorites(): Flow<List<Lecture>>
    fun lecturesParCategorie(categorieId: Long): Flow<List<Lecture>>
    suspend fun basculerFavori(lectureId: Long)
    fun categories(): Flow<List<Categorie>>
}

// model — commun (modifié seulement par une PR approuvée par les deux)
// data/ et lecture/ dépendent de model/, jamais l'une de l'autre
enum class TypeNumero { DIN, NPN }
data class NumeroTrouve(val numero: String, val type: TypeNumero)
fun normaliser(texte: String): String                    // majuscules, accents, espaces, unités — utilisée par l'OCR ET par la concordance

// lecture — Isabelle
fun extraireNumeros(texte: String): List<NumeroTrouve>   // 8 chiffres après corrections O→0, T→1, l→1, I→1
fun preparerPourVoix(texte: String, langue: String): String
```

**Flux de données :** le repository renvoie des `Flow` venant de Room, qui se mettent à jour **automatiquement** après chaque insertion. Chaque ViewModel les transforme en `StateFlow` avec `stateIn(viewModelScope, …)` pour son écran.

**Règle de concordance** (`identifier`, Xuefeng) : un produit est accepté si le texte lu, après `normaliser()`, contient **le nom d'un ingrédient actif** (ou un mot de 4 lettres et plus du nom de marque, à 2 erreurs près) **et**, si une concentration est lue sur l'étiquette, qu'elle correspond à celle de l'API. Exemple validé : le pot Kirkland (« ACETAMINOPHEN 500 mg ») concorde avec la fiche DPD « Comprimés d'acétaminophène… » grâce à l'ingrédient, pas à la marque.

---

## 4. Règles de travail sur GitHub

1. **Démarrer une tâche :** `git checkout main` → `git pull` → `git checkout -b feature/nom-de-la-tache`.
2. **Pendant la tâche :** commits petits et fréquents, poussés sur la branche.
3. **Si `main` a avancé :** `git pull origin main` dans la branche (fusion, pas de rebase), résoudre les conflits en local, retester, pousser.
4. **Terminer :** ouvrir une pull request vers `main`, avec une courte description et une capture si c'est un écran.
5. **Revue :** l'autre relit **dans les 24 heures** (48 heures la fin de semaine). Elle approuve ou demande des changements.
6. **Fusion :** **« Squash and merge »**, un seul commit propre par fonctionnalité, puis **suppression de la branche**.
7. **Interdits :** travail direct sur `main` ; clé d'API ou capture avec nom de patient dans le dépôt.

**Le dépôt est public (confirmé le 25 nov.).** Tout ce qu'on y pousse est visible par tout le monde :

| Permis | Interdit |
|---|---|
| Code, docs, diagrammes, maquettes | Clés d'API, mots de passe, `local.properties` |
| Photos de test de pots **sans** nom de patient (ou floutées) | Toute capture où un nom, une adresse ou un numéro de patient est lisible |
| Numéros DIN/NPN, réponses de l'API (données publiques) | Base de données réelle d'un utilisateur, fichiers `.db` |
| Numéros d'ordonnance masqués | Numéros de téléphone personnels |

Messages de commit en français, à l'infinitif : « Ajouter l'entité Medicament ».

**Gemini :** retiré de la version de base. Aucune clé d'API n'est nécessaire en S1–S3 (l'API de Santé Canada n'en demande pas). Si Gemini est ajouté plus tard en bonus, sa clé ira dans `local.properties`, ignoré par Git.

### Structure du code

```
app/src/main/java/com/lismoica/
├── ui/navigation/        ← Isabelle
├── ui/theme/             ← Isabelle
├── ui/composants/        ← Isabelle
├── ui/accueil/           ← Isabelle
├── ui/lire/              ← Isabelle
├── ui/historique/        ← Isabelle
├── ui/medicaments/       ← Xuefeng (écran « Mes médicaments »)
├── model/                ← commun (TypeNumero, NumeroTrouve, normaliser) — PR approuvée par les deux
├── camera/               ← Isabelle
├── lecture/              ← Isabelle (extraction, normalisation, préparation pour la voix)
├── voix/                 ← Isabelle
├── data/local/           ← Xuefeng
├── data/remote/          ← Xuefeng
├── data/repository/      ← Xuefeng
└── AppContainer.kt       ← Xuefeng
```

### Configuration du projet

| Réglage | Valeur |
|---|---|
| Langage | Kotlin, Jetpack Compose (gabarit *Empty Activity* d'Android Studio) |
| Package | `com.lismoica` |
| `minSdk` | 26 (Android 8) : couvre les téléphones plus anciens des aînés ; `RuleBasedNumberFormat` demande 24 |
| `compileSdk` / `targetSdk` | 37 |
| Conversion JSON de Retrofit | **kotlinx.serialization** (`converter-kotlinx-serialization`), pas Gson, puisque les DTO sont `@Serializable` |
| Versions Kotlin, Compose BOM, Room, CameraX, ML Kit, Retrofit, kotlinx.serialization | **Fixées** (numéros exacts) dans `libs.versions.toml` lors de la création du projet. Une mise à jour de version passe par une PR dédiée, testée sur les deux téléphones |

---

## 5. Stratégie de tests

| Type | Quoi | Qui |
|---|---|---|
| Tests unitaires (JUnit) | `extraireNumeros()` : vrais DIN/NPN des tests, lectures erronées (`00321772`, `800T6452`, `bIN 02354950`), numéro d'ordonnance et de lot à ignorer | Isabelle |
| Tests unitaires | `normaliser()` (package commun `model/`) : majuscules, accents, espaces dans les nombres, unités (UI, IU, 1U, UNIT, Unité, mcg), « 1,25 » / « 1.25 » | Isabelle |
| Tests unitaires | `preparerPourVoix()` : les 8 phrases testées à la voix (« 1 000 UI » → « mille unités internationales », DIN chiffre par chiffre…) | Isabelle |
| Tests unitaires | Règle de concordance : Dexilant, Kirkland/acétaminophène, D-Tabs, DIN inconnu | Xuefeng |
| Tests unitaires | Repository avec un **faux DAO** et une **fausse API** : chaque cas de `ResultatIdentification` | Xuefeng |
| Tests instrumentés | DAO avec une base Room en mémoire | Xuefeng |
| Tests sur appareil | Mêmes scénarios sur **Samsung (One UI)** et **Pixel 10 (Android natif)** | Les deux |

### Matrice de compatibilité (`docs/tests/compatibilite.md`)

| Scénario | Samsung S25 Ultra | Pixel 10 |
|---|---|---|
| **Démo :** lancer l'app, permission caméra | | |
| **Démo :** scanner Dexilant, DIN identifié par l'API | | |
| **Démo :** confirmation du médicament et lecture vocale | | |
| **Démo :** enregistrer le médicament et la lecture, afficher « Mes médicaments » | | |
| Scanner un pot rond d'ordonnance (en tournant) | | |
| Lampe automatique / bouton | | |
| Lecture vocale des 8 phrases de test | | |
| Mode avion : produit en cache / jamais vu (après ajout du cache) | | |
| Historique, photo fixe et saisie manuelle du numéro (après le 9 déc.) | | |
| Favoris et filtres par catégorie (amélioration future) | | |
| Particularités du système (Auto Blocker, antivirus, voix par défaut…) | | |

---

## 6. Plan des 3 prochaines semaines

### Semaine 1 — Fondations (26 nov. au 2 déc.)

**Objectif atteint :** contrat, maquettes, diagrammes, squelette Compose et navigation en place dans `main`. La PR du thème accessible et des composants communs est relue puis fusionnée avant les branches de fonctionnalités.

| Tâche | Qui | Livrable |
|---|---|---|
| Valider ensemble le contrat (section 3) et le mettre dans `docs/contrat.md` | Les deux | PR approuvée par les deux |
| Créer le projet Android et la navigation entre les cinq écrans | Isabelle | Projet qui compile sur les deux téléphones |
| Thème accessible et composants communs (gros bouton, carte, liste) | Isabelle | `ui/theme/`, `ui/composants/` |
| Maquettes des 5 écrans, ER et diagrammes de classes | Xuefeng | `docs/maquettes/`, `docs/uml/` |

### Semaine 2 — Parcours de démonstration (3 au 9 déc.)

**Objectif :** la démo complète du 9 déc. fonctionne : caméra/DIN → API Santé Canada → confirmation et voix → enregistrement dans « Mes médicaments ». Répétition ensemble le 8 déc.

| Tâche | Qui | Livrable |
|---|---|---|
| Client Retrofit DPD, DTO, `identifier()` et règle de concordance | Xuefeng | Tests avec fausse API et faux DAO ; cas principaux de `ResultatIdentification` |
| Tables Room nécessaires à la démo, DAO, `AppDatabase`, `AppContainer` | Xuefeng | `enregistrerMedicament()`, `ajouterLecture()` |
| Écran « Mes médicaments » : liste accessible et état vide | Xuefeng | Écran relié aux `Flow` Room, utilisation des composants communs |
| Écran Lire : CameraX, permission, analyse du texte, `extraireNumeros()` et `VoteurNumeros` | Isabelle | DIN stable transmis au ViewModel |
| Écran Confirmation et TextToSpeech | Isabelle | Résultat confirmé puis lu à voix haute |
| Branchement entre `LireViewModel` et `LisMoiRepository` | Les deux | Parcours complet du pot à l'enregistrement |
| Première matrice de compatibilité sur Samsung et Pixel | Les deux | Résultats des scénarios de démo |

La saisie manuelle du numéro et la photo fixe ne sont pas des blocages de la démo ; elles reviennent en semaine 3 si le temps le permet.

### Semaine 3 — Finition et remise (10 au 15 déc.)

**Objectif :** compléter les fonctions secondaires, stabiliser l'app, finaliser la documentation et la vidéo.

| Tâche | Qui | Livrable |
|---|---|---|
| Cache hors ligne : `ProduitReference`, `IngredientReference` et rafraîchissement après 30 jours | Xuefeng | Scan répété ou mode avion sans reproposer l'API |
| Diagrammes PNG, journal des défis et partie du rapport | Xuefeng | Documents prêts pour la remise |
| Écran Historique et réécoute d'une lecture | Isabelle | Liste des lectures reliée aux `Flow` |
| Photo fixe et saisie manuelle du numéro | Isabelle | Solutions de repli quand la caméra ne lit pas l'étiquette |
| Tests complémentaires et matrice de compatibilité complétée | Les deux | `docs/tests/compatibilite.md` |
| Vidéo de démonstration et rapport final | Les deux | Remise avant le 15 déc. |

### Vidéo de démonstration (fin de la S3)

- **Durée :** conforme aux consignes du cours ; scénario enregistré ensemble, en classe ou en appel vidéo.
- **Enregistrement :** enregistreur d'écran du Samsung (Isabelle) ; Xuefeng filme le pot en même temps avec le Pixel pour montrer le geste.
- **Scénario principal :** Accueil → Lire → scan du Dexilant → identification → confirmation vocale → enregistrement → « Mes médicaments ». Le Historique, le cache hors ligne, la photo fixe et la saisie manuelle sont ajoutés si la version finale les inclut.

---

## 7. Point d'équipe chaque semaine

À la fin de chaque semaine (15 minutes) :
1. Qu'est-ce qui est fusionné dans `main` ?
2. Quels défis noter dans le journal ? Quelles différences entre Samsung et Pixel ?
3. Quelque chose bloque ? On réajuste la semaine suivante.

**Filet de sécurité :** si la S2 prend du retard, on reporte d'abord le cache hors ligne, l'Historique, la photo fixe et la saisie manuelle, mais jamais le cœur : **caméra/DIN → API → confirmation → voix → enregistrement**.

## 8. Améliorations futures (rappel)

Les éléments suivants ne sont pas comptés dans la démo du 9 déc. ni dans la remise minimale du 15 déc. ; ils seront présentés comme évolutions possibles du produit :

- Table `Rappel` et rappels WorkManager programmés. (La table `Prise`, le bouton « Pris » et l'alerte de double dose sont traités dans la présente remise.)
- Reconnaissance et association du code-barres UPC/pharmacie.
- Parcours complet des produits naturels NPN (client LNHPD et suppléments).
- Favoris et filtres de l'historique par catégorie.
- Accessibilité TalkBack approfondie et tests complémentaires après la remise.

---

## Annexe — Réponses à la revue de Xuefeng (27 nov.)

| # | Point | Décision |
|---|---|---|
| 1 | Classes de données non définies | Définies : section 3.1 à 3.3 |
| 2 | `identifierMedicament()` sans texte lu | Devenue `identifier(numero, texteLu)` |
| 3 | Contrat d'erreur absent | `ResultatIdentification` + tableau des messages + correspondance situation → cas : réponse vide, timeout, erreur HTTP, ingrédients introuvables (3.3) ; délai réseau 10 s |
| 4 | Types | `drugCode: Int` ; `Flow` depuis Room, `StateFlow` dans les ViewModels ; mise à jour automatique |
| 5 | « 4 DIN validés » | Corrigé : 3 DIN valides + 1 DIN mal lu rejeté |
| 6 | Flux Git incomplet | Section 4 : branche, PR, revue sous 24 h, squash and merge, suppression de branche, fusion de `main` en cas de retard |
| 7 | Fichiers partagés | Section 2 |
| 8 | Clé Gemini | Gemini retiré de la version de base ; aucune clé en S1–S3 |
| 9 | Rôle de Xuefeng | Confirmé : couche de données complète + écran Mes médicaments |
| 10 | ViewModels et composants communs | ViewModel par propriétaire d'écran ; composants communs à Isabelle (section 2) |
| 11 | Tests unitaires | Section 5 |
| 12 | Code-barres et historique | Révisé le 2 déc. : colonne `codeBarres`, favoris et filtres restent des améliorations futures ; les méthodes correspondantes sont marquées hors périmètre de la démo |
| 13 | Cas limites | Tableau 3.3 ; saisie manuelle et photo fixe sont reportées en S3 si le temps le permet ; la voix anglaise reste un objectif de finition |
| 14 | Chemin NPN | `ProduitNaturelNonPrisEnCharge` peut être conservé comme état de repli, mais le parcours NPN complet est reporté en amélioration future |
| 15 | Vidéo de mi-parcours | Section 6 |
| 16 | Format des maquettes | draw.io (`.drawio` + `.png`) |
| 17 | SDK et versions | Section 4 |
| 18 | Détail S4–S6 | Reste au niveau du résumé |
| 19 | Converter Retrofit | kotlinx.serialization, pas Gson (section 4) |
| 20 | Concentration | `concentrationTexte` (brut) + `concentration: Double?` (3.2) |
| 21 | Dépendance data/ → lecture/ | `TypeNumero`, `NumeroTrouve` et `normaliser()` déplacés dans `model/` (3.4) |
| 22 | Dépôt public ou privé | Public, confirmé ; tableau Permis / Interdit (section 4) |
| 23 | Versions | Numéros exacts fixés dans `libs.versions.toml` ; mise à jour par PR (section 4) |
| 24 | Suppression et catégories | `Medicament.produitId` en RESTRICT ; catégories par défaut par `RoomDatabase.Callback` (3.2) |
| 25 | Nom du package commun | `model/` (anglais, comme `data/` et `ui/`) au lieu de `modele/` |
| 26 | Tests de `normaliser()` | Isabelle, puisque l'entrée OCR est de son côté (section 5) |
| — | Proposition : deux appareils | Acceptée : matrice de compatibilité Samsung / Pixel |
| — | Proposition : écran Mes médicaments | Acceptée : Xuefeng |
