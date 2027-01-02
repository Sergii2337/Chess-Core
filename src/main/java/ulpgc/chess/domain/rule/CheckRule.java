package ulpgc.chess.domain.rule;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.board.Square;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.rule.movement.RuleMovements;

public class CheckRule {

    public static boolean isInCheck(Board board, Color color) {
        Square king = board.kingSquare(color);
        return board.pieces().keySet().stream().anyMatch(square -> attacks(board, square, king));
    }

    private static boolean attacks(Board board, Square square, Square king) {
        Piece piece = board.pieceAt(square);
        Piece target = board.pieceAt(king);
        return piece.color() != target.color()
                && RuleMovements.of(piece.type()).isValid(board, new Move(square, king));
    }
}
