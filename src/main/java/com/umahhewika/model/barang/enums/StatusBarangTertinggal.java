package com.umahhewika.model.barang.enums;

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

    public static StatusBarangTertinggal fromString(String value) {
        if (value == null || value.isBlank()) {
            return BELUM_DIAMBIL;
        }
        for (StatusBarangTertinggal status : values()) {
            if (status.dbValue.equalsIgnoreCase(value.trim()) || status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        return BELUM_DIAMBIL;
    }
}