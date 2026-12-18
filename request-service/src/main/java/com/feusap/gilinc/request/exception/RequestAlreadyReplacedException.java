package com.feusap.gilinc.request.exception;

import com.feusap.gilinc.request.domain.RequestStatus;

public class RequestAlreadyReplacedException extends RuntimeException{
    public RequestAlreadyReplacedException(String reference, RequestStatus status){
        super("Request " + reference + " cannot be reopened: its status is " + status
                + ", expected " + RequestStatus.COMPLETED );
    }
}
