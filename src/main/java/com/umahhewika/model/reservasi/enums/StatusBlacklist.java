package com.umahhewika.model.reservasi.enums;

public enum StatusBlacklist {
    MENUNGGU("menunggu"),
    DISETUJUI("disetujui"),
    DITOLAK("ditolak"),
    DICABUT("dicabut");

    private final String dbValue;

    StatusBlacklist(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusBlacklist fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusBlacklist item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusBlacklist tidak dikenal: " + value);
    }
}
