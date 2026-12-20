# Stores: F-Droid und Zapstore

Nur für Voilà Speech. Texte und Bilder liegen in `fastlane/metadata/android/`, die Bilder entstehen aus
`store-listing/`. Wie, steht in [store-images.md](store-images.md).

## Eine neue Version veröffentlichen

1. Voilà-eigene Änderungen stehen im `CHANGELOG.md` direkt unter `## [Unreleased]`, ohne Leerzeile darüber.
2. Vor dem Tag in Voilà: `fastlane/metadata/android/{en-US,de-DE}/changelogs/<versionCode>.txt` (höchstens 500 Zeichen).
   Haben sich Texte oder Bilder geändert, auch diese in `fastlane/metadata/android/`.
3. Version und Tag entstehen in Volla Speech und kommen von dort (siehe `CLAUDE.md`). Das Release-Workflow baut,
   signiert und veröffentlicht auf GitHub. `scripts/voila-release-notes.sh` hängt Voilàs eigene Einträge an die Notes.
4. Nach jedem Release veröffentlicht der Workflow „Zapstore“ (`.github/workflows/zapstore.yml`) die Version dort und
   wartet, bis sie gelistet ist. Schlägt er fehl, bleibt das GitHub-Release davon unberührt: Ursache beheben und
   `gh workflow run zapstore.yml` starten. Kontrolle: `scripts/zapstore.sh check`.
5. Danach per PR die Voilà-Einträge aus „Unreleased“ unter die Überschrift der neuen Version verschieben. Vergisst man
   es, werden sie trotzdem nicht doppelt angekündigt.

## Zapstore einrichten (einmalig, nur der Entwickler selbst)

`scripts/zapstore.sh` starten, im Terminal und mit dem Release-Keystore zur Hand. Der Assistent fragt nach

- der Quelle: den vorgeschlagenen Link auf das GitHub-Repository übernehmen,
- Keystore-Datei und Passwort: das beweist, dass die App dem Entwickler gehört,
- dem Nostr-Schlüssel: am besten eine `bunker://`-Adresse aus einer Signier-App, sonst `nsec`,
- „Publish … now?“: „Publish now“, vorher zeigt er eine Vorschau,
- künftigen Versionen: siehe nächster Abschnitt.

Keystore, Passwort, `nsec` und Bunker-Adresse nie an eine KI geben oder committen (`.env` ist ignoriert). Der Nachweis
gilt zwei Jahre, dann den Assistenten erneut starten.

### Veröffentlichen über GitHub (einmalig)

Zapstore will neue GitHub-Versionen selbst übernehmen, hat es bei 0.6.0 aber nicht getan. Darum veröffentlicht GitHub
Actions mit einem eigenen Nostr-Schlüssel (Delegate). Er darf Versionen veröffentlichen, aber nicht ändern, wem die App
gehört.

1. `node scripts/zapstore-key.mjs` erzeugt den Schlüssel, legt den geheimen Teil ungesehen als GitHub-Secret
   `ZAPSTORE_SIGN_WITH` ab und zeigt nur den öffentlichen Teil (`npub1…`).
2. `scripts/zapstore.sh` starten, bei der Frage nach künftigen Versionen „Set up CI/CD publishing (advanced)“ wählen,
   diesen `npub` einfügen, dann Keystore und den eigenen Nostr-Zugang angeben.
3. `gh workflow run zapstore.yml` veröffentlicht die neueste fertige Version.

Schlüssel verloren oder bekannt geworden: Schritte 1 und 2 wiederholen, der neue ersetzt den alten.

## Beta-Versionen

`versionName = "0.5.0-beta1"`, eigener (höherer) `versionCode`, Tag `v0.5.0-beta1`. Das Release-Workflow macht daraus
ein Pre-Release. Die endgültige Version bekommt wieder einen höheren `versionCode`.

- **F-Droid:** `CurrentVersionCode` bleibt auf der stabilen Version, die Beta steht als zusätzlicher Eintrag in
  `Builds`. Angeboten wird sie nur, wer in F-Droid für die App Beta-Versionen erlaubt.
- **Zapstore:** übernimmt nur fertige Versionen. Betas gibt es auf GitHub.

## F-Droid

Das Rezept liegt in `fdroid/app.voilaspeech.yml`, eingereicht wird es als Merge Request bei
https://gitlab.com/fdroid/fdroiddata (`metadata/app.voilaspeech.yml`), zuerst am 20.12.2026 als
[!63297](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/63297). Der Workflow „F-Droid“
(`.github/workflows/fdroid.yml`) baut die App in F-Droids Umgebung und vergleicht sie mit dem veröffentlichten Release.
Nur wenn beide gleich sind, erscheint die App dort mit unserer Signatur. Neue Versionen findet F-Droid selbst über die
Tags `vX.Y.Z`.
