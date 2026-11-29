package com.umahhewika.model.kamar.enums;

public enum StatusBarangTertinggal {
    BELUM_DIAMBIL("belum_diambil"),
    SUDAH_DIAMBIL("sudah_diambil");

    private final String dbValue;

    StatusBarangTertinggal(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusBarangTertinggal fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusBarangTertinggal item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusBarangTertinggal tidak dikenal: " + value);
    }
}