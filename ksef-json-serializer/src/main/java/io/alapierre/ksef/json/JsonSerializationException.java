package io.alapierre.ksef.json;

import java.io.IOException;

/** A JSON encoding or decoding failure, independent of the underlying library. */
public class JsonSerializationException extends IOException {
    private static final long serialVersionUID = 1L;

    /**
     * Describes a JSON encoding or decoding failure.
     *
     * @param message detail of the failure
     */
    public JsonSerializationException(String message) {
        super(message);
    }

    /**
     * Wraps the cause of a JSON encoding or decoding failure.
     *
     * @param message detail of the failure
     * @param cause underlying error
     */
    public JsonSerializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
