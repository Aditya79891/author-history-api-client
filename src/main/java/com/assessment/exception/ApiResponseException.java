package com.assessment.exception;

import java.io.IOException;

public class ApiResponseException extends IOException {

    int statusCode;

    public ApiResponseException(String errorMessage,int statusCode){
        super(errorMessage);
        this.statusCode = statusCode;
    }
}
