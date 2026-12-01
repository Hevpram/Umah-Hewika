package com.umahhewika.exception;

public class KamarTidakTersediaException extends Exception {

    public KamarTidakTersediaException(String message) {
        super(message);
    }

    public KamarTidakTersediaException(String message, Throwable cause) {
        super(message, cause);
    }
}
