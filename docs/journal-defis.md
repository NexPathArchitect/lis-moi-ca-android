# Lis-moi ça — Journal des défis

**Projet final — Développement mobile Android (A26)** · Isabelle Easton · Xuefeng Hu
**Dernière mise à jour :** 7 décembre 2026

Ce journal note chaque défi rencontré, sa cause, la solution essayée et le résultat, comme demandé pour le rapport.
Les captures doivent être **floutées** (aucun nom de patient) avant d'être ajoutées au dépôt public.

Légende du résultat : ✅ réglé · 🔄 en cours · ⏭️ reporté (amélioration future)

---

## 1. Tests de faisabilité (12 au 21 novembre)

| Date | Défi | Cause | Solution essayée | Résultat | Capture |
|---|---|---|---|---|---|
| 12 nov. | Google Lens ne donne pas une mesure fiable de l'OCR | L'IA de Lens résume et filtre le texte | Tests refaits avec l'app d'exemple officielle ML Kit (`vision-quickstart`) | ✅ Mesures fiables de l'OCR brut | à ajouter |
| 12 nov. | Dosage invisible sur une seule photo | Courbure du pot rond | Lecture continue en tournant le pot ; accumulation des fragments lus | ✅ Le `LireViewModel` garde les 10 derniers fragments (2 déc.) | à ajouter |
| 12 nov. | DIN mal lu avec le flash (`00321772` au lieu de `00821772`) | Reflet sur le plastique brillant | Validation par l'API (liste vide = DIN invalide) ; vote sur 3 images | ✅ API : liste vide confirmée ; vote codé et testé (2 déc.) | à ajouter |
| 12 nov. | DIN sans le mot « DIN », imprimé à la verticale | Mise en page des étiquettes | Recherche des nombres de 8 chiffres, puis validation par l'API | ✅ `extraireNumeros()` (2 déc.) | — |
| 12 nov. | Numéro d'ordonnance, lot, UPC, téléphone pris pour un DIN | Autres nombres sur l'étiquette | Ne garder que les nombres d'exactement 8 caractères | ✅ Test `autresNombresIgnores` | — |
| 13 nov. | Peu de texte lu en direct (dosage « 30- », ingrédient absent) | Résolution d'analyse de 640×480 | Résolution d'analyse plus haute | ✅ 1920×1080 demandé dans `ApercuCamera` (le téléphone plafonne à 1088×1088) | à ajouter |
| 13 nov. | Clavier et objets lus en arrière-plan | Champ de la caméra trop large | Guider l'utilisateur pour que le pot remplisse l'écran | ✅ Message « Approchez le pot et tournez-le lentement » | à ajouter |
| 13 nov. | Texte illisible en faible lumière (acétaminophène, 3 images/s) | Manque de lumière | Lampe ; photo fixe pour l'enregistrement | 🔄 Bouton de lampe fait (2 déc.) ; photo fixe après la démo | à ajouter |
| 14 nov. | Confusions lettres/chiffres : `OO605778`, `800T6452`, `bIN` | Erreurs de l'OCR | Table de correction (`CorrectionsOcr`) ; étiquette « DIN » tolérante | ✅ Tests `lettresOAuLieuDeZeros`, `npnAvecTAuLieuDe1`, `etiquetteDinMalLue` | à ajouter |
| 14 nov. | NPN lu à l'envers (`2991008 NdN`) | Texte vertical | Analyser l'image tournée | ⏭️ NPN complet reporté | à ajouter |
| 14 nov. | Chiffres de l'UPC mal lus par l'OCR | Code-barres lu comme du texte | ML Kit Barcode Scanning (lu instantanément) | ⏭️ Code-barres reporté | — |
| 14 nov. | Marque maison (Kirkland) ≠ nom dans la base (Vita Health) | Produit fabriqué par un autre labo | Comparer l'ingrédient actif et la concentration, pas la marque | 🔄 Règle de concordance dans `identifier()` (Xuefeng) | — |
| 14 nov. | La base DPD contient elle-même des fautes (« COMPIRMÉS ») | Saisie dans la base | Comparaison de noms tolérante | 🔄 `identifier()` (Xuefeng) | — |
| 14 nov. | Unités variées : UI, IU, 1U, UNIT, Unité, mcg, µg ; « 10 000 » et « 1,000 » | Étiquettes et base différentes | Fonction `normaliser()` | ✅ 7 tests JUnit (2 déc.) | — |
| 14 nov. | Fiches LNHPD en anglais seulement | Langue de soumission du fabricant | Traduction ML Kit ou voix anglaise | ⏭️ Reporté avec les NPN | — |
| 21 nov. | Voix : « 1 000 UI » lu « 1 zéro zéro zéro U-I », « 1000 » lu « dix zéro zéro » | Espaces et contexte des nombres | Convertir les nombres en lettres ; « unités internationales » | 🔄 `preparerPourVoix()` à coder | à ajouter |
| 21 nov. | Voix : « D-TABS » épelé « D-T-A-B-S » | Nom de marque en majuscules | Mettre les noms de marque en minuscules | 🔄 `preparerPourVoix()` | — |
| 21 nov. | Voix : « ONCE DAILY » prononcé en français | Posologie en anglais | Voix anglaise ou dictionnaire de posologie | 🔄 `preparerPourVoix()` | — |

## 2. Environnement de développement

| Date | Défi | Cause | Solution essayée | Résultat |
|---|---|---|---|---|
| 13 nov. | Le projet d'exemple ML Kit ne compile pas | Incompatible avec Java 25 | JVM 17 | ✅ |
| 13 nov. | Débogage USB grisé sur le Samsung | Bloqueur automatique (Auto Blocker) de Samsung | Désactivation temporaire | ✅ |
| 13 nov. | Débogage sans fil impossible au collège | Réseau Wi-Fi du collège | Câble USB | ✅ |
| 13 nov. | Avast signale l'app de développement | Faux positif : app installée hors Play Store | Appuyer sur Annuler | ✅ |

## 3. Développement (à partir du 25 novembre)

| Date | Défi | Cause | Solution essayée | Résultat |
|---|---|---|---|---|
| 30 nov. | « New Project » dans le dossier du dépôt ne crée rien | Android Studio refuse un dossier non vide sans le dire | Créer le projet dans un dossier temporaire, puis copier les fichiers dans le dépôt | ✅ |
| 30 nov. | `gradle-wrapper.jar` ignoré par Git | L'ancien `.gitignore` Java excluait tous les `*.jar` | `.gitignore` Android avec l'exception `!gradle/wrapper/gradle-wrapper.jar` | ✅ |
| 30 nov. | Fichier créé avec un nom littéral « ui.composants.X » ou dans le mauvais package | Type « File » au lieu de « Class » ; mauvais dossier au clic droit | Type « Class » avec nom pointé, clic droit sur `com.lismoica` | ✅ |
| 30 nov. | Le dossier `.git` semble absent | Dossier caché | Afficher les fichiers cachés | ✅ |
| 1er déc. | Impossible de supprimer une branche locale | On ne peut pas supprimer la branche courante | Passer sur `main` d'abord | ✅ |
| 30 nov. au 1er déc. | Les champs du DPD sont en `snake_case`, et le DIN peut commencer par un zéro | L'API expose `drug_code`, `drug_identification_number`, `brand_name`, `company_name` ; un entier perdrait le zéro initial du DIN `02354950` | DTO `@Serializable` avec `@SerialName` ; DIN conservé en `String` ; `Json { ignoreUnknownKeys = true }` | ✅ `DpdDtoTest` parse le produit, l'ingrédient, un champ inconnu et une liste vide ; essai local avec le DIN `02354950` |
| 1er déc. | Le produit et ses ingrédients viennent de deux appels API | Le DPD sépare `drugproduct/` et `activeingredient/` ; une liste produit vide correspond à un numéro inconnu | `chercherParDin()` d'abord ; une liste vide donne `NumeroInconnu` ; puis `ingredients(drugCode)` ; `DpdMapper` transforme les DTO en références locales | ✅ Branches `Identifie`, `NumeroInconnu`, `NonConcordant` et erreur réseau couvertes par les tests Repository |
| 1er déc. | Les erreurs réseau ne doivent pas remonter en exception brute à l'écran | Hôte absent, délai dépassé, erreur HTTP et annulation de coroutine sont des situations différentes ; un `catch(Exception)` global pouvait masquer l'annulation | Le Repository classe l'erreur : `UnknownHostException`/`ConnectException` donne `HorsLigneSansCache` ; `SocketTimeoutException`/`IOException`/`HttpException` donne `ErreurReseau` ; `CancellationException` relancée ; timeouts OkHttp à 10 s | ✅ Tests hors-ligne produit, hors-ligne ingrédients et dépassement de délai ; l'écran propose `Réessayer` |
| 1er déc. | Diagrammes PNG peu lisibles (lignes qui traversent les boîtes, émojis affichés □, cardinalités absentes) | Génération automatique | Corriger dans une prochaine PR | 🔄 Avant le 15 déc. |
| 2 déc. | Délais raccourcis : présentation le 9 déc., remise le 15 déc. | Calendrier du cours | Périmètre réduit au parcours cœur (plan v2.3, contrat v1.4) ; code-barres, NPN, favoris et rappels reportés | ✅ Validé par les deux |
| 2 déc. | `CorrectionsOcr` créé dans `model/lecture` au lieu de `lecture` | Clic droit sur le mauvais dossier | Supprimer (Safe delete → Refactor Anyway) et recréer au bon endroit | ✅ |
| 2 déc. | Le bouton ▶️ relance les tests au lieu d'installer l'app | Configuration « Tests » sélectionnée | Choisir la configuration « app » | ✅ |
| 2 déc. | L'aperçu caméra déborde sur la barre d'état et sur le texte | `PreviewView` (SurfaceView) ignore le découpage de Compose | Mode `COMPATIBLE` + `clipToBounds()` | ✅ |
| 2 déc. | La date d'expiration Familiprix (2027-03-10) est lue `20270310` et confirmée comme DIN | L'OCR perd les tirets ; la date est identique sur 3 images | Sans le mot « DIN »/« NPN », accepter seulement un numéro qui commence par 0 (DIN) ou 8 (NPN) | ✅ Test `dateSansTiretsIgnoree` ; 21 tests passent |
| 2 déc. | « 25 µg » lu « vingt-cinq unités » au lieu de « microgrammes » dans `preparerPourVoix()` | En Kotlin, `"µ".uppercase()` donne la lettre grecque « Μ », pas « µ » | Remplacer µ par u avant de mettre en majuscules | ✅ Erreur trouvée par un test JUnit avant d'arriver sur le téléphone |
| 2 déc. | L'app reste muette ; le bouton « Écouter encore » n'apparaît pas | Le téléphone n'était pas synchronisé avec l'ordinateur : l'ancienne version de l'app tournait encore | Reconnecter le téléphone et relancer avec la configuration « app » | ✅ La voix lit le DIN |
| 2 déc. | « DIN » prononcé comme un mot (« daïne ») par la voix Samsung | Le moteur lit les sigles comme des mots (la voix de Google Traduction l'épelait) | `preparerPourVoix()` épelle les sigles : « D. I. N. », « N. P. N. » | ✅ Tests mis à jour |
| 3 déc. | Lampe automatique : s'allume dans le noir complet, mais pas dans une pièce sombre avec un peu d'éclairage | L'exposition automatique de la caméra éclaircit l'image : luminosité moyenne mesurée d'environ 55 à 65 dans une pièce sombre (3 lux), 100 à 115 dans une pièce éclairée, 0 à 11 objectif caché | Journal Logcat pour mesurer, puis seuil remonté de 50 à 75 | ✅ Validé sur le Samsung : la lampe s'allume dans la pièce sombre et reste éteinte dans la pièce éclairée |
| 3 déc. | Lampe automatique peu fiable quand la pièce est moyennement sombre | La luminosité oscille autour du seuil ; une seule image plus claire remettait à zéro le compteur d'images sombres de suite | Moyenne glissante des 10 dernières images, seuil 80 (pas plus haut : le reflet du flash faussait la lecture pendant les tests de faisabilité) | ✅ Fonctionne parfaitement ; tests `moyennementSombre` et `pieceEclaireeAvecUneOmbre` |
| 3 déc. | Le bouton affiche « Éteindre la lampe » alors que la lampe est éteinte | L'ordre d'allumer est ignoré si la caméra n'est pas prête | Surveiller l'état réel de la lampe (`torchState`) et renvoyer l'ordre s'il ne correspond pas | ✅ |
| 3 déc. | Après avoir touché le bouton, la lampe ne s'allume plus toute seule, même dans le noir | Comportement voulu : l'utilisateur a choisi, l'app ne décide plus à sa place jusqu'à la sortie de l'écran | Confirmé par le journal (`manuelle=true`) ; à expliquer dans le guide d'utilisation | ✅ |
| 3 déc. | Le bouton « Autoriser la caméra » ne fait rien, même au premier refus | Une permission retirée dans les réglages (ou refusée deux fois) est un refus définitif : Android n'affiche plus sa fenêtre | Détecter le refus définitif (`shouldShowRequestPermissionRationale`) ; bouton « Ouvrir les réglages » ; revérifier la permission au retour (`ON_RESUME`) | ✅ Testé sur le Samsung |
| 3 déc. | Une personne qui voit mal ne lit pas les consignes à l'écran | L'écran Lire était seulement visuel | Guidage vocal : consigne, rappel toutes les 20 s, lampe, numéro trouvé, caméra refusée ; désactivé si TalkBack est actif (pas de double voix) | ✅ |
| 3 déc. | Avec la saisie manuelle, aucun texte lu pour vérifier le nom et le dosage | Pas de caméra, donc pas d'OCR | Si `texteLu` est vide, `identifier()` ne vérifie pas la concordance | ✅ Fait par Xuefeng (PR #12) |
| 6 déc. | Concordance refusée à tort pour D-Tabs, Dexilant (« 60 gélules ») et l'acétaminophène (mode d'emploi « 4 000 mg ») | Unité de l'API « Unité » non normalisée en « UI » ; « 60 G » lu dans « gélules » ; toutes les doses lues devaient correspondre | Revue de code de la PR #12 avec des textes d'étiquettes réels : unité normalisée, limite de mot dans la regex, `any` au lieu de `all` | ✅ Corrigé par Xuefeng, 5 tests de régression |
| 6 déc. | Deux PR modifient les mêmes fichiers Gradle (#11 caméra, #12 Room) | Dépendances ajoutées en parallèle | Fusion simulée avant de fusionner : garder les deux dépendances lifecycle, une seule déclaration `kotlin-serialization`, conserver KSP | ✅ Conflit résolu après fusion des deux PR |
| 5 au 7 déc. | La catégorie par défaut ne doit pas utiliser un ID en dur | `Lecture.categorieId` est une clé étrangère ; la base de test en mémoire peut insérer les catégories dans un ordre différent et l'ID auto-généré n'est pas garanti | Le callback Room insère `Médicament`, `Courrier`, `Menu`, `Autre` ; le Repository cherche `Médicament` par nom, l'insère si elle est absente, puis utilise son ID | ✅ Deux tests Repository : catégorie absente créée, catégorie existante réutilisée |
| 5 au 7 déc. | Une deuxième reconnaissance du même médicament ne doit pas créer une deuxième carte | `ProduitReference`/`IngredientReference` décrivent la référence, tandis que `Medicament` est le médicament actif de l'utilisateur ; reconnaître deux fois le même DIN ne doit pas dupliquer la carte | Index unique `type + numero` sur `ProduitReference` ; `MedicamentDao.parProduitId(produitId, actif = 1)` réutilise le médicament actif ; ingrédients remplacés par suppression/insertion ; la lecture est liée au médicament réutilisé | ✅ Test `deux lectures du même produit réutilisent le médicament` : une seule carte active, deux lectures |
| 5 au 7 déc. | Les relations entre ingrédients, médicaments et lectures doivent rester cohérentes | Une référence orpheline peut empêcher l'affichage ou violer une clé étrangère SQLite | Clés étrangères : ingrédient `CASCADE`, médicament `RESTRICT`, catégorie `RESTRICT`, lecture/médicament `SET_NULL` | ✅ Schéma compilé par KSP ; DAO médicament et lecture couverts par des tests sur base en mémoire ; aucune interface de suppression n'est prévue pour la démo |
| 5 au 7 déc. | Le type de numéro (`DIN`/`NPN`) doit être conservé entre deux lancements | Room doit relire le bon type sans dépendre du texte OCR | `TypeNumeroConverter` stocke le nom de l'énumération et le restaure avec `valueOf` | ✅ `TypeNumeroConverterTest` valide l'aller-retour entre l'énumération, la base et l'énumération |
| 7 déc. | Le cache hors-ligne complet n'est pas encore utilisé pour la démo | Le périmètre est réduit ; l'app ne relit pas encore une référence sauvegardée quand l'appareil est hors ligne | `identifier()` retourne explicitement `HorsLigneSansCache` ; le cache hors-ligne reste une amélioration future | ⏭️ Message hors-ligne et bouton `Réessayer` prêts ; limite documentée pour le rapport |
| 7 déc. | Sur le Pixel de Xuefeng (système en chinois), TalkBack lit les boutons français avec une voix chinoise | TalkBack utilise la langue du système, pas celle des textes de l'app | Limite connue : le public visé a un téléphone en français ; plus tard, marquer les textes en français (`LocaleSpan`) | ⏭️ Amélioration future |
| 2 déc. | Le vote était prévu dans `AnalyseurEtiquette`, mais le numéro et le texte lu doivent passer à l'écran Confirmation | Conception initiale | Vote déplacé dans `LireViewModel`, partagé par Lire et Confirmation | ✅ Code ; 🔄 contrat et diagrammes à aligner après la PR #8 |

### Résultats sur de vrais pots (2 déc., Samsung S25 Ultra)

| Produit | Étiquette | Numéro lu | Correct |
|---|---|---|---|
| Dexilant 30 mg | Fabricant | DIN 02354950 | ✅ |
| D-Tabs 10 000 UI | Pharmacie Jean Coutu | DIN 00821772 | ✅ |
| Apo-Indapamide | Pharmacie Jean Coutu, pénombre | DIN 02245246 | ✅ |
| Pot Familiprix | Pharmacie | date `20270310` avant la correction, ignorée après | ✅ après correction |
| Emballage de supplément (Pixel 10 de Xuefeng, 6 déc.) | Fabricant | DIN reconnu | ✅ ; saisie manuelle, voix fr-CA, lampe et réglages aussi vérifiés |

---

## Idées pour la présentation du 9 décembre

- **« Comment l'app lit un DIN » :** caméra → ML Kit → extraction → vote → `LireViewModel` → API de Santé Canada.
- **Exemples réels d'erreurs de l'OCR :** `bIN`, `OO605778`, `800T6452`, `00321772`, la date `20270310`.
- **Trois protections en couches :** correction des lettres, vote sur 3 images, validation par l'API.
- **Une décision qui a évolué :** le vote déplacé de l'analyseur vers le ViewModel (état gardé entre les écrans, vote testable sans téléphone).
