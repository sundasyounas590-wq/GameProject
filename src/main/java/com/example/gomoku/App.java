package com.example.gomoku;

import com.example.gomoku.model.Board;
import com.example.gomoku.model.Board.Cell;
import com.example.gomoku.model.Move;
import com.example.gomoku.persistence.BoardDao;
import com.example.gomoku.persistence.Database;
import com.example.gomoku.service.GameService;
import com.example.gomoku.service.RandomAi;
import com.example.gomoku.util.ConsoleUi;

import java.util.List;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Main CLI application: board editor + human vs random-AI gameplay.
 */
public class App {
    private static final Logger LOG = Logger.getLogger(App.class.getName());

    public static void main(String[] args) throws Exception {
        setupLogging();
        ConsoleUi ui = new ConsoleUi();
        String dbFile = "gomoku.db";
        Database db = new Database(dbFile);
        BoardDao dao = new BoardDao(db);

        int rows = ui.askInt("Board rows (default 15)", 15);
        int cols = ui.askInt("Board cols (default 15)", 15);
        Board board = new Board(rows, cols);
        GameService service = new GameService(board);
        RandomAi ai = new RandomAi();

        while (true) {
            ui.printBoard(board);
            String cmd = ui.ask("Command: (place r c | remove r c | save name | load name | play | quit)");
            if (cmd.isBlank()) continue;
            String[] parts = cmd.split("\\s+");
            try {
                switch (parts[0]) {
                    case "place" -> { int r = Integer.parseInt(parts[1]); int c = Integer.parseInt(parts[2]); board.place(r, c, Cell.BLACK); }
                    case "remove" -> { int r = Integer.parseInt(parts[1]); int c = Integer.parseInt(parts[2]); board.remove(r, c); }
                    case "save" -> { dao.save(parts[1], board); System.out.println("Saved."); }
                    case "load" -> {
                        Board b2 = dao.load(parts[1]);
                        if (b2 == null) System.out.println("Not found"); else { board = b2; service = new GameService(board); System.out.println("Loaded."); }
                    }
                    case "play" -> doPlay(ui, service, ai);
                    case "quit" -> { System.out.println("Bye"); return; }
                    default -> System.out.println("Unknown cmd");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                LOG.warning("Command error: " + e.getMessage());
            }
        }
    }

    private static void doPlay(ConsoleUi ui, GameService service, RandomAi ai) {
        boolean humanTurn = true;
        while (true) {
            ui.printBoard(service.getBoardCopy());
            if (humanTurn) {
                String input = ui.ask("Your move (r c) or pass or stop");
                if (input.equals("stop")) return;
                if (input.equals("pass")) { humanTurn = false; continue; }
                var p = input.split("\\s+");
                int r = Integer.parseInt(p[0]); int c = Integer.parseInt(p[1]);
                service.play(new Move(r,c), Cell.BLACK);
                if (service.checkWin(Cell.BLACK)) { System.out.println("You win!"); LOG.info("Human won"); return; }
                humanTurn = false;
            } else {
                List<Move> moves = service.availableMoves();
                if (moves.isEmpty()) { if (service.isDraw()) System.out.println("Draw"); return; }
                Move m = ai.choose(moves);
                service.play(m, Cell.WHITE);
                System.out.println("AI played: " + m.row() + "," + m.col());
                if (service.checkWin(Cell.WHITE)) { System.out.println("AI wins"); LOG.info("AI won"); return; }
                humanTurn = true;
            }
        }
    }

    private static void setupLogging() throws Exception {
        Logger root = Logger.getLogger("");
        FileHandler fh = new FileHandler("gomoku.log", true);
        fh.setFormatter(new SimpleFormatter());
        root.addHandler(fh);
        root.setLevel(Level.INFO);
    }
}
