package com.umahhewika.model.reservasi.enums;

public enum JenisReservasi {
    ONLINE("online"),
    WALK_IN("walk_in");

    private final String dbValue;

    JenisReservasi(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static JenisReservasi fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (JenisReservasi item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai JenisReservasi tidak dikenal: " + value);
    }
}