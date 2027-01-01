package org.enterprise.expensereimbursement.dto.context;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class AuditLogOperationContext {

    private final ClientContext clientContext;
    private final List<FieldChangeContext> fieldChangeContext;

     class ClientContext {
        private final String ipAddress;
        private final String userAgent;

        ClientContext(final String ipAddress, final String userAgent){
            this.ipAddress = ipAddress;
            this.userAgent = userAgent;
        }

        String getIpAddress(){return this.ipAddress;}
        String getUserAgent(){return this.userAgent;}
    }

     class FieldChangeContext {
        private final String field;
        private final String oldValue;
        private final String newValue;

        FieldChangeContext(final String field, final String oldValue, final String newValue){
            this.field = field;
            this.oldValue = oldValue;
            this.newValue = newValue;
        }

        String getField(){return this.field;}
        String getOldValue(){return this.oldValue;}
        String getNewValue(){return this.newValue;}
    }

     ClientContext setClientContext(String ipAddress, String userAgent){
         return new ClientContext(ipAddress, userAgent);
    }

     FieldChangeContext setFieldChangeContext(String field, String oldValue, String newValue){
         return new FieldChangeContext(field, oldValue, newValue);
    }
}
