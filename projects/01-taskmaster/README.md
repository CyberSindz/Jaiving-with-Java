# TaskMaster

A desktop to-do manager built with **Java 17+ and Swing**. Add tasks with a priority, mark them done, filter them, and your list is saved automatically when you close the window.

![TaskMaster screenshot](docs/screenshot.png)

## Features

- Add tasks with a priority (LOW, MEDIUM, HIGH). Press Enter or click **Add**.
- Tasks are sorted by priority (highest first), then alphabetically.
- Toggle done with a button or by **double-clicking** a task. Delete one task, or clear all finished ones.
- Filter the view: **All / Open / Done**.
- Colour coding: HIGH priority in red, finished tasks greyed out.
- Soft pink theme. The palette is three `Color` constants at the top of `TaskMasterApp`, so re-theming is a one-minute change.
- Live status bar: "2 of 7 done | open: {LOW=1, MEDIUM=2, HIGH=2}".
- Input validation (blank titles are rejected with a dialog).
- Automatic save on close and load on start (`tasks.txt`). Corrupt lines are skipped instead of crashing.

## Run it

**Requirements:** JDK 17 or newer. Check with `javac -version`.

### In VS Code
1. Install the **Extension Pack for Java** (Microsoft).
2. `File > Open Folder...` and choose **this folder** (`projects/01-taskmaster`).
3. Open `src/TaskMasterApp.java` and click **Run** above `main` (or press `F5`).

### In a terminal

macOS / Linux / Git Bash:

```bash
cd projects/01-taskmaster
mkdir -p out
javac -d out src/*.java
java -cp out TaskMasterApp
```

Windows PowerShell:

```powershell
cd projects\01-taskmaster
mkdir out -Force
javac -d out (Get-ChildItem src -Filter *.java).FullName
java -cp out TaskMasterApp
```

The app creates `tasks.txt` in the folder you run it from.

## Code structure

```
src/
├── Priority.java        enum: LOW, MEDIUM, HIGH
├── Task.java            immutable record with validation
├── TaskStore.java       the model: data, rules, streams, file I/O, change notifications
└── TaskMasterApp.java   the Swing window: layout, listeners, rendering
```

**Design in one line:** `TaskStore` (model) knows nothing about Swing. `TaskMasterApp` (view/controller) sends user actions to the store and redraws when the store announces a change (observer pattern).

## What this project demonstrates

| Skill | Where |
|---|---|
| Encapsulation, immutability | `TaskStore` (private list), `Task` (record) |
| Enums and records | `Priority`, `Task` |
| Lambdas and functional interfaces | button handlers, `Predicate` filters, custom cell renderer |
| Method references | `Task::done`, `store::toggle`, `this::refresh` |
| Streams and collectors | `TaskStore.filter`, `openCountByPriority`, `summary` |
| `Optional` | `TaskMasterApp.selectedTask()` |
| Switch expressions | filter selection in `refresh()` |
| Exceptions | validation in `Task`, `IOException` handling in save/load |
| File I/O (`java.nio.file`) | `TaskStore.save` / `load` |
| Observer pattern, separation of concerns | `TaskStore.onChange` + `TaskMasterApp.refresh` |
| Swing: layouts, models, listeners, renderers, EDT | `TaskMasterApp` |

A step-by-step explanation of each concept, using this code, is in [`/lessons`](../../lessons).

## Known limitations and next steps

- [ ] Tasks are matched by value, so two identical tasks can be confused. Give each task a unique id.
- [ ] No editing of an existing task title.
- [ ] Plain-text save format. Switch to JSON.
- [ ] No automated tests. Add JUnit 5 tests for `TaskStore` (easy, because it has no GUI code).
- [ ] Due dates with `java.time.LocalDate`.
- [ ] Use the system look and feel, or FlatLaf (the pink theme is hand-applied to panels and buttons).
