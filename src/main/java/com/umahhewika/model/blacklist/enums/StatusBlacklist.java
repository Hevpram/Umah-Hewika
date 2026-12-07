package com.umahhewika.model.blacklist.enums;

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

    public static StatusBlacklist fromString(String value) {
        if (value == null || value.isBlank()) {
            return MENUNGGU;
        }
        for (StatusBlacklist s : values()) {
            if (s.dbValue.equalsIgnoreCase(value.trim()) || s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        return MENUNGGU;
    }
}