package org.enterprise.expensereimbursement.exception;

import lombok.Getter;

@Getter
public class ResourceNotAllowedException extends RuntimeException {

    private final String resource;
    private final String field;

    public ResourceNotAllowedException(String resource, String field){
        super(String.format("%s resource field %s cannot be null", resource, field));
        this.resource = resource;
        this.field = field;
    }

    public ResourceNotAllowedException(String message, String resource, String field){
        super(message);
        this.resource = resource;
        this.field = field;
    }
}
