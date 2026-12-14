
package com.sait.parking.model;

public enum Size {
    COMPACT(1), LARGE(2);

    private final int rank;

    private Size(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }

    /**
     * A vehicle of this size fits a spot whose rank is equal or larger.
     */
    public boolean canFitIn(Size spotSize) {
        return spotSize != null && spotSize.rank >= this.rank;
    }

    /**
     * Parses "compact" / "LARGE" etc. (case-insensitive, trims spaces).
     */
    public static Size parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("size is blank");
        }
        try {
            return Size.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "size '" + text + "' is not valid (expected compact/large)");
        }
    }
}
