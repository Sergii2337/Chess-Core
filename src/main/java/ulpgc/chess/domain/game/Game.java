package ulpgc.chess.domain.game;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.exception.GameFinishedException;
import ulpgc.chess.domain.exception.IllegalMoveException;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.rule.movement.RuleMovements;
import ulpgc.chess.domain.rule.CheckRule;

import java.util.ArrayList;
import java.util.List;

public record Game(Board actualBoard, Color turn, List<Move> moves, GameStatus gameStatus) {

    public static Game initialGame() {
        return new Game(Board.initialBoard(), Color.WHITE, new ArrayList<>(), GameStatus.PLAYING);
    }

    public Game forfeit(Color loser) {

        if (gameStatus != GameStatus.PLAYING) {
            throw new GameFinishedException("Game has been finished");
        }

        if (loser == Color.WHITE) {
            return new Game(actualBoard, turn, moves, GameStatus.BLACK_WINS);
        } else {
            return new Game(actualBoard, turn, moves, GameStatus.WHITE_WINS);
        }
    }

    public Game draw() {

        if (gameStatus != GameStatus.PLAYING) {
            throw new GameFinishedException("Game has been finished");
        }

        return new Game(actualBoard, turn, moves, GameStatus.DRAW);
    }

    public Game play(Move move) {
        if (gameStatus != GameStatus.PLAYING) {
            throw new GameFinishedException("Game has been finished");
        }

        Board newBoard = actualBoard.movePiece(move);

        if (actualBoard.pieceAt(move.from()).color() != turn) {
            throw new IllegalMoveException("You have to move a piece of your color");
        }

        Piece piece = actualBoard.pieceAt(move.from());

        if (actualBoard.isOccupied(move.to()) && actualBoard.pieceAt(move.to()).color() == turn) {
            throw new IllegalMoveException("You cannot capture your own piece");
        }
        if (!RuleMovements.of(piece.type()).isValid(actualBoard, move)) {
            throw new IllegalMoveException("This piece cannot move like that");
        }

        if (CheckRule.isInCheck(newBoard, turn)) {
            throw new IllegalMoveException("You cannot leave your king in check");
        }

        List<Move> newMoves = new ArrayList<>(moves);
        newMoves.add(move);
        if (turn == Color.WHITE) {
            return new Game(newBoard, Color.BLACK, newMoves, GameStatus.PLAYING);
        } else {
            return new Game(newBoard, Color.WHITE, newMoves, GameStatus.PLAYING);
        }
    }

}
