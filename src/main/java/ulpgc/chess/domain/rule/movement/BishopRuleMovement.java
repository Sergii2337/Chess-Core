package ulpgc.chess.domain.rule.movement;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;

public class BishopRuleMovement implements RuleMovement {
    @Override
    public boolean isValid(Board board, Move move) {
        return move.isDiagonal() && board.isPathClear(move);
    }
}
