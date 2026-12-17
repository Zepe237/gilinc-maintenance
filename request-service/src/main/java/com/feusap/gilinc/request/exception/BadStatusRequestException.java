package com.feusap.gilinc.request.exception;

import com.feusap.gilinc.request.domain.RequestStatus;

public class BadStatusRequestException extends RuntimeException{
    public BadStatusRequestException(String reference, RequestStatus status){
        super("Request " + reference + " cannot be reopened: its status is " + status
                + ", expected " + RequestStatus.COMPLETED + " or " + RequestStatus.CLOSED);
    }
}
