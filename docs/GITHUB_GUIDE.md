# GitHub Guide: Using GitHub to the Fullest

Written for the **Jaiving-with-Java** repo (`CyberSindz/Jaiving-with-Java`). Follow the parts in order. Part 1 gets everything online; the rest turns the repo into a professional workspace.

---

## Part 1: Put the project on GitHub (including the main README)

**You don't "open" the README to push it.** Git doesn't care which files you have open. It tracks every file inside the folder, and `README.md` sits at the root of that folder, so it goes to `main` together with everything else.

### Step by step (terminal)

1. **Create an empty repo on GitHub.** Click **New repository**, name it `Jaiving-with-Java`, choose **Public**, and leave **"Add a README file" OFF**, because you already have one. Click **Create repository**.
2. **Unzip** `Jaiving-with-Java.zip`. Open a terminal *inside the unzipped folder* (in VS Code: `File > Open Folder`, then `Terminal > New Terminal`).
3. **Tell git who you are** (first time on this computer only):

   ```bash
   git config --global user.name "Chipo Mnisi"
   git config --global user.email "sinidlemnisi8@gmail.com"
   ```

4. **Turn the folder into a repo and make the first commit:**

   ```bash
   git init
   git add .
   git commit -m "Start Jaiving with Java: TaskMaster, lessons and README"
   git branch -M main
   ```

   `git add .` stages *every* file, including `README.md`. `git commit` saves a snapshot. `git branch -M main` names your branch `main`.
5. **Connect and push:**

   ```bash
   git remote add origin https://github.com/CyberSindz/Jaiving-with-Java.git
   git push -u origin main
   ```

6. **Refresh the repo page.** GitHub shows `README.md` automatically below the file list. Done.

**Logging in:** the first push asks you to sign in. The easiest route is to install the [GitHub CLI](https://cli.github.com) and run `gh auth login`, or install **GitHub Desktop**, or use the VS Code **Source Control** panel (it prompts you to sign in with GitHub). GitHub no longer accepts your account password for git pushes.

### Prefer no terminal? Two alternatives
- **GitHub Desktop:** `File > Add local repository`, choose the folder, `Publish repository`.
- **Web upload:** in an empty repo click **uploading an existing file**, drag the *contents* of the folder in, and commit. Works, but you lose git history habits, so use it only as a last resort.

### If something goes wrong

| Message | Cause and fix |
|---|---|
| `! [rejected] main -> main (fetch first)` | You created the repo **with** a README, so GitHub already has a commit. Run `git pull origin main --allow-unrelated-histories`, resolve the README conflict (keep yours), commit, then `git push`. |
| `remote origin already exists` | Run `git remote set-url origin https://github.com/CyberSindz/Jaiving-with-Java.git` instead. |
| `Permission denied` / `Authentication failed` | Sign in with `gh auth login` or via GitHub Desktop / VS Code. |
| README shows but images are broken | The image paths are relative (`projects/01-taskmaster/docs/screenshot.png`). Check the file really got committed: `git ls-files | grep screenshot`. |

### Changing the README later
Small fixes can go straight to `main`. For bigger changes use your normal flow (Part 5): `git switch -c docs/readme-update`, edit, commit, push, open a pull request.

---

## Part 2: Polish the repo page (5 minutes, big first impression)

On the repo page, click the **gear icon next to "About"**:

- **Description:** `Learning Java in public: 6 projects in 6 weeks, plus lessons. Swing, streams, REST, JDBC.`
- **Topics:** `java`, `swing`, `learning-in-public`, `portfolio`, `beginner-friendly`, `lambdas` (add `maven`, `rest-api`, `jdbc` as you reach them).
- **Website:** leave empty, or add your LinkedIn.

Then:
- **Pin the repo** on your profile: go to `github.com/CyberSindz`, click **Customize your pins**, tick `Jaiving-with-Java`.
- **Social preview image:** *Settings > General > Social preview*, upload `projects/01-taskmaster/docs/screenshot.png`. This is the picture shown when you share the link on LinkedIn.
- **Settings > General > Pull Requests:** tick **Automatically delete head branches** so merged branches tidy themselves up.

---

## Part 3: Labels, milestones and issues

**The three ideas**
- **Issue** = one task ("Build a custom table model").
- **Milestone** = a group of issues with a due date ("02 - ExpenseTracker, due 30 Dec"). GitHub draws a progress bar as issues close.
- **Label** = a colour tag (`swing`, `testing`, `docs`, `lesson`...).

### The fast way: run the script I wrote
`scripts/setup-github.sh` creates 6 labels, **6 milestones with your due dates**, and about 40 starter issues (one set per project). Milestone 01 is created already closed with its issues done, so your history starts honestly with TaskMaster finished.

1. Install the [GitHub CLI](https://cli.github.com) and run `gh auth login`.
2. In Git Bash (Windows), macOS or Linux terminal, from the repo folder:

   ```bash
   bash scripts/setup-github.sh
   ```

3. Open `github.com/CyberSindz/Jaiving-with-Java/milestones`.

**Run it only once.** A second run duplicates everything. If you ever need to start over, delete the milestones and issues in the GitHub UI first.

### The manual way
- **Milestones:** *Issues > Milestones > New milestone*. Title, due date, description.
- **Issues:** *Issues > New issue*. Choose a template, add a label, and set the **Milestone** in the right-hand sidebar.
- **Labels:** *Issues > Labels > New label*.

### Using issue and PR templates
Issue templates are in `.github/ISSUE_TEMPLATE/`, and the pull request template is `.github/pull_request_template.md`. GitHub offers them automatically when you create an issue or pull request.

---

## Part 4: A project board (Kanban)

1. On your profile or repo: **Projects > New project > Board**. Name it `Jaiving with Java: Jan 31 challenge`.
2. Columns: **Todo, In progress, Done**.
3. Open the project's **Workflows** (the `...` menu) and enable **Auto-add to project** for this repo and **Item closed → Done**.
4. Drag an issue to *In progress* when you start it. It moves to *Done* by itself when you close it.

Link the board from your README once it exists. Recruiters love seeing a live board.

---

## Part 5: The daily workflow (issue → branch → PR → merge)

This is how professional teams work, practised on your own:

```bash
# 1. Pick an issue, e.g. #12 "Custom AbstractTableModel"
git switch project/02-expense-tracker          # (or `git switch main` for small fixes)
git pull
git switch -c feature/table-model              # short-lived branch for this one task

# 2. Work, then commit small and often
git add .
git commit -m "Add ExpenseTableModel with sortable columns"

# 3. Publish the branch
git push -u origin feature/table-model
```

4. On GitHub click **Compare & pull request**. In the description write `Closes #12`.
5. Check the **Build** workflow shows a green tick (Part 7), then **Merge pull request**.
6. Issue #12 closes automatically, and the milestone bar moves.

```bash
git switch project/02-expense-tracker
git pull
git branch -d feature/table-model
```

**Good commit messages** start with a verb and say what changed: `Add CSV export`, `Fix crash when amount is blank`, `Update README with screenshot`. Avoid `stuff`, `fix`, `final`.

**Merging a finished project into `main`:** open a pull request from `project/02-expense-tracker` into `main` and merge. Do this when the project is done, so the front page of your repo shows everything.

---

## Part 6: Releases (let people run TaskMaster without compiling)

A release attaches a ready-to-run file to a version number. I built `TaskMaster-v1.0.0.jar` for you. Anyone with Java 17+ can run it with:

```bash
java -jar TaskMaster-v1.0.0.jar
```

Publish it from the repo folder:

```bash
git tag v1.0.0
git push origin v1.0.0
gh release create v1.0.0 TaskMaster-v1.0.0.jar \
  --title "TaskMaster v1.0.0" \
  --notes "First release: Swing to-do manager with priorities, filters and auto-save. Run with: java -jar TaskMaster-v1.0.0.jar"
```

(Or in the browser: **Releases > Draft a new release**, choose tag `v1.0.0`, drag the `.jar` in.) Do one release per finished project (`v1.0.0` style, or prefix like `snake-v1.0.0`).

Don't commit `.jar` files into the repo itself. Attach them to releases.

---

## Part 7: GitHub Actions (automatic checks and the green badge)

`.github/workflows/build.yml` is already in the repo. On every push to `main` and every pull request, GitHub spins up a machine, installs Java 21 and **compiles every project and lesson example**. If you break the build, you see a red cross before merging.

- See it under the repo's **Actions** tab.
- The README already has the badge: it turns green after the first successful run.
- Action versions move quickly. If GitHub warns about an old version, update the `@v7` / `@v6` numbers in the file, or enable **Dependabot** (*Settings > Code security > Dependabot version updates*) to propose updates for you.
- In project 04 you'll extend this workflow to run `mvn test`.

---

## Part 8: Your profile README (the page recruiters see first)

GitHub shows a special README on your profile if you create a repo **named exactly like your username**.

1. New repository, name: `CyberSindz`, Public, tick **Add a README file**.
2. Edit that README. Suggested content: one line about you, "Currently building: Jaiving with Java (6 Java projects, December to January)", a link to the repo, your LinkedIn and email, and the tech you're using.

---

## Part 9: Habits recruiters notice

- **A tidy README** with a screenshot (you have this).
- **Small, regular commits** with clear messages. The green squares on your profile show consistency.
- **Issues and milestones closing over time:** proof you plan and finish.
- **Pull requests** with a short "what I learned" note.
- **Honest limitations** in each README ("Known limitations and next steps").
- **Don't commit secrets** (passwords, API keys, tokens). Ever. Project 06 and any later web work will use a `.env` file listed in `.gitignore`.

## Setup checklist

- [ ] Repo created empty and pushed to `main`
- [ ] README renders, with screenshot
- [ ] About box: description and topics
- [ ] Repo pinned on profile
- [ ] Social preview image uploaded
- [ ] `bash scripts/setup-github.sh` run once
- [ ] Project board created
- [ ] `v1.0.0` release published with the JAR
- [ ] Build badge is green
- [ ] Profile README created
- [ ] LinkedIn link and "About me" line filled in README
