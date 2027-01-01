package org.enterprise.expensereimbursement.dto.patch;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.Optional;

@Getter
@NoArgsConstructor
public class ExpenseClaimPatchRequest {

    private Optional<@Size(max = 150) String> title;
    private Optional<@Size(max = 200) String> description;

    public ExpenseClaimPatchRequest(String title, String description){
        this.title = Optional.ofNullable(title);
        this.description = Optional.ofNullable(description);
    }
}
