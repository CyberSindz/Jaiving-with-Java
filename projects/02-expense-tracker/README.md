# ExpenseTracker

A Swing app to log income and expenses in a sortable table and see totals per category and per month.

![ExpenseTracker screenshot](docs/screenshot.png)

## Run it

Needs JDK 17 or newer. In a terminal, inside this folder:

```
javac ExpenseTracker.java
java ExpenseTracker
```

In VS Code: open this folder, open `ExpenseTracker.java`, click **Run** above `main`.

## How to use it

- Fill in the date (`2026-12-30`), type, category, amount and note, then click **Add**.
- Click a column title to sort. Select a row and click **Delete selected** to remove it.
- **Summary** shows expenses per category and per month.
- Data is saved to `expenses.csv` when you close the window (or click **Save CSV**) and loaded when you start.

## What's inside (one file: `ExpenseTracker.java`)

Every comment names the class or method used, so you can look it up in the [Java 21 Javadoc](https://docs.oracle.com/en/java/javase/21/docs/api/).

| Idea | Look up in the Javadoc |
|---|---|
| Record (one row of data) | `java.lang.Record` |
| Table on screen | `JTable`, `DefaultTableModel`, `JTable.setAutoCreateRowSorter` |
| Dates | `LocalDate.parse`, `YearMonth` |
| Money | `BigDecimal`, `RoundingMode` |
| Button clicks (lambda) | `ActionListener`, `Map.forEach` |
| Totals (streams) | `Stream.filter`, `Stream.map`, `Stream.reduce`, `Collectors.groupingBy`, `Collectors.reducing` |
| Saving and loading | `Files.write`, `Files.readAllLines` |
| Errors | `DateTimeParseException`, `IllegalArgumentException` |

## Next steps

- [ ] Edit an existing row
- [ ] Choose the currency
- [ ] Chart of spending per category
