import javax.swing.*;
import java.awt.*;

/** Shows why the Event Dispatch Thread must never be blocked, and how SwingWorker fixes it. */
public class SlowTaskDemo {

    private void show() {
        JFrame frame = new JFrame("Freeze vs SwingWorker");
        JLabel label = new JLabel("Idle", SwingConstants.CENTER);
        JButton freeze = new JButton("Freeze the window (bad)");
        JButton worker = new JButton("Use SwingWorker (good)");

        // BAD: this lambda runs on the EDT, so sleeping here freezes everything, including repainting.
        freeze.addActionListener(e -> {
            label.setText("Working...");   // you will never see this text: no repaint can happen
            sleep(3000);
            label.setText("Done (the window was frozen)");
        });

        // GOOD: slow work happens on a background thread; the result is delivered back on the EDT.
        worker.addActionListener(e -> {
            label.setText("Working in the background...");
            worker.setEnabled(false);
            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {      // background thread
                    sleep(3000);
                    return "Done (the window stayed responsive)";
                }

                @Override
                protected void done() {                   // back on the EDT
                    try {
                        label.setText(get());
                    } catch (Exception ex) {
                        label.setText("Failed: " + ex.getMessage());
                    }
                    worker.setEnabled(true);
                }
            }.execute();
        });

        JPanel buttons = new JPanel();
        buttons.add(freeze);
        buttons.add(worker);
        frame.add(label, BorderLayout.CENTER);
        frame.add(buttons, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(520, 180);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SlowTaskDemo().show());
    }
}
