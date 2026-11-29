package com.umahhewika.model.kamar.enums;

public enum StatusKebersihan {
    DIBERSIHKAN("dibersihkan"),
    SIAP("siap");

    private final String dbValue;

    StatusKebersihan(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue () {
        return dbValue;
    }

    public static StatusKebersihan fromDb (String value) {
        if (value == null) {
            return null;
        }

        for (StatusKebersihan item : values()) {
            if(item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }

        throw new IllegalArgumentException("Nilai Status Kebersihan Tidak Dikenal : " + value);
    }
}
