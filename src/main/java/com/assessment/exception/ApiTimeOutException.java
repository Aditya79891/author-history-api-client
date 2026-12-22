package com.assessment.exception;

import java.io.IOException;

public class ApiTimeOutException extends IOException {

    public ApiTimeOutException(String errorMessage, Throwable e){
        super(errorMessage,e);
    }
}
