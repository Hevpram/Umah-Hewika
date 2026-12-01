package com.umahhewika.model.reservasi.enums;

public enum StatusReservasi {
    MENUNGGU_PEMBAYARAN("menunggu_pembayaran"),
    MENUNGGU_VERIFIKASI("menunggu_verifikasi"),
    DIKONFIRMASI("dikonfirmasi"),
    CHECK_IN("check_in"),
    CHECK_OUT("check_out"),
    DIBATALKAN("dibatalkan"),
    DITOLAK("ditolak");

    private final String dbValue;

    StatusReservasi(String dbValue) {
        this.dbValue = dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public static StatusReservasi fromDb(String value) {
        if (value == null) {
            return null;
        }
        for (StatusReservasi item : values()) {
            if (item.dbValue.equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new IllegalArgumentException("Nilai StatusReservasi tidak dikenal: " + value);
    }
}
