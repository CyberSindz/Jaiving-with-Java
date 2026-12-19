/**
 * A record is a short way to write an immutable data class.
 * Java generates the constructor, getters (title(), priority(), done()),
 * equals(), hashCode() and toString() for us.
 */
public record Task(String title, Priority priority, boolean done) {

    // "Compact constructor": runs before the fields are assigned, so we can validate.
    public Task {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        title = title.trim();
    }

    // Records are immutable, so "changing" a task means making a modified copy.
    public Task toggled() {
        return new Task(title, priority, !done);
    }

    // JList calls toString() to decide what text to show.
    @Override
    public String toString() {
        return (done ? "[x] " : "[ ] ") + title + "  (" + priority + ")";
    }
}
