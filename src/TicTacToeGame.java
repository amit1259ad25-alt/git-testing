/*
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class TicTacToeGame extends JPanel {
    private static final int GRID_COUNT = 3;
    private static final int CELL_SIZE = 150; // Size of each cell block in pixels
    private static final int PADDING = 30;    // Interior spacing context for shapes

    // Core game state storage array
    private char[][] boardMatrix;
    private char activePlayer;
    private boolean isFinished;
    private String feedbackLabel;

    public TicTacToeGame() {
        this.boardMatrix = new char[GRID_COUNT][GRID_COUNT];
        resetMatch();

        // Mouse interaction event handler
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // If game is over, any click clears the board canvas
                if (isFinished) {
                    resetMatch();
                    repaint();
                    return;
                }

                // Map raw window pixel positions directly to 0-2 array index steps
                int columnIdx = e.getX() / CELL_SIZE;
                int rowIdx = e.getY() / CELL_SIZE;

                // Guard boundary validation condition
                if (rowIdx >= 0 && rowIdx < GRID_COUNT && columnIdx >= 0 && columnIdx < GRID_COUNT) {
                    if (boardMatrix[rowIdx][columnIdx] == '\0') {
                        boardMatrix[rowIdx][columnIdx] = activePlayer;
                        evaluateMatchResult(rowIdx, columnIdx);
                        if (!isFinished) {
                            togglePlayerTurn();
                        }
                        repaint(); // Requests structural window update refresh
                    }
                }
            }
        });
    }

    private void resetMatch() {
        for (int row = 0; row < GRID_COUNT; row++) {
            for (int col = 0; col < GRID_COUNT; col++) {
                boardMatrix[row][col] = '\0';
            }
        }
        activePlayer = 'X';
        isFinished = false;
        feedbackLabel = "Player X's Turn";
    }

    private void togglePlayerTurn() {
        activePlayer = (activePlayer == 'X') ? 'O' : 'X';
        feedbackLabel = "Player " + activePlayer + "'s Turn";
    }

    private void evaluateMatchResult(int lastR, int lastC) {
        // 1. Horizontal row evaluation check
        if (boardMatrix[lastR][0] == activePlayer && boardMatrix[lastR][1] == activePlayer && boardMatrix[lastR][2] == activePlayer) {
            triggerWinState(); return;
        }
        // 2. Vertical column evaluation check
        if (boardMatrix[0][lastC] == activePlayer && boardMatrix[1][lastC] == activePlayer && boardMatrix[2][lastC] == activePlayer) {
            triggerWinState(); return;
        }
        // 3. Main diagonal evaluation check
        if (boardMatrix[0][0] == activePlayer && boardMatrix[1][1] == activePlayer && boardMatrix[2][2] == activePlayer) {
            triggerWinState(); return;
        }
        // 4. Inverse diagonal evaluation check
        if (boardMatrix[0][2] == activePlayer && boardMatrix[1][1] == activePlayer && boardMatrix[2][0] == activePlayer) {
            triggerWinState(); return;
        }

        // 5. Full grid sequence iteration to identify stalemate draw
        boolean cellsRemaining = false;
        for (int r = 0; r < GRID_COUNT; r++) {
            for (int c = 0; c < GRID_COUNT; c++) {
                if (boardMatrix[r][c] == '\0') {
                    cellsRemaining = true;
                }
            }
        }

        if (!cellsRemaining) {
            isFinished = true;
            feedbackLabel = "Stalemate Draw! Click anywhere to reset.";
        }
    }

    private void triggerWinState() {
        isFinished = true;
        feedbackLabel = "Player " + activePlayer + " Wins! Click anywhere to reset.";
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Configuration: Enable spatial edge anti-aliasing smoothing properties
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw solid background layer panel
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Vector Graphics Loop Sequence: Iterates structural grid frame boundaries
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(6));
        for (int lineOffset = 1; lineOffset < GRID_COUNT; lineOffset++) {
            // Draw matching vertical separating bars
            g2d.drawLine(lineOffset * CELL_SIZE, 0, lineOffset * CELL_SIZE, CELL_SIZE * GRID_COUNT);
            // Draw matching horizontal separating bars
            g2d.drawLine(0, lineOffset * CELL_SIZE, CELL_SIZE * GRID_COUNT, lineOffset * CELL_SIZE);
        }

        // Symbol Matrix Iteration Sequence: Checks array memory contents to paint tokens
        for (int row = 0; row < GRID_COUNT; row++) {
            for (int col = 0; col < GRID_COUNT; col++) {
                int pxX = col * CELL_SIZE;
                int pxY = row * CELL_SIZE;

                if (boardMatrix[row][col] == 'X') {
                    g2d.setColor(new Color(230, 50, 50)); // Red line styling
                    g2d.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(pxX + PADDING, pxY + PADDING, pxX + CELL_SIZE - PADDING, pxY + CELL_SIZE - PADDING);
                    g2d.drawLine(pxX + CELL_SIZE - PADDING, pxY + PADDING, pxX + PADDING, pxY + CELL_SIZE - PADDING);
                } else if (boardMatrix[row][col] == 'O') {
                    g2d.setColor(new Color(50, 120, 230)); // Blue oval geometry styling
                    g2d.setStroke(new BasicStroke(10));
                    g2d.drawOval(pxX + PADDING, pxY + PADDING, CELL_SIZE - (PADDING * 2), CELL_SIZE - (PADDING * 2));
                }
            }
        }

        // Bottom informational text state bar panel drawing instructions
        g2d.setColor(new Color(235, 235, 235));
        g2d.fillRect(0, CELL_SIZE * GRID_COUNT, getWidth(), 60);
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString(feedbackLabel, 24, (CELL_SIZE * GRID_COUNT) + 36);
    }

    public static void main(String[] args) {
        // Main program frame window assembly initialization
        SwingUtilities.invokeLater(() -> {
            JFrame gameFrame = new JFrame("Java Graphics Tic-Tac-Toe");
            TicTacToeGame boardPanel = new TicTacToeGame();

            // Adjust frame canvas sizing context parameters automatically
            gameFrame.setSize(CELL_SIZE * GRID_COUNT + 16, CELL_SIZE * GRID_COUNT + 99);
            gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            gameFrame.add(boardPanel);
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setVisible(true);
        });
    }
}
*//*import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class TicTacToeGame extends JPanel {
    private static final int GRID_COUNT = 3;
    private static final int CELL_SIZE = 150;
    private static final int PADDING = 30;

    private char[][] boardMatrix;
    private char activePlayer;
    private boolean isFinished;
    private String feedbackLabel;

    // Dynamic Color Variable
    private float colorHue = 0.0f;

    public TicTacToeGame() {
        this.boardMatrix = new char[GRID_COUNT][GRID_COUNT];
        resetMatch();

        // Animation Timer: Shifts background colors dynamically at 60 Frames Per Second
        Timer animationTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                colorHue += 0.002f; // Controls the speed of color transformation
                if (colorHue > 1.0f) colorHue = 0.0f;
                repaint(); // Forces Graphics layout to redraw color frames continuously
            }
        });
        animationTimer.start();

        // Mouse click processor
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isFinished) {
                    resetMatch();
                    return;
                }

                int columnIdx = e.getX() / CELL_SIZE;
                int rowIdx = e.getY() / CELL_SIZE;

                if (rowIdx >= 0 && rowIdx < GRID_COUNT && columnIdx >= 0 && columnIdx < GRID_COUNT) {
                    if (boardMatrix[rowIdx][columnIdx] == '\0') {
                        boardMatrix[rowIdx][columnIdx] = activePlayer;

                        // Play placement audio effect
                        playSound("place_token.wav");

                        evaluateMatchResult(rowIdx, columnIdx);
                        if (!isFinished) {
                            togglePlayerTurn();
                        }
                    }
                }
            }
        });
    }

    // Audio Engine Module
    private void playSound(String soundFile) {
        new Thread(() -> {
            try {
                java.io.File file = new java.io.File(soundFile);
                if (!file.exists()) {
                    System.out.println("Audio track file missing: " + soundFile);
                    return;
                }

                // Standard modern javax.sound interface pipeline
                javax.sound.sampled.AudioInputStream stream = javax.sound.sampled.AudioSystem.getAudioInputStream(file);
                javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                clip.open(stream);

                // Explicitly rewind and trigger playback
                clip.setFramePosition(0);
                clip.start();

                // Keep the thread alive just long enough for the sound effect to stream
                Thread.sleep(200);

            } catch (Exception e) {
                System.out.println("Audio playback error: " + e.getMessage());
            }
        }).start();
    }

    private void resetMatch() {
        for (int row = 0; row < GRID_COUNT; row++) {
            for (int col = 0; col < GRID_COUNT; col++) {
                boardMatrix[row][col] = '\0';
            }
        }
        activePlayer = 'X';
        isFinished = false;
        feedbackLabel = "Player X's Turn";
    }

    private void togglePlayerTurn() {
        activePlayer = (activePlayer == 'X') ? 'O' : 'X';
        feedbackLabel = "Player " + activePlayer + "'s Turn";
    }

    private void evaluateMatchResult(int lastR, int lastC) {
        if (boardMatrix[lastR][0] == activePlayer && boardMatrix[lastR][1] == activePlayer && boardMatrix[lastR][2] == activePlayer) { triggerWinState(); return; }
        if (boardMatrix[0][lastC] == activePlayer && boardMatrix[1][lastC] == activePlayer && boardMatrix[2][lastC] == activePlayer) { triggerWinState(); return; }
        if (boardMatrix[0][0] == activePlayer && boardMatrix[1][1] == activePlayer && boardMatrix[2][2] == activePlayer) { triggerWinState(); return; }
        if (boardMatrix[0][2] == activePlayer && boardMatrix[1][1] == activePlayer && boardMatrix[2][0] == activePlayer) { triggerWinState(); return; }

        boolean cellsRemaining = false;
        for (int r = 0; r < GRID_COUNT; r++) {
            for (int c = 0; c < GRID_COUNT; c++) {
                if (boardMatrix[r][c] == '\0') cellsRemaining = true;
            }
        }
        if (!cellsRemaining) {
            isFinished = true;
            feedbackLabel = "Stalemate Draw! Click anywhere to reset.";
        }
    }

    private void triggerWinState() {
        isFinished = true;
        feedbackLabel = "Player " + activePlayer + " Wins! Click anywhere to reset.";
        playSound("victory.wav"); // Play winning fanfare sequence
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dynamic Colors implementation via HSB spectrum configuration
        Color cyclicColor1 = Color.getHSBColor(colorHue, 0.25f, 0.95f);
        Color cyclicColor2 = Color.getHSBColor((colorHue + 0.3f) % 1.0f, 0.25f, 0.95f);

        // Gradient assignment mapping from top corner to bottom corner
        GradientPaint movingGradient = new GradientPaint(0, 0, cyclicColor1, getWidth(), getHeight(), cyclicColor2);
        g2d.setPaint(movingGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw structural grid grid bars
        g2d.setColor(new Color(40, 40, 40, 180)); // Semitransparent line integration
        g2d.setStroke(new BasicStroke(6));
        for (int lineOffset = 1; lineOffset < GRID_COUNT; lineOffset++) {
            g2d.drawLine(lineOffset * CELL_SIZE, 0, lineOffset * CELL_SIZE, CELL_SIZE * GRID_COUNT);
            g2d.drawLine(0, lineOffset * CELL_SIZE, CELL_SIZE * GRID_COUNT, lineOffset * CELL_SIZE);
        }

        // Draw individual token nodes matrix
        for (int row = 0; row < GRID_COUNT; row++) {
            for (int col = 0; col < GRID_COUNT; col++) {
                int pxX = col * CELL_SIZE;
                int pxY = row * CELL_SIZE;

                if (boardMatrix[row][col] == 'X') {
                    g2d.setColor(new Color(210, 40, 40));
                    g2d.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(pxX + PADDING, pxY + PADDING, pxX + CELL_SIZE - PADDING, pxY + CELL_SIZE - PADDING);
                    g2d.drawLine(pxX + CELL_SIZE - PADDING, pxY + PADDING, pxX + PADDING, pxY + CELL_SIZE - PADDING);
                } else if (boardMatrix[row][col] == 'O') {
                    g2d.setColor(new Color(30, 100, 210));
                    g2d.setStroke(new BasicStroke(10));
                    g2d.drawOval(pxX + PADDING, pxY + PADDING, CELL_SIZE - (PADDING * 2), CELL_SIZE - (PADDING * 2));
                }
            }
        }

        // Bottom status panel bar graphics operations
        g2d.setColor(new Color(30, 30, 30, 40));
        g2d.fillRect(0, CELL_SIZE * GRID_COUNT, getWidth(), 60);
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString(feedbackLabel, 24, (CELL_SIZE * GRID_COUNT) + 36);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame gameFrame = new JFrame("Java Animated Tic-Tac-Toe");
            TicTacToeGame boardPanel = new TicTacToeGame();
            gameFrame.setSize(CELL_SIZE * GRID_COUNT + 16, CELL_SIZE * GRID_COUNT + 99);
            gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            gameFrame.add(boardPanel);
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setVisible(true);
        });
    }
}*/
import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class TicTacToeGame extends JPanel {
    private static final int GRID_COUNT = 3;
    private static final int CELL_SIZE = 150;
    private static final int PADDING = 30;

    private char[][] boardMatrix;
    private char activePlayer;
    private boolean isFinished;
    private String feedbackLabel;

    // Animation background color tracking
    private float colorHue = 0.0f;


    // Track the coordinates for drawing the winning line
    private boolean hasWinningLine = false;
    private int winStartRow, winStartCol, winEndRow, winEndCol;

    public TicTacToeGame() {
        this.boardMatrix = new char[GRID_COUNT][GRID_COUNT];
        resetMatch();

        // 60 FPS Background color shifting timer
        Timer animationTimer = new Timer(16, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                colorHue += 0.002f;
                if (colorHue > 1.0f) colorHue = 0.0f;
                repaint();
            }
        });
        animationTimer.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isFinished) {
                    resetMatch();
                    return;
                }

                int columnIdx = e.getX() / CELL_SIZE;
                int rowIdx = e.getY() / CELL_SIZE;

                if (rowIdx >= 0 && rowIdx < GRID_COUNT && columnIdx >= 0 && columnIdx < GRID_COUNT) {
                    if (boardMatrix[rowIdx][columnIdx] == '\0') {
                        boardMatrix[rowIdx][columnIdx] = activePlayer;

                        playSound("place_token.wav");
                        evaluateMatchResult(rowIdx, columnIdx);

                        if (!isFinished) {
                            togglePlayerTurn();
                        }
                    }
                }
            }
        });
    }

    private void playSound(String soundFile) {
        new Thread(() -> {
            try {
                File file = new File(soundFile);
                if (!file.exists()) return;
                AudioInputStream stream = AudioSystem.getAudioInputStream(file);
                Clip clip = AudioSystem.getClip();
                clip.open(stream);
                clip.setFramePosition(0);
                clip.start();
                Thread.sleep(200);
            } catch (Exception e) {
                System.out.println("Audio error: " + e.getMessage());
            }
        }).start();
    }

    private void resetMatch() {
        for (int row = 0; row < GRID_COUNT; row++) {
            for (int col = 0; col < GRID_COUNT; col++) {
                boardMatrix[row][col] = '\0';
            }
        }
        activePlayer = 'X';
        isFinished = false;
        hasWinningLine = false;
        feedbackLabel = "Player X's Turn";
    }

    private void togglePlayerTurn() {
        activePlayer = (activePlayer == 'X') ? 'O' : 'X';
        feedbackLabel = "Player " + activePlayer + "'s Turn";
    }

    private void evaluateMatchResult(int lastR, int lastC) {
        // 1. Horizontal check
        if (boardMatrix[lastR][0] == activePlayer && boardMatrix[lastR][1] == activePlayer && boardMatrix[lastR][2] == activePlayer) {
            setWinningLine(lastR, 0, lastR, 2);
            triggerWinState(); return;
        }
        // 2. Vertical check
        if (boardMatrix[0][lastC] == activePlayer && boardMatrix[1][lastC] == activePlayer && boardMatrix[2][lastC] == activePlayer) {
            setWinningLine(0, lastC, 2, lastC);
            triggerWinState(); return;
        }
        // 3. Main diagonal check
        if (boardMatrix[0][0] == activePlayer && boardMatrix[1][1] == activePlayer && boardMatrix[2][2] == activePlayer) {
            setWinningLine(0, 0, 2, 2);
            triggerWinState(); return;
        }
        // 4. Inverse diagonal check
        if (boardMatrix[0][2] == activePlayer && boardMatrix[1][1] == activePlayer && boardMatrix[2][0] == activePlayer) {
            setWinningLine(0, 2, 2, 0);
            triggerWinState(); return;
        }

        // 5. Stalemate evaluation loop
        boolean cellsRemaining = false;
        for (int r = 0; r < GRID_COUNT; r++) {
            for (int c = 0; c < GRID_COUNT; c++) {
                if (boardMatrix[r][c] == '\0') cellsRemaining = true;
            }
        }
        if (!cellsRemaining) {
            isFinished = true;
            feedbackLabel = "Stalemate Draw! Click anywhere to reset.";
        }
    }

    private void setWinningLine(int startR, int startC, int endR, int endC) {
        hasWinningLine = true;
        winStartRow = startR;
        winStartCol = startC;
        winEndRow = endR;
        winEndCol = endC;
    }

    private void triggerWinState() {
        isFinished = true;
        feedbackLabel = "Player " + activePlayer + " Wins! Click anywhere to reset.";
        playSound("victory.wav");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Render moving gradient canvas
        Color cyclicColor1 = Color.getHSBColor(colorHue, 0.25f, 0.95f);
        Color cyclicColor2 = Color.getHSBColor((colorHue + 0.3f) % 1.0f, 0.25f, 0.95f);
        GradientPaint movingGradient = new GradientPaint(0, 0, cyclicColor1, getWidth(), getHeight(), cyclicColor2);
        g2d.setPaint(movingGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Render black grid separation boundaries
        g2d.setColor(new Color(40, 40, 40, 180));
        g2d.setStroke(new BasicStroke(6));
        for (int i = 1; i < GRID_COUNT; i++) {
            g2d.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, CELL_SIZE * GRID_COUNT);
            g2d.drawLine(0, i * CELL_SIZE, CELL_SIZE * GRID_COUNT, i * CELL_SIZE);
        }

        // Render placed game tokens
        for (int row = 0; row < GRID_COUNT; row++) {
            for (int col = 0; col < GRID_COUNT; col++) {
                int pxX = col * CELL_SIZE;
                int pxY = row * CELL_SIZE;

                if (boardMatrix[row][col] == 'X') {
                    g2d.setColor(new Color(210, 40, 40));
                    g2d.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(pxX + PADDING, pxY + PADDING, pxX + CELL_SIZE - PADDING, pxY + CELL_SIZE - PADDING);
                    g2d.drawLine(pxX + CELL_SIZE - PADDING, pxY + PADDING, pxX + PADDING, pxY + CELL_SIZE - PADDING);
                } else if (boardMatrix[row][col] == 'O') {
                    g2d.setColor(new Color(30, 100, 210));
                    g2d.setStroke(new BasicStroke(10));
                    g2d.drawOval(pxX + PADDING, pxY + PADDING, CELL_SIZE - (PADDING * 2), CELL_SIZE - (PADDING * 2));
                }
            }
        }

        // Draw the explicit win indication line sequence if a win is logged
        if (hasWinningLine) {
            g2d.setColor(new Color(40, 165, 80)); // Vibrant emerald green line
            g2d.setStroke(new BasicStroke(12, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Calculate center point pixel locations for the targeted cell items
            int startX = (winStartCol * CELL_SIZE) + (CELL_SIZE / 2);
            int startY = (winStartRow * CELL_SIZE) + (CELL_SIZE / 2);
            int endX = (winEndCol * CELL_SIZE) + (CELL_SIZE / 2);
            int endY = (winEndRow * CELL_SIZE) + (CELL_SIZE / 2);

            g2d.drawLine(startX, startY, endX, endY);
        }

        // Bottom status panel bar graphics
        g2d.setColor(new Color(30, 30, 30, 40));
        g2d.fillRect(0, CELL_SIZE * GRID_COUNT, getWidth(), 60);
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString(feedbackLabel, 24, (CELL_SIZE * GRID_COUNT) + 36);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame gameFrame = new JFrame("Java Animated Tic-Tac-Toe");
            TicTacToeGame boardPanel = new TicTacToeGame();
            gameFrame.setSize(CELL_SIZE * GRID_COUNT + 16, CELL_SIZE * GRID_COUNT + 99);
            gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            gameFrame.add(boardPanel);
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setVisible(true);
        });
    }
}


