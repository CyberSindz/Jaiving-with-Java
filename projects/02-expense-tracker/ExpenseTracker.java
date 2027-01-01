//importing the tools we need
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class ExpenseTracker {

    //declaring variables
    //a record holds one row of data -> Javadoc: java.lang.Record
    record Expense(LocalDate date, String type, String category, BigDecimal amount, String note) { }

    static final Path FILE = Path.of("expenses.csv");   //where the data is saved -> Javadoc: java.nio.file.Path
    static final String[] COLUMNS = {"Date", "Type", "Category", "Amount", "Note"};
    static final Color PINK_LIGHT = new Color(255, 232, 240);
    static final Color PINK = new Color(255, 160, 200);

    //declaring the table model, overriding 2 methods -> Javadoc: javax.swing.table.DefaultTableModel
    DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   //the user cannot type inside the table
        }

        @Override
        public Class<?> getColumnClass(int column) {
            //so sorting works for dates and numbers, not only text
            if (column == 0) return LocalDate.class;
            if (column == 3) return BigDecimal.class;
            return String.class;
        }
    };

    //declaring the screen parts -> Javadoc: javax.swing.JTable, JTextField, JComboBox, JLabel, JFrame
    JTable table = new JTable(tableModel);
    JTextField dateField = new JTextField(LocalDate.now().toString(), 8);
    JComboBox<String> typeBox = new JComboBox<>(new String[]{"Expense", "Income"});
    JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Food", "Transport", "Rent", "Fun", "Other"});
    JTextField amountField = new JTextField(6);
    JTextField noteField = new JTextField(12);
    JLabel totalsLabel = new JLabel(" ");
    JFrame frame = new JFrame("ExpenseTracker");

    void show() {
        //building the top form -> Javadoc: javax.swing.JPanel, java.awt.FlowLayout
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBackground(PINK_LIGHT);
        JButton addButton = new JButton("Add");
        form.add(new JLabel("Date:"));
        form.add(dateField);
        form.add(typeBox);
        form.add(categoryBox);
        form.add(new JLabel("Amount:"));
        form.add(amountField);
        form.add(new JLabel("Note:"));
        form.add(noteField);
        form.add(addButton);

        //building the bottom buttons
        JButton deleteButton = new JButton("Delete selected");
        JButton summaryButton = new JButton("Summary");
        JButton saveButton = new JButton("Save CSV");
        JButton loadButton = new JButton("Load CSV");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(PINK_LIGHT);
        buttons.add(deleteButton);
        buttons.add(summaryButton);
        buttons.add(saveButton);
        buttons.add(loadButton);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(PINK_LIGHT);
        bottom.add(buttons, BorderLayout.WEST);
        bottom.add(totalsLabel, BorderLayout.EAST);

        //colouring the buttons pink using a loop
        for (JButton b : new JButton[]{addButton, deleteButton, summaryButton, saveButton, loadButton}) {
            b.setBackground(PINK);
            b.setFocusPainted(false);
        }

        //letting the user click a column title to sort -> Javadoc: JTable.setAutoCreateRowSorter
        table.setAutoCreateRowSorter(true);

        //assigning the button actions using lambda (ActionListener) -> Javadoc: java.awt.event.ActionListener
        addButton.addActionListener(e -> addExpense());
        summaryButton.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, makeSummary(getExpenses()), "Summary", JOptionPane.INFORMATION_MESSAGE));
        saveButton.addActionListener(e -> saveCsv());
        loadButton.addActionListener(e -> loadCsv());
        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                //the table may be sorted, so we convert the row number -> Javadoc: JTable.convertRowIndexToModel
                tableModel.removeRow(table.convertRowIndexToModel(row));
                updateTotals();
            }
        });

        //saving when the window closes (anonymous class, not a lambda, because WindowAdapter has many methods)
        //-> Javadoc: java.awt.event.WindowAdapter
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveCsv();
            }
        });

        //putting everything in the window -> Javadoc: java.awt.BorderLayout, javax.swing.JScrollPane
        frame.setLayout(new BorderLayout());
        frame.add(form, BorderLayout.NORTH);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 460);
        frame.setLocationRelativeTo(null);

        //loading old data if the file exists
        if (Files.exists(FILE)) {
            loadCsv();
        }
        updateTotals();
        frame.setVisible(true);
    }

    void addExpense() {
        try {
            //assigning the variables
            //text to date -> Javadoc: java.time.LocalDate.parse
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            //text to money -> Javadoc: java.math.BigDecimal, setScale
            BigDecimal amount = new BigDecimal(amountField.getText().trim()).setScale(2, RoundingMode.HALF_UP);
            if (amount.signum() <= 0) {
                throw new IllegalArgumentException("Amount must be above 0");
            }
            String note = noteField.getText().trim().replace(",", ";");   //a comma would break the CSV line

            //giving output: a new row in the table
            tableModel.addRow(new Object[]{date, typeBox.getSelectedItem(), categoryBox.getSelectedItem(), amount, note});
            amountField.setText("");
            noteField.setText("");
            updateTotals();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(frame, "Date must look like 2026-12-30");
        } catch (IllegalArgumentException ex) {
            //NumberFormatException is a kind of IllegalArgumentException
            JOptionPane.showMessageDialog(frame, "Amount must be a number above 0");
        }
    }

    //turning the table rows into a list of Expense objects
    List<Expense> getExpenses() {
        List<Expense> list = new ArrayList<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            list.add(new Expense(
                    (LocalDate) tableModel.getValueAt(i, 0),
                    (String) tableModel.getValueAt(i, 1),
                    (String) tableModel.getValueAt(i, 2),
                    (BigDecimal) tableModel.getValueAt(i, 3),
                    (String) tableModel.getValueAt(i, 4)));
        }
        return list;
    }

    void updateTotals() {
        List<Expense> list = getExpenses();
        //adding numbers using stream -> Javadoc: Stream.filter, Stream.map, Stream.reduce, BigDecimal::add
        BigDecimal income = list.stream()
                .filter(x -> x.type().equals("Income"))
                .map(Expense::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = list.stream()
                .filter(x -> x.type().equals("Expense"))
                .map(Expense::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalsLabel.setText("Income: " + income + "    Expenses: " + spent + "    Balance: " + income.subtract(spent) + "   ");
    }

    static String makeSummary(List<Expense> list) {
        //grouping using stream -> Javadoc: Collectors.groupingBy, Collectors.reducing
        Map<String, BigDecimal> perCategory = list.stream()
                .filter(x -> x.type().equals("Expense"))
                .collect(Collectors.groupingBy(Expense::category, TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Expense::amount, BigDecimal::add)));

        //grouping by month -> Javadoc: java.time.YearMonth
        Map<YearMonth, BigDecimal> perMonth = list.stream()
                .filter(x -> x.type().equals("Expense"))
                .collect(Collectors.groupingBy(x -> YearMonth.from(x.date()), TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Expense::amount, BigDecimal::add)));

        //building the text -> Javadoc: StringBuilder, Map.forEach (lambda with two inputs)
        StringBuilder text = new StringBuilder("Expenses per category:\n");
        perCategory.forEach((category, total) -> text.append("   ").append(category).append(": ").append(total).append("\n"));
        text.append("\nExpenses per month:\n");
        perMonth.forEach((month, total) -> text.append("   ").append(month).append(": ").append(total).append("\n"));
        return text.toString();
    }

    //one CSV line looks like: 2026-12-30,Expense,Food,45.50,Lunch
    static String toCsvLine(Expense e) {
        return String.join(",", e.date().toString(), e.type(), e.category(), e.amount().toPlainString(), e.note());
    }

    static Expense fromCsvLine(String line) {
        String[] parts = line.split(",", 5);   //Javadoc: String.split
        return new Expense(
                LocalDate.parse(parts[0]),
                parts[1],
                parts[2],
                new BigDecimal(parts[3]).setScale(2, RoundingMode.HALF_UP),
                parts.length > 4 ? parts[4] : "");
    }

    void saveCsv() {
        try {
            //turning every expense into a line using stream -> Javadoc: Stream.map, Stream.toList
            List<String> lines = getExpenses().stream().map(ExpenseTracker::toCsvLine).toList();
            Files.write(FILE, lines);   //Javadoc: java.nio.file.Files.write
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not save: " + ex.getMessage());
        }
    }

    void loadCsv() {
        try {
            List<String> lines = Files.readAllLines(FILE);   //Javadoc: java.nio.file.Files.readAllLines
            tableModel.setRowCount(0);                       //clearing the table first
            for (String line : lines) {
                try {
                    Expense e = fromCsvLine(line);
                    tableModel.addRow(new Object[]{e.date(), e.type(), e.category(), e.amount(), e.note()});
                } catch (RuntimeException ex) {
                    //a broken line is skipped instead of crashing the app
                }
            }
            updateTotals();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not load: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        //starting Swing on the right thread using lambda (Runnable) -> Javadoc: SwingUtilities.invokeLater
        SwingUtilities.invokeLater(() -> new ExpenseTracker().show());
    }
}
