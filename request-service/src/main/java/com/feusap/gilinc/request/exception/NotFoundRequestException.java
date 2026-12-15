package com.feusap.gilinc.request.exception;

public class NotFoundRequestException extends RuntimeException{
    public NotFoundRequestException(String reference){
        super("the request: " + reference + "not found");
    }
}
