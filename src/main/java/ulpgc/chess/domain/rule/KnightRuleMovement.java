package ulpgc.chess.domain.rule;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;

public class KnightRuleMovement implements RuleMovement {
    @Override
    public boolean isValid(Board board, Move move) {
        return move.isLShaped();
    }
}
