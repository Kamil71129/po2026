# Pomysły na dalszy rozwój projektu (Gra Strategiczna 4X)

Lista ulepszeń do wdrożenia w kolejnych krokach (obecna wersja konsolowa jest już kompletna i w pełni działa — 56/56 testów JUnit, UML zsynchronizowany z kodem).

## Uwagi od prowadzącego (priorytet)

- [x] **Wyniesienie drzewka technologii do pliku konfiguracyjnego JSON** (łatwe aktualizacje i dodawanie nowych technologii bez rekompilacji kodu):
  - plik konfiguracyjny `src/main/resources/technologie.json` (plus obsługa opcjonalnego zewnętrznego pliku `technologie.json` obok gry),
  - zapisanie w JSON zarówno metadanych (`kod`, `nazwa`, `kosztNauki`, `wymaganeKody`, `opisEfektu`), jak i efektów liczbowych (`bonusAtaku`, `bonusObrony`, `bonusyPrzychodu`),
  - publiczny `record DefinicjaTechnologii` + konstruktor `DrzewkoTechnologii(List<DefinicjaTechnologii>)` i metody liczące bonusy w `gra.model` (nadal zero importów Gsona w modelu!),
  - loader `KonfiguracjaTechnologiiJson` w `gra.persystencja` z walidacją (brak duplikatów, istniejące `wymaganeKody`, obsługa `BladPersystencjiException`),
  - wstrzykiwanie wczytanego `DrzewkoTechnologii` w `Main` do `SilnikGry` oraz `StanGryZapisJson`,
  - testy jednostkowe w `KonfiguracjaTechnologiiJsonTest` (domyślna konfiguracja, własny JSON z nową technologią w silniku i zapisie, błędny plik JSON).
- [x] **Rozdzielenie dużego diagramu klas (`03-diagram-klas.puml`) na kilka mniejszych, czytelniejszych plików** (`03-diagram-klas-architektura.puml`, `03a-diagram-klas-model-mapa-i-jednostki.puml`, `03b-diagram-klas-model-silnik-i-rozwoj.puml`, `03c-diagram-klas-persystencja.puml`, `03d-diagram-klas-widok-i-kontroler.puml`).

## Małe ulepszenia rozgrywki (ok. 3–10 min każde)

  - [x] **Tematyczne bonusy dla budynków** (`Osada.obliczPrzychod()` + opisy w `MenuKonsolowe`):
  - `Spichlerz` → `+4 Żywności/turę`
  - `Biblioteka` → `+3 Nauki/turę`
  - `Koszary` → `+4 Produkcji/turę`
  - `Targowisko` → `+4 Złota/turę`
  - dowolny inny budynek wpisany komendą → domyślny bonus (`+2 Produkcji, +1 Nauki`)
- [x] **Mądrzejsze AI — leczenie jednostek i budowa budynków** (`ProstaStrategiaAI`):
  - leczenie rannych jednostek AI za `10 Żywności` (gdy `HP <= maxHP - 20`),
  - stawianie pseudolosowych budynków w osadzie AI, gdy ma nadmiar Produkcji i Złota.
- [x] **Menu startowe przy uruchomieniu gry** (`Main`):
  - gdy `zapis_gry.json` istnieje na dysku, wybór na starcie: `[1] Nowa gra` / `[2] Kontynuuj zapisaną grę` (z bezpiecznym fallbackiem do nowej gry przy błędzie wczytania).
- [x] **Losowa mapa w każdej nowej partii** (`MapaHeksagonalna` / `Main`):
  - przeniesiono generator losowej mapy do `MapaHeksagonalna.utworzMapeLosowa(promien, ziarnoMapy, polaStartowe)` (SRP),
  - zachowano `Main.utworzGreStartowa()` ze stałym ziarnem `2026L` (pod deterministyczne testy),
  - dodano przeciążenie `Main.utworzGreStartowa(long ziarnoMapy)` wywoływane z `System.currentTimeMillis()` w `main()`.
- [ ] **Wiele slotów zapisu (opcjonalnie)** (`StanGryZapisJson` / `MenuKonsolowe`):
  - zapisywanie w katalogu `zapisy/` (już dodanym do `.gitignore`), np. `zapisy/autosave.json` + własne nazwy zapisów.
- [x] **Wybór rozmiaru mapy przy starcie / nowej grze (opcjonalnie)** (`GraController` / `Main`):
  - domyślnie w GUI mapa ma promień `5` (`91` pól) z automatycznym centrowaniem planszy,
  - dodać dialog wyboru rozmiaru mapy (Mała `37` / Średnia `61` / Duża `91` pól) przy starcie gry lub kliknięciu `Nowa gra`.
- [ ] **Wyniesienie budynków do `budynki.json` + dodatkowe budynki (opcjonalnie, po GUI)** (`Osada` / `KonfiguracjaBudynkowJson`):
  - przeniesienie definicji budynków (koszt, bonusy przychodu, opis) do pliku JSON i dodanie kilku nowych typów budynków.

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
