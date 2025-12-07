package com.example.gomoku.service;

import com.example.gomoku.model.Board;
import com.example.gomoku.model.Board.Cell;
import com.example.gomoku.model.Move;

import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * Business logic for Gomoku: move validation, win detection, turns.
 */
public class GameService {
    private static final Logger LOG = Logger.getLogger(GameService.class.getName());
    private final Board board;

    /**
     * Number of stones in line required to win (standard Gomoku = 5).
     */
    public static final int WIN_LENGTH = 5;

    public GameService(Board board) {
        this.board = Objects.requireNonNull(board);
    }

    /**
     * Attempt to play a move for player cell (BLACK/WHITE). Throws if invalid.
     */
    public void play(Move m, Cell cell) {
        if (cell == Cell.EMPTY) throw new IllegalArgumentException("Invalid player cell");
        if (m.row() < 0 || m.row() >= board.getRows() || m.col() < 0 || m.col() >= board.getCols()) throw new IllegalArgumentException("Out of bounds");
        board.place(m.row(), m.col(), cell);
        LOG.info(() -> String.format("Played %s at (%d,%d)", cell, m.row(), m.col()));
    }

    /**
     * Check if the specified player has a winning line.
     */
    public boolean checkWin(Cell cell) {
        for (int r = 0; r < board.getRows(); r++) for (int c = 0; c < board.getCols(); c++) if (board.get(r, c) == cell) {
            if (countLine(r, c, 0, 1, cell) >= WIN_LENGTH) return true; // horizontal
            if (countLine(r, c, 1, 0, cell) >= WIN_LENGTH) return true; // vertical
            if (countLine(r, c, 1, 1, cell) >= WIN_LENGTH) return true; // diag down-right
            if (countLine(r, c, 1, -1, cell) >= WIN_LENGTH) return true; // diag down-left
        }
        return false;
    }

    private int countLine(int r, int c, int dr, int dc, Cell cell) {
        int count = 0;
        int rr = r, cc = c;
        while (rr >= 0 && rr < board.getRows() && cc >= 0 && cc < board.getCols() && board.get(rr, cc) == cell) {
            count++; rr += dr; cc += dc;
        }
        return count;
    }

    /**
     * Check if board is full (draw).
     */
    public boolean isDraw() {
        return board.getEmptyCells().isEmpty();
    }

    /**
     * Returns a defensive copy of board for UI/tests.
     */
    public Board getBoardCopy() { return board.copy(); }

    /**
     * Get available moves.
     */
    public List<Move> availableMoves() { return board.getEmptyCells(); }
}
