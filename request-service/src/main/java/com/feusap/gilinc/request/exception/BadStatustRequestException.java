package com.feusap.gilinc.request.exception;

import com.feusap.gilinc.request.domain.RequestStatus;

public class BadStatustRequestException extends RuntimeException{
    public BadStatustRequestException(String reference, RequestStatus status){
        super("Request " + reference + " cannot be reopened: its status is " + status
                + ", expected " + RequestStatus.COMPLETED + " or " + RequestStatus.CLOSED);
    }
}
