# Store-Bilder erzeugen: Anleitung für eine KI

So entstehen die fünf Store-Bilder von Voilà Speech in allen 65 Sprachen. Die Anleitung ist für eine KI geschrieben,
die mit Shell, `adb` und `gh` arbeitet. Das Prinzip passt auch für andere Apps.

**Werkzeug:** [Screenshot Studio](https://github.com/bernaferrari/screenshot-studio) 0.1.1 setzt echte Aufnahmen in
gestaltete Karten. Außerdem nötig: Node, Python 3, ImageMagick (`convert`, `montage`), die Noto-Sans-Schriften aller
Schriftsysteme und ein Android-Telefon mit USB-Debugging.

## Was wo liegt

| Datei | Inhalt |
| --- | --- |
| `store-listing/<Store-Sprache>/copy.json` | Titel und Text der fünf Karten; `*Wort*` wird farbig, `\n` bricht um |
| `store-listing/<Store-Sprache>/listing.json` | Name, Kurz- und Langbeschreibung |
| `store-listing/studio.json`, `gallery.json` | Sprachenliste; Karten und ihre Aufnahmen |
| `store-listing/theme.css` | Aussehen, Schriften je Schriftsystem, Rechts-nach-links |
| `store-listing/capture/languages.json` | App-Sprache → Store-Sprache und die Beispielnotiz im Bild |
| `store-listing/capture/capture.patch` | Änderungen am Code **nur für die Aufnahmen** |
| `store-listing/capture/capture.py`, `demo.sh` | Aufnahmen am Telefon, aufgeräumte Statusleiste |
| `store-listing/capture/publish.py` | Komprimiert und schreibt nach `fastlane/metadata/android/` |

## Regeln

1. **Erst zwei Sprachen, dann alle.** Deutsch und Englisch rendern, dem Nutzer zeigen, Freigabe abwarten.
2. **Nichts Privates.** Nur die eigene App aufnehmen, nie Startbildschirm oder andere Apps. Die Aufnahmen laufen mit
   offenem Mikrofon: Gesprochenes aus dem Raum kann im Bild landen, ebenso Benachrichtigungen. Jede Aufnahme ansehen,
   bevor sie gerendert oder hochgeladen wird. Unbrauchbare löschen und neu machen.
3. **Den Nutzer vorwarnen:** Das Telefon ist etwa 25 Minuten belegt. Tastatur, Sprache und Statusleiste danach
   zurückstellen.
4. **`capture.patch` kommt nie nach `main`.** Er zeigt die Sprache der Oberfläche als geladen und ausgewählt, damit
   kein Sprachpaket geladen werden muss.
5. Übersetzungen sind maschinell; das im Pull Request dazuschreiben.

## Ablauf

**1. Texte.** Für jede Sprache `copy.json` und `listing.json` schreiben, für neue Sprachen auch `studio.json` und
`languages.json` ergänzen. Titel höchstens zwei kurze Zeilen. Grenzen: Name 50, Kurztext 80, Langtext 4000 Zeichen.

**2. Aufnahme-Version bauen.** Auf einem Wegwerf-Branch `git apply store-listing/capture/capture.patch`, einen
Debug-Build machen (lokal oder über GitHub Actions, Artefakt `voila-speech-debug`) und installieren:

```bash
adb install -r --user 0 app-debug.apk
```

Passt der Patch nicht mehr, die Stellen von Hand nachziehen. Er bewirkt: Die Tastatur folgt der App-Sprache statt der
Systemsprache (auch die Schreibrichtung), und `--ez languages true` öffnet direkt die Sprachenseite.

**3. Aufnehmen.** In eine Arbeitskopie, damit keine Rohbilder ins Repo geraten:

```bash
mkdir -p /tmp/shots && cp -r store-listing /tmp/shots/
```

```bash
adb shell settings get secure default_input_method
```

```bash
sh store-listing/capture/demo.sh on
```

```bash
python3 store-listing/capture/capture.py /tmp/shots/store-listing fr ar
```

Die gemerkte Tastatur aus dem zweiten Befehl wird in Schritt 7 gebraucht. Stimmen die zwei Probesprachen, denselben
Befehl ohne Sprachen im Hintergrund starten: Er nimmt alle fehlenden auf. Mikrofon-Erlaubnis und mindestens ein
Sprachpaket müssen vorher da sein. Die Position der Enter-Taste gilt für 1080 × 2400 Pixel und steht oben in
`capture.py`.

**4. Aufnahmen prüfen.** Je Ansicht eine Übersicht bauen und ansehen:

```bash
montage /tmp/shots/store-listing/*/raw/phone/04-everywhere.png -tile 13x5 -geometry 150x+4+4 /tmp/shots/check.jpg
```

Achten auf: erkannten Text im Sprachfenster, Benachrichtigungen, Systemknöpfe, falsche Sprache, fehlende Spiegelung
bei Arabisch, Persisch, Hebräisch und Urdu. Zum Wiederholen `capture.py` mit genau diesen Sprachen aufrufen.

**5. Rendern.** Etwa zehn Sekunden je Sprache, alle zusammen im Hintergrund:

```bash
cd /tmp/shots && npm install screenshot-studio@0.1.1 && npx screenshot-studio export --gallery phone
```

Eine Sprache allein: `--locale fr-FR`. Danach die Titelzeilen aller Sprachen ansehen: nichts überlappt, nichts läuft
aus dem Bild, Satzzeichen stehen auf der richtigen Seite.

**6. Übernehmen.** Zurück im Repo:

```bash
python3 store-listing/capture/publish.py /tmp/shots/store-listing
```

Das prüft die Textlängen und legt je Sprache fünf JPGs ab. Nur PNG und JPG sind für F-Droid erlaubt; als PNG wären es
rund 260 MB statt etwa 40 MB. Dann Branch, Pull Request, Checks, wie in `CLAUDE.md`.

**7. Aufräumen.** Normale App-Version installieren, dann:

```bash
sh store-listing/capture/demo.sh off
```

```bash
adb shell cmd locale set-app-locales app.voilaspeech --user 0 --locales '""'
```

```bash
adb shell ime set --user 0 <gemerkte Tastatur>
```

## Stolperfallen

- **Tastatur zeigt die Systemsprache:** Der Tastatur-Dienst folgt der App-Sprache nicht von selbst; dafür ist der Patch.
- **Erste Sprache nach dem Wechsel falsch:** Die App muss neu starten, und die Tastatur darf erst nach den App-Seiten
  aktiv werden. `am force-stop` schaltet sie ohnehin ab.
- **Grünes Mikrofon-Symbol in der Statusleiste:** gut fünf Sekunden warten.
- **`uiautomator dump` scheitert** an der Dauer-Animation; deshalb feste Koordinaten.
- **Urdu überlappt:** Das System nimmt Nastaliq. `theme.css` legt je Schriftsystem eine Noto-Sans-Schrift fest. Neue
  Schriften dort eintragen, hohe Schriften mit kleinerem Titel und mehr Zeilenabstand.
- **Lint bricht den Bau der Aufnahme-Version ab,** obwohl er übersetzt: `LocalContext.current.resources` nicht direkt
  in Compose lesen, sondern über eine Hilfsfunktion.
- **Karten fehlen nach dem Rendern:** Ist ein Titel zu lang, bricht der Export für diese Sprache ab („Copy does not
  fit“). Darum zählen: fünf JPGs je Sprache. Titel kürzen und die Sprache neu rendern.
- **Odia:** Die Noto-Schrift aus den Linux-Paketen setzt Vokalzeichen falsch; die richtige liegt in
  `store-listing/assets/`.
