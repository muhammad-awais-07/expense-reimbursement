package org.enterprise.expensereimbursement.dto.response;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.enterprise.expensereimbursement.dto.payload.AuditPayload;
import java.time.Instant;

@Getter
@NoArgsConstructor
public class AuditLogDetailResponseDto{

    @NotNull
    private Long id;

    @Setter
    @NotNull
    private String actionName;

    private String performedBy;

    @Setter
    @NotNull
    private String targetEntity;

    @Setter
    @NotNull
    private Long targetEntityId;

    @Setter
    @NotNull
    private Long executionMs;

    @NotNull
    private Instant createdAt;
//        AuditPayload payload

    public AuditLogDetailResponseDto(
            Long id,
            String actionName,
            String performedBy,
            String targetEntity,
            Long targetEntityId,
            Long executionMs,
            Instant createdAt
    ) {
        this.id = id;
        this.actionName = actionName;
        this.performedBy = performedBy;
        this.targetEntity = targetEntity;
        this.targetEntityId = targetEntityId;
        this.executionMs = executionMs;
        this.createdAt = createdAt;
    }
}
