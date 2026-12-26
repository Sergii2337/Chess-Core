package ulpgc.chess.domain.rule;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;

public interface RuleMovement {
    boolean isValid(Board board, Move move);
}
