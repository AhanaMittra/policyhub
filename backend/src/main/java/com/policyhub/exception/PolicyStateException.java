package com.policyhub.exception;

/** Thrown when an action is not allowed in the policy's current status (e.g. editing a cancelled policy). */
public class PolicyStateException extends RuntimeException {
    public PolicyStateException(String message) {
        super(message);
    }
}