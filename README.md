![Jason Bird — Object-oriented Java text adventure](docs/assets/cover.png)

# Java Text Adventure — Jason Bird e il Teschio di Cristallo

Object-oriented Java text adventure with a Swing terminal UI, developed for the *Advanced Programming Methods* (*Metodi Avanzati di Programmazione*) course at the **University of Bari Aldo Moro** (Academic Year 2022–2023).

[Maven `pom.xml`](Consegna_MAP_NicolaMastromarino_RobertoRotunno/adventure/adventure/pom.xml) · [Original Project Report (DOCX, Italian)](Consegna_MAP_NicolaMastromarino_RobertoRotunno/DOCUMENTAZIONE_JASON_BIRD.docx)

---

## Overview

Co-authored by **Nicola Mastromarino** and **Roberto Rotunno**, *Jason Bird e il Teschio di Cristallo* is an interactive Italian-language exploration and puzzle game demonstrating modular OOP design, natural-language command parsing, timed state transitions, and HTTP weather integration using the Java standard library.

---

## Architecture & Game Mechanics

The Maven project under [`Consegna_MAP_NicolaMastromarino_RobertoRotunno/adventure/adventure/`](Consegna_MAP_NicolaMastromarino_RobertoRotunno/adventure/adventure) has **zero external third-party dependencies** (`java.*` and `javax.swing.*` only):

- `com.mycompany.adventure` — Core `Engine`, abstract `GameDescription` contract, and file/token utilities (`Utils`).
- `games` — Concrete adventure story graph (`JasonBirdEilTeschioDiCristallo`: `7` interconnected rooms, interactive containers, traps, and a Caesar-cipher scroll decryption puzzle).
- `parser` — Stopword-filtered Italian command parser (`Parser`, `ParserOutput`) supporting `13` command types (`CommandType`).
- `type` — Domain model entities (`Room`, `AdvObject`, `AdvObjectContainer`, `Command`, `Inventory`).
- `timer` — Real-time `20`-minute curse countdown (`TimerController`, `TimerBoundary`), extendable via in-game potion items.
- `swing` — Desktop GUI console (`Terminal`, `SwingOutputStream`) redirecting standard output and command input.
- `rest` — Startup HTTP client (`Weather`) querying Open-Meteo (`api.open-meteo.com`) to reflect live day/night conditions.

---

## Build & Execution

The [`pom.xml`](Consegna_MAP_NicolaMastromarino_RobertoRotunno/adventure/adventure/pom.xml) configuration specifies **Java 20** (`maven.compiler.source` / `target = 20`; source files compile cleanly on **JDK 17+**) and sets `swing.Terminal` as the main class (`com.mycompany.adventure.Engine` also exposes a console `main` method).

Run commands from the Maven project directory so relative resource paths (`./resources/stopwords` and `./resources/pergamena`) resolve properly:

```bash
cd Consegna_MAP_NicolaMastromarino_RobertoRotunno/adventure/adventure
mvn compile
java -cp target/classes swing.Terminal
```

*(Note: `pom.xml` does not configure a `Main-Class` manifest entry for `java -jar`, so launching via `-cp target/classes swing.Terminal` or `mvn exec:java` is recommended.)*

### Runtime Requirements & Caveats

- **Desktop Display:** `swing.Terminal` requires an active graphical display environment (non-headless).
- **Network Connectivity at Startup:** `Terminal` invokes `rest.Weather.getWeather()` synchronously during initialization against `https://api.open-meteo.com` (keyless public endpoint) and throws an uncaught `RuntimeException` if the host is offline.
- **Licensing:** Academic coursework repository ( Nicola Mastromarino & Roberto Rotunno ); no standalone open-source `LICENSE` file is bundled.
