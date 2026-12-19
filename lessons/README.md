# Lessons

Self-study material that explains the code in [`projects/`](../projects). Lessons are kept separate from projects on purpose: the lessons say *why*, the projects prove *that I can build it*.

| # | Lesson | What it covers |
|---|---|---|
| 01 | [Core Java through TaskMaster](01-core-java-through-taskmaster.md) | classes, enums, records, collections, exceptions, lambdas, method references, streams, `Optional`, switch expressions, file I/O, observer pattern |
| 02 | [Swing deep dive](02-swing-deep-dive.md) | how a GUI program runs, containers, layouts, events, models, renderers, the Event Dispatch Thread, look and feel |
| - | [`examples/`](examples) | small runnable programs: `CounterApp`, `LayoutPlayground`, `SlowTaskDemo` |

## Two-day study plan

**Day 1: Core Java (about 4 to 5 hours)**

| Block | Do |
|---|---|
| Morning | Lesson 01, sections 1 to 5. Read the matching code, do each *Try it*. |
| Midday | Lesson 01, sections 6 to 10. Also read the [dev.java lambda tutorials](https://dev.java/learn/lambdas), and write 3 lambdas of your own in a scratch file. |
| Afternoon | Sections 11 to 13, then the *Trace one action* and *Check yourself* quiz. Cover the answers and say them out loud. |
| Evening | Without looking, write `Task` and `Priority` from memory. Then `TaskStore.filter`. |

**Day 2: Swing and shipping (about 4 to 5 hours)**

| Block | Do |
|---|---|
| Morning | Watch the Bro Code Swing videos on frames, labels, panels, buttons, BorderLayout and FlowLayout (links below). Then read Lesson 02 sections 1 to 5. |
| Midday | Run the three examples, do Lesson 02 exercises 1 to 4. Read sections 6 to 9. |
| Afternoon | Rebuild TaskMaster's *window only* from memory (no model), using the recipe in section 10. |
| Evening | Push to GitHub, take a fresh screenshot, update the repo README with what you learned. |

**How to make it stick:** after each section, close the file and explain the idea out loud as if teaching a friend. If you can't, reread that section. Typing the code yourself beats reading it.

## Resources

Official docs and tutorials
- [Oracle: Creating a GUI with Swing](https://docs.oracle.com/javase/tutorial/uiswing/index.html), the official Swing tutorial (written for older JDKs, but Swing hasn't changed much). Most useful parts: *Laying Out Components*, *Writing Event Listeners*, *Concurrency in Swing*.
- [dev.java: Lambda Expressions](https://dev.java/learn/lambdas), a short series from lambdas through method references to comparators. [dev.java](https://dev.java/learn) also has up-to-date guides on streams and the rest of the language.

Free courses
- [University of Helsinki Java Programming MOOC](https://java-programming.mooc.fi/), a free, exercise-based course in object-oriented Java, with a certificate. The best structured way to fill gaps in the basics.
- Bro Code, [Java GUI Tutorial for Beginners (Swing Graphics)](https://classcentral.com/course/youtube-java-gui-107936), a YouTube series that covers frames, labels, panels, buttons, BorderLayout and FlowLayout, then key bindings and 2D graphics. [Direct YouTube link to the first video](https://www.youtube.com/watch?v=Kmgo00avvEw).
- Bro Code, [Java Full Course for Beginners](https://classcentral.com/course/youtube-java-full-course-for-beginners-107934), if you want every core topic as short videos.

Git and GitHub
- [GitHub Docs: Quickstart for repositories](https://docs.github.com/en/repositories/creating-and-managing-repositories/quickstart-for-repositories)

Search terms that find good explanations: "Java Swing event dispatch thread explained", "Java Swing layout managers visual guide", "Java streams groupingBy examples".
