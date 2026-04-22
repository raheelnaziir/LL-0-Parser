# LR(0) Parser Simulator

A complete Java Swing application for visualizing and simulating LR(0) parsing.

---

## Features

- **Grammar Input** — Enter any context-free grammar; includes 3 preset examples
- **LR(0) DFA Construction** — Full canonical item set construction with CLOSURE and GOTO
- **Visual DFA** — Graph-based diagram showing states (I0, I1, ...) with dot-notation items and labeled transitions
- **Zoom & Pan** — Mouse wheel zoom, right-click drag to pan, +/- keyboard shortcuts
- **ACTION/GOTO Table** — Auto-generated LR(0) parsing table with color-coded entries
- **Conflict Detection** — Reports shift-reduce and reduce-reduce conflicts clearly
- **Real-Time Simulation** — Animates transitions with Start / Pause / Step / Reset controls

---

## Requirements

- Java 11 or later (JDK)
- Download from: https://adoptium.net

---

## How to Run

### Option A — Prebuilt JAR (fastest)
```bash
java -jar LR0ParserSimulator.jar
```

### Option B — Shell script (Linux/macOS)
```bash
chmod +x run.sh
./run.sh
```

### Option C — Batch script (Windows)
```
run.bat
```

### Option D — Manual compile
```bash
# Compile
find src -name "*.java" | xargs javac -d out

# Run
java -cp out lr0parser.Main
```

---

## Grammar Format

One rule per line. Use `|` for alternatives. Separate all symbols with spaces.

```
E -> E + T | T
T -> T * F | F
F -> ( E ) | id
```

Rules:
- First production's LHS becomes the start symbol
- Terminals = any symbol not used as a LHS
- The tool automatically augments: adds `E' -> E`

---

## DFA Controls

| Control              | Action                  |
|----------------------|-------------------------|
| Mouse Wheel          | Zoom In / Out           |
| Right-Click + Drag   | Pan                     |
| `+` / `-` keys       | Zoom In / Out           |
| `0` key              | Reset view              |
| ⊙ button             | Reset view              |

---

## Parsing Table Legend

| Entry  | Meaning                              |
|--------|--------------------------------------|
| `sN`   | Shift to state N                     |
| `rN`   | Reduce using production N            |
| `acc`  | Accept                               |
| number | GOTO state (non-terminal transitions)|
| blank  | Error                                |

---

## Project Structure

```
LR0ParserSimulator/
├── src/
│   └── lr0parser/
│       ├── Main.java               ← Entry point
│       ├── model/
│       │   ├── Grammar.java        ← CFG representation & parser
│       │   ├── Production.java     ← Single production rule
│       │   ├── Item.java           ← LR(0) item with dot position
│       │   ├── State.java          ← DFA state (set of items)
│       │   ├── DFA.java            ← Canonical item set builder
│       │   └── ParserTable.java    ← ACTION/GOTO table generator
│       ├── gui/
│       │   ├── MainWindow.java     ← Main application frame
│       │   ├── GrammarInputPanel.java  ← Grammar text input
│       │   ├── DFACanvas.java      ← DFA graph renderer (zoom/pan)
│       │   ├── ParsingTablePanel.java  ← Table view
│       │   └── SimulationPanel.java    ← Animation controls
│       └── util/
│           └── DFALayout.java      ← State layout algorithm
├── out/                            ← Compiled classes
├── LR0ParserSimulator.jar          ← Runnable JAR
├── run.sh                          ← Linux/macOS launcher
├── run.bat                         ← Windows launcher
└── README.md
```

---

## Sample Grammars

**Grammar 1 — Simple Arithmetic:**
```
E -> E + T | T
T -> id
```
Expected: 6 states, no conflicts

**Grammar 2 — Full Arithmetic:**
```
E -> E + T | T
T -> T * F | F
F -> ( E ) | id
```
Expected: 12 states, no conflicts

**Grammar 3 — Ambiguous (shows conflicts):**
```
E -> E + E | id
```
Expected: shift-reduce conflicts detected

---

## OOP Design

| Class            | Responsibility                                 |
|------------------|------------------------------------------------|
| `Grammar`        | Parse input text; store productions/symbols   |
| `Production`     | Single `A -> B C` rule                        |
| `Item`           | `A -> B . C` with dot position                |
| `State`          | A DFA state (closure set of items)            |
| `DFA`            | CLOSURE/GOTO, builds full automaton           |
| `ParserTable`    | Builds ACTION/GOTO; detects conflicts         |
| `DFACanvas`      | Custom Swing renderer with zoom/pan           |
| `MainWindow`     | Application shell, ties everything together  |
| `SimulationPanel`| Timer-driven animation controller            |
| `DFALayout`      | BFS-based positional layout for states       |
