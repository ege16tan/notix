# Notix Roadmap

Diese Roadmap verbindet die aktuelle Notix-App mit den Funktionen, die bei modernen Noten-Apps üblich sind, und berücksichtigt die Besonderheiten von Baden-Württemberg und der Berufsschule.

## Recherche-Ergebnisse

Öffentliche Noten-Apps zeigen wiederkehrende Bausteine: Dashboard mit Gesamt- und Fachschnitt, Schuljahre und Halbjahre, Fächer und Lehrkräfte, Prüfungen, frei konfigurierbare Prüfungs- und Fachgewichtungen, Statistiken, Zielnoten, Notenverlauf, Kalender, Hausaufgaben und Export. Die [Notenapp](https://play.google.com/store/apps/details?gl=de&hl=de&id=com.notenapp) beschreibt diese Funktionen öffentlich. Ihre [FAQ zur Bewertung](https://www.notenapp.com/faqs/) unterscheidet zwischen Gewichtung nach Prüfungsart, Einzelprüfung und Fach.

[Schuno](https://www.schuno.app/de/) zeigt zusätzlich ein gutes Modell für Zeiträume, Fachgewichtungen, Faktoren pro Note, Kernfachschnitt, Zielnoten, Notenverlauf und transparente Berechnungen. Diese Funktionen sind gute Vorbilder für Notix, ohne die Apps technisch nachzubauen.

## Baden-Württemberg: Notensystem

Die [Notenbildungsverordnung Baden-Württemberg](https://www.landesrecht-bw.de/bsbw/?docId=jlr-NNLBW00007BBD&query=JURISLINK%3A%22NotBildV+BW%22) ist die zentrale Grundlage für Leistungsbewertung. Für Notix bedeutet das:

- deutsche Notenskala 1 bis 6: sehr gut bis ungenügend
- interne Dezimalwerte wie 2,3 oder 3,7 können gespeichert werden
- Zeugnisnoten werden als ganze Noten behandelt
- Plus-/Minus-Tendenzen müssen getrennt von der Hauptnote gespeichert werden
- Rundung, Abschneiden und Anzeige müssen konfigurierbar sein

## Baden-Württemberg: Berufsschule

Die Regeln hängen vom Bildungsgang und Ausbildungsberuf ab. Die offizielle Broschüre [Berufliche Bildung in Baden-Württemberg](https://km.baden-wuerttemberg.de/fileadmin/redaktion/m-km/intern/PDF/Publikationen/Berufliche_Bildung/2025_Berufliche_Bildung_in_BW.pdf#page=8) nennt unter anderem Fächer, Lernfelder, Wirtschaftskompetenz, Projektkompetenz und berufsfachliche Kompetenz.

Die [Berufsschulordnung § 5](https://www.landesrecht-bw.de/bsbw/document/jlr-NNLBW00007E10NN00000000009) regelt unter anderem:

- Pflichtbereichsnoten zählen grundsätzlich für Versetzung und Berufsschulabschlussprüfung; Religionslehre ist ausgenommen.
- In berufsfachlicher Kompetenz und Projektkompetenz sind pro Schuljahr zusammen mindestens acht Klassenarbeiten vorgesehen.
- Jahreszeugnisse werden jedes Jahr ausgestellt; im zweiten und dritten Ausbildungsjahr gibt es zusätzlich Halbjahreszeugnisse.
- Im ersten Ausbildungsjahr wird normalerweise kein Halbjahreszeugnis ausgestellt.
- Am Ausbildungsende gibt es ein Abschlusszeugnis oder ein Abgangszeugnis.

Weitere wichtige Regeln:

- [§ 10 Anmeldenoten](https://www.landesrecht-bw.de/bsbw/document/jlr-BerSchulAPVBWpP10): Anmeldenoten werden aus den Leistungen des Schuljahres gebildet und als ganze Noten angegeben.
- [§ 12 Prüfungsdurchführung](https://www.landesrecht-bw.de/bsbw/document/jlr-BerSchulAPVBWpP12): Prüfungen können Dezimalnoten verwenden; Bewertungen können zu einer Note auf eine Dezimalstelle zusammengeführt werden.
- [§ 13 Prüfungsergebnis](https://www.landesrecht-bw.de/bsbw/document/jlr-BerSchulAPVBWpP13) und [§ 14 Zeugnis](https://www.landesrecht-bw.de/bsbw/document/jlr-BerSchulAPVBWpP14): Endnoten, Durchschnitt und Zeugnis müssen getrennt abgebildet werden.

Notix darf deshalb keine einzige feste Berufsschulformel hardcodieren. Stattdessen braucht die App Berechnungsprofile pro Schulart und Bildungsgang.

## Datenmodell für den Berufsschulmodus

```text
SchoolYear
├── Period (Halbjahr, Schuljahr, Abschlusszeitraum)
├── EducationTrack (allgemein, duale Berufsschule, AVdual, Berufskolleg ...)
├── Subject
│   ├── LearningField
│   ├── CompetenceArea
│   └── SubjectWeight
├── Assessment
│   ├── AssessmentType
│   ├── Factor
│   ├── Date
│   ├── PreliminaryGrade
│   └── ExamGrade
└── CalculationProfile
    ├── GradeScale
    ├── RoundingRule
    ├── InclusionRules
    └── WeightingRules
```

## Roadmap nach Priorität

### P0 – schnell und standardmäßig

- [x] Anzeigeeinstellung für Note oder Punkte dauerhaft speichern
- [x] Schuljahr und Halbjahr als Zeitraum anlegen
- [x] Fächer, Lehrkräfte und Noten im aktiven Zeitraum filtern
- [x] Prüfungsarten mit frei wählbarem Faktor speichern
- [x] Berechnung im Detail anzeigen: Werte, Faktoren und Ergebnis
- [x] deutsche Noten 1–6 mit Dezimalwerten und Plus-/Minus-Tendenzen
- leere, fehlerhafte und abgeschlossene Zeiträume sauber behandeln
- [x] lokaler JSON-Export; Wiederherstellung folgt mit dem Import-Assistenten

### P1 – Berufsschule BW

- [x] Berechnungsprofil-Grundlage „Berufsschule Baden-Württemberg"
- [x] Lernfelder und Kompetenzbereiche
- [x] Berufsfachliche Kompetenz, Projektkompetenz und Wirtschaftskompetenz (als Kompetenzbereich auswählbar)
- [x] Klassenarbeit, Kompetenzfeststellung, Projekt, mündliche Leistung, Prüfung und Praxis
- [x] Anmeldenote, Prüfungsnote und Endnote getrennt berechnen
- [x] Jahreszeugnis und Halbjahreszeugnis als Zeiträume vorbereiten
- [ ] Pflichtbereich, Wahlpflichtbereich, Zusatzqualifikation und Religion getrennt ausweisen
- [ ] Regeln pro Ausbildungsberuf anpassbar machen

### P2 – hilfreiche Auswertung

- [x] Notenverlauf als Diagramm
- [x] Zielnote pro Fach und für den Gesamtschnitt (Fachdialog)
- [x] „Welche Note brauche ich?“
- bestes und schwierigstes Fach
- Warnung bei fehlenden oder zu wenigen Bewertungen
- Vergleich nach Zeitraum
- Zeugnisansicht mit nachvollziehbarer Berechnung

### P3 – Alltag und Export

- Prüfungstermine und Erinnerungen
- Stundenplan und Räume
- Hausaufgaben und To-dos
- [x] JSON- und CSV-Export; PDF-Export folgt
- verschlüsseltes Backup
- optionaler Gerätewechsel ohne Konto
- Widgets und Schnellzugriff zum Eintragen einer Note

## Empfohlene App-Struktur

1. **Dashboard:** Gesamtschnitt, aktueller Zeitraum, letzte Noten, nächste Prüfungen.
2. **Fächer:** Fachschnitt, Gewichtung, Lehrkräfte, Lernfelder und Notenverlauf.
3. **Note hinzufügen:** Wert, Notenart, Faktor, Datum, Beschreibung und optionaler Anhang.
4. **Berechnung:** Jede Rechnung mit Zwischenschritten sichtbar.
5. **Zeugnis:** Anmeldenoten, Prüfungsnoten, Endnoten und Durchschnitt.
6. **Einstellungen:** Schulart, Bildungsgang, Notensystem, Rundung, Datenschutz und Backup.

## Annahmen

- Notix bleibt lokal und benötigt kein Konto.
- Die BW-Berufsschulregeln werden als Profile umgesetzt, weil nicht jeder Ausbildungsberuf dieselbe Berechnung verwendet.
- Schulische Regeln können von der App nur unterstützt, nicht verbindlich ersetzt werden. Die Nutzer sollen das Berechnungsprofil mit den Vorgaben ihrer Schule abgleichen.
