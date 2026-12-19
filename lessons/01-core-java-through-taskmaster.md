# Lesson 01: Core Java, Learned Through TaskMaster

Every section has three parts: **The idea** (plain explanation), **In TaskMaster** (where it lives in the code) and **Try it** (an exercise).
Code lives in [`projects/01-taskmaster/src`](../projects/01-taskmaster/src). Keep it open next to this lesson.

**The big picture.** TaskMaster has two halves:

| Half | Files | Job |
|---|---|---|
| Model (data and rules) | `Priority`, `Task`, `TaskStore` | Stores, validates, filters and saves tasks. Knows nothing about windows. |
| View and controller (screen and clicks) | `TaskMasterApp` | Builds the window, reacts to clicks, asks the model to change, redraws. |

---

## 1. Classes, objects and encapsulation

**The idea.** A class is a blueprint, an object is a thing built from it. Encapsulation means keeping data `private` and exposing only safe operations so other code can't break your rules.

**In TaskMaster.** `TaskStore` hides its list:

```java
private final List<Task> tasks = new ArrayList<>();

public void add(Task task) {
    tasks.add(task);
    fireChanged();
}
```

Every change goes through `add`, `toggle`, `remove` or `clearDone`, and each announces the change afterwards. `final` means the variable can't point at a different list (the contents can still change).

**Try it.** Add `public int size()` to `TaskStore`. Why is that safer than making `tasks` public?

## 2. Enums

**The idea.** A fixed set of named values. A typo becomes a compile error instead of a silent bug (compare with the string `"hgih"`).

**In TaskMaster.** `Priority` is `LOW, MEDIUM, HIGH`.
- `Priority.values()` fills the drop-down.
- Declaration order gives sorting order (HIGH first after `.reversed()`).
- `EnumMap` stores the counts per priority.
- `Priority.valueOf("HIGH")` turns saved text back into an enum when loading.

**Try it.** Add `URGENT` after `HIGH`. What changed without editing any other file?

## 3. Records and immutability

**The idea.** A record is a short class for carrying data. Java writes the constructor, getters (`title()`), `equals`, `hashCode` and `toString` for you. Fields can't change after creation (immutability), which prevents bugs where shared data is changed by accident.

**In TaskMaster.**

```java
public record Task(String title, Priority priority, boolean done) {
    public Task {                       // compact constructor: validate here
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        title = title.trim();
    }
    public Task toggled() {             // "changing" = making a modified copy
        return new Task(title, priority, !done);
    }
}
```

The store then swaps the old task for the copy: `tasks.set(i, task.toggled())`. Because the constructor validates, an invalid task can never exist.

**Try it.** Add `Task withTitle(String newTitle)`. It's the first step toward an Edit feature.

## 4. Collections and generics

**The idea.** `List` keeps order, `Map` links keys to values, `Set` holds unique items. `List<Task>` (generics) tells the compiler what's inside so you never cast.

**In TaskMaster.** `List<Task>` (the data), `Map<Priority, Long>` (open count per priority), `DefaultListModel<Task>` and `JList<Task>` (the Swing list), `JComboBox<Priority>` (the drop-down). One cast remains, `(Priority) priorityBox.getSelectedItem()`, because Swing returns a plain `Object` there. That's what generics save you from everywhere else.

**Try it.** Write a method that returns a `Set<String>` of lower-case titles. How would a `Set` help detect duplicates?

## 5. Exceptions

**The idea.** An exception reports "something went wrong". You `throw` where you find the problem and `catch` where you know what to do about it. Unchecked ones (`IllegalArgumentException`) signal bad input or bugs. Checked ones (`IOException`) must be handled or declared.

**In TaskMaster.**
1. `Task` throws for a blank title.
2. The `addTask` lambda in `TaskMasterApp` catches it and shows a dialog.
3. `save(...) throws IOException` is caught when the window closes. `load` skips corrupt lines.

The code that detects a problem (`Task`) and the code that talks to the user (`TaskMasterApp`) are different places. The exception carries the message between them.

**Try it.** Press Add with an empty box. Then add a garbage line to `tasks.txt` and restart. Why doesn't it crash?

## 6. Lambdas and functional interfaces

**The idea.** A lambda is a small unnamed function: `(inputs) -> result`. Java accepts one wherever it expects a **functional interface** (an interface with exactly one abstract method).

**In TaskMaster.**

| Interface | Shape | Where |
|---|---|---|
| `ActionListener` | `e -> ...` | every button |
| `Runnable` | `() -> ...` | `addTask`, change listeners, `invokeLater` |
| `Predicate<T>` | `t -> boolean` | filters such as `t -> !t.done()` |
| `Comparator<T>` | two inputs, int result | sorting |
| `ListCellRenderer<T>` | five inputs, a component | colouring list rows |

`addTask` is stored in a variable and reused for two triggers:

```java
Runnable addTask = () -> { /* validate, add, clear the box */ };
addButton.addActionListener(e -> addTask.run());
input.addActionListener(e -> addTask.run());   // pressing Enter
```

The lambda also uses `input`, `priorityBox` and `frame` from the surrounding method. That's called *capturing*, and it works only for variables that are never reassigned (effectively final).

**Try it.** Add a "Clear all" button with a lambda calling a new `store.clearAll()`.

## 7. Method references

**The idea.** Shorthand for a lambda that only calls one existing method.

| Reference | Same as |
|---|---|
| `Task::done` | `t -> t.done()` |
| `store::toggle` | `t -> store.toggle(t)` |
| `Runnable::run` | `r -> r.run()` |
| `this::refresh` | `() -> this.refresh()` |

**Try it.** Find every `->` in `TaskStore.java`. Which could become a method reference, and which couldn't (and why)?

## 8. Streams

**The idea.** Describe *what* you want from a collection as a pipeline: a source, steps (`filter`, `map`, `sorted`), then a finish (`toList()`, `count()`). The original list is never changed.

**In TaskMaster.**
- `filter` + `sorted` + `toList` produce what the screen shows.
- `count()` builds the "2 of 7 done" text.
- `map` converts tasks to text lines when saving.
- `Collectors.groupingBy(Task::priority, ..., Collectors.counting())` builds the open-per-priority map.

```java
Comparator.comparing(Task::priority).reversed()
          .thenComparing(Task::title, String.CASE_INSENSITIVE_ORDER)
```

Read it as: by priority, flipped so HIGH is first, ties broken alphabetically ignoring case.

**Try it.** Write `List<Task> highPriorityOpen()` with one stream pipeline and add an "Urgent" filter option.

## 9. Optional

**The idea.** `Optional<T>` is a box that may be empty. It makes "there might be nothing" visible in the type rather than hiding it in a `null` that crashes later.

**In TaskMaster.**

```java
private Optional<Task> selectedTask() {
    return Optional.ofNullable(list.getSelectedValue());
}
// usage:
selectedTask().ifPresent(store::remove);
```

**Try it.** Make Delete show "Select a task first" when nothing is selected (hint: `ifPresentOrElse`).

## 10. Switch expressions

**The idea.** A `switch` that produces a value, with `->` arms and no fall-through bugs.

**In TaskMaster.**

```java
Predicate<Task> condition = switch ((String) filterBox.getSelectedItem()) {
    case "Open" -> t -> !t.done();
    case "Done" -> Task::done;
    default     -> t -> true;
};
```

It combines a switch expression, a lambda and a method reference. The value is a *behaviour* you hand to `store.filter(condition)`. Passing behaviour like data is the core of functional style.

**Try it.** Add a case that shows only HIGH priority tasks.

## 11. Files

**The idea.** `java.nio.file` gives you `Path` (a location) and `Files` (read/write helpers).

**In TaskMaster.** One task per line, `done|PRIORITY|title`, e.g. `false|HIGH|Write README`. Saving uses `Files.write`, loading uses `Files.readAllLines`, and on a first run (no file yet) `load` returns quietly after `Files.exists`.

**Try it.** What happens if a title contains `|`? Why does loading still work? (Hint: the second argument of `split`.)

## 12. Design: model/view and the observer pattern

**The idea.** Keep what the program knows (model) apart from how it looks (view). Connect them with the observer pattern: the model keeps a list of listeners and calls them when something changes, without knowing who they are.

**In TaskMaster.**

```java
// TaskStore: announces changes
private void fireChanged() { listeners.forEach(Runnable::run); }

// TaskMasterApp: subscribes
store.onChange(this::refresh);
```

Add, toggle, delete, clear or load: the store fires, `refresh()` redraws. No button handler ever has to remember to update the screen.

**Try it.** Add a second listener that prints "Tasks changed!". You won't touch `TaskStore`.

## 13. Lambda versus anonymous class

**The idea.** Before Java 8 every listener was an anonymous class. Lambdas replaced that, but only for single-method interfaces.

**In TaskMaster.** `MouseAdapter` has many methods, so the double-click handler is the old style:

```java
list.addMouseListener(new MouseAdapter() {
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) selectedTask().ifPresent(store::toggle);
    }
});
```

**Try it.** Rewrite one button handler as an anonymous class, feel the boilerplate, then undo it.

---

## Trace one action end to end

You type "Buy milk", choose HIGH, press Enter.

1. Swing, on the Event Dispatch Thread, calls the lambda `e -> addTask.run()`.
2. `addTask` builds `new Task("Buy milk", HIGH, false)`. The record trims and validates the title.
3. `store.add(task)` appends to the private list.
4. `fireChanged()` runs every listener, including `this::refresh`.
5. `refresh()` uses a switch expression to pick a `Predicate`.
6. `store.filter(...)` runs a stream: filter, sort, collect.
7. `listModel.clear()` and `addAll(...)` update the list's model. `JList` repaints and the renderer lambda colours HIGH tasks red.
8. The status label shows the new summary (`count` + `groupingBy`).
9. The box is cleared and focus returns to it.
10. On window close, `store.save` writes `tasks.txt`.

If you can explain each step in your own words, you understand the program.

## Check yourself

1. Why does `Task` validate in its constructor instead of in the window code?
2. What is the difference between `t -> t.done()` and `Task::done`?
3. Why can't the double-click listener be a lambda?
4. Why does `TaskStore` take a `Runnable` instead of a reference to the window?
5. What goes wrong if `main` calls `new TaskMasterApp().show()` directly?
6. Why is `tasks` declared `private final`?

<details>
<summary>Answers</summary>

1. So an invalid task can never exist anywhere, whichever code creates it.
2. Nothing functionally. The method reference is shorter.
3. `MouseAdapter` is a class with many methods, not an interface with one abstract method.
4. So the model doesn't depend on Swing. A window, a test or a console can all subscribe.
5. Components would be created off the Event Dispatch Thread, which is not thread-safe and causes intermittent failures.
6. `private` stops outside code changing the list, `final` stops the variable being re-pointed.

</details>

**Next:** [Lesson 02, Swing deep dive](02-swing-deep-dive.md)
