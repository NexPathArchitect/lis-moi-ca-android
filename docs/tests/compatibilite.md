# Matrice de compatibilité — Lis-moi ça

> Tests sur deux appareils réels et un émulateur. `minSdk 26`, `targetSdk` / `compileSdk 37`.
> Les captures conservées pour le rapport sont floutées (aucun nom de patient).

## 1. Appareils de test

| Appareil | Système | Réalisé par | Type de test |
|---|---|---|---|
| Pixel 10 (`frankel`, `57021FDCR006AQ`) | Android 17 (Android natif) | Xuefeng | Instrumenté + manuel |
| Samsung Galaxy S25 Ultra | One UI 9 (version Android non relevée) | Isabelle | Manuel sur vrais pots |
| Émulateur `Medium_Phone_API_37.0` (`emulator-5554`) | Android 17 / API 37 | Xuefeng | Instrumenté + interface |
| Machine de développement (JVM) | — | Xuefeng | Tests unitaires |

## 2. Scénarios par appareil

Légende : ✅ vérifié · ⚠️ partiel ou limité · ⏭️ amélioration future / non livré · — non vérifié.

| Scénario | Samsung S25 Ultra | Pixel 10 |
|---|---|---|
| Lancer l'app, permission caméra | ✅ | ✅ |
| Scanner un produit, DIN identifié par l'API | ✅ vrais pots (Dexilant `02354950`, D-Tabs `00821772`, Apo-Indapamide `02245246`) | ⚠️ saisie manuelle + un emballage de supplément reconnu |
| Confirmation du médicament et lecture vocale | ✅ | ✅ synthèse `fr-CA` (Wi-Fi) |
| Enregistrer le médicament et la lecture, liste / historique | ✅ | — boucle complète non revérifiée sur Pixel |
| Pot rond tourné (OCR trois images) | ✅ | — |
| Lampe automatique / bouton | ✅ automatique + bouton | ✅ bouton ; automatique ⏭️ observation à poursuivre |
| Lecture des phrases de test à la voix | — | — |
| Mode avion : produit en cache / jamais vu | ⏭️ cache hors ligne non livré | ⏭️ cache hors ligne non livré |
| Historique, saisie manuelle du numéro | ✅ historique conservé après migration | ✅ saisie manuelle validée (8 chiffres) |
| Particularités système (Auto Blocker, voix par défaut…) | ✅ Auto Blocker désactivé temporairement | ⚠️ TalkBack lit les textes français avec la voix du système |

## 3. Tests automatisés

| Lot | Exécution | Résultat |
|---|---|---|
| Tests unitaires JVM | Machine de développement, 17 classes | 115 tests, 0 échec, 0 erreur ; Room et API remplacés par des simulacres internes |
| Tests instrumentés | Émulateur API 37 + Pixel 10 | 7 tests (6 DAO + 1 contexte d'application), 0 échec, 0 erreur |
| Migration Room 1 → 2 | Samsung S25 Ultra, ancienne base v1 avec lectures | ✅ l'app démarre sans désinstallation, anciennes lectures conservées dans l'Historique |

## 4. Limites et cas non couverts

- Le Pixel 10 n'a pas revérifié la boucle complète avec un vrai pot : OCR caméra → identification → enregistrement → liste / historique visibles. La reconnaissance des vrais médicaments a été faite sur Samsung.
- Le naturel de la voix `fr-CA` sur les longues phrases et l'écoute complète TalkBack par une personne restent des contrôles non bloquants.
- Stabilité de la lampe automatique en éclairage moyen : seuil et moyenne glissante validés sur Samsung ; observation à poursuivre.
- iOS et autres marques Android non testés.
- NPN / produits naturels non pris en charge dans cette version.
