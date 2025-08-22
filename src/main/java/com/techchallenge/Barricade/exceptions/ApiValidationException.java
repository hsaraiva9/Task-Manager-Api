package com.techchallenge.Barricade.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class ApiValidationException extends ErrorResponseException {

    public ApiValidationException(String field, String message) {
        super(HttpStatus.BAD_REQUEST, body(field, message), null);
    }

    private static ProblemDetail body(String field, String message) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("VALIDATION_ERROR");
        pd.setDetail("Invalid input.");
        pd.setProperty(field, message);
        return pd;
    }
}