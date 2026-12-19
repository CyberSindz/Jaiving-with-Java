# Lesson 02: Swing Deep Dive (How a Java GUI Comes to Life)

Goal: after this lesson you can build a new Swing screen from a blank file, and explain *why* each line is there.

Runnable examples for this lesson are in [`examples/`](examples/). Run each one as you read.

---

## 1. What Swing is

Swing is the GUI toolkit that ships with Java (package `javax.swing`). It is built on top of AWT (`java.awt`), Java's older window toolkit. You use Swing for the widgets (`JButton`, `JList`, ...) and AWT for helper classes (`Color`, `Font`, layouts, events).

Key idea: Swing components are **lightweight**. The operating system only gives Java one empty native window. Swing then *draws every button, label and list itself* in Java code. That's why a Swing app looks the same on Windows, macOS and Linux (and why the default look feels a bit dated).

## 2. How a GUI actually comes about (the life of a Swing program)

```
main()                         you create objects (JFrame, JButton, ...) and connect listeners
  |
  v
frame.setVisible(true)         Swing asks the OS for a real window and paints the component tree into it
  |
  v
main() returns                 but the program keeps running...
  |
  v
Event Dispatch Thread (EDT)    ...because Swing started a thread that loops forever:
   loop:  wait for an event (click, key, resize, timer)
          find the component it happened on
          call that component's listener  <-- YOUR code (e.g. a lambda)
          repaint whatever changed
```

Three things to take away:

1. **Building a GUI is just creating objects.** `new JButton("Add")` is a Java object. Nothing is on screen until the top-level window is made visible.
2. **Your code mostly *reacts*.** You don't write a loop that waits for clicks. You register a listener and Swing calls it. This style is called event-driven programming.
3. **There is one special thread, the EDT**, and all GUI work must happen on it (more in section 8).

## 3. The containment tree

Swing screens are trees. A container holds components, and containers can hold other containers. TaskMaster's tree:

```
JFrame "TaskMaster"                         top-level window
 └─ content pane (BorderLayout)
     ├─ NORTH:  JPanel (FlowLayout)         the input row
     │    ├─ JLabel "Task:"
     │    ├─ JTextField
     │    ├─ JComboBox<Priority>
     │    ├─ JButton "Add"
     │    ├─ JLabel "Show:"
     │    └─ JComboBox<String>              All / Open / Done
     ├─ CENTER: JScrollPane
     │    └─ JList<Task>                    the task list
     └─ SOUTH:  JPanel (BorderLayout)
          ├─ WEST:  JPanel (FlowLayout)     Toggle / Delete / Clear buttons
          └─ EAST:  JLabel                  status text
```

Rules of thumb:
- Every window needs a **top-level container** (`JFrame`, or `JDialog` for pop-ups).
- Group related widgets into a `JPanel` and give each panel its own layout.
- `frame.add(x)` and `panel.add(x)` put `x` into that container's content.

## 4. Layout managers: who decides where things go?

You almost never set pixel positions. Each container has a **layout manager** that asks every child for its preferred size and arranges them. That is why windows resize gracefully.

| Layout | Behaviour | Use it for |
|---|---|---|
| `FlowLayout` | Left to right, wraps to a new line when full (default for `JPanel`) | Rows of buttons or fields |
| `BorderLayout` | Five regions: NORTH, SOUTH, EAST, WEST, CENTER (default for `JFrame`). CENTER takes all leftover space | The skeleton of a whole window |
| `GridLayout` | Equal-sized cells in rows and columns | Keypads, calendars, uniform grids |
| `BoxLayout` | One row or one column | Forms and vertical stacks |
| `GridBagLayout` | Powerful and fiddly grid with spanning cells | Complex forms (learn it later) |

The standard recipe is **nesting**: BorderLayout for the window skeleton, then FlowLayout/GridLayout/BoxLayout panels inside the regions. TaskMaster does exactly this.

Run `LayoutPlayground.java` and resize the window to see each layout react.

Sizing tips: `frame.setSize(w, h)` sets a fixed size. `frame.pack()` instead shrinks the window to fit its contents' preferred sizes.

## 5. Events and listeners

An **event** is "something happened" (an `ActionEvent` for a click, a `MouseEvent`, a `KeyEvent`...). The pattern has three roles:

1. **Source**: the component the user touched (the button).
2. **Listener**: your code that wants to know (a lambda).
3. **Event object**: the details, passed to your code (`e`).

```java
button.addActionListener(e -> label.setText("Clicked!"));
//      ^ register          ^ event object  ^ your reaction
```

Common listeners:

| Listener | Fires when | Lambda-friendly? |
|---|---|---|
| `ActionListener` | button click, Enter in a text field, drop-down choice | Yes (one method) |
| `ListSelectionListener` | list or table selection changes | Yes |
| `DocumentListener` | text in a field changes | No (3 methods) |
| `MouseListener` / `MouseAdapter` | clicks, hovers | No, extend the Adapter |
| `KeyListener` / `KeyAdapter` | key presses | No, extend the Adapter |
| `WindowListener` / `WindowAdapter` | window opening, closing | No, extend the Adapter |

An `Adapter` is a ready-made class with empty versions of every method, so you override only the one you need. That is why TaskMaster uses `MouseAdapter` and `WindowAdapter` for double-click and close.

## 6. Models: why changing the data changes the screen

Complex components follow a **model/view split**:

| View (what you see) | Model (what it shows) |
|---|---|
| `JList` | `ListModel` (`DefaultListModel`) |
| `JTable` | `TableModel` |
| `JComboBox` | `ComboBoxModel` |
| `JTree` | `TreeModel` |

You change the model, and the view repaints itself. In TaskMaster, `refresh()` does `listModel.clear()` then `listModel.addAll(...)`, and the list on screen updates. You never draw rows by hand.

TaskMaster adds a second layer of the same idea: `TaskStore` is *your* model, and it notifies `TaskMasterApp` through the observer pattern (Lesson 01, section 12). So the data flows:

```
click -> listener lambda -> store.add(...) -> store fires change -> refresh() -> listModel updated -> JList repaints
```

## 7. Renderers: controlling how each row looks

A `JList` draws each row using a **cell renderer**. `ListCellRenderer` has a single method, so a lambda works:

```java
list.setCellRenderer((jl, task, index, selected, focused) -> {
    JLabel label = (JLabel) base.getListCellRendererComponent(jl, task, index, selected, focused);
    label.setForeground(task.done() ? Color.GRAY : Color.BLACK);
    return label;
});
```

The trick: start from the default renderer and tweak it, instead of building a label from scratch.

## 8. Threads: the Event Dispatch Thread (the most important Swing rule)

Swing components are **not thread-safe**. So Swing's rule is:

> Create and change GUI components only on the Event Dispatch Thread (EDT).

Two consequences:

**(a) Start the GUI on the EDT.** That is why every example ends with:

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new CounterApp().show());
}
```

`invokeLater` says "run this lambda on the EDT when you can."

**(b) Never do slow work on the EDT.** The EDT is also the thread that repaints the window. If a listener sleeps, downloads or loops for 3 seconds, the whole window freezes, because nobody is free to repaint or handle clicks. Fix: do the slow work on a background thread with `SwingWorker`, which hands the result back on the EDT.

Run `SlowTaskDemo.java`. Click "Freeze the window" and try to move the window; then try the SwingWorker button. The difference is the whole lesson.

## 9. Look and feel

By default Swing uses the cross-platform "Metal" look (what you see in the screenshot). To match the user's operating system, set a look and feel **before creating any components**:

```java
try {
    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); // native look
    // or: Nimbus, a more modern built-in look. Search "Swing Nimbus look and feel" to see how.
} catch (Exception ignored) { }
```

Free libraries such as FlatLaf give a modern flat look with a single line, once you learn how to add a dependency (Maven or Gradle).

## 10. The recipe: build any Swing screen

1. **Sketch** the screen on paper as boxes. Draw the nesting (the containment tree).
2. **Model first**: decide what data and operations exist, and write them *without* any Swing (like `TaskStore`).
3. **Create the components** (`new JButton(...)`, `new JList<>(model)`).
4. **Group and lay out**: put them into panels with the right layout managers, then add the panels to the frame.
5. **Wire the events**: add listeners (lambdas) that call the model.
6. **Subscribe to the model** so the view refreshes itself when data changes.
7. **Show it** with `setVisible(true)` inside `SwingUtilities.invokeLater`.

## 11. Exercises

1. Run all three examples. Change a colour, a text, a button label in each.
2. Add a "-1" button to `CounterApp`. Then add a "Double" button. Why does `count` have to be a field and not a local variable?
3. In `LayoutPlayground`, change the `GridLayout` to 3 rows by 2 columns. Resize the window and describe what happens.
4. In TaskMaster, move the "Show:" filter from the top row to the bottom panel. Which line of the containment tree changes?
5. Make TaskMaster use the system look and feel (section 9). Does the screenshot still match what you see?
6. **Stretch:** add a `JTextArea` in a `JScrollPane` to the EAST of the window that shows the selected task's details, using a `ListSelectionListener` (`list.addListSelectionListener(e -> ...)`).

## Further reading and watching

See the curated list in [`README.md`](README.md#resources). Start with the Bro Code Swing videos for frames, panels, buttons and layouts, then use the official Oracle Swing tutorial as a reference.
