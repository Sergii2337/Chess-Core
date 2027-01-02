package ulpgc.chess.domain.rule;

import ulpgc.chess.domain.board.Board;
import ulpgc.chess.domain.board.File;
import ulpgc.chess.domain.board.Move;
import ulpgc.chess.domain.board.Rank;
import ulpgc.chess.domain.board.Square;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.rule.movement.RuleMovements;

import java.util.stream.Stream;

public class LegalMoveRule {

    public static boolean isLegal(Board board, Move move) {
        Piece piece = board.pieceAt(move.from());
        if (board.isOccupied(move.to()) && board.pieceAt(move.to()).color() == piece.color()) {
            return false;
        }
        if (!RuleMovements.of(piece.type()).isValid(board, move)) {
            return false;
        }
        Board newBoard = board.movePiece(move);
        return !CheckRule.isInCheck(newBoard, piece.color());
    }

    public static boolean hasLegalMove(Board board, Color color) {
        return board.pieces().keySet().stream()
                .filter(from -> board.pieceAt(from).color() == color)
                .anyMatch(from -> canMoveFrom(board, from));
    }

    private static boolean canMoveFrom(Board board, Square from) {
        return allSquares()
                .filter(to -> !to.equals(from))
                .anyMatch(to -> isLegal(board, new Move(from, to)));
    }

    private static Stream<Square> allSquares() {
        return Stream.of(File.values())
                .flatMap(file -> Stream.of(Rank.values()).map(rank -> new Square(file, rank)));
    }
}
