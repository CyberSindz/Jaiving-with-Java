#!/usr/bin/env bash
# One-time setup: labels, milestones and starter issues for the Jaiving-with-Java challenge.
#
# Requires the GitHub CLI (https://cli.github.com) and a login:  gh auth login
# Run from Git Bash (Windows), macOS or Linux:   bash scripts/setup-github.sh
# Run it ONCE. Running it twice creates duplicate milestones and issues.
set -euo pipefail

REPO="CyberSindz/Jaiving-with-Java"

command -v gh >/dev/null || { echo "Install the GitHub CLI first: https://cli.github.com"; exit 1; }
gh auth status >/dev/null 2>&1 || { echo "Run 'gh auth login' first."; exit 1; }

# ---------- helpers ----------
label() {   # name color description
  gh label create "$1" --repo "$REPO" --color "$2" --description "$3" --force >/dev/null
}

new_milestone() {   # title due_on description  -> prints the milestone number
  gh api "repos/$REPO/milestones" \
    -f title="$1" -f state=open -f due_on="$2" -f description="$3" --jq .number
}

close_milestone() { # number
  gh api -X PATCH "repos/$REPO/milestones/$1" -f state=closed >/dev/null
}

issue() {           # title milestone labels branch  -> prints the issue URL
  gh issue create --repo "$REPO" --title "$1" --milestone "$2" --label "$3" \
    --body "Part of milestone **$2**. Branch: \`$4\`.

**Done when:** this works, is committed on the branch, and the project README mentions it."
}

# ---------- labels ----------
echo "Creating labels..."
label "swing"   "ff69b4" "GUI work with Swing"
label "testing" "0e8a16" "Unit tests and CI"
label "docs"    "0075ca" "README and documentation"
label "lesson"  "5319e7" "Written lesson"
label "backend" "d93f0b" "API, database, server side"
label "stretch" "cfd3d7" "Nice to have if time allows"
# 'bug' and 'enhancement' already exist on every new repo.

# ---------- 01 TaskMaster (already finished: create, then close) ----------
echo "Milestone 01..."
M="01 - TaskMaster"; B="main"
N=$(new_milestone "$M" "2026-12-19T23:59:59Z" "Swing to-do manager, built 15-19 Dec 2026")
u1=$(issue "Build the model (Task, Priority, TaskStore)" "$M" "enhancement" "$B")
u2=$(issue "Build the Swing window" "$M" "swing" "$B")
u3=$(issue "Add the pink theme" "$M" "swing" "$B")
u4=$(issue "Write project README and lessons 01-02" "$M" "docs,lesson" "$B")
for u in "$u1" "$u2" "$u3" "$u4"; do gh issue close "$u" --repo "$REPO" >/dev/null; done
close_milestone "$N"

# ---------- 02 ExpenseTracker ----------
echo "Milestone 02..."
M="02 - ExpenseTracker"; B="project/02-expense-tracker"
new_milestone "$M" "2026-12-30T23:59:59Z" "JTable, LocalDate, BigDecimal and CSV" >/dev/null
issue "Design the model: Expense record, Category enum, BigDecimal amounts" "$M" "enhancement" "$B" >/dev/null
issue "Build a custom AbstractTableModel and show it in a JTable"          "$M" "swing"       "$B" >/dev/null
issue "Add-expense form with validation (date, amount, category)"         "$M" "swing"       "$B" >/dev/null
issue "Totals per category and per month using streams"                   "$M" "enhancement" "$B" >/dev/null
issue "Save and load CSV"                                                 "$M" "enhancement" "$B" >/dev/null
issue "Write the project README and take a screenshot"                    "$M" "docs"        "$B" >/dev/null
issue "Write lesson 03: tables, dates and money"                          "$M" "lesson"      "$B" >/dev/null

# ---------- 03 Snake ----------
echo "Milestone 03..."
M="03 - Snake"; B="project/03-snake"
new_milestone "$M" "2027-01-08T23:59:59Z" "Game loop, key bindings and custom painting" >/dev/null
issue "Grid and snake model (no Swing)"                  "$M" "enhancement" "$B" >/dev/null
issue "Game loop with javax.swing.Timer"                 "$M" "swing"       "$B" >/dev/null
issue "Keyboard input with key bindings"                 "$M" "swing"       "$B" >/dev/null
issue "Custom painting with paintComponent"              "$M" "swing"       "$B" >/dev/null
issue "Collisions, score and game over"                  "$M" "enhancement" "$B" >/dev/null
issue "High score saved to a file"                       "$M" "stretch"     "$B" >/dev/null
issue "Write the project README (add a GIF)"             "$M" "docs"        "$B" >/dev/null
issue "Write lesson 04: custom painting and game loops"  "$M" "lesson"      "$B" >/dev/null

# ---------- 04 Inventory Manager ----------
echo "Milestone 04..."
M="04 - Inventory Manager"; B="project/04-inventory-manager"
new_milestone "$M" "2027-01-16T23:59:59Z" "Maven, JUnit 5 and CI" >/dev/null
issue "Set up the Maven project (pom.xml)"                       "$M" "testing"     "$B" >/dev/null
issue "Core model with interfaces and polymorphism"              "$M" "enhancement" "$B" >/dev/null
issue "Unit tests with JUnit 5 for the core logic"               "$M" "testing"     "$B" >/dev/null
issue "Console menu"                                             "$M" "enhancement" "$B" >/dev/null
issue "GitHub Actions: run mvn test on every push"               "$M" "testing"     "$B" >/dev/null
issue "Write the project README with a CI badge"                 "$M" "docs"        "$B" >/dev/null
issue "Write lesson 05: Maven and testing"                       "$M" "lesson"      "$B" >/dev/null

# ---------- 05 Notes API ----------
echo "Milestone 05..."
M="05 - Notes API"; B="project/05-notes-api"
new_milestone "$M" "2027-01-24T23:59:59Z" "HTTP, REST and JSON" >/dev/null
issue "Pick a framework (Javalin or Spring Boot) and get Hello World running" "$M" "backend"     "$B" >/dev/null
issue "GET /notes and GET /notes/{id}"                                        "$M" "backend"     "$B" >/dev/null
issue "POST /notes with validation"                                           "$M" "backend"     "$B" >/dev/null
issue "PUT and DELETE"                                                        "$M" "backend"     "$B" >/dev/null
issue "Proper error responses (400, 404)"                                     "$M" "backend"     "$B" >/dev/null
issue "Document every endpoint with a curl example"                           "$M" "docs"        "$B" >/dev/null
issue "Write lesson 06: HTTP and REST"                                        "$M" "lesson"      "$B" >/dev/null

# ---------- 06 TaskMaster Pro ----------
echo "Milestone 06..."
M="06 - TaskMaster Pro"; B="project/06-taskmaster-pro"
new_milestone "$M" "2027-01-31T23:59:59Z" "Capstone: API + SQLite + Swing client" >/dev/null
issue "Draw the architecture diagram for the README"                  "$M" "docs"    "$B" >/dev/null
issue "SQLite schema and a JDBC repository"                           "$M" "backend" "$B" >/dev/null
issue "REST API on top of the repository"                             "$M" "backend" "$B" >/dev/null
issue "Swing client talking to the API with HttpClient"               "$M" "swing"   "$B" >/dev/null
issue "Use SwingWorker so the window never freezes on network calls"  "$M" "swing"   "$B" >/dev/null
issue "End-to-end check: add a task, restart everything, task is still there" "$M" "testing" "$B" >/dev/null
issue "README, demo GIF, lesson 07 and a v1.0 release"                "$M" "docs"    "$B" >/dev/null

echo
echo "Done. Open https://github.com/$REPO/milestones to see your six milestones."
