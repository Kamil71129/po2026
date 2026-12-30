# Gra Strategiczna 4X

Projekt zaliczeniowy z przedmiotu **Programowanie Obiektowe** (temat nr 25).
Autorzy: **Kamil Pałka**, **Aleksander Nowakowski**.

---

## Opis gry

Turowa gra strategiczna typu **4X** rozgrywana na losowo generowanej mapie heksagonalnej (współrzędne osiowe `q, r`) przeciwko przeciwnikowi sterowanemu przez AI:

- **eXplore (Eksploracja):** odkrywanie mapy pokrytej mgłą wojny, różne typy terenów (`ROWNINA`, `LAS`, `GORY`, `WODA`) o odmiennych kosztach ruchu i premiach do obrony, wyszukiwanie najkrótszej ścieżki algorytmem **Dijkstry** z odkrywaniem pól po drodze.
- **eXpand (Ekspansja):** zakładanie nowych osad jednostką `Osadnik`, przejmowanie niebronionych osad wroga.
- **eXploit (Eksploatacja):** gospodarka oparta na 4 zasobach (`ZYWNOSC`, `PRODUKCJA`, `NAUKA`, `ZLOTO`), rozbudowa osad, tematyczne budynki (`Spichlerz`, `Biblioteka`, `Koszary`, `Targowisko`), leczenie rannych jednostek za Żywność oraz drzewko technologii z zależnościami i zachowywaniem postępu badań.
- **eXterminate (Eksterminacja):** walka wręcz (`Wojownik`, `Zwiadowca`, `Osadnik`) i dystansowa (`Lucznik` o zasięgu 2 pól, strzelający również nad wodą), z uwzględnieniem premii jednostek, terenu i zbadanych technologii.

### Warunki zwycięstwa
1. **Zwycięstwo militarne** — wyeliminowanie wszystkich jednostek oraz przejęcie wszystkich osad przeciwnika.
2. **Zwycięstwo naukowe** — zbadanie wszystkich technologii z aktualnego drzewka technologii.

---

## Wymagania i uruchomienie

Wymagane środowisko: **Java 21** oraz **Maven** (zależności: `Gson 2.11.0`, `JavaFX 21.0.5`, `JUnit 4.13.1`).

### 1. Wersja konsolowa (tekstowa)
- W **IntelliJ IDEA**: uruchom metodę `main()` w klasie `gra.Main`.
- Gra oferuje kolorową mapę heksagonalną (ANSI), menu startowe (nowa gra / kontynuacja zapisu), proste numerowane menu `0–6`, komendy tekstowe oraz dziennik zdarzeń.

### 2. Wersja graficzna (GUI JavaFX)
- W **IntelliJ IDEA**: uruchom metodę `main()` w klasie **`gra.gui.Launcher`** *(klasa startowa pozwala uruchomić JavaFX bezpośrednio bez ręcznego ustawiania opcji VM)*.
- Z wiersza poleceń (w katalogu `projekt/`):
  ```bash
  mvn javafx:run
  ```

### 3. Testy jednostkowe
Z katalogu `projekt/`:
```bash
mvn test
```
Projekt zawiera **57 testów jednostkowych JUnit** obejmujących logikę modelu (`gra.model`), persystencję i konfigurację JSON (`gra.persystencja`) oraz warstwę widoku i kontrolera (`gra.widok`).

---

## Architektura i struktura pakietów

Projekt rozdzielono na niezależne warstwy — **model (`gra.model`) nie ma żadnych zależności od widoku konsolowego, JavaFX ani biblioteki Gson**:

```text
projekt/
├── pom.xml
├── uml/                                ← diagramy PlantUML (przypadki użycia, sekwencji, klas, obiektów)
└── src/
    ├── main/
    │   ├── java/gra/
    │   │   ├── Main.java               ← punkt wejścia wersji konsolowej i konfiguracja gry startowej
    │   │   ├── model/                  ← logika domenowa 4X (mapa, jednostki, walka, osady, badania, AI, wątki)
    │   │   ├── persystencja/           ← zapis/odczyt stanu gry JSON (DTO) oraz loader konfiguracji technologii
    │   │   ├── widok/                  ← warstwa prezentacji konsolowej (WidokGry, WidokKonsolowy, KontrolerGry, MenuKonsolowe)
    │   │   └── gui/                    ← warstwa prezentacji JavaFX (Launcher, GraApp, GraController, DrzewkoTechnologiiController, PanelOsadyWidok, IkonyMapy)
    │   └── resources/
    │       ├── technologie.json        ← domyślna konfiguracja drzewka technologii
    │       └── gra/gui/                ← widoki FXML (glowny-widok.fxml, drzewko-technologii.fxml) i arkusz styl.css
    └── test/java/gra/                  ← testy jednostkowe JUnit (model, persystencja, widok)
```

### Zastosowane wzorce projektowe i mechanizmy PO
- **MVC / architektura warstwowa** — wyraźne rozdzielenie modelu (`gra.model`), persystencji (`gra.persystencja`) oraz dwóch wymiennych warstw prezentacji (`gra.widok` i `gra.gui`).
- **Observer (`Obserwowany` / `Obserwator`)** — `SilnikGry` powiadamia zarejestrowane widoki (`WidokKonsolowy`, `GraController`) o każdej zmianie stanu gry bez znajomości konkretnej implementacji widoku.
- **Factory (`FabrykaJednostek`)** — centralne tworzenie polimorficznych podklas `Jednostka` (`Wojownik`, `Zwiadowca`, `Osadnik`, `Lucznik`) na podstawie `TypJednostki`.
- **Strategy (`StrategiaAI` / `ProstaStrategiaAI`)** — wymienna logika podejmowania decyzji przez gracza komputerowego (badania, osady, budynki, rekrutacja, leczenie, walka, eksploracja).
- **Repository + DTO (`RepozytoriumStanuGry` / `StanGryZapisJson` / `*Dane`)** — płaskie obiekty transferu danych (`StanGryDane`, `HeksDane`, `GraczDane`, `JednostkaDane`, `OsadaDane`) eliminują cykle referencji (`Heks <-> Jednostka`) oraz obsługują polimorficzne odtwarzanie jednostek w JSON.
- **Wielowątkowość i synchronizacja** — `WatekTuryAI` (`implements Runnable`) wykonuje turę przeciwnika AI asynchronicznie, a dostęp do stanu w `SilnikGry` oraz migawka zapisu w `StanGryZapisJson` są chronione przez `synchronized`.

---

## Zewnętrzna konfiguracja drzewka technologii

Drzewko technologii nie jest zaszyte na sztywno w kodzie — definiuje się je w formacie JSON:
- Domyślna konfiguracja znajduje się w zasobach projektu: [`src/main/resources/technologie.json`](src/main/resources/technologie.json).
- Można ją nadpisać lub rozszerzyć **bez rekompilacji projektu**, umieszczając własny plik `technologie.json` w katalogu roboczym uruchomienia gry.
- Wczytywaniem i walidacją pliku (sprawdzenie duplikatów kodów, poprawności zależności `wymaganeKody` i wartości liczbowych) zajmuje się `gra.persystencja.KonfiguracjaTechnologiiJson`.

---

## Diagramy UML

Wszystkie diagramy projektowe (PlantUML `.puml`) znajdują się w katalogu [`uml/`](uml/README.md), w tym:
- diagram przypadków użycia (`01-przypadki-uzycia.puml`),
- diagramy sekwencji (`02-sekwencja-ruch-i-walka.puml`, `02-sekwencja-zakonczenie-tury.puml`),
- przegląd architektury i modułowe diagramy klas (`03-diagram-klas-architektura.puml`, `03a`–`03e`),
- diagram obiektów (`04-diagram-obiektow.puml`).
