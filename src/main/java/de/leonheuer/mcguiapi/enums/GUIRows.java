package de.leonheuer.mcguiapi.enums;

/**
 * The amount of rows a GUI can have. Using this enum guarantees at compile time
 * that only 1 to 6 rows are possible.
 */
public enum GUIRows {

    ONE(1),
    TWO(2),
    THREE(3),
    FOUR(4),
    FIVE(5),
    SIX(6);

    private final int rows;

    GUIRows(int rows) {
        this.rows = rows;
    }

    /**
     * @return The amount of rows
     */
    public int rows() {
        return rows;
    }

    /**
     * @return The amount of slots, i.e. rows times nine
     */
    public int slots() {
        return rows * 9;
    }

}
