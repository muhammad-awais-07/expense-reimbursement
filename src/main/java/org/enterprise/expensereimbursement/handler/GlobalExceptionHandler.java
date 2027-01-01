package org.enterprise.expensereimbursement.handler;

import jakarta.servlet.http.HttpServletRequest;
import org.enterprise.expensereimbursement.constant.ErrorCode;
import org.enterprise.expensereimbursement.exception.DuplicateResourceException;
import org.enterprise.expensereimbursement.exception.ResourceNotAllowedException;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.exception.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(HttpServletRequest request, ResourceNotFoundException ex){
        ErrorResponse response = ErrorResponse.errorResponse(
                HttpStatus.NOT_FOUND.value(),
                request.getServletPath(),
                ErrorCode.NOT_FOUND
        );
        response.setTitle("Resource Not Found");
        response.setDetail(ex.getLocalizedMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ResourceNotAllowedException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotAllowedException(HttpServletRequest request,
                                                                           ResourceNotAllowedException ex){
        ErrorResponse response = ErrorResponse.errorResponse(
                HttpStatus.BAD_REQUEST.value(),
                request.getServletPath(),
                ErrorCode.INVALID_STATE
        );
        response.setTitle("Resource Not Allowed");
        response.setDetail(ex.getLocalizedMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResourceException(HttpServletRequest request,
                                                                          DuplicateResourceException ex){
        ErrorResponse response = ErrorResponse.errorResponse(
                HttpStatus.BAD_REQUEST.value(),
                request.getServletPath(),
                ErrorCode.DUPLICATE_RESOURCE
        );
        response.setTitle("Duplicate Resource");
        response.setDetail(ex.getLocalizedMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUsernameNotFoundException(HttpServletRequest request,
                                                                         UsernameNotFoundException ex){
        ErrorResponse response = ErrorResponse.errorResponse(
                HttpStatus.NOT_FOUND.value(),
                request.getServletPath(),
                ErrorCode.NOT_FOUND
        );
        response.setTitle("User Not Found");
        response.setDetail(ex.getLocalizedMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }


}
