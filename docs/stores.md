# Stores: F-Droid und Zapstore

Nur für Voilà Speech. Texte und Bilder liegen in `fastlane/metadata/android/`, die Bilder entstehen aus
`store-listing/`. Wie, steht in [store-images.md](store-images.md).

## Beta-Versionen

`versionName = "0.5.0-beta1"`, eigener (höherer) `versionCode`, Tag `v0.5.0-beta1`. Das Release-Workflow macht daraus
ein Pre-Release. Die endgültige Version bekommt wieder einen höheren `versionCode`.

- **F-Droid:** `CurrentVersionCode` bleibt auf der stabilen Version, die Beta steht als zusätzlicher Eintrag in
  `Builds`. Angeboten wird sie nur, wer in F-Droid für die App Beta-Versionen erlaubt.
- **Zapstore:** `prerelease_channel: beta` und `channel: beta` in `zapstore.yaml` für diese Veröffentlichung.

## F-Droid: Entwurf für `metadata/app.voilaspeech.yml` (nicht gebaut oder geprüft)

Einreichen als Merge Request bei https://gitlab.com/fdroid/fdroiddata, Titel `New App: app.voilaspeech`.

```yaml
Categories:
  - Keyboard & IME
License: GPL-3.0-or-later
AuthorName: AlphaMiro9
SourceCode: https://github.com/AlphaMiro9/Voila-Speech
IssueTracker: https://github.com/AlphaMiro9/Voila-Speech/issues
Changelog: https://github.com/AlphaMiro9/Voila-Speech/blob/HEAD/CHANGELOG.md
Donate: https://buymeacoffee.com/alphamiro

AutoName: Voilà Speech

RepoType: git
Repo: https://github.com/AlphaMiro9/Voila-Speech.git
Binaries: https://github.com/AlphaMiro9/Voila-Speech/releases/download/v%v/VoilaSpeech-%v.apk

Builds:
  - versionName: <Version>
    versionCode: <Code>
    commit: <voller Commit-Hash des Tags>
    subdir: app
    sudo:
      - apt-get update
      - apt-get install -y rustup openjdk-21-jdk-headless
    gradle:
      - yes
    prebuild: sed -i -e '/signingConfig = /d' build.gradle.kts
    build:
      - rustup default <feste Version>
      - rustup target add aarch64-linux-android x86_64-linux-android
    ndk: 30.0.16248370

AllowedAPKSigningKeys: 579abf7bf953191c29056a6ec4928750276a8e1b8d5e3cfedd8e109c3567d6e7

AutoUpdateMode: Version
UpdateCheckMode: Tags ^v[0-9.]+$
CurrentVersion: <stabile Version>
CurrentVersionCode: <stabiler Code>
```
