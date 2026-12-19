import javax.swing.*;
import java.awt.*;

/** Smallest useful Swing app: one label, two buttons, two lambdas. */
public class CounterApp {

    // An instance field, so lambdas may change it. (Local variables captured by a lambda must not be reassigned.)
    private int count = 0;

    private void show() {
        JFrame frame = new JFrame("Counter");
        JLabel label = new JLabel("Count: 0", SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(28f));
        JButton plus = new JButton("+1");
        JButton reset = new JButton("Reset");

        plus.addActionListener(e -> label.setText("Count: " + (++count)));
        reset.addActionListener(e -> {
            count = 0;
            label.setText("Count: 0");
        });

        JPanel buttons = new JPanel();   // FlowLayout by default
        buttons.add(plus);
        buttons.add(reset);

        frame.add(label, BorderLayout.CENTER);
        frame.add(buttons, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 180);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);          // nothing appears until this line
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CounterApp().show());
    }
}
