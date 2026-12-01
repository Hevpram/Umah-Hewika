package com.umahhewika.exception;

public class PromoTidakBerlakuException extends Exception {

    public PromoTidakBerlakuException(String message) {
        super(message);
    }

    public PromoTidakBerlakuException(String message, Throwable cause) {
        super(message, cause);
    }
}
