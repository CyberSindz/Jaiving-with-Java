//importing the tools we need
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//Snake is a JPanel: a blank area we draw on -> Javadoc: javax.swing.JPanel
public class Snake extends JPanel {

    //declaring variables
    static final int CELL = 25;   //size of one square in pixels
    static final int COLS = 20;   //squares across
    static final int ROWS = 20;   //squares down
    static final int TOP = 40;    //space at the top for the score
    static final Path SCORE_FILE = Path.of("highscore.txt");
    static final Color PINK_LIGHT = new Color(255, 232, 240);
    static final Color PINK = new Color(255, 140, 190);
    static final Color PINK_DARK = new Color(200, 40, 120);

    List<Point> snake = new ArrayList<>();   //every square of the snake, head first -> Javadoc: java.awt.Point, java.util.ArrayList
    Point food;
    int dx, dy;                //direction we are moving now
    int nextDx, nextDy;        //direction the player asked for
    int score;
    int highScore;
    boolean gameOver;
    Random random = new Random();   //Javadoc: java.util.Random
    Timer timer;                    //Javadoc: javax.swing.Timer

    Snake() {
        //assigning the variables
        setPreferredSize(new Dimension(COLS * CELL, ROWS * CELL + TOP));
        setBackground(PINK_LIGHT);

        //assigning keys to actions using lambda (Runnable) -> Javadoc: java.lang.Runnable
        bindKey(KeyEvent.VK_UP, () -> turn(0, -1));
        bindKey(KeyEvent.VK_DOWN, () -> turn(0, 1));
        bindKey(KeyEvent.VK_LEFT, () -> turn(-1, 0));
        bindKey(KeyEvent.VK_RIGHT, () -> turn(1, 0));
        bindKey(KeyEvent.VK_W, () -> turn(0, -1));
        bindKey(KeyEvent.VK_S, () -> turn(0, 1));
        bindKey(KeyEvent.VK_A, () -> turn(-1, 0));
        bindKey(KeyEvent.VK_D, () -> turn(1, 0));
        bindKey(KeyEvent.VK_SPACE, () -> {
            if (gameOver) {
                newGame();
            }
        });

        //the game loop using lambda (ActionListener): every 120 milliseconds move and redraw
        //-> Javadoc: javax.swing.Timer, Component.repaint
        timer = new Timer(120, e -> {
            tick();
            repaint();
        });

        highScore = loadHighScore();
        newGame();
        timer.start();
    }

    //connecting a key to an action -> Javadoc: javax.swing.InputMap, javax.swing.ActionMap, javax.swing.AbstractAction
    void bindKey(int keyCode, Runnable action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), keyCode);
        getActionMap().put(keyCode, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    void newGame() {
        //assigning the variables: a snake of 3 squares moving right
        snake.clear();
        snake.add(new Point(5, 10));
        snake.add(new Point(4, 10));
        snake.add(new Point(3, 10));
        dx = 1;
        dy = 0;
        nextDx = 1;
        nextDy = 0;
        score = 0;
        gameOver = false;
        timer.setDelay(120);
        placeFood();
    }

    void turn(int newDx, int newDy) {
        //the snake cannot turn back on itself
        if (newDx == -dx && newDy == -dy) {
            return;
        }
        nextDx = newDx;
        nextDy = newDy;
    }

    //this runs every time the timer fires: move the snake one square
    void tick() {
        if (gameOver) {
            return;
        }
        dx = nextDx;
        dy = nextDy;
        Point head = snake.get(0);
        Point newHead = new Point(head.x + dx, head.y + dy);

        //checking for a crash
        boolean hitWall = newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS;
        boolean hitSelf = snake.contains(newHead);   //Javadoc: List.contains (uses Point.equals)
        if (hitWall || hitSelf) {
            gameOver = true;
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }
            return;
        }

        snake.add(0, newHead);   //the new head goes in front
        if (newHead.equals(food)) {
            score++;
            timer.setDelay(Math.max(60, 120 - score * 3));   //faster after every food -> Javadoc: Timer.setDelay
            placeFood();
        } else {
            snake.remove(snake.size() - 1);   //no food eaten: the tail moves away
        }
    }

    void placeFood() {
        if (snake.size() >= COLS * ROWS) {
            gameOver = true;   //the snake fills the whole board: you win
            return;
        }
        //picking random squares until one is empty -> Javadoc: Random.nextInt
        do {
            food = new Point(random.nextInt(COLS), random.nextInt(ROWS));
        } while (snake.contains(food));
    }

    //giving output: drawing the game -> Javadoc: javax.swing.JComponent.paintComponent, java.awt.Graphics
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        //score bar
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("Score: " + score + "      High score: " + highScore, 10, 26);

        //board
        g.setColor(Color.WHITE);
        g.fillRect(0, TOP, COLS * CELL, ROWS * CELL);

        //food
        g.setColor(new Color(200, 30, 60));
        g.fillOval(food.x * CELL + 3, TOP + food.y * CELL + 3, CELL - 6, CELL - 6);

        //snake: drawing every square using a loop (the head is darker)
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            g.setColor(i == 0 ? PINK_DARK : PINK);
            g.fillRoundRect(p.x * CELL + 1, TOP + p.y * CELL + 1, CELL - 2, CELL - 2, 8, 8);
        }

        //game over message
        if (gameOver) {
            g.setColor(new Color(255, 255, 255, 200));
            g.fillRect(0, TOP, COLS * CELL, ROWS * CELL);
            g.setColor(PINK_DARK);
            g.setFont(new Font("SansSerif", Font.BOLD, 40));
            drawCentered(g, "GAME OVER", TOP + 230);
            g.setFont(new Font("SansSerif", Font.PLAIN, 18));
            drawCentered(g, "Press SPACE to play again", TOP + 270);
        }
    }

    //centring text using FontMetrics -> Javadoc: java.awt.FontMetrics.stringWidth
    void drawCentered(Graphics g, String text, int y) {
        FontMetrics fm = g.getFontMetrics();
        int x = (COLS * CELL - fm.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    int loadHighScore() {
        try {
            //reading the number from the file -> Javadoc: Files.readString, Integer.parseInt
            return Integer.parseInt(Files.readString(SCORE_FILE).trim());
        } catch (IOException | NumberFormatException ex) {
            return 0;   //no file yet, or the file is broken
        }
    }

    void saveHighScore() {
        try {
            Files.writeString(SCORE_FILE, String.valueOf(highScore));   //Javadoc: Files.writeString
        } catch (IOException ex) {
            System.out.println("Could not save the high score: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        //starting Swing on the right thread using lambda (Runnable) -> Javadoc: SwingUtilities.invokeLater
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake");
            frame.add(new Snake());
            frame.pack();   //making the window fit the panel -> Javadoc: Window.pack
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
