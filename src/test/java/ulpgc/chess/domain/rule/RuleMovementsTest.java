package ulpgc.chess.domain.rule;

import org.junit.jupiter.api.Test;
import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.File;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.board.Rank;
import ulpgc.chess.domain.board.Square;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.piece.PieceType;
import ulpgc.chess.domain.rule.movement.RuleMovements;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuleMovementsTest {

    private static final Square D4 = new Square(File.D, Rank.R4);
    private static final Square D5 = new Square(File.D, Rank.R5);
    private static final Square D6 = new Square(File.D, Rank.R6);
    private static final Square D8 = new Square(File.D, Rank.R8);
    private static final Square E5 = new Square(File.E, Rank.R5);
    private static final Square E6 = new Square(File.E, Rank.R6);
    private static final Square H8 = new Square(File.H, Rank.R8);

    private static final Square E2 = new Square(File.E, Rank.R2);
    private static final Square E3 = new Square(File.E, Rank.R3);
    private static final Square E4 = new Square(File.E, Rank.R4);
    private static final Square D3 = new Square(File.D, Rank.R3);

    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, Color.WHITE);
    private static final Piece BLACK_PAWN = new Piece(PieceType.PAWN, Color.BLACK);

    @Test
    void kingMovesOnlyOneSquare() {
        assertTrue(canMove(PieceType.KING, D4, D5));
        assertTrue(canMove(PieceType.KING, D4, E5));
        assertFalse(canMove(PieceType.KING, D4, D6));
    }

    @Test
    void rookMovesInStraightLine() {
        assertTrue(canMove(PieceType.ROOK, D4, D8));
        assertFalse(canMove(PieceType.ROOK, D4, H8));
    }

    @Test
    void bishopMovesInDiagonal() {
        assertTrue(canMove(PieceType.BISHOP, D4, H8));
        assertFalse(canMove(PieceType.BISHOP, D4, D8));
    }

    @Test
    void queenMovesInStraightLineAndDiagonal() {
        assertTrue(canMove(PieceType.QUEEN, D4, D8));
        assertTrue(canMove(PieceType.QUEEN, D4, H8));
        assertFalse(canMove(PieceType.QUEEN, D4, E6));
    }

    @Test
    void knightMovesInLShape() {
        assertTrue(canMove(PieceType.KNIGHT, D4, E6));
        assertFalse(canMove(PieceType.KNIGHT, D4, D6));
    }

    @Test
    void rookBishopAndQueenCannotJump() {
        Board board = new Board(Map.of(D5, WHITE_PAWN, E5, WHITE_PAWN));

        assertFalse(isValid(PieceType.ROOK, board, D4, D8));
        assertFalse(isValid(PieceType.BISHOP, board, D4, H8));
        assertFalse(isValid(PieceType.QUEEN, board, D4, D8));
    }

    @Test
    void knightCanJump() {
        Board board = new Board(Map.of(D5, WHITE_PAWN, E5, WHITE_PAWN));

        assertTrue(isValid(PieceType.KNIGHT, board, D4, E6));
    }

    @Test
    void pawnMovesOneSquareForward() {
        assertTrue(isValid(PieceType.PAWN, new Board(Map.of(E2, WHITE_PAWN)), E2, E3));
        assertTrue(isValid(PieceType.PAWN, new Board(Map.of(E6, BLACK_PAWN)), E6, E5));
    }

    @Test
    void pawnCannotMoveBackwards() {
        assertFalse(isValid(PieceType.PAWN, new Board(Map.of(E3, WHITE_PAWN)), E3, E2));
        assertFalse(isValid(PieceType.PAWN, new Board(Map.of(E5, BLACK_PAWN)), E5, E6));
    }

    @Test
    void pawnMovesTwoSquaresOnlyFromInitialRank() {
        assertTrue(isValid(PieceType.PAWN, new Board(Map.of(E2, WHITE_PAWN)), E2, E4));
        assertFalse(isValid(PieceType.PAWN, new Board(Map.of(E3, WHITE_PAWN)), E3, E5));
    }

    @Test
    void pawnCannotMoveForwardWhenBlocked() {
        Board board = new Board(Map.of(E2, WHITE_PAWN, E3, BLACK_PAWN));

        assertFalse(isValid(PieceType.PAWN, board, E2, E3));
        assertFalse(isValid(PieceType.PAWN, board, E2, E4));
    }

    @Test
    void pawnCapturesOnlyRivalPiecesInDiagonal() {
        assertTrue(isValid(PieceType.PAWN, new Board(Map.of(E2, WHITE_PAWN, D3, BLACK_PAWN)), E2, D3));
        assertFalse(isValid(PieceType.PAWN, new Board(Map.of(E2, WHITE_PAWN, D3, WHITE_PAWN)), E2, D3));
        assertFalse(isValid(PieceType.PAWN, new Board(Map.of(E2, WHITE_PAWN)), E2, D3));
    }

    private boolean canMove(PieceType type, Square from, Square to) {
        Board emptyBoard = new Board(Map.of());

        return isValid(type, emptyBoard, from, to);
    }

    private boolean isValid(PieceType type, Board board, Square from, Square to) {
        return RuleMovements.of(type).isValid(board, new Move(from, to));
    }
}
