package org.enterprise.expensereimbursement.mapper;

import org.enterprise.expensereimbursement.dto.response.ApprovalRecordResponseDto;
import org.enterprise.expensereimbursement.entity.ApprovalRecord;
import org.enterprise.expensereimbursement.entity.Employee;
import org.enterprise.expensereimbursement.entity.ExpenseClaim;
import org.springframework.stereotype.Component;


@Component
public class ApprovalRecordMapper {

    public ApprovalRecord mapToEntity(Employee manager, ExpenseClaim claim){
        ApprovalRecord approvalRecord = new ApprovalRecord();
        approvalRecord.setClaim(claim);
        approvalRecord.setApprover(manager);
        return approvalRecord;
    }

    public ApprovalRecordResponseDto mapToResponseDto(ApprovalRecord approvalRecord){
        String managerName = approvalRecord.getApprover().getFirstName() + " " + approvalRecord.getApprover().getLastName();

        return new ApprovalRecordResponseDto(
                approvalRecord.getId(),
                managerName,
                approvalRecord.getAction(),
                approvalRecord.getComments(),
                approvalRecord.getActionTimestamp()
        );
    }
}
