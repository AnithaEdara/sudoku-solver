# 🧩 Sudoku Solver

A Java Swing desktop application that solves any valid Sudoku puzzle using **backtracking + recursion**.

## Features
- 9×9 interactive grid with 3×3 box highlighting
- Backtracking recursive solver
- Load a built-in hard puzzle to try it out
- Color-coded output — given digits vs. solved digits
- Input validation with error highlighting

## How It Works

The solver uses classic **recursive backtracking**:
1. Scan cells left→right, top→bottom.
2. Skip pre-filled (given) cells.
3. For each empty cell, try digits 1–9.
4. Check validity against the row, column, and 3×3 box.
5. If valid, place the digit and recurse to the next cell.
6. If no digit works, **backtrack** (reset to 0) and try the next option in the previous cell.
7. Repeat until the board is full (solved) or all options are exhausted (no solution).

## Running

```bash
# Compile
javac SudokuSolver.java

# Run
java SudokuSolver
```

Requires **Java 8+**.

## Project Structure

```
SudokuSolver.java   # All-in-one: GUI + solver logic
README.md
```

## Screenshot

| Empty Board | Solved |
|---|---|
| Enter numbers manually or click **Example** | Click **Solve** to fill the solution in green |

## License
MIT
