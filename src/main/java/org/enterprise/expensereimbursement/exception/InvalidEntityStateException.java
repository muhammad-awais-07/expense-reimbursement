package org.enterprise.expensereimbursement.exception;

import lombok.Getter;

@Getter
public class InvalidEntityStateException extends RuntimeException {
    private final String resource;
    private final String state;

    public InvalidEntityStateException(String message, String state) {
        super(message + " " + state);
        this.state = state;
        this.resource = null;
    }

    public InvalidEntityStateException(String message, String resource, String state) {
        super(message);
        this.resource = resource;
        this.state = state;
    }

}
