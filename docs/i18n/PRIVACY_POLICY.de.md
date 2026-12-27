# Datenschutzrichtlinie — BeatWeave

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Anwendung:** BeatWeave (`com.northfield.beatweave`)  
**Support-Kontakt:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Offline-First-Architektur & Keine erzwungenen Konten
BeatWeave ist so konzipiert, dass es standardmäßig **100 % offline** funktioniert. Ihre Romane, Blake-Snyder-Beat-Karten, Figurenbeziehungsdiagramme, Wort-Sprint-Timer und Schreib-Streaks werden lokal auf Ihrem Gerät in einer Room-SQLite-Datenbank auf dem Gerät und Jetpack-DataStore-Einstellungen gespeichert. BeatWeave erfordert **keine obligatorische Kontoerstellung** und zeigt **keinerlei Werbung von Drittanbietern**.

## 2. Berechtigungsrichtlinie
BeatWeave fordert **keinerlei sensible Laufzeitberechtigungen** an (keinen Standort, kein Mikrofon, keine Kontakte oder dauerhaften Speicherberechtigungen). Wenn Sie sich entscheiden, eine physische Karte zu scannen oder eine Manuskriptdatei zu importieren/exportieren, verwendet BeatWeave den berechtigungsfreien System-Foto-Picker (`PickVisualMedia`) und das Storage Access Framework (`OpenDocument` / `FileProvider`), sodass nur auf die exakte Datei oder das Bild zugegriffen wird, die/das Sie ausdrücklich auswählen.

## 3. Optionale Google-Anmeldung & Cloud-Synchronisierung (Pro)
Wenn Sie sich optional mit Google im **Studio Vault** anmelden, verwendet BeatWeave den Google Credential Manager und Firebase Authentication (Identity Platform Mandant `beat-weave-kc2dx`), um Ihr Konto zu authentifizieren und Ihre Aufzeichnungen (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, Einstellungen und KI-Audit-Zusammenfassungen) mit einer mandantenisolierten Cloud Firestore-Datenbank (`beat-weave`) unter Ihrem privaten Benutzerpfad `/users/{uid}/` zu synchronisieren. Sie können sich jederzeit abmelden oder offline fortfahren.

## 4. Optionaler Gemini 2.5 Flash Continuity Auditor (Pro)
Wenn Sie explizit **Run Beat-Gap Audit** oder **Scan Index Card** aufrufen, sendet BeatWeave Ihre aktuelle Beat-Sheet-JSON oder das ausgewählte Indexkarten-Bild an Googles Firebase AI Logic (`gemini-2.5-flash`), ausschließlich um Kontinuitätsdiagnosen zurückzugeben oder Ihre Karte zu transkribieren. Im Offline- oder unkonfigurierten Zustand führt BeatWeave deterministische lokale Strukturdiagnosen auf dem Gerät durch, ohne Daten zu übertragen.

## 5. Google Play Billing
Optionale Abonnements (`beatweave_pro_monthly`, `beatweave_pro_yearly`) und lebenslange Freischaltungen (`beatweave_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Zahlungskartendaten.

## 6. Datenspeicherung & Löschung
Lokale Story-Daten verbleiben auf Ihrem Gerät, bis Sie ein Projekt löschen oder die App deinstallieren. Um die Löschung optionaler, in der Cloud synchronisierter Firestore-Datensätze zu beantragen, wenden Sie sich an `maanindersinghsidhu@gmail.com`.
