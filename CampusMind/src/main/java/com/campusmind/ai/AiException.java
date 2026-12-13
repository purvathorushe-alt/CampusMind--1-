package com.campusmind.ai;

/** An AI failure with a message that is safe to show to students. */
public class AiException extends RuntimeException {
    public AiException(String message) {
        super(message);
    }
}
