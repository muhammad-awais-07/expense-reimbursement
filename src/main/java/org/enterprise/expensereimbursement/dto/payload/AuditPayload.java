package org.enterprise.expensereimbursement.dto.payload;

import java.util.List;

public record AuditPayload(ClientContext clientContext, List<FieldChange> changes){
    public record ClientContext (String ipAddress, String userAgent){}
    public record FieldChange (String field, String oldValue, String newValue){}
}