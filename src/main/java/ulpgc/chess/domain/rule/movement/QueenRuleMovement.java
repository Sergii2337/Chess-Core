package ulpgc.chess.domain.rule.movement;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;

public class QueenRuleMovement implements RuleMovement {
    @Override
    public boolean isValid(Board board, Move move) {
        return (move.isHorizontal() || move.isVertical() || move.isDiagonal()) && board.isPathClear(move);
    }
}
