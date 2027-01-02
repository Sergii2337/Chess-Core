package ulpgc.chess.domain.game;

import org.junit.jupiter.api.Test;
import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.File;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.board.Rank;
import ulpgc.chess.domain.board.Square;
import ulpgc.chess.domain.exception.GameFinishedException;
import ulpgc.chess.domain.exception.IllegalMoveException;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.piece.PieceType;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    private static final Move E2_E4 = move(File.E, Rank.R2, File.E, Rank.R4);
    private static final Move D7_D5 = move(File.D, Rank.R7, File.D, Rank.R5);
    private static final Move E4_D5 = move(File.E, Rank.R4, File.D, Rank.R5);

    private static final Square D1 = new Square(File.D, Rank.R1);
    private static final Square E1 = new Square(File.E, Rank.R1);
    private static final Square A2 = new Square(File.A, Rank.R2);
    private static final Square E2 = new Square(File.E, Rank.R2);
    private static final Square E8 = new Square(File.E, Rank.R8);
    private static final Square H8 = new Square(File.H, Rank.R8);

    private static final Piece WHITE_KING = new Piece(PieceType.KING, Color.WHITE);
    private static final Piece WHITE_ROOK = new Piece(PieceType.ROOK, Color.WHITE);
    private static final Piece BLACK_KING = new Piece(PieceType.KING, Color.BLACK);
    private static final Piece BLACK_ROOK = new Piece(PieceType.ROOK, Color.BLACK);

    private final Game game = Game.initialGame();

    @Test
    void initialGameStartsWithWhiteAndNoMoves() {
        assertEquals(Color.WHITE, game.turn());
        assertEquals(GameStatus.PLAYING, game.gameStatus());
        assertTrue(game.moves().isEmpty());
    }

    @Test
    void playMovesThePieceAndChangesTurn() {
        Game next = game.play(E2_E4);

        assertTrue(next.actualBoard().isOccupied(new Square(File.E, Rank.R4)));
        assertEquals(Color.BLACK, next.turn());
        assertEquals(Color.WHITE, next.play(D7_D5).turn());
    }

    @Test
    void playSavesTheMovesInOrder() {
        Game next = game.play(E2_E4).play(D7_D5);

        assertEquals(List.of(E2_E4, D7_D5), next.moves());
    }

    @Test
    void playDoesNotChangeThePreviousGame() {
        game.play(E2_E4);

        assertEquals(Game.initialGame(), game);
    }

    @Test
    void playCapturesRivalPiece() {
        Game next = game.play(E2_E4).play(D7_D5).play(E4_D5);

        assertEquals(31, next.actualBoard().pieces().size());
        assertEquals(new Piece(PieceType.PAWN, Color.WHITE),
                next.actualBoard().pieceAt(new Square(File.D, Rank.R5)));
    }

    @Test
    void cannotMoveRivalPiece() {
        assertThrows(IllegalMoveException.class, () -> game.play(D7_D5));
    }

    @Test
    void cannotMoveFromEmptySquare() {
        Move fromEmptySquare = move(File.E, Rank.R4, File.E, Rank.R5);

        assertThrows(IllegalMoveException.class, () -> game.play(fromEmptySquare));
    }

    @Test
    void cannotCaptureOwnPiece() {
        Move rookToOwnPawn = move(File.A, Rank.R1, File.A, Rank.R2);

        assertThrows(IllegalMoveException.class, () -> game.play(rookToOwnPawn));
    }

    @Test
    void cannotBreakTheRuleOfThePiece() {
        Move pawnThreeSquares = move(File.E, Rank.R2, File.E, Rank.R5);

        assertThrows(IllegalMoveException.class, () -> game.play(pawnThreeSquares));
    }

    @Test
    void rivalWinsWhenAPlayerForfeits() {
        assertEquals(GameStatus.BLACK_WINS, game.forfeit(Color.WHITE).gameStatus());
        assertEquals(GameStatus.WHITE_WINS, game.forfeit(Color.BLACK).gameStatus());
    }

    @Test
    void drawFinishesTheGame() {
        assertEquals(GameStatus.DRAW, game.draw().gameStatus());
    }

    @Test
    void nothingCanBeDoneWhenTheGameIsFinished() {
        Game finished = game.draw();

        assertThrows(GameFinishedException.class, () -> finished.play(E2_E4));
        assertThrows(GameFinishedException.class, () -> finished.forfeit(Color.WHITE));
        assertThrows(GameFinishedException.class, finished::draw);
    }

    @Test
    void cannotIgnoreACheck() {
        Game inCheck = whiteToPlay(Map.of(E1, WHITE_KING, A2, WHITE_ROOK, E8, BLACK_ROOK, H8, BLACK_KING));
        Move ignoreCheck = move(File.A, Rank.R2, File.A, Rank.R3);

        assertThrows(IllegalMoveException.class, () -> inCheck.play(ignoreCheck));
    }

    @Test
    void canEscapeFromCheck() {
        Game inCheck = whiteToPlay(Map.of(E1, WHITE_KING, A2, WHITE_ROOK, E8, BLACK_ROOK, H8, BLACK_KING));
        Move moveKing = move(File.E, Rank.R1, File.D, Rank.R1);
        Move blockWithRook = move(File.A, Rank.R2, File.E, Rank.R2);

        assertEquals(Color.BLACK, inCheck.play(moveKing).turn());
        assertEquals(Color.BLACK, inCheck.play(blockWithRook).turn());
    }

    @Test
    void cannotMoveAPinnedPiece() {
        Game pinned = whiteToPlay(Map.of(E1, WHITE_KING, E2, WHITE_ROOK, E8, BLACK_ROOK, H8, BLACK_KING));
        Move leaveKingAlone = move(File.E, Rank.R2, File.D, Rank.R2);

        assertThrows(IllegalMoveException.class, () -> pinned.play(leaveKingAlone));
    }

    @Test
    void kingCannotMoveToAnAttackedSquare() {
        Game game = whiteToPlay(Map.of(D1, WHITE_KING, E8, BLACK_ROOK, H8, BLACK_KING));
        Move toAttackedSquare = move(File.D, Rank.R1, File.E, Rank.R1);

        assertThrows(IllegalMoveException.class, () -> game.play(toAttackedSquare));
    }

    @Test
    void foolsMateIsWonByBlack() {
        Game finished = foolsMate();

        assertEquals(GameStatus.BLACK_WINS, finished.gameStatus());
    }

    @Test
    void scholarsMateIsWonByWhite() {
        Game finished = game
                .play(E2_E4)
                .play(move(File.E, Rank.R7, File.E, Rank.R5))
                .play(move(File.D, Rank.R1, File.H, Rank.R5))
                .play(move(File.B, Rank.R8, File.C, Rank.R6))
                .play(move(File.F, Rank.R1, File.C, Rank.R4))
                .play(move(File.G, Rank.R8, File.F, Rank.R6))
                .play(move(File.H, Rank.R5, File.F, Rank.R7));

        assertEquals(GameStatus.WHITE_WINS, finished.gameStatus());
    }

    @Test
    void stalemateIsADraw() {
        Square f7 = new Square(File.F, Rank.R7);
        Square g5 = new Square(File.G, Rank.R5);
        Piece whiteQueen = new Piece(PieceType.QUEEN, Color.WHITE);
        Game almostStalemate = whiteToPlay(Map.of(f7, WHITE_KING, g5, whiteQueen, H8, BLACK_KING));

        Game finished = almostStalemate.play(move(File.G, Rank.R5, File.G, Rank.R6));

        assertEquals(GameStatus.DRAW, finished.gameStatus());
    }

    @Test
    void cannotPlayAfterCheckmate() {
        Game finished = foolsMate();

        assertThrows(GameFinishedException.class, () -> finished.play(E2_E4));
    }

    private Game foolsMate() {
        return game
                .play(move(File.F, Rank.R2, File.F, Rank.R3))
                .play(move(File.E, Rank.R7, File.E, Rank.R5))
                .play(move(File.G, Rank.R2, File.G, Rank.R4))
                .play(move(File.D, Rank.R8, File.H, Rank.R4));
    }

    private static Game whiteToPlay(Map<Square, Piece> pieces) {
        return new Game(new Board(pieces), Color.WHITE, List.of(), GameStatus.PLAYING);
    }

    private static Move move(File fromFile, Rank fromRank, File toFile, Rank toRank) {
        return new Move(new Square(fromFile, fromRank), new Square(toFile, toRank));
    }
}
