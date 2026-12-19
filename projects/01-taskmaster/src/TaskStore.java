import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * The "model": holds the data and the rules, and knows nothing about Swing.
 * Keeping logic out of the GUI makes it easy to test and to change later.
 */
public class TaskStore {

    private final List<Task> tasks = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    // ---- Observer pattern: anyone can say "tell me when something changes" ----
    public void onChange(Runnable listener) {
        listeners.add(listener);
    }

    private void fireChanged() {
        listeners.forEach(Runnable::run); // method reference: same as l -> l.run()
    }

    // ---- Changing data ----
    public void add(Task task) {
        tasks.add(task);
        fireChanged();
    }

    public void toggle(Task task) {
        int i = tasks.indexOf(task);
        if (i >= 0) {
            tasks.set(i, task.toggled());
            fireChanged();
        }
    }

    public void remove(Task task) {
        if (tasks.remove(task)) {
            fireChanged();
        }
    }

    public void clearDone() {
        if (tasks.removeIf(Task::done)) { // removeIf takes a Predicate
            fireChanged();
        }
    }

    // ---- Reading data with streams ----
    /** Tasks matching the filter, highest priority first, then A-Z. */
    public List<Task> filter(Predicate<Task> condition) {
        return tasks.stream()
                .filter(condition)
                .sorted(Comparator.comparing(Task::priority).reversed()
                        .thenComparing(Task::title, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /** How many unfinished tasks there are at each priority. */
    public Map<Priority, Long> openCountByPriority() {
        return tasks.stream()
                .filter(t -> !t.done())
                .collect(Collectors.groupingBy(
                        Task::priority,
                        () -> new EnumMap<>(Priority.class),
                        Collectors.counting()));
    }

    public String summary() {
        long done = tasks.stream().filter(Task::done).count();
        return done + " of " + tasks.size() + " done";
    }

    // ---- Saving and loading (one task per line: done|PRIORITY|title) ----
    public void save(Path file) throws IOException {
        List<String> lines = tasks.stream()
                .map(t -> t.done() + "|" + t.priority() + "|" + t.title())
                .toList();
        Files.write(file, lines);
    }

    public void load(Path file) throws IOException {
        if (!Files.exists(file)) {
            return; // first run: nothing to load
        }
        tasks.clear();
        for (String line : Files.readAllLines(file)) {
            String[] parts = line.split("\\|", 3);
            if (parts.length == 3) {
                try {
                    tasks.add(new Task(parts[2], Priority.valueOf(parts[1]), Boolean.parseBoolean(parts[0])));
                } catch (IllegalArgumentException e) {
                    // bad line in the file: skip it rather than crash
                }
            }
        }
        fireChanged();
    }
}
