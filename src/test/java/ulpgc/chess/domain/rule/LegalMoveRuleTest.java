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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegalMoveRuleTest {

    private final Board initialBoard = Board.initialBoard();

    @Test
    void legalMoveFollowsTheRuleOfThePiece() {
        assertTrue(LegalMoveRule.isLegal(initialBoard, move(File.E, Rank.R2, File.E, Rank.R4)));
        assertFalse(LegalMoveRule.isLegal(initialBoard, move(File.E, Rank.R2, File.E, Rank.R5)));
    }

    @Test
    void capturingOwnPieceIsNotLegal() {
        assertFalse(LegalMoveRule.isLegal(initialBoard, move(File.A, Rank.R1, File.A, Rank.R2)));
    }

    @Test
    void leavingTheKingInCheckIsNotLegal() {
        Board board = new Board(Map.of(
                new Square(File.E, Rank.R1), new Piece(PieceType.KING, Color.WHITE),
                new Square(File.E, Rank.R2), new Piece(PieceType.ROOK, Color.WHITE),
                new Square(File.E, Rank.R8), new Piece(PieceType.ROOK, Color.BLACK)
        ));

        assertFalse(LegalMoveRule.isLegal(board, move(File.E, Rank.R2, File.D, Rank.R2)));
    }

    @Test
    void bothPlayersHaveLegalMovesAtTheBeginning() {
        assertTrue(LegalMoveRule.hasLegalMove(initialBoard, Color.WHITE));
        assertTrue(LegalMoveRule.hasLegalMove(initialBoard, Color.BLACK));
    }

    @Test
    void checkmateIsCheckWithoutLegalMoves() {
        Board foolsMate = initialBoard
                .movePiece(move(File.F, Rank.R2, File.F, Rank.R3))
                .movePiece(move(File.E, Rank.R7, File.E, Rank.R5))
                .movePiece(move(File.G, Rank.R2, File.G, Rank.R4))
                .movePiece(move(File.D, Rank.R8, File.H, Rank.R4));

        assertTrue(CheckRule.isInCheck(foolsMate, Color.WHITE));
        assertFalse(LegalMoveRule.hasLegalMove(foolsMate, Color.WHITE));
    }

    @Test
    void stalemateIsNoCheckAndNoLegalMoves() {
        Board stalemate = new Board(Map.of(
                new Square(File.H, Rank.R8), new Piece(PieceType.KING, Color.BLACK),
                new Square(File.F, Rank.R7), new Piece(PieceType.KING, Color.WHITE),
                new Square(File.G, Rank.R6), new Piece(PieceType.QUEEN, Color.WHITE)
        ));

        assertFalse(CheckRule.isInCheck(stalemate, Color.BLACK));
        assertFalse(LegalMoveRule.hasLegalMove(stalemate, Color.BLACK));
    }

    private static Move move(File fromFile, Rank fromRank, File toFile, Rank toRank) {
        return new Move(new Square(fromFile, fromRank), new Square(toFile, toRank));
    }
}
