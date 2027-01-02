package ulpgc.chess.domain.rule.movement;

import ulpgc.chess.domain.piece.PieceType;

import java.util.Map;

public class RuleMovements {

    private static final Map<PieceType, RuleMovement> RULES = Map.of(
            PieceType.KING, new KingRuleMovement(),
            PieceType.QUEEN, new QueenRuleMovement(),
            PieceType.ROOK, new RookRuleMovement(),
            PieceType.BISHOP, new BishopRuleMovement(),
            PieceType.KNIGHT, new KnightRuleMovement(),
            PieceType.PAWN, new PawnRuleMovement()
    );

    public static RuleMovement of(PieceType type) {
        return RULES.get(type);
    }
}