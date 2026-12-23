package com.backendstudywinter.studycafe.common;

import java.util.List;

public record ErrorResponse(String code,String message,List<FieldReason> errors) {
    public record FieldReason(String field, String reason) {
    }

}
