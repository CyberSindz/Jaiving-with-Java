# Snake

The classic Snake game in a Swing window, with score, speed-up and a saved high score.

![Snake gameplay](docs/screenshot.png)

## Run it

Needs JDK 17 or newer. In a terminal, inside this folder:

```
javac Snake.java
java Snake
```

In VS Code: open this folder, open `Snake.java`, click **Run** above `main`.

## How to play

| Key | Action |
|---|---|
| Arrow keys or W A S D | Turn the snake |
| Space | Play again after Game Over |

Eat the red food to grow and score. The game speeds up as you score. Hitting a wall or yourself ends the game. The high score is saved to `highscore.txt`.

![Game over screen](docs/screenshot-gameover.png)

## What's inside (one file: `Snake.java`)

Every comment names the class or method used, so you can look it up in the [Java 21 Javadoc](https://docs.oracle.com/en/java/javase/21/docs/api/).

| Idea | Look up in the Javadoc |
|---|---|
| Drawing on screen | `JPanel`, `JComponent.paintComponent`, `Graphics`, `FontMetrics` |
| Game loop (lambda) | `javax.swing.Timer`, `Timer.setDelay`, `Component.repaint` |
| Keyboard input (lambda) | `InputMap`, `ActionMap`, `AbstractAction`, `Runnable` |
| Snake and food positions | `java.awt.Point`, `ArrayList`, `List.contains` |
| Random food | `Random.nextInt` |
| High score file | `Files.readString`, `Files.writeString` |
| Starting safely | `SwingUtilities.invokeLater`, `Window.pack` |

## Next steps

- [ ] Pause with P
- [ ] Walls that wrap around
- [ ] Difficulty levels (start speed)
