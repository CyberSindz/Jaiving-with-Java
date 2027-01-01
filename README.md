# Jaiving with Java 🎉☕

*It's December. Instead of partying hard, I'm jaiving with Java.*

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Projects](https://img.shields.io/badge/projects-3%20of%206-ff69b4)
![Status](https://img.shields.io/badge/challenge-in%20progress-blue)
[![Build](https://github.com/CyberSindz/Jaiving-with-Java/actions/workflows/build.yml/badge.svg)](https://github.com/CyberSindz/Jaiving-with-Java/actions)

Hi, I'm **Chipo Mnisi**. This repository is where I learn Java in public.

**The challenge: build 6 Java projects by 31 January 2027,** each one on its own branch with its own README, and each one teaching me something new. Alongside the code I write lessons that explain *what I learned and why the code works*, because if I can't explain a line, I don't understand it yet.

> **For recruiters (2-minute tour):**
> 1. Check the [progress tracker](#progress-tracker) to see what's finished and what's coming.
> 2. Open a finished project's README (it has a screenshot, run instructions and design notes).
> 3. Skim [`lessons/`](lessons) to see how I explain concepts.

---

## Progress tracker

| # | Project | What it is | New skills | Target | Status | Branch |
|---|---|---|---|---|---|---|
| 01 | **TaskMaster** | Swing to-do manager with priorities, filters and auto-save | Swing, lambdas, streams, records, MVC-style design | 15–19 Dec 2026 | ✅ Done | [`project/01-taskmaster`](https://github.com/CyberSindz/Jaiving-with-Java/tree/project/01-taskmaster) |
| 02 | **ExpenseTracker** | Swing app to log income/expenses and see totals by category | `JTable` + table models, `LocalDate`, `BigDecimal`, CSV files | 30 Dec 2026 | ✅ Done | [`project/02-expense-tracker`](https://github.com/CyberSindz/Jaiving-with-Java/tree/project/02-expense-tracker) |
| 03 | **Snake** | Classic Snake game in Swing | game loop with `Timer`, key bindings, custom painting, grid logic | 8 Jan 2027 | ✅ Done | [`project/03-snake`](https://github.com/CyberSindz/Jaiving-with-Java/tree/project/03-snake) |
| 04 | **Inventory Manager** | Console app with a tested core, built with Maven | Maven, JUnit 5, interfaces and polymorphism, GitHub Actions | 16 Jan 2027 | 📝 Planned | [`project/04-inventory-manager`](https://github.com/CyberSindz/Jaiving-with-Java/tree/project/04-inventory-manager) |
| 05 | **Notes API** | A small REST API for notes (create, read, update, delete) | HTTP and REST, JSON, routing (Javalin or Spring Boot) | 24 Jan 2027 | 📝 Planned | [`project/05-notes-api`](https://github.com/CyberSindz/Jaiving-with-Java/tree/project/05-notes-api) |
| 06 | **TaskMaster Pro** (capstone) | TaskMaster rebuilt as a REST API + SQLite database + Swing client | JDBC and SQL, `HttpClient`, `SwingWorker`, layered architecture | 31 Jan 2027 | 📝 Planned | [`project/06-taskmaster-pro`](https://github.com/CyberSindz/Jaiving-with-Java/tree/project/06-taskmaster-pro) |

Follow the work live: [Milestones](https://github.com/CyberSindz/Jaiving-with-Java/milestones) · [Issues](https://github.com/CyberSindz/Jaiving-with-Java/issues) · [Releases](https://github.com/CyberSindz/Jaiving-with-Java/releases)

Status key: ✅ done, 🚧 in progress, 📝 planned. Dates are targets: if a project needs more time, I'll shrink its scope rather than ship something I don't understand.

---

## Featured: TaskMaster

![TaskMaster screenshot](projects/01-taskmaster/docs/screenshot.png)

A desktop to-do manager in Java and Swing: priorities, filtering, sorting, input validation, a soft pink theme and automatic saving.

- Model (`TaskStore`) is separate from the UI (`TaskMasterApp`) and connected with the observer pattern.
- Modern Java: records, enums, lambdas, method references, streams and collectors, `Optional`, switch expressions.
- Defensive code: validation in the constructor, exceptions handled where the user can be told, corrupt save files tolerated.

[Read the project README](projects/01-taskmaster/README.md) · [Browse the source](projects/01-taskmaster/src)

---

## Project briefs

<details>
<summary><b>02 · ExpenseTracker</b>: tables, dates and money</summary>

A Swing app where you add income and expenses (date, category, amount, note), see them in a sortable table and get totals per category and per month. Data is saved to CSV.

**Why this project:** real apps are full of tables, dates and money. I'll learn to write a custom `AbstractTableModel`, use `LocalDate` instead of strings, and use `BigDecimal` because `double` is wrong for money.

**Done when:** table with sorting, add/delete rows, monthly summary, CSV save/load, input validation.
</details>

<details>
<summary><b>03 · Snake</b>: game loop and custom painting</summary>

The classic game in a Swing window: a snake that grows when it eats, dies on collision, with score and high score.

**Why this project:** it introduces a different kind of Swing program, one that draws itself (`paintComponent`, `Graphics2D`), updates on a `javax.swing.Timer` and reads the keyboard with key bindings.

**Done when:** smooth movement, growth, collision, game-over and restart, high score saved to a file.
</details>

<details>
<summary><b>04 · Inventory Manager</b>: testing and build tools</summary>

A console app to manage stock (add item, remove, search, low-stock report), built as a **Maven** project with unit tests in **JUnit 5**, and a GitHub Actions workflow that runs the tests on every push.

**Why this project:** professional Java is built with Maven or Gradle and covered by tests. I'll practise interfaces, polymorphism and writing code that's easy to test.

**Done when:** at least 80% of the core logic is covered by tests, the build passes in GitHub Actions, and a badge in the README shows it.
</details>

<details>
<summary><b>05 · Notes API</b>: HTTP and REST</summary>

A small web service: `GET /notes`, `POST /notes`, `PUT /notes/{id}`, `DELETE /notes/{id}`, returning JSON. Stored in memory first.

**Why this project:** most Java jobs involve backends. I'll learn how HTTP requests, status codes and JSON map to Java methods, and test the API with `curl` or Postman.

**Done when:** all four endpoints work, errors return sensible status codes (404, 400), and the README documents each endpoint with an example request and response.
</details>

<details>
<summary><b>06 · TaskMaster Pro</b>: capstone that ties it all together</summary>

TaskMaster rebuilt in layers: a REST API (project 05), a **SQLite** database accessed with **JDBC** (replacing `tasks.txt`), and the Swing client (project 01) talking to the API with `java.net.http.HttpClient`, using `SwingWorker` so the window never freezes.

**Why this project:** it combines everything: GUI, concurrency, HTTP, SQL and a layered architecture, with an architecture diagram in the README.

**Done when:** I can start the server, open the Swing client, add a task, restart everything and still see the task.
</details>

---

## How this repository is organised

```
Jaiving-with-Java/
├── README.md                    this hub page (lives on main)
├── .github/                     issue templates, PR template, CI workflow (GitHub Actions)
├── docs/GITHUB_GUIDE.md         how I use GitHub: milestones, issues, PRs, releases
├── scripts/setup-github.sh      one-time script that creates labels, milestones and issues
├── lessons/                     written lessons and runnable examples
├── templates/                   README template used by every project
└── projects/
    ├── 01-taskmaster/           on branch project/01-taskmaster (also kept on main as the showcase)
    ├── 02-expense-tracker/      on branch project/02-expense-tracker
    ├── 03-snake/                on branch project/03-snake
    ├── 04-inventory-manager/    on branch project/04-inventory-manager
    ├── 05-notes-api/            on branch project/05-notes-api
    └── 06-taskmaster-pro/       on branch project/06-taskmaster-pro
```

**Branching model**
- `main` always contains working code, this hub README and the finished TaskMaster as the showcase.
- Work is planned with GitHub **milestones** (one per project, with a due date) and **issues**, and shipped through pull requests that say `Closes #N`. Details in [docs/GITHUB_GUIDE.md](docs/GITHUB_GUIDE.md).
- Each project is built on its own branch named `project/NN-name`, containing `projects/NN-name/` with its **own README**, source, screenshots and tests.
- Small changes inside a project use short-lived branches off the project branch (for example `feature/add-sorting`) and are merged back with a pull request.
- A finished project is merged into `main` so the default branch shows everything completed.

Every project README follows the same [template](templates/PROJECT_README_TEMPLATE.md): what it is, screenshot, how to run, structure, what it demonstrates, limitations and next steps.

---

## How to read the code

Projects 02 and 03 are **one commented file each**, so they are easy to study from top to bottom. Every comment says *what* is happening in plain words and ends with the class or method used (for example `-> Javadoc: LocalDate.parse`), so I can look it up in the [Java 21 Javadoc](https://docs.oracle.com/en/java/javase/21/docs/api/) and study it properly.

---

## Skills map (fills in as projects are finished)

| Skill | 01 | 02 | 03 | 04 | 05 | 06 |
|---|:-:|:-:|:-:|:-:|:-:|:-:|
| OOP, encapsulation, records, enums | ✅ | ✅ | ✅ | 📝 | 📝 | 📝 |
| Lambdas, method references, streams | ✅ | ✅ | | | 📝 | 📝 |
| Swing GUI | ✅ | ✅ | ✅ | | | 📝 |
| Custom painting and game loop | | | ✅ | | | |
| `java.time` and `BigDecimal` | | ✅ | | | | |
| File I/O | ✅ | ✅ | ✅ | | | |
| Maven and unit testing (JUnit 5) | | | | 📝 | 📝 | 📝 |
| CI (GitHub Actions) | | | | 📝 | | 📝 |
| REST and JSON | | | | | 📝 | 📝 |
| SQL and JDBC | | | | | | 📝 |
| Concurrency (`SwingWorker`, `Timer`) | ✅ | | ✅ | | | 📝 |

---

## Lessons

Each project comes with a lesson that explains the new ideas using that project's own code.

| Lesson | Status |
|---|---|
| [01 · Core Java through TaskMaster](lessons/01-core-java-through-taskmaster.md) | ✅ |
| [02 · Swing deep dive](lessons/02-swing-deep-dive.md) | ✅ |
| 03 · Tables, dates and money | ✅ explained in the comments of [`ExpenseTracker.java`](projects/02-expense-tracker/ExpenseTracker.java) |
| 04 · Custom painting and game loops | ✅ explained in the comments of [`Snake.java`](projects/03-snake/Snake.java) |
| 05 · Maven and testing | 📝 with project 04 |
| 06 · HTTP and REST | 📝 with project 05 |
| 07 · SQL, JDBC and layered design | 📝 with project 06 |

Study plan and resource links: [`lessons/README.md`](lessons/README.md)

---

## Run a project

Each project README has exact steps. With JDK 17 or newer, the first one is:

```bash
cd projects/01-taskmaster
mkdir -p out && javac -d out src/*.java && java -cp out TaskMasterApp
```

---

## Learning log

| Date | What I did | What I learned |
|---|---|---|
| 15–19 Dec 2026 | Built TaskMaster, wrote lessons 01 and 02 | Swing is event-driven and single-threaded (the EDT). Records make invalid data impossible. |
| 1 Jan 2027 | Built ExpenseTracker and Snake as single, commented files | A `JTable` needs a table model. `BigDecimal` is for money. A game loop is a `Timer` plus `repaint()`. Key bindings connect keys to lambdas. |
| | | |

---

## About me and contact

I'm Chipo Mnisi, an aspiring software developer learning Java by building one project at a time and writing down what each one teaches me. This repository is my public record of that journey: six projects, plus lessons that explain every concept in my own words. I'm looking for internships and entry-level software developer opportunities, and I'm happy to talk about any line of code in this repo.

- GitHub: [@CyberSindz](https://github.com/CyberSindz)
- LinkedIn: [linkedin.com/in/chipo-mnisi](https://www.linkedin.com/in/chipo-mnisi)
- Email: [sinidlemnisi8@gmail.com](mailto:sinidlemnisi8@gmail.com)
