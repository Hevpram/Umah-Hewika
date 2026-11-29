package com.umahhewika.model.pengguna.enums;

public enum Role {
    TAMU("tamu"),
    RESEPSIONIS("resepsionis"),
    HOUSEKEEPING("housekeeping"),
    OWNER("owner");

    private final String dbValue;

    Role(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue () {
        return dbValue;
    }

    public static Role fromDb (String value) {
        if (value == null) {
            return null;
        }

        for (Role item : values()) {
            if(item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }

        throw new IllegalArgumentException("Nilai role tidak dikenali: " + value);
    }
}
