package ulpgc.chess.domain.board;

import org.junit.jupiter.api.Test;
import ulpgc.chess.domain.exception.IllegalMoveException;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.piece.PieceType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    private static final List<PieceType> BACK_RANK = List.of(
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    );

    private final Board board = Board.initialBoard();

    @Test
    void initialBoardHas32Pieces() {
        assertEquals(32, board.pieces().size());
    }

    @Test
    void initialBoardPlacesWhiteBackRank() {
        assertBackRank(Rank.R1, Color.WHITE);
    }

    @Test
    void initialBoardPlacesBlackBackRank() {
        assertBackRank(Rank.R8, Color.BLACK);
    }

    @Test
    void initialBoardPlacesWhitePawnsOnRank2() {
        assertPawns(Rank.R2, Color.WHITE);
    }

    @Test
    void initialBoardPlacesBlackPawnsOnRank7() {
        assertPawns(Rank.R7, Color.BLACK);
    }

    @Test
    void initialBoardHasEmptyMiddleRanks() {
        for (Rank rank : List.of(Rank.R3, Rank.R4, Rank.R5, Rank.R6)) {
            for (File file : File.values()) {
                Square square = new Square(file, rank);

                assertFalse(board.isOccupied(square), square + " should be empty");
                assertNull(board.pieceAt(square), square + " should have no piece");
            }
        }
    }

    @Test
    void isOccupiedIsTrueWhenSquareHasPiece() {
        assertTrue(board.isOccupied(new Square(File.E, Rank.R1)));
    }

    @Test
    void piecesCannotBeModified() {
        Square square = new Square(File.E, Rank.R4);
        Piece piece = new Piece(PieceType.QUEEN, Color.WHITE);

        assertThrows(UnsupportedOperationException.class, () -> board.pieces().put(square, piece));
    }

    @Test
    void boardIsNotAffectedByChangesToOriginalMap() {
        Square square = new Square(File.E, Rank.R4);
        Piece piece = new Piece(PieceType.QUEEN, Color.WHITE);
        Map<Square, Piece> original = new HashMap<>();
        original.put(square, piece);

        Board copy = new Board(original);
        original.clear();

        assertEquals(piece, copy.pieceAt(square));
    }

    @Test
    void movePieceLeavesOriginEmptyAndOccupiesDestination() {
        Square origin = new Square(File.E, Rank.R2);
        Square destination = new Square(File.E, Rank.R4);

        Board moved = board.movePiece(new Move(origin, destination));

        assertFalse(moved.isOccupied(origin));
        assertEquals(new Piece(PieceType.PAWN, Color.WHITE), moved.pieceAt(destination));
    }

    @Test
    void movePieceDoesNotChangeOriginalBoard() {
        Square origin = new Square(File.E, Rank.R2);
        Square destination = new Square(File.E, Rank.R4);

        board.movePiece(new Move(origin, destination));

        assertTrue(board.isOccupied(origin));
        assertFalse(board.isOccupied(destination));
    }

    @Test
    void movePieceFromEmptySquareThrowsIllegalMove() {
        Move move = new Move(new Square(File.E, Rank.R4), new Square(File.E, Rank.R5));

        assertThrows(IllegalMoveException.class, () -> board.movePiece(move));
    }

    @Test
    void pathIsClearWhenThereAreNoPiecesInBetween() {
        Move move = new Move(new Square(File.A, Rank.R2), new Square(File.A, Rank.R7));

        assertTrue(board.isPathClear(move));
    }

    @Test
    void pathIsNotClearWhenThereIsAPieceInBetween() {
        Move vertical = new Move(new Square(File.A, Rank.R1), new Square(File.A, Rank.R5));
        Move diagonal = new Move(new Square(File.C, Rank.R1), new Square(File.E, Rank.R3));

        assertFalse(board.isPathClear(vertical));
        assertFalse(board.isPathClear(diagonal));
    }

    private void assertBackRank(Rank rank, Color color) {
        for (File file : File.values()) {
            Piece expected = new Piece(BACK_RANK.get(file.ordinal()), color);

            assertEquals(expected, board.pieceAt(new Square(file, rank)), file + " " + rank);
        }
    }

    private void assertPawns(Rank rank, Color color) {
        Piece expected = new Piece(PieceType.PAWN, color);

        for (File file : File.values()) {
            assertEquals(expected, board.pieceAt(new Square(file, rank)), file + " " + rank);
        }
    }
}
