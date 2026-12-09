package com.example.stocktake.domain;

public enum StocktakeOutcome {

    SURPLUS("盘盈"),
    SHORTAGE("盘亏"),
    MATCH("一致");

    private final String label;

    StocktakeOutcome(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static StocktakeOutcome fromDifference(int difference) {
        if (difference > 0) {
            return SURPLUS;
        }
        if (difference < 0) {
            return SHORTAGE;
        }
        return MATCH;
    }
}
