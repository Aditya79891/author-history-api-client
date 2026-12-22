package com.assessment.exception;

public class ApiValidationException extends RuntimeException{

    public ApiValidationException(String errorMessage){
        super(errorMessage);
    }
}
