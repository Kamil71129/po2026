# Diagramy UML projektu

Tu trafiają diagramy projektowe jako pliki PlantUML (`.puml`) — tekstowo, bez eksportowania do PNG/SVG.

Zobacz sekcję **Projekt** w głównym [README](../../README.md) repozytorium — tam jest pełny opis konwencji, narzędzi i rekomendowanej kolejności diagramów.

## Spis diagramów projektu

```text
01-przypadki-uzycia.puml                    - aktorzy i przypadki użycia gry 4X
02-sekwencja-ruch-i-walka.puml              - scenariusz ruchu (Dijkstra) i starcia jednostek
02-sekwencja-zakonczenie-tury.puml          - scenariusz końca tury, wątku AI i autozapisu
03-diagram-klas-architektura.puml           - przegląd architektury MVC i relacji między pakietami
03a-diagram-klas-model-mapa-i-jednostki.puml - Model cz. 1: mapa heksagonalna, jednostki i fabryka
03b-diagram-klas-model-silnik-i-rozwoj.puml - Model cz. 2: silnik gry, rozwój, walka, AI i wątki
03c-diagram-klas-persystencja.puml          - warstwa Persystencji JSON i DTO (gra.persystencja)
03d-diagram-klas-widok-i-kontroler.puml     - warstwa Widoku i Kontrolera konsolowego (gra.widok + Main)
03e-diagram-klas-gui.puml                   - warstwa GUI JavaFX (gra.gui: FXML, CSS, ikony wektorowe)
04-diagram-obiektow.puml                    - migawka stanu obiektów w pamięci (tura 2)
```
