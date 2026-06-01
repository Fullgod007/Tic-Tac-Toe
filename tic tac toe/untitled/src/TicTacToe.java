import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class TicTacToe {
    int boardWidth = 600;
    int boardHeight = 750;

    JFrame frame = new JFrame("Tic-Tac-Toe");

    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel boardPanel = new JPanel();
    JPanel scorePanel = new JPanel();

    JLabel scoreLabel = new JLabel();
    JLabel timerLabel = new JLabel();
    JButton restartButton = new JButton("Restart");

    JMenuBar menuBar = new JMenuBar();
    JMenu gameMenu = new JMenu("Game");
    JMenuItem newGameItem = new JMenuItem("New Game");
    JMenuItem exitItem = new JMenuItem("Exit");
    JMenu helpMenu = new JMenu("Help");
    JMenuItem aboutItem = new JMenuItem("About");

    JButton[][] board = new JButton[3][3];
    String playerX = "X";
    String playerO = "O";
    String currentPlayer = playerX;

    boolean gameStarted = false;
    boolean gameOver = false;
    int turns = 0;
    int xWins = 0;
    int oWins = 0;
    int ties = 0;

    long startTime;
    Timer timer;

    TicTacToe() {
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setupMenuBar();

        // Main panel using BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        frame.setContentPane(mainPanel);

        // Top label
        textLabel.setBackground(Color.darkGray);
        textLabel.setForeground(Color.white);
        textLabel.setFont(new Font("Arial", Font.BOLD, 50));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Welcome to Tic-Tac-Toe");
        textLabel.setOpaque(true);
        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel);
        textPanel.setPreferredSize(new Dimension(boardWidth, 70));

        // Score panel
        scorePanel.setLayout(new GridLayout(1, 3));
        scorePanel.setBackground(Color.darkGray);
        scorePanel.setPreferredSize(new Dimension(boardWidth, 80));

        scoreLabel.setFont(new Font("Arial", Font.BOLD, 20));
        scoreLabel.setForeground(Color.white);
        scoreLabel.setHorizontalAlignment(JLabel.CENTER);
        scoreLabel.setText("X: 0 | O: 0 | Ties: 0");

        timerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        timerLabel.setForeground(Color.white);
        timerLabel.setHorizontalAlignment(JLabel.CENTER);
        timerLabel.setText("Time: 0s");

        restartButton.setFont(new Font("Arial", Font.BOLD, 18));
        restartButton.setFocusable(false);
        restartButton.setBackground(Color.black);
        restartButton.setForeground(Color.white);
        restartButton.addActionListener(e -> {
            if (gameStarted) resetGame();
        });

        scorePanel.add(scoreLabel);
        scorePanel.add(timerLabel);
        scorePanel.add(restartButton);

        // Board setup
        boardPanel.setLayout(new GridLayout(3, 3));
        boardPanel.setBackground(Color.darkGray);
        boardPanel.setPreferredSize(new Dimension(boardWidth, 600));

        // Add all panels to main frame
        mainPanel.add(textPanel, BorderLayout.NORTH);
        mainPanel.add(scorePanel, BorderLayout.CENTER);
        mainPanel.add(boardPanel, BorderLayout.SOUTH);

        initializeBoard();

        frame.setVisible(true);
    }

    void setupMenuBar() {
        gameMenu.add(newGameItem);
        gameMenu.add(exitItem);
        helpMenu.add(aboutItem);

        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        frame.setJMenuBar(menuBar);

        newGameItem.addActionListener(e -> {
            resetGame();
            gameStarted = true;
        });

        exitItem.addActionListener(e -> System.exit(0));

        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(frame,
                "Tic-Tac-Toe\nCreated in Java using Swing", "About", JOptionPane.INFORMATION_MESSAGE));
    }

    void initializeBoard() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                JButton tile = new JButton();
                board[r][c] = tile;
                boardPanel.add(tile);

                tile.setBackground(Color.darkGray);
                tile.setForeground(Color.white);
                tile.setFont(new Font("Arial", Font.BOLD, 120));
                tile.setFocusable(false);

                tile.addActionListener(e -> {
                    if (!gameStarted || gameOver) return;
                    JButton clicked = (JButton) e.getSource();
                    if (clicked.getText().isEmpty()) {
                        clicked.setText(currentPlayer);
                        turns++;
                        checkWinner();
                        if (!gameOver) {
                            currentPlayer = currentPlayer.equals(playerX) ? playerO : playerX;
                            textLabel.setText(currentPlayer + "'s turn.");
                        }
                    }
                });
            }
        }
    }

    void startTimer() {
        startTime = System.currentTimeMillis();
        timer = new Timer(1000, e -> {
            long elapsedTime = (System.currentTimeMillis() - startTime) / 1000;
            timerLabel.setText("Time: " + elapsedTime + "s");
        });
        timer.start();
    }

    void resetTimer() {
        if (timer != null) {
            timer.stop();
        }
        startTimer();
    }

    void updateScore() {
        scoreLabel.setText("X: " + xWins + " | O: " + oWins + " | Ties: " + ties);
    }

    void resetGame() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c].setText("");
                board[r][c].setBackground(Color.darkGray);
                board[r][c].setForeground(Color.white);
                board[r][c].setEnabled(true);
            }
        }

        currentPlayer = playerX;
        turns = 0;
        gameOver = false;
        textLabel.setText(currentPlayer + "'s turn.");
        resetTimer();
    }

    void checkWinner() {
        for (int r = 0; r < 3; r++) {
            if (board[r][0].getText().isEmpty()) continue;
            if (board[r][0].getText().equals(board[r][1].getText()) &&
                    board[r][1].getText().equals(board[r][2].getText())) {
                for (int i = 0; i < 3; i++) setWinner(board[r][i]);
                updateWinCount();
                timer.stop();
                return;
            }
        }

        for (int c = 0; c < 3; c++) {
            if (board[0][c].getText().isEmpty()) continue;
            if (board[0][c].getText().equals(board[1][c].getText()) &&
                    board[1][c].getText().equals(board[2][c].getText())) {
                for (int i = 0; i < 3; i++) setWinner(board[i][c]);
                updateWinCount();
                timer.stop();
                return;
            }
        }

        if (!board[0][0].getText().isEmpty() &&
                board[0][0].getText().equals(board[1][1].getText()) &&
                board[1][1].getText().equals(board[2][2].getText())) {
            for (int i = 0; i < 3; i++) setWinner(board[i][i]);
            updateWinCount();
            timer.stop();
            return;
        }

        if (!board[0][2].getText().isEmpty() &&
                board[0][2].getText().equals(board[1][1].getText()) &&
                board[1][1].getText().equals(board[2][0].getText())) {
            setWinner(board[0][2]);
            setWinner(board[1][1]);
            setWinner(board[2][0]);
            updateWinCount();
            timer.stop();
            return;
        }

        if (turns == 9) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) setTie(board[r][c]);
            }
            ties++;
            updateScore();
            gameOver = true;
            timer.stop();
        }
    }

    void updateWinCount() {
        if (currentPlayer.equals(playerX)) xWins++;
        else oWins++;
        updateScore();
        gameOver = true;
    }

    void setWinner(JButton tile) {
        tile.setForeground(Color.green);
        tile.setBackground(Color.gray);
        textLabel.setText(currentPlayer + " wins!");
    }

    void setTie(JButton tile) {
        tile.setForeground(Color.orange);
        tile.setBackground(Color.gray);
        textLabel.setText("It's a tie!");
    }

    public static void main(String[] args) {
        new TicTacToe();
    }
}
