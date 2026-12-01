package com.umahhewika.exception;

public class CheckInTidakValidException extends Exception {

    public CheckInTidakValidException(String message) {
        super(message);
    }

    public CheckInTidakValidException(String message, Throwable cause) {
        super(message, cause);
    }
}
