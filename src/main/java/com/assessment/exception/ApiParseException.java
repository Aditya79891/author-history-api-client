package com.assessment.exception;

import java.io.IOException;

public class ApiParseException extends IOException {

    public ApiParseException(String errormMessage,Throwable throwable){
        super(errormMessage,throwable);
    }
}

