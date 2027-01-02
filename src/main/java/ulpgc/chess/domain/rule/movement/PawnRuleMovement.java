package ulpgc.chess.domain.rule.movement;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.board.Rank;
import ulpgc.chess.domain.piece.Color;

public class PawnRuleMovement implements RuleMovement {
    @Override
    public boolean isValid(Board board, Move move) {
        Color color = board.pieceAt(move.from()).color();

        return isOneStep(board, move, color)
                || isTwoSteps(board, move, color)
                || isCapture(board, move, color);
    }

    private boolean isOneStep(Board board, Move move, Color color) {
        return move.isVertical()
                && move.rankAdvance() == directionOf(color)
                && !board.isOccupied(move.to());
    }

    private boolean isTwoSteps(Board board, Move move, Color color) {
        return move.isVertical()
                && move.rankAdvance() == 2 * directionOf(color)
                && move.from().rank() == initialRankOf(color)
                && board.isPathClear(move)
                && !board.isOccupied(move.to());
    }

    private boolean isCapture(Board board, Move move, Color color) {
        return move.isDiagonal()
                && move.rankAdvance() == directionOf(color)
                && board.isOccupied(move.to())
                && board.pieceAt(move.to()).color() != color;
    }

    private int directionOf(Color color) {
        if (color == Color.WHITE) {
            return 1;
        }
        return -1;
    }

    private Rank initialRankOf(Color color) {
        if (color == Color.WHITE) {
            return Rank.R2;
        }
        return Rank.R7;
    }
}
