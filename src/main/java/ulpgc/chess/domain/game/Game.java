package ulpgc.chess.domain.game;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.exception.GameFinishedException;
import ulpgc.chess.domain.exception.IllegalMoveException;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.rule.LegalMoveRule;
import ulpgc.chess.domain.rule.movement.RuleMovements;
import ulpgc.chess.domain.rule.CheckRule;

import java.util.ArrayList;
import java.util.List;

public record Game(Board actualBoard, Color turn, List<Move> moves, GameStatus gameStatus) {

    public static Game initialGame() {
        return new Game(Board.initialBoard(), Color.WHITE, new ArrayList<>(), GameStatus.PLAYING);
    }

    public Game forfeit(Color loser) {
        checkIsPlaying();
        return new Game(actualBoard, turn, moves, winsOver(loser));
    }

    public Game draw() {
        checkIsPlaying();
        return new Game(actualBoard, turn, moves, GameStatus.DRAW);
    }

    public Game play(Move move) {
        checkIsPlaying();
        Board newBoard = actualBoard.movePiece(move);
        checkIsLegal(move, newBoard);

        Color next = turn.opposite();
        return new Game(newBoard, next, movesWith(move), statusOf(newBoard, next));
    }

    private void checkIsPlaying() {
        if (gameStatus != GameStatus.PLAYING) {
            throw new GameFinishedException("Game has been finished");
        }
    }

    private void checkIsLegal(Move move, Board newBoard) {
        Piece piece = actualBoard.pieceAt(move.from());

        if (piece.color() != turn) {
            throw new IllegalMoveException("You have to move a piece of your color");
        }
        if (actualBoard.isOccupied(move.to()) && actualBoard.pieceAt(move.to()).color() == turn) {
            throw new IllegalMoveException("You cannot capture your own piece");
        }
        if (!RuleMovements.of(piece.type()).isValid(actualBoard, move)) {
            throw new IllegalMoveException("This piece cannot move like that");
        }
        if (CheckRule.isInCheck(newBoard, turn)) {
            throw new IllegalMoveException("You cannot leave your king in check");
        }
    }

    private List<Move> movesWith(Move move) {
        List<Move> newMoves = new ArrayList<>(moves);
        newMoves.add(move);
        return newMoves;
    }

    private static GameStatus statusOf(Board board, Color next) {
        if (LegalMoveRule.hasLegalMove(board, next)) {
            return GameStatus.PLAYING;
        }
        if (CheckRule.isInCheck(board, next)) {
            return winsOver(next);
        }
        return GameStatus.DRAW;
    }

    private static GameStatus winsOver(Color loser) {
        if (loser == Color.WHITE) {
            return GameStatus.BLACK_WINS;
        }
        return GameStatus.WHITE_WINS;
    }
}
