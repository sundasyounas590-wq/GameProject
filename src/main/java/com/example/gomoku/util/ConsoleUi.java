package com.example.gomoku.util;

import com.example.gomoku.model.Board;
import com.example.gomoku.model.Board.Cell;
import com.example.gomoku.model.Move;

import java.util.List;
import java.util.Scanner;

/**
 * Minimal console UI for editing and playing.
 */
public class ConsoleUi {
    private final Scanner scanner = new Scanner(System.in);

    public void printBoard(Board b) {
        System.out.println();
        System.out.print("   ");
        for (int c = 0; c < b.getCols(); c++) System.out.printf("%2d", c);
        System.out.println();
        for (int r = 0; r < b.getRows(); r++) {
            System.out.printf("%2d ", r);
            for (int c = 0; c < b.getCols(); c++) {
                var ch = switch (b.get(r, c)) {
                    case EMPTY -> '.';
                    case BLACK -> 'B';
                    case WHITE -> 'W';
                };
                System.out.printf(" %c", ch);
            }
            System.out.println();
        }
    }

    public String ask(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine().trim();
    }

    public int askInt(String prompt, int fallback) {
        try { return Integer.parseInt(ask(prompt)); } catch (Exception e) { return fallback; }
    }

    public void printMoves(List<Move> moves) {
        for (Move m : moves) System.out.printf("(%d,%d) ", m.row(), m.col());
        System.out.println();
    }
}
