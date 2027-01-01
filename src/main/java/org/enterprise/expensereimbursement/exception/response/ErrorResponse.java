package org.enterprise.expensereimbursement.exception.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.enterprise.expensereimbursement.constant.ErrorCode;

import java.time.Instant;

@Getter
@NoArgsConstructor
public class ErrorResponse {

    @Setter
    private String type;

    @Setter
    private String title;

    @Setter
    private int status;

    @Setter
    private String detail;

    @Setter
    private String instance;

    private final Instant timestamp = Instant.now();

    @Setter
    ErrorCode errorCode;

    public ErrorResponse(String type, String title, int status, String detail, String instance, ErrorCode errorCode){
       this.type = type;
       this.title = title;
       this.status = status;
       this.detail = detail;
       this.instance = instance;
       this.errorCode = errorCode;
    }

    public ErrorResponse(int status, String instance, ErrorCode errorCode){
        this.status = status;
        this.instance = instance;
        this.errorCode = errorCode;
    }

    public static ErrorResponse errorResponse(int status, String instance, ErrorCode errorCode){
        return new ErrorResponse(status, instance, errorCode);
    }
}
