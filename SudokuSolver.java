import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class SudokuSolver extends JFrame {

    private static final int SIZE = 9;
    private static final int BOX_SIZE = 3;

    private JTextField[][] cells = new JTextField[SIZE][SIZE];
    private int[][] board = new int[SIZE][SIZE];

    
    private static final Color BG_COLOR        = new Color(30, 30, 46);
    private static final Color PANEL_COLOR      = new Color(49, 50, 68);
    private static final Color CELL_COLOR       = new Color(69, 71, 90);
    private static final Color BOX_BORDER_COLOR = new Color(137, 180, 250);
    private static final Color INPUT_FG         = new Color(205, 214, 244);
    private static final Color GIVEN_FG         = new Color(137, 180, 250);
    private static final Color SOLVED_FG        = new Color(166, 227, 161);
    private static final Color BTN_SOLVE        = new Color(137, 180, 250);
    private static final Color BTN_CLEAR        = new Color(243, 139, 168);
    private static final Color BTN_EXAMPLE      = new Color(166, 227, 161);
    private static final Color ERROR_COLOR      = new Color(243, 139, 168);

    private boolean[] givenCells = new boolean[SIZE * SIZE];

    public SudokuSolver() {
        setTitle("Sudoku Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("SUDOKU SOLVER", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 22));
        title.setForeground(BOX_BORDER_COLOR);
        title.setBorder(BorderFactory.createEmptyBorder(18, 0, 8, 0));
        add(title, BorderLayout.NORTH);

        add(buildGrid(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildGrid() {
        JPanel outer = new JPanel(new GridLayout(BOX_SIZE, BOX_SIZE, 3, 3));
        outer.setBackground(BOX_BORDER_COLOR);
        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(6, 12, 6, 12),
                BorderFactory.createLineBorder(BOX_BORDER_COLOR, 3)
        ));

        for (int br = 0; br < BOX_SIZE; br++) {
            for (int bc = 0; bc < BOX_SIZE; bc++) {
                JPanel box = new JPanel(new GridLayout(BOX_SIZE, BOX_SIZE, 1, 1));
                box.setBackground(BOX_BORDER_COLOR);

                for (int r = 0; r < BOX_SIZE; r++) {
                    for (int c = 0; c < BOX_SIZE; c++) {
                        int row = br * BOX_SIZE + r;
                        int col = bc * BOX_SIZE + c;

                        JTextField tf = new JTextField();
                        tf.setHorizontalAlignment(JTextField.CENTER);
                        tf.setFont(new Font("Monospaced", Font.BOLD, 20));
                        tf.setBackground(CELL_COLOR);
                        tf.setForeground(INPUT_FG);
                        tf.setCaretColor(INPUT_FG);
                        tf.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
                        tf.setPreferredSize(new Dimension(54, 54));
                        tf.addKeyListener(new KeyAdapter() {
                            @Override
                            public void keyTyped(KeyEvent e) {
                                char ch = e.getKeyChar();
                                if (!Character.isDigit(ch) || ch == '0') {
                                    e.consume();
                                }
                                if (tf.getText().length() >= 1) {
                                    tf.setText("");
                                }
                            }
                        });

                        cells[row][col] = tf;
                        box.add(tf);
                    }
                }
                outer.add(box);
            }
        }
        return outer;
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        panel.setBackground(BG_COLOR);

        panel.add(styledButton("▶  Solve",   BTN_SOLVE,   e -> solve()));
        panel.add(styledButton("✦  Example", BTN_EXAMPLE, e -> loadExample()));
        panel.add(styledButton("✕  Clear",   BTN_CLEAR,   e -> clearBoard()));

        return panel;
    }

    private JButton styledButton(String text, Color accent, ActionListener al) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBackground(PANEL_COLOR);
        btn.setForeground(accent);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 2),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(accent.darker()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(PANEL_COLOR); }
        });
        btn.addActionListener(al);
        return btn;
    }


    private void solve() {
        resetCellColors();

        if (!readBoard()) return;  
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                givenCells[r * SIZE + c] = (board[r][c] != 0);
                if (board[r][c] != 0) {
                    cells[r][c].setForeground(GIVEN_FG);
                }
            }

        if (backtrack(board, 0, 0)) {
            displaySolution();
            JOptionPane.showMessageDialog(this, "✔  Puzzle solved!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "✘  No solution exists for this puzzle.",
                    "No Solution", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean backtrack(int[][] b, int row, int col) {
        if (row == SIZE) return true;

        int nextRow = (col == SIZE - 1) ? row + 1 : row;
        int nextCol = (col == SIZE - 1) ? 0       : col + 1;

        if (b[row][col] != 0)
            return backtrack(b, nextRow, nextCol);

        for (int num = 1; num <= SIZE; num++) {
            if (isValid(b, row, col, num)) {
                b[row][col] = num;
                if (backtrack(b, nextRow, nextCol)) return true;
                b[row][col] = 0;   
            }
        }
        return false;   
    }

    private boolean isValid(int[][] b, int row, int col, int num) {
        // Row check
        for (int c = 0; c < SIZE; c++)
            if (b[row][c] == num) return false;

        // Column check
        for (int r = 0; r < SIZE; r++)
            if (b[r][col] == num) return false;

        // 3×3 box check
        int boxRow = (row / BOX_SIZE) * BOX_SIZE;
        int boxCol = (col / BOX_SIZE) * BOX_SIZE;
        for (int r = 0; r < BOX_SIZE; r++)
            for (int c = 0; c < BOX_SIZE; c++)
                if (b[boxRow + r][boxCol + c] == num) return false;

        return true;
    }


    private boolean readBoard() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                String text = cells[r][c].getText().trim();
                if (text.isEmpty()) {
                    board[r][c] = 0;
                } else {
                    try {
                        int val = Integer.parseInt(text);
                        if (val < 1 || val > 9) throw new NumberFormatException();
                        board[r][c] = val;
                    } catch (NumberFormatException ex) {
                        cells[r][c].setBackground(ERROR_COLOR);
                        JOptionPane.showMessageDialog(this,
                                "Invalid value at row " + (r + 1) + ", col " + (c + 1),
                                "Input Error", JOptionPane.ERROR_MESSAGE);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void displaySolution() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                cells[r][c].setText(String.valueOf(board[r][c]));
                if (!givenCells[r * SIZE + c]) {
                    cells[r][c].setForeground(SOLVED_FG);
                }
            }
    }

    private void clearBoard() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                cells[r][c].setText("");
                cells[r][c].setForeground(INPUT_FG);
                cells[r][c].setBackground(CELL_COLOR);
                board[r][c] = 0;
                givenCells[r * SIZE + c] = false;
            }
    }

    private void resetCellColors() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                cells[r][c].setBackground(CELL_COLOR);
                cells[r][c].setForeground(INPUT_FG);
            }
    }

    private void loadExample() {
        clearBoard();
        int[][] example = {
            {8, 0, 0,  0, 0, 0,  0, 0, 0},
            {0, 0, 3,  6, 0, 0,  0, 0, 0},
            {0, 7, 0,  0, 9, 0,  2, 0, 0},

            {0, 5, 0,  0, 0, 7,  0, 0, 0},
            {0, 0, 0,  0, 4, 5,  7, 0, 0},
            {0, 0, 0,  1, 0, 0,  0, 3, 0},

            {0, 0, 1,  0, 0, 0,  0, 6, 8},
            {0, 0, 8,  5, 0, 0,  0, 1, 0},
            {0, 9, 0,  0, 0, 0,  4, 0, 0}
        };

        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (example[r][c] != 0) {
                    cells[r][c].setText(String.valueOf(example[r][c]));
                    cells[r][c].setForeground(GIVEN_FG);
                }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SudokuSolver::new);
    }
}
