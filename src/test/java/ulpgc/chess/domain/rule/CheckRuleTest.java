package ulpgc.chess.domain.rule;

import org.junit.jupiter.api.Test;
import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.File;
import ulpgc.chess.domain.board.Rank;
import ulpgc.chess.domain.board.Square;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.piece.PieceType;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckRuleTest {

    private static final Square E1 = new Square(File.E, Rank.R1);
    private static final Square D2 = new Square(File.D, Rank.R2);
    private static final Square E2 = new Square(File.E, Rank.R2);
    private static final Square F3 = new Square(File.F, Rank.R3);
    private static final Square H4 = new Square(File.H, Rank.R4);
    private static final Square A8 = new Square(File.A, Rank.R8);
    private static final Square E8 = new Square(File.E, Rank.R8);

    private static final Piece WHITE_KING = new Piece(PieceType.KING, Color.WHITE);
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, Color.WHITE);
    private static final Piece WHITE_ROOK = new Piece(PieceType.ROOK, Color.WHITE);
    private static final Piece BLACK_ROOK = new Piece(PieceType.ROOK, Color.BLACK);

    private final CheckRule checkRule = new CheckRule();

    @Test
    void rookGivesCheck() {
        assertTrue(isWhiteInCheck(Map.of(E1, WHITE_KING, E8, BLACK_ROOK)));
    }

    @Test
    void bishopGivesCheck() {
        Piece bishop = new Piece(PieceType.BISHOP, Color.BLACK);

        assertTrue(isWhiteInCheck(Map.of(E1, WHITE_KING, H4, bishop)));
    }

    @Test
    void knightGivesCheck() {
        Piece knight = new Piece(PieceType.KNIGHT, Color.BLACK);

        assertTrue(isWhiteInCheck(Map.of(E1, WHITE_KING, F3, knight)));
    }

    @Test
    void pawnGivesCheckOnlyInDiagonal() {
        Piece pawn = new Piece(PieceType.PAWN, Color.BLACK);

        assertTrue(isWhiteInCheck(Map.of(E1, WHITE_KING, D2, pawn)));
        assertFalse(isWhiteInCheck(Map.of(E1, WHITE_KING, E2, pawn)));
    }

    @Test
    void pieceInBetweenBlocksCheck() {
        assertFalse(isWhiteInCheck(Map.of(E1, WHITE_KING, E2, WHITE_PAWN, E8, BLACK_ROOK)));
    }

    @Test
    void noCheckWhenNoRivalAttacksTheKing() {
        assertFalse(isWhiteInCheck(Map.of(E1, WHITE_KING, A8, BLACK_ROOK)));
        assertFalse(isWhiteInCheck(Map.of(E1, WHITE_KING, E8, WHITE_ROOK)));
    }

    private boolean isWhiteInCheck(Map<Square, Piece> pieces) {
        return checkRule.isInCheck(new Board(pieces), Color.WHITE);
    }
}
