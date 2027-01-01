package org.enterprise.expensereimbursement.dto.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class AuditLogContext {

    private Long executionTimeMs;
    private String actionName;
    private String performedBy;

    public AuditLogContext(Long executionTimeMs, String actionName, String performedBy){
        this.executionTimeMs = executionTimeMs;
        this.actionName = actionName;
        this.performedBy = performedBy;
    }
}
