package com.umahhewika.model.member.enums;

public enum StatusLangganan {
    AKTIF("aktif"),
    KEDALUWARSA("kedaluwarsa"),
    DIBATALKAN("dibatalkan");

    private final String dbValue;

    StatusLangganan(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusLangganan fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusLangganan item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusLangganan tidak dikenal: " + value);
    }
}
