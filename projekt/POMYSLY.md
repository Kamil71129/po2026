# Pomysły na dalszy rozwój projektu (Gra Strategiczna 4X)

Lista opcjonalnych ulepszeń do wdrożenia w kolejnych krokach (obecna wersja konsolowa jest już kompletna i w pełni działa — 50/50 testów JUnit, UML zsynchronizowany z kodem).

## Małe ulepszenia rozgrywki (ok. 3–10 min każde)

- [ ] **Tematyczne bonusy dla budynków** (`Osada.obliczPrzychod()` + opisy w `MenuKonsolowe`):
  - `Spichlerz` → `+4 Żywności/turę`
  - `Biblioteka` → `+3 Nauki/turę`
  - `Koszary` → `+4 Produkcji/turę`
  - `Targowisko` → `+4 Złota/turę`
  - dowolny inny budynek wpisany komendą → domyślny bonus (`+2 Produkcji, +1 Nauki`)
- [ ] **Mądrzejsze AI — leczenie jednostek i budowa budynków** (`ProstaStrategiaAI`):
  - leczenie rannych jednostek AI za `10 Żywności` (gdy `HP <= maxHP - 20`),
  - stawianie budynków w osadzie AI, gdy ma nadmiar Produkcji i Złota.
- [ ] **Menu startowe przy uruchomieniu gry** (`Main` / `MenuKonsolowe`):
  - gdy `zapis_gry.json` istnieje na dysku, wybór na starcie: `[1] Nowa gra` / `[2] Kontynuuj zapisaną grę`.
- [ ] **Losowa mapa w każdej nowej partii** (`Main`):
  - zachować `utworzGreStartowa()` ze stałym ziarnem `2026L` (pod deterministyczne testy),
  - dodać przeciążenie z losowym ziarnem (`System.currentTimeMillis()`) dla rozgrywki z `main()`.
- [ ] **Wiele slotów zapisu (opcjonalnie)** (`StanGryZapisJson` / `MenuKonsolowe`):
  - zapisywanie w katalogu `zapisy/` (już dodanym do `.gitignore`), np. `zapisy/autosave.json` + własne nazwy zapisów.

## Większe rozszerzenie (opcjonalne)

- [ ] **GUI w JavaFX (`gra.gui`)** — druga, wymienna warstwa prezentacji obok `gra.widok` (bez zmian w `gra.model`):
  - dopisanie zależności JavaFX `21.0.5` + `javafx-maven-plugin 0.0.8` do `projekt/pom.xml` (tak jak w `lab/pom.xml`),
  - `GraApp` + `GraController implements WidokGry` (z `Platform.runLater(...)` pod wątek `WatekTuryAI`),
  - klikalna plansza z sześciokątów (`Polygon`) z kolorami terenów, mgłą wojny, podświetlaniem ścieżki z `znajdzNajkrotszaSciezke()` oraz paskami HP z `getMaksymalnePunktyZycia()`,
  - osobne okno modalne `DrzewkoTechnologiiController` (drugi kontroler jak w PDF),
  - dopisanie pakietu `gra.gui` do `projekt/uml/03-diagram-klas.puml`.

## Przed samym oddaniem

- [ ] Uzupełnić `projekt/README.md` o krótki opis gry, instrukcję uruchomienia (`gra.Main`, `mvn test`), strukturę pakietów i listę zastosowanych wzorców projektowych.
- [ ] Usunąć ten plik roboczy (`POMYSLY.md`) albo zamienić na notatkę w dokumentacji, jeśli nie będzie już potrzebny.
