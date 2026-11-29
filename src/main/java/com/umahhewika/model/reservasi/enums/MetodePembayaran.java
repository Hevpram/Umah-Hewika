package com.umahhewika.model.reservasi.enums;

public enum MetodePembayaran {
    TRANSFER("transfer"),
    QRIS("qris"),
    TUNAI("tunai");

    private final String dbValue;

    MetodePembayaran(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static MetodePembayaran fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (MetodePembayaran item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai MetodePembayaran tidak dikenal: " + value);
    }
}