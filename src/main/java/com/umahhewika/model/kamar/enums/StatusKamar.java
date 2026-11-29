package com.umahhewika.model.kamar.enums;

public enum StatusKamar {
    TERSEDIA("tersedia"),
    TERISI("terisi"),
    PERLU_DIBERSIHKAN("perlu_dibersihkan"),
    RUSAK("rusak");

    private final String dbValue;

    StatusKamar(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue () {
        return dbValue;
    }

    public static StatusKamar fromDb(String value) {
        if (value == null) {
            return null;
        }

        for (StatusKamar item : values()) {
            if(item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }

        throw new IllegalArgumentException("Nilai Status Kamar Tidak Dikenal : " + value);
    }
}
