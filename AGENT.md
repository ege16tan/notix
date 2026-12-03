# Notix – Status & Arbeitsplan

## Projekt
Persönliche Schulnoten-Verwaltungs-App (nativ Android, Kotlin, Jetpack Compose Material 3 Expressive).
Ziel: Android 17 (API 37) only (`minSdk = targetSdk = compileSdk = 37`), rein lokal, Clean Architecture, Room + Hilt.

## Was bisher gemacht wurde
- [x] Plan/Architektur ausgearbeitet (siehe `README`/Plan): Projektstruktur, Datenbank-Schema (Teacher/Subject/Grade + M:N Subject↔Teacher), UDF-ViewModels, M3-Expressive-Screens, Type-Safe Navigation.
- [x] Umgebung geprüft:
  - SDK vorhanden: `platforms/android-37.0`, build-tools 35/36.
  - Gradle 9.9.0 (Wrapper-Distribution vorhanden), JDK 25 (Temurin) verfügbar, JDK 17/21 ebenfalls.
  - AGP 9.5.1, Kotlin 2.4.21, KSP 2.3.13, Room 2.8.5, Compose BOM 2026.09.00, Navigation Compose 2.10.2, kotlinx-serialization/coroutines gecacht.
- [ ] **Code noch nicht geschrieben** – bisher nur Planung/Umgebungsprüfung.

## Offene Punkte / Blocker
1. **Hilt fehlt im Gradle-Cache.** Es wurde kein `com.google.dagger:hilt-android` (oder `hilt-compiler`) gefunden. Entweder:
   - Netzwerk-Zugriff für den ersten Build (Gradle lädt Hilt nach), oder
   - auf reine manuelle DI (AppContainer) bzw. Koin umstellen, um offline zu bleiben.
   → Empfehlung: beim ersten Build Netzwerk erlauben und Hilt cachen; alternativ manuelle DI als Fallback.
2. **M3 Expressive-Komponenten prüfen**: `FlexibleBottomSheet`, `FloatingActionButtonGroup`/Menu-FAB, `LoadingIndicator` müssen in der Compose-Version 2026.09.00 verfügbar sein – API-Namen beim Implementieren verifizieren.
3. **Type-Safe Navigation**: `navigation-compose 2.10.2` + `kotlinx-serialization` Plugin korrekt verdrahten.
4. **Build & Release**: sobald Code steht, Debug-/Release-Build, Signierung (Keystore), GitHub-Repo + Release mit APK.

## Nächste Schritte (in dieser Reihenfolge)
1. `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `app/build.gradle.kts` anlegen (minSdk=37).
2. AndroidManifest, Theme, `NotixApplication` (`@HiltAndroidApp`), `MainActivity`.
3. Domain-Modelle & Enums (`GradeLevel` 1+…6− ↔ 0–15, `GradeType`, `SubjectColor`).
4. Room: Entities, `Converters`, DAOs, `NotixDatabase` (exportSchema=true).
5. Repositories + Hilt-Module + `CalculateAveragesUseCase`.
6. ViewModels (UDF: `UiState` + Events) für Dashboard, Fach-Detail, Lehrer, Note-Editor.
7. Compose-UI: Theme (Dynamic Color, Spring-Physics), Dashboard (Hero-Card + Grid + Menu-FAB), Fach-Detail, BottomSheets/Dialoge.
8. Strings/Ressourcen, Edge-to-Edge, `collectAsStateWithLifecycle`.
9. Unit-Tests (`GradeLevel`-Mapping, Durchschnittsrechnung).
10. Build prüfen (`./gradlew assembleDebug`), dann Release-APK, GitHub-Release.

## Hinweis
Keine Dateien außer `AGENT.md` wurden bisher erstellt. Fortsetzung beim nächsten Mal mit dem Gradle-Setup.
