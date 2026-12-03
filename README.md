<img src="assets/icon.svg" width="64" height="64" alt="Notix" />

# Notix

Notix ist eine lokale Android-App zur Verwaltung von Fächern, Lehrkräften und Schulnoten.
Noten werden als deutsche Notenstufen und 0–15 Punkte gespeichert. Fächer- und Gesamtdurchschnitte werden gewichtet berechnet.

## Bauen

Voraussetzungen: Android SDK 37 und JDK 17 oder neuer.

```powershell
.\gradlew.bat assembleDebug
```

Die APK liegt anschließend unter `app/build/outputs/apk/debug/app-debug.apk`.

Die geplante Weiterentwicklung für BW- und Berufsschulnoten steht in [ROADMAP.md](ROADMAP.md).
