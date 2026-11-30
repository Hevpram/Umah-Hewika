package com.umahhewika.exception;

public class DataTidakDitemukanException extends Exception {

    public DataTidakDitemukanException(String message) {
        super(message);
    }

    public DataTidakDitemukanException(String message, Throwable cause) {
        super(message, cause);
    }
}
