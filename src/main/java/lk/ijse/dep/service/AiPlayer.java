package lk.ijse.dep.service;

import java.util.*;

public class AiPlayer extends Player {
    private static final int SIMULATIONS = 2000;
    private final Random random = new Random();

    public AiPlayer(Board board) {
        super(board);
    }

    private static class Node {
        Board board; // allows us to use variables and methods in Board interface
        int col;
        Piece player; // The player whose turn it is in the *next* move from this node/board state
        Node parent;
        List<Node> children = new ArrayList<>();
        int wins = 0;
        int visits = 0;

        Node(Board board, int col, Piece player, Node parent) {
            this.board = board;
            this.col = col;
            this.player = player;
            this.parent = parent;
        }

        double getUCT() {
            if (visits == 0) return Double.MAX_VALUE;
            double exploitation = wins / (double) visits;
            double exploration = Math.sqrt(2) * Math.sqrt(Math.log(parent.visits) / visits);
            return exploitation + exploration;
        }
    }

    @Override
    public void movePiece(int col) {
        // Node represents a current board situation
        // The root node represents the board *before* the AI's move.
        // The AI is Piece.GREEN, so the root's 'player' field is set to the opponent (Piece.BLUE)
        // because the children will be created after the AI (GREEN) plays.
        Node root = new Node(board.cloneBoard(), -1, Piece.BLUE, null);

        // Expand root with all legal moves
        // The current turn is GREEN (the AI)
        for (int c = 0; c < Board.NUM_OF_COLS; c++) { // CORRECTED: NUM_OF_COLUMNS -> NUM_OF_COLS
            if (root.board.isLegalMove(c)) {
                Board newBoard = root.board.cloneBoard();
                int row = newBoard.findNextAvailableSpot(c);
                newBoard.updateMove(c, row, Piece.GREEN);
                // The next turn (for the children) will be BLUE
                root.children.add(new Node(newBoard, c, Piece.BLUE, root));
            }
        }

        // Run MCTS
        for (int i = 0; i < SIMULATIONS; i++) {
            Node node = select(root);
            int result = simulate(node);
            backpropagate(node, result);
        }

        // Choose best move
        Node best = null;
        int maxVisits = -1;
        // In MCTS, the best move from the root is typically the child with the highest win rate (wins/visits)
        // or the highest visit count. Using visit count is a common approach.

        for (Node child : root.children) {
            if (child.visits > maxVisits) {
                maxVisits = child.visits;
                best = child;
            }
        }

        if (best != null) {
            board.updateMove(best.col, Piece.GREEN);
            board.getBoardUI().update(best.col, false);
        }

        // Check winner
        Winner winner = board.findWinner();
        if (winner != null && winner.getWinningPiece() != Piece.EMPTY) {
            board.getBoardUI().notifyWinner(winner);
        } else if (winner == null && !board.existLegalMoves()) { // Handle the case where findWinner returns null for ongoing game
            board.getBoardUI().notifyWinner(new Winner(Piece.EMPTY));
        }
    }

    private Node select(Node node) {
        while (!node.children.isEmpty()) {
            Node best = null;
            double bestScore = Double.NEGATIVE_INFINITY;

            // Evaluate each child using the UCT formula.
            for (Node child : node.children) {
                double uct = child.getUCT();
                if (uct > bestScore) {
                    bestScore = uct;
                    best = child;
                }
            }
            if (best == null) break;
            node = best;
        }
        return node;
    }

    private int simulate(Node node) {
        Board simulationBoard = node.board.cloneBoard();
        Piece current = node.player;

        while (simulationBoard.existLegalMoves()) {
            Winner w = simulationBoard.findWinner();
            // Check for immediate win after the move that created this node's board state
            if (w != null && w.getWinningPiece() != Piece.EMPTY) {
                // Return 1 (win) if the *previous* player (the one who made the move) is GREEN
                Piece lastPlayer = (current == Piece.GREEN) ? Piece.BLUE : Piece.GREEN;
                return (w.getWinningPiece() == Piece.GREEN) ? 1 : 0;
            }

            List<Integer> legalColumns = new ArrayList<>();
            for (int c = 0; c < Board.NUM_OF_COLS; c++) { // CORRECTED: NUM_OF_COLUMNS -> NUM_OF_COLS
                if (simulationBoard.isLegalMove(c)) {
                    legalColumns.add(c);
                }
            }
            if (legalColumns.isEmpty()) break;

            int col = legalColumns.get(random.nextInt(legalColumns.size()));
            int row = simulationBoard.findNextAvailableSpot(col);
            simulationBoard.updateMove(col, row, current);
            current = (current == Piece.GREEN) ? Piece.BLUE : Piece.GREEN;
        }

        // Check for winner after the simulation ends (due to full board or win)
        Winner finalWinner = simulationBoard.findWinner();
        if (finalWinner != null && finalWinner.getWinningPiece() == Piece.GREEN) {
            return 1;
        }
        return 0; // Loss or Draw
    }

    private void backpropagate(Node node, int result) {
        while (node != null) {
            node.visits++;
            if (node.player == Piece.BLUE) {
                node.wins += result;
            }
            node = node.parent;
        }
    }
}