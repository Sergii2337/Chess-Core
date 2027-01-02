package ulpgc.chess.domain.rule.movement;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;

public class KingRuleMovement implements RuleMovement {
    @Override
    public boolean isValid(Board board, Move move) {
        return move.fileDistance() <= 1 && move.rankDistance() <= 1;
    }
}
