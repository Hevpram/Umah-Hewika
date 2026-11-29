package com.umahhewika.model.kamar.enums;

public enum TingkatKerusakan {
    RENDAH("rendah"),
    SEDANG("sedang"),
    TINGGI("tinggi");

    private final String dbValue;

    TingkatKerusakan(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static TingkatKerusakan fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (TingkatKerusakan item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai TingkatKerusakan tidak dikenal: " + value);
    }
}
