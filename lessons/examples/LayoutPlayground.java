import javax.swing.*;
import java.awt.*;

/** One window that shows four layout managers side by side. Resize it and watch what each one does. */
public class LayoutPlayground {

    private static JPanel box(String title, LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBorder(BorderFactory.createTitledBorder(title));
        return p;
    }

    private void show() {
        JFrame frame = new JFrame("Layout playground");

        JPanel flow = box("FlowLayout: left to right, wraps", new FlowLayout());
        for (int i = 1; i <= 6; i++) flow.add(new JButton("Btn " + i));

        JPanel border = box("BorderLayout: 5 regions", new BorderLayout(4, 4));
        border.add(new JButton("NORTH"), BorderLayout.NORTH);
        border.add(new JButton("SOUTH"), BorderLayout.SOUTH);
        border.add(new JButton("WEST"), BorderLayout.WEST);
        border.add(new JButton("EAST"), BorderLayout.EAST);
        border.add(new JButton("CENTER (takes the rest)"), BorderLayout.CENTER);

        JPanel grid = box("GridLayout: equal cells", new GridLayout(2, 3, 4, 4));
        for (int i = 1; i <= 6; i++) grid.add(new JButton("Cell " + i));

        JPanel boxPanel = box("BoxLayout: one column", null);
        boxPanel.setLayout(new BoxLayout(boxPanel, BoxLayout.Y_AXIS));
        for (int i = 1; i <= 3; i++) boxPanel.add(new JButton("Row " + i));

        frame.setLayout(new GridLayout(2, 2, 8, 8));
        frame.add(flow);
        frame.add(border);
        frame.add(grid);
        frame.add(boxPanel);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(780, 460);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LayoutPlayground().show());
    }
}
