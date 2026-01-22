package com.traceability.exception;

public class LockedDocumentVersionException extends RuntimeException {
    public LockedDocumentVersionException(String message) {
        super(message);
    }
}
