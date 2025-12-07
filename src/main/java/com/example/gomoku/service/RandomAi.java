package com.example.gomoku.service;

import com.example.gomoku.model.Move;

import java.util.List;
import java.util.Random;

/**
 * Very simple random AI.
 */
public class RandomAi {
    private final Random rnd = new Random();

    /**
     * Choose a random move from available moves.
     */
    public Move choose(List<Move> moves) {
        if (moves.isEmpty()) throw new IllegalArgumentException("No moves available");
        return moves.get(rnd.nextInt(moves.size()));
    }
}
