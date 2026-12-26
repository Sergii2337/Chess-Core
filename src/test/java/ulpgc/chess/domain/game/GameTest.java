package ulpgc.chess.domain.game;

import org.junit.jupiter.api.Test;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    private static final Move E2_E4 = move(File.E, Rank.R2, File.E, Rank.R4);
    private static final Move D7_D5 = move(File.D, Rank.R7, File.D, Rank.R5);
    private static final Move E4_D5 = move(File.E, Rank.R4, File.D, Rank.R5);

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

    private static Move move(File fromFile, Rank fromRank, File toFile, Rank toRank) {
        return new Move(new Square(fromFile, fromRank), new Square(toFile, toRank));
    }
}
