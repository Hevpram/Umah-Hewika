package com.umahhewika.model.kamar.enums;

public enum StatusLaporanKerusakan {
    DILAPORKAN("dilaporkan"),
    DIPROSES("diproses"),
    SELESAI("selesai");

    private final String dbValue;

    StatusLaporanKerusakan(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusLaporanKerusakan fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusLaporanKerusakan item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusLaporanKerusakan tidak dikenal: " + value);
    }
}
