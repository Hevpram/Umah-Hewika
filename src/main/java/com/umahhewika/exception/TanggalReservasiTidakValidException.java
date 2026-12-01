package com.umahhewika.exception;

public class TanggalReservasiTidakValidException extends Exception {

    public TanggalReservasiTidakValidException(String message) {
        super(message);
    }

    public TanggalReservasiTidakValidException(String message, Throwable cause) {
        super(message, cause);
    }
}
