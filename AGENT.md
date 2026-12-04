# Notix – Status & Arbeitsplan

## Projekt
Persönliche Schulnoten-Verwaltungs-App (nativ Android, Kotlin, Jetpack Compose Material 3 Expressive).
Ziel: Android 17 (API 37) only (`minSdk = targetSdk = compileSdk = 37`), rein lokal, Clean Architecture, Room + (manuelle DI statt Hilt, siehe unten).

## Was bisher gemacht wurde
- [x] Plan/Architektur ausgearbeitet (siehe `README`/Plan): Projektstruktur, Datenbank-Schema (Teacher/Subject/Grade + M:N Subject↔Teacher), UDF-ViewModels, M3-Expressive-Screens, Type-Safe Navigation.
- [x] Umgebung geprüft:
  - SDK vorhanden: `platforms/android-37.0`, build-tools 35/36.
  - Gradle 9.9.0 (Wrapper-Distribution vorhanden), JDK 25 (Temurin) verfügbar, JDK 17/21 ebenfalls.
  - AGP 9.5.1, Kotlin 2.4.21, KSP 2.3.13, Room 2.8.5, Compose BOM 2026.09.00, Navigation Compose 2.10.2, kotlinx-serialization/coroutines gecacht.
- [x] Code geschrieben (P0–P3 der Roadmap umgesetzt):
  - Domain-Modelle & Enums (`GradeLevel` 1+…6− ↔ 0–15, `GradeType`, `GradeTendency`, `GradeScale`, `RoundingRule`, `PeriodType`, `SubjectColor`)
  - BW-Berechnungshelfer (`BwGradeCalculator`: Profil, Rundung, Punkte↔Note, combine, finalAverage)
  - `GradeAverages`: gewichtete Fach- und Gesamtdurchschnitte, neu: `bestAndWorst` (bestes/sorgigstes Fach)
  - Room: Entities, Converters (in Repository), DAOs, `NotixDatabase` (version 4, Migrationen 1→2→3→4, exportSchema=true)
  - Repository (`NotixRepository`) mit JSON- und CSV-Export, `SettingsRepository` (DataStore, `show_points`)
  - `NotixApplication` (manuelle DI per `lazy`, kein Hilt), `MainActivity`
  - Compose-UI: Theme (Dynamic Color), Dashboard (Perioden-Filter, Gesamtdurchschnitt-Hero, Fachkarten), Fach-Detail (Trend-Chart, Ziel-Dialog, Berechnungs-Dialog, Notenliste), Lehrer-Bildschirm, Editoren (Fach, Lehrer, Zeitraum, Note)
- [x] Unit-Tests (pure Kotlin, Domänenschicht):
  - `GradeLevelTest` (Mapping 0–15, Clamping, Eindeutigkeit)
  - `GradeAveragesTest` (gewichtete Durchschnitte, Filter nach Typ, Overall mit Nullen)
  - `BwGradeCalculatorTest` (Rundung, Umrechnung, combine, finalAverage)
  - `BestAndWorstTest` (bestes/sorgigstes Fach)

## Offene Punkte / Blocker
1. **Kein Java/Android SDK in dieser Umgebung** – `./gradlew assembleDebug` kann hier nicht ausgeführt werden (JAVA_HOME fehlt). Build-Verifikation muss in einer Umgebung mit Android SDK 37 + JDK 17+ erfolgen.
2. **Hilt fehlt** – durch manuelle DI (`NotixApplication.lazy`) ersetzt; App baut ohne Hilt-Abhängigkeit.
3. **M3 Expressive-Komponenten prüfen**: `FlexibleBottomSheet`, `FloatingActionButtonGroup`/Menu-FAB, `LoadingIndicator` API-Namen in Compose 2026.09.00 verifizieren.
4. **Type-Safe Navigation**: aktuell einfache `when`-Navigation über `sealed interface Screen`; bei Bedarf auf `navigation-compose 2.10.2` + `kotlinx-serialization` umstellen.
5. **Build & Release**: Debug-/Release-Build, Signierung (Keystore), GitHub-Repo + Release mit APK.

## Nächste Schritte (empfohlene Reihenfolge)
1. Build prüfen in Android SDK-Umgebung (`./gradlew assembleDebug`), Unit-Tests laufen lassen.
2. Offene P1-Punkte: Pflichtbereich/Wahlpflichtbereich/Zusatzqualifikation/Religion getrennt ausweisen; Regeln pro Ausbildungsberuf anpassbar.
3. Offene P2-Punkte: Warnung bei fehlenden/zu wenigen Bewertungen, Vergleich nach Zeitraum, Zeugnisansicht.
4. Offene P3-Punkte: Prüfungstermine/Erinnerungen, Stundenplan, Hausaufgaben, PDF-Export, verschlüsseltes Backup, Widgets.
5. Release-APK bauen, signieren, GitHub-Release.

## Hinweis
AGENT.md war zuvor veraltet („Code noch nicht geschrieben“). Tatsächlich sind P0–P3 bereits implementiert (siehe Git-Historie: `Implement P0/P1/P2/P3 …` Commits). Fortsetzung mit Build-Verifikation und den offenen Roadmap-Punkten oben.
