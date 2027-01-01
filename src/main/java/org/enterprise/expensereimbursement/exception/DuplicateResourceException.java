package org.enterprise.expensereimbursement.exception;

import lombok.Getter;

@Getter
public class DuplicateResourceException extends RuntimeException {

    private final String resourceName;
    private final String fieldName;
    private final String value;

    public DuplicateResourceException(String resourceName, String fieldName, String value) {
        super(String.format("%s already exists with %s = \"%s\"", resourceName, fieldName, value));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.value = value;
    }
}
