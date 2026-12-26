package ulpgc.chess.domain.board;

import ulpgc.chess.domain.exception.IllegalMoveException;

import java.util.Objects;

public record Move(Square from, Square to) {

    public Move {
        Objects.requireNonNull(from, "from cannot be null");
        Objects.requireNonNull(to, "to cannot be null");
        if (from.equals(to)) {
            throw new IllegalMoveException("from and to cannot be the same");
        }
    }

    public int fileDistance() {
        return Math.abs(to.file().ordinal() - from.file().ordinal());
    }

    public int rankDistance() {
        return Math.abs(to.rank().ordinal() - from.rank().ordinal());
    }

    public boolean isVertical() {
        return fileDistance() == 0;
    }

    public boolean isHorizontal() {
        return rankDistance() == 0;
    }

    public boolean isDiagonal() {
        return fileDistance() == rankDistance();
    }

    public boolean isLShaped() {
        return fileDistance() * rankDistance() == 2;
    }

    public int rankAdvance() {
        return to.rank().ordinal() - from.rank().ordinal();
    }
}
