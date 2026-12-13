
package com.bookmyshow.theatre.exception;

public class MovieServiceUnavailableException extends RuntimeException {

    public MovieServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
