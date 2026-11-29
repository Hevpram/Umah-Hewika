package com.umahhewika.model.pengguna.enums;

public enum Shift {
    PAGI("pagi"),
    SIANG("siang"),
    MALAM("malam");

    private final String dbValue;

    Shift(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static Shift fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (Shift item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai shift tidak dikenal: " + value);
    }
}