package com.example.gomoku.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an N x M Gomoku board.
 */
public class Board {
    public enum Cell { EMPTY, BLACK, WHITE }

    private final int rows;
    private final int cols;
    private final Cell[][] grid;

    /**
     * Construct a board with given dimensions.
     * @param rows number of rows (>0)
     * @param cols number of columns (>0)
     */
    public Board(int rows, int cols) {
        if (rows <= 0 || cols <= 0) throw new IllegalArgumentException("rows/cols must be > 0");
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) grid[r][c] = Cell.EMPTY;
    }

    /**
     * Get number of rows.
     */
    public int getRows() { return rows; }

    /**
     * Get number of columns.
     */
    public int getCols() { return cols; }

    /**
     * Get the cell value at (row, col).
     */
    public Cell get(int row, int col) {
        checkBounds(row, col);
        return grid[row][col];
    }

    private void checkBounds(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) throw new IndexOutOfBoundsException("Position out of bounds");
    }

    /**
     * Place a piece; throws if not empty.
     * @param row 0-based row
     * @param col 0-based col
     * @param cell BLACK or WHITE
     */
    public void place(int row, int col, Cell cell) {
        checkBounds(row, col);
        if (cell == Cell.EMPTY) throw new IllegalArgumentException("Cannot place EMPTY");
        if (grid[row][col] != Cell.EMPTY) throw new IllegalStateException("Cell already occupied");
        grid[row][col] = cell;
    }

    /**
     * Remove piece at position (used by editor/tests).
     */
    public void remove(int row, int col) {
        checkBounds(row, col);
        grid[row][col] = Cell.EMPTY;
    }

    /**
     * Returns a list of empty positions as moves.
     */
    public List<com.example.gomoku.model.Move> getEmptyCells() {
        List<com.example.gomoku.model.Move> list = new ArrayList<>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) if (grid[r][c] == Cell.EMPTY) list.add(new com.example.gomoku.model.Move(r, c));
        return list;
    }

    /**
     * Serialize board to a simple string (rows;cols;row-major letters) for DB storage.
     */
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(rows).append(';').append(cols).append(';');
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) sb.append(cellToChar(grid[r][c]));
        return sb.toString();
    }

    private char cellToChar(Cell cell) {
        return switch (cell) {
            case EMPTY -> '.';
            case BLACK -> 'B';
            case WHITE -> 'W';
        };
    }

    /**
     * Deserialize a board string created by serialize().
     */
    public static Board deserialize(String s) {
        String[] parts = s.split(";");
        int r = Integer.parseInt(parts[0]);
        int c = Integer.parseInt(parts[1]);
        Board b = new Board(r, c);
        String body = parts[2];
        if (body.length() != r * c) throw new IllegalArgumentException("Invalid serialization length");
        for (int i = 0; i < body.length(); i++) {
            int rr = i / c;
            int cc = i % c;
            char ch = body.charAt(i);
            b.grid[rr][cc] = switch (ch) {
                case '.' -> Cell.EMPTY;
                case 'B' -> Cell.BLACK;
                case 'W' -> Cell.WHITE;
                default -> throw new IllegalArgumentException("Invalid cell char");
            };
        }
        return b;
    }

    /**
     * Create a deep copy of the board.
     */
    public Board copy() {
        Board nb = new Board(rows, cols);
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) nb.grid[r][c] = this.grid[r][c];
        return nb;
    }
}
