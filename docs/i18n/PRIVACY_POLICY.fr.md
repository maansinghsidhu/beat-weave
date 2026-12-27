# Politique de confidentialité — BeatWeave

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Application :** BeatWeave (`com.northfield.beatweave`)  
**Contact de support :** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Architecture 100 % hors ligne et absence de comptes forcés
BeatWeave est conçu pour fonctionner **100 % hors ligne** par défaut. Vos romans, cartes de battement Blake Snyder, graphiques de relations de personnages, minuteurs de sprint et séries d'écriture sont stockés localement sur votre appareil dans une base de données Room SQLite et les préférences Jetpack DataStore. BeatWeave ne requiert **aucune création de compte obligatoire** et n'affiche **aucune publicité tierce**.

## 2. Politique d'autorisations
BeatWeave ne demande **aucune autorisation sensible à l'exécution** (pas de localisation, de microphone, de contacts ou de stockage persistant). Lorsque vous choisissez de scanner une carte physique ou d'importer/exporter un fichier de manuscrit, BeatWeave utilise le sélecteur de photos système sans autorisation (`PickVisualMedia`) et le cadre d'accès au stockage (`OpenDocument` / `FileProvider`) afin que seul le fichier ou l'image exact que vous sélectionnez explicitement soit accessible.

## 3. Connexion Google facultative et synchronisation cloud (Pro)
Si vous choisissez de vous connecter avec Google dans **Studio Vault**, BeatWeave utilise Google Credential Manager et Firebase Authentication (locataire Identity Platform `beat-weave-kc2dx`) pour authentifier votre compte et synchroniser vos enregistrements d'histoires (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, préférences et résumés d'audit IA) vers une base de données Cloud Firestore isolée par locataire (`beat-weave`) sous votre chemin utilisateur privé `/users/{uid}/`. Vous pouvez vous déconnecter ou continuer hors ligne à tout moment.

## 4. Auditeur de continuité facultatif Gemini 2.5 Flash (Pro)
Lorsque vous invoquez explicitement **Run Beat-Gap Audit** ou **Scan Index Card**, BeatWeave envoie le JSON de votre feuille de battement actuelle ou l'image de la carte d'index sélectionnée à Firebase AI Logic de Google (`gemini-2.5-flash`) uniquement pour renvoyer des diagnostics de continuité ou transcrire votre carte. Hors ligne ou non configuré, BeatWeave exécute des diagnostics structurels locaux déterministes sur l'appareil sans transmettre de données.

## 5. Google Play Billing
Les abonnements facultatifs (`beatweave_pro_monthly`, `beatweave_pro_yearly`) et les déblocages à vie (`beatweave_pro_lifetime`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte de paiement.

## 6. Conservation et suppression des données
Les données d'histoires locales restent sur votre appareil jusqu'à ce que vous supprimiez un projet ou désinstalliez l'application. Pour demander la suppression des enregistrements cloud Firestore synchronisés facultatifs, contactez `maanindersinghsidhu@gmail.com`.
