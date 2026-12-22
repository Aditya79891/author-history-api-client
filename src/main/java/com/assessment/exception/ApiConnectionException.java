package com.assessment.exception;

import java.io.IOException;

public class ApiConnectionException extends IOException {
    public ApiConnectionException(String errorMessage, Throwable e){
        super(errorMessage,e);
    }
}
