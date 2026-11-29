package com.umahhewika.model.member.enums;

public enum StatusVoucher {
    TERSEDIA("tersedia"),
    TERPAKAI("terpakai"),
    KEDALUWARSA("kedaluwarsa");

    private final String dbValue;

    StatusVoucher(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusVoucher fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusVoucher item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusVoucher tidak dikenal: " + value);
    }
}