package com.example.gomoku.service;

import com.example.gomoku.model.Board;
import com.example.gomoku.model.Board.Cell;
import com.example.gomoku.model.Move;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameServiceTest {
    @Test
    public void testWinHorizontal() {
        Board b = new Board(1, 10);
        GameService s = new GameService(b);
        for (int i = 0; i < GameService.WIN_LENGTH; i++) s.play(new Move(0, i), Cell.BLACK);
        assertTrue(s.checkWin(Cell.BLACK));
    }

    @Test
    public void testWinVertical() {
        Board b = new Board(10, 1);
        GameService s = new GameService(b);
        for (int i = 0; i < GameService.WIN_LENGTH; i++) s.play(new Move(i, 0), Cell.WHITE);
        assertTrue(s.checkWin(Cell.WHITE));
    }

    @Test
    public void testWinDiagonal() {
        Board b = new Board(6, 6);
        GameService s = new GameService(b);
        for (int i = 0; i < GameService.WIN_LENGTH; i++) s.play(new Move(i, i), Cell.BLACK);
        assertTrue(s.checkWin(Cell.BLACK));
    }

    @Test
    public void testNoWin() {
        Board b = new Board(5, 5);
        GameService s = new GameService(b);
        s.play(new Move(0,0), Cell.BLACK);
        s.play(new Move(0,1), Cell.WHITE);
        s.play(new Move(1,0), Cell.BLACK);
        assertFalse(s.checkWin(Cell.BLACK));
    }

    @Test
    public void testDraw() {
        Board b = new Board(2, 2);
        GameService s = new GameService(b);
        s.play(new Move(0,0), Cell.BLACK);
        s.play(new Move(0,1), Cell.WHITE);
        s.play(new Move(1,0), Cell.BLACK);
        s.play(new Move(1,1), Cell.WHITE);
        assertTrue(s.isDraw());
    }

    @Test
    public void testInvalidPlace() {
        Board b = new Board(3,3);
        GameService s = new GameService(b);
        s.play(new Move(0,0), Cell.BLACK);
        assertThrows(IllegalStateException.class, () -> s.play(new Move(0,0), Cell.WHITE));
    }
}
