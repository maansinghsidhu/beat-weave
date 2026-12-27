# Informativa sulla Privacy — BeatWeave

**Data di Efficacia:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Applicazione:** BeatWeave (`com.northfield.beatweave`)  
**Contatto di Supporto:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Architettura Offline-First e Zero Account Forzati
BeatWeave è progettato per funzionare **al 100% offline** per impostazione predefinita. I tuoi romanzi, le schede beat di Blake Snyder, i grafici delle relazioni dei personaggi, i timer per i word-sprint e le serie di scrittura sono archiviati localmente sul tuo dispositivo in un database Room SQLite sul dispositivo e nelle preferenze Jetpack DataStore. BeatWeave non richiede **alcuna creazione obbligatoria di account** e mostra **zero pubblicità di terze parti**.

## 2. Politica sui Permessi
BeatWeave richiede **zero permessi di runtime sensibili** (nessuna geolocalizzazione, microfono, contatti o permessi di memorizzazione persistente). Quando scegli di scansionare una scheda fisica o di importare/esportare un file di manoscritto, BeatWeave utilizza il Selettore Foto di sistema senza permessi (`PickVisualMedia`) e il Framework di Accesso all'Archiviazione (`OpenDocument` / `FileProvider`) in modo che venga acceduto solo al file o all'immagine esatti che selezioni esplicitamente.

## 3. Accesso Opzionale con Google e Sincronizzazione Cloud (Pro)
Se accedi facoltativamente con Google in **Studio Vault**, BeatWeave utilizza Google Credential Manager e Firebase Authentication (tenant Identity Platform `beat-weave-kc2dx`) per autenticare il tuo account e sincronizzare i tuoi record di storie (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, preferenze e riassunti di audit IA) su un database Cloud Firestore isolato per tenant (`beat-weave`) sotto il tuo percorso utente privato `/users/{uid}/`. Puoi disconnetterti o continuare offline in qualsiasi momento.

## 4. Auditor di Continuità Opzionale Gemini 2.5 Flash (Pro)
Quando invochi esplicitamente **Run Beat-Gap Audit** o **Scan Index Card**, BeatWeave invia il JSON del tuo beat-sheet corrente o l'immagine della scheda indice selezionata a Firebase AI Logic di Google (`gemini-2.5-flash`) esclusivamente per restituire diagnosi di continuità o trascrivere la tua scheda. Quando è offline o non configurato, BeatWeave esegue diagnosi strutturali locali deterministiche sul dispositivo senza trasmettere dati.

## 5. Google Play Billing
Gli abbonamenti opzionali (`beatweave_pro_monthly`, `beatweave_pro_yearly`) e gli sblocchi a vita (`beatweave_pro_lifetime`) sono gestiti esclusivamente da Google Play Billing. Northfield Software LTD non riceve né memorizza mai i dettagli della tua carta di pagamento.

## 6. Conservazione ed Eliminazione dei Dati
I dati delle storie locali rimangono sul tuo dispositivo finché non elimini un progetto o disinstalli l'app. Per richiedere l'eliminazione dei record Firestore sincronizzati sul cloud opzionali, contatta `maanindersinghsidhu@gmail.com`.
