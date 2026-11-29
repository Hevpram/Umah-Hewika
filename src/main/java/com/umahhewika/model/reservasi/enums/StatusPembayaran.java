package com.umahhewika.model.reservasi.enums;

public enum StatusPembayaran {
    MENUNGGU("menunggu"),
    DITERIMA("diterima"),
    DITOLAK("ditolak");

    private final String dbValue;

    StatusPembayaran(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusPembayaran fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusPembayaran item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusPembayaran tidak dikenal: " + value);
    }
}
