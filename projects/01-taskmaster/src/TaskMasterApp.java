import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

/** The "view + controller": builds the window and connects clicks to the model. */
public class TaskMasterApp {

    private static final Path SAVE_FILE = Path.of("tasks.txt");

    // Colour palette: a touch of pink. Change these three lines to re-theme the whole app.
    private static final Color PINK_LIGHT = new Color(255, 232, 240);     // panel backgrounds
    private static final Color PINK = new Color(255, 160, 200);           // buttons
    private static final Color PINK_SELECTION = new Color(255, 192, 217); // selected row

    private final TaskStore store = new TaskStore();
    private final DefaultListModel<Task> listModel = new DefaultListModel<>();
    private final JList<Task> list = new JList<>(listModel);
    private final JComboBox<String> filterBox = new JComboBox<>(new String[]{"All", "Open", "Done"});
    private final JLabel status = new JLabel(" ");
    private final JFrame frame = new JFrame("TaskMaster");

    private void show() {
        // --- Top row: type a task, pick a priority, add it ---
        JTextField input = new JTextField(20);
        JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
        priorityBox.setSelectedItem(Priority.MEDIUM);
        JButton addButton = new JButton("Add");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(PINK_LIGHT);
        top.add(new JLabel("Task:"));
        top.add(input);
        top.add(priorityBox);
        top.add(addButton);
        top.add(new JLabel("  Show:"));
        top.add(filterBox);

        // A Runnable is a lambda with no inputs and no output. We reuse it for two triggers.
        Runnable addTask = () -> {
            try {
                store.add(new Task(input.getText(), (Priority) priorityBox.getSelectedItem(), false));
                input.setText("");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
            input.requestFocusInWindow();
        };
        addButton.addActionListener(e -> addTask.run()); // click the button
        input.addActionListener(e -> addTask.run());     // or press Enter

        // --- Centre: the list. A cell renderer decides how each row looks. ---
        ListCellRenderer<Object> base = new DefaultListCellRenderer();
        list.setCellRenderer((jl, task, index, selected, focused) -> {
            JLabel label = (JLabel) base.getListCellRendererComponent(jl, task, index, selected, focused);
            if (!selected) {
                label.setForeground(task.done() ? Color.GRAY
                        : task.priority() == Priority.HIGH ? new Color(180, 30, 30) : Color.BLACK);
            }
            return label;
        });

        // The old way: an anonymous class. MouseAdapter has several methods, so it is not a
        // functional interface and we cannot use a lambda here.
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    selectedTask().ifPresent(store::toggle); // double-click toggles done
                }
            }
        });

        // --- Bottom row: actions and status ---
        JButton toggleButton = new JButton("Toggle done");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear done");

        toggleButton.addActionListener(e -> selectedTask().ifPresent(store::toggle));
        deleteButton.addActionListener(e -> selectedTask().ifPresent(store::remove));
        clearButton.addActionListener(e -> store.clearDone());
        filterBox.addActionListener(e -> refresh());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(PINK_LIGHT);
        buttons.add(toggleButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(PINK_LIGHT);
        bottom.add(buttons, BorderLayout.WEST);
        bottom.add(status, BorderLayout.EAST);
        status.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        // Style every button in one go; stylePink is passed as a method reference.
        Stream.of(addButton, toggleButton, deleteButton, clearButton).forEach(TaskMasterApp::stylePink);
        list.setSelectionBackground(PINK_SELECTION);

        // --- Wire the model to the view: whenever data changes, redraw the list ---
        store.onChange(this::refresh);

        try {
            store.load(SAVE_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not load tasks: " + e.getMessage());
        }
        refresh();

        // --- Assemble the window ---
        frame.setLayout(new BorderLayout());
        frame.add(top, BorderLayout.NORTH);
        frame.add(new JScrollPane(list), BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    store.save(SAVE_FILE);
                } catch (IOException ex) {
                    System.err.println("Could not save: " + ex.getMessage());
                }
            }
        });

        frame.setSize(680, 420);
        frame.setLocationRelativeTo(null); // centre on screen
        frame.setVisible(true);
        input.requestFocusInWindow();
    }

    private static void stylePink(JButton button) {
        button.setBackground(PINK);
        button.setFocusPainted(false);
    }

    /** Optional says "there may or may not be a selection" without using null checks. */
    private Optional<Task> selectedTask() {
        return Optional.ofNullable(list.getSelectedValue());
    }

    private void refresh() {
        // A switch expression whose arms are lambdas/method references of type Predicate<Task>.
        Predicate<Task> condition = switch ((String) filterBox.getSelectedItem()) {
            case "Open" -> t -> !t.done();
            case "Done" -> Task::done;
            default -> t -> true;
        };
        listModel.clear();
        listModel.addAll(store.filter(condition));
        status.setText(store.summary() + "   |   open: " + store.openCountByPriority());
    }

    public static void main(String[] args) {
        // Swing is not thread-safe: all GUI work must happen on the Event Dispatch Thread.
        SwingUtilities.invokeLater(() -> new TaskMasterApp().show());
    }
}
