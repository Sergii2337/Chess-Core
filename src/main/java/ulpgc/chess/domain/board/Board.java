package ulpgc.chess.domain.board;

import ulpgc.chess.domain.exception.IllegalMoveException;
import ulpgc.chess.domain.piece.Color;
import ulpgc.chess.domain.piece.Piece;
import ulpgc.chess.domain.piece.PieceType;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record Board(Map<Square, Piece> pieces) {

    public Board {
        pieces = Map.copyOf(pieces);
    }

    public Piece pieceAt(Square square) {
        return pieces.get(square);
    }

    public boolean isOccupied(Square square) {
        return pieces.containsKey(square);
    }

    public static Board initialBoard() {
        PieceType[] backRank = {
                PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
                PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };

        Map<Square, Piece> finalPieces = Stream.of(File.values())
                .flatMap(file -> {
                    return Stream.of(Map.entry(new Square(file, Rank.R1), new Piece(backRank[file.ordinal()], Color.WHITE)),
                            Map.entry(new Square(file, Rank.R8), new Piece(backRank[file.ordinal()], Color.BLACK)),
                            Map.entry(new Square(file, Rank.R2), new Piece(PieceType.PAWN, Color.WHITE)),
                            Map.entry(new Square(file, Rank.R7), new Piece(PieceType.PAWN, Color.BLACK))
                    );
                }).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        return new Board(finalPieces);
    }

    public Board movePiece(Move move) {
        Square origin = move.from();
        Square destination = move.to();

        if (!pieces.containsKey(origin)) {
            throw new IllegalMoveException("There is not a piece in origin");
        }
        Map<Square, Piece> newPieces = new HashMap<>(pieces);
        newPieces.put(destination, pieceAt(origin));
        newPieces.remove(origin);
        return new Board(newPieces);
    }

    public boolean isPathClear(Move move) {
        int fileStep = Integer.compare(move.to().file().ordinal(), move.from().file().ordinal());
        int rankStep = Integer.compare(move.to().rank().ordinal(), move.from().rank().ordinal());
        int distance = Math.max(move.fileDistance(), move.rankDistance());

        for (int i = 1; i < distance; i++) {
            File file = File.values()[move.from().file().ordinal() + i * fileStep];
            Rank rank = Rank.values()[move.from().rank().ordinal() + i * rankStep];
            if (isOccupied(new Square(file, rank))) {
                return false;
            }
        }
        return true;
    }

    public Square kingSquare(Color color) {
        Piece king = new Piece(PieceType.KING, color);
        for (Square square : pieces.keySet()) {
            if (pieceAt(square).equals(king)) {
                return square;
            }
        }
        throw new IllegalStateException("There is no king on the board");
    }
}