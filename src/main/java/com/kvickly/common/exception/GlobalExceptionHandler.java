package com.kvickly.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        problem.setType(URI.create("https://api.kvickly.com/errors/" + ex.getErrorCode().toLowerCase().replace('_', '-')));
        problem.setTitle(ex.getStatus().getReasonPhrase());
        problem.setProperty("code", ex.getErrorCode());
        return problem;
    }
}
