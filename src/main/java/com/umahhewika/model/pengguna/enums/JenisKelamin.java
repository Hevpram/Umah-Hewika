package com.umahhewika.model.pengguna.enums;

public enum JenisKelamin {
    L("L"),
    P("P");

    private final String dbValue;

    JenisKelamin(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static JenisKelamin fromDb(String value) {
        if (value == null) {
            return null;
        }

        for (JenisKelamin item : values()) {
            if(item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }

        throw new IllegalArgumentException("Nilai jenis kelamin tidak dikenal: " + value);
    }
}
