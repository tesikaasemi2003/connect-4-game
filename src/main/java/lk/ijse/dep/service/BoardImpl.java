package lk.ijse.dep.service;

import java.util.Arrays;

public class BoardImpl implements Board {
    private final Piece[][] pieces;
    private final BoardUI boardUI;


    public BoardImpl(BoardUI boardUI) {
        this.boardUI = boardUI;
        // The array dimensions are [COLUMNS][ROWS]
        this.pieces = new Piece[NUM_OF_COLS][NUM_OF_ROWS];


        // Initialize all spots to EMPTY
        for (int i = 0; i < NUM_OF_COLS; i++) {
            for (int j = 0; j < NUM_OF_ROWS; j++) {
                this.pieces[i][j] = Piece.EMPTY;
            }
        }
    }

    @Override
    public BoardUI getBoardUI() {
        return boardUI;
    }

    @Override
    public int findNextAvailableSpot(int col) {
        for (int row = 0; row < NUM_OF_ROWS; row++) {
            if (pieces[col][row] == Piece.EMPTY) {
                return row;
            }
        }
        // If the column is full
        return -1;
    }

    @Override
    public boolean isLegalMove(int col) {
        // Move is legal if findNextAvailableSpot returns a valid row (not -1)
        return findNextAvailableSpot(col) != -1;
    }

    @Override
    public boolean existLegalMoves() {
        for (int col = 0; col < NUM_OF_COLS; col++) {
            if (isLegalMove(col)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void updateMove(int col, Piece move) {
        int row = findNextAvailableSpot(col);
        if (row != -1) {
            pieces[col][row] = move;
        }
    }


    @Override
    public void updateMove(int col, int row, Piece move) {
        pieces[col][row] = move;
    }

    @Override
    public Winner findWinner() {

        // Check for vertical win
        for (int col = 0; col < NUM_OF_COLS; col++) {
            for (int row = 0; row <= NUM_OF_ROWS - 4; row++) {
                Piece p = pieces[col][row];

                if (p != Piece.EMPTY &&
                        p == pieces[col][row + 1] &&
                        p == pieces[col][row + 2] &&
                        p == pieces[col][row + 3]) {


                    return new Winner(p, col, row, col, row + 3);
                }
            }
        }


        // Check for horizontal win
        for (int row = 0; row < NUM_OF_ROWS; row++) {
            for (int col = 0; col <= NUM_OF_COLS - 4; col++) {
                Piece p = pieces[col][row];


                if (p != Piece.EMPTY &&
                        p == pieces[col + 1][row] &&
                        p == pieces[col + 2][row] &&
                        p == pieces[col + 3][row]) {

                    // Winner found horizontally
                    return new Winner(p, col, row, col + 3, row);
                }
            }
        }

        // Note: Diagonal checks are typically also included in a Connect Four game.
        // As they were not in your original findWinner, I have omitted them.


        // Check for a tied match (no winner, and no more legal moves)
        if (!existLegalMoves()) {
            return new Winner(Piece.EMPTY);
        }

        // Game is still ongoing
        return null;
    }


    @Override
    public Board cloneBoard() {
        // create new BoardImpl; pass the same BoardUI (safe because clones won't call UI)
        // This is the implementation you provided, adjusted for correct constant name (NUM_OF_COLS)
        BoardImpl clone = new BoardImpl(this.boardUI);

        // copy all cell values (deep copy of the 2D array contents)
        for (int c = 0; c < NUM_OF_COLS; c++) {
            for (int r = 0; r < NUM_OF_ROWS; r++) {
                clone.pieces[c][r] = this.pieces[c][r];
            }
        }

        return clone;
    }
}