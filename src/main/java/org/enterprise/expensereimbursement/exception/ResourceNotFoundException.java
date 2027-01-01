package org.enterprise.expensereimbursement.exception;

import lombok.Getter;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private final String resource;
    private final String field;
    private final String fieldValue;

    public ResourceNotFoundException(String resource) {
        super(String.format("%s resource not found!", resource));
        this.resource = resource;
        this.field = null;
        this.fieldValue = null;
    }

    public ResourceNotFoundException(String resource, String field){
        super(String.format("%s resource not found with field %s", resource, field));
        this.resource = resource;
        this.field = field;
        this.fieldValue = null;
    }

    public ResourceNotFoundException(String resource, String field, String fieldValue){
        super(String.format("%s resource not found by field %s with fieldValue %s", resource, field, fieldValue));
        this.resource = resource;
        this.field = field;
        this.fieldValue = fieldValue;
    }
}
