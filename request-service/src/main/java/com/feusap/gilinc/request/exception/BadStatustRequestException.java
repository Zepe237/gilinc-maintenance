package com.feusap.gilinc.request.exception;

import com.feusap.gilinc.request.domain.RequestStatus;

public class BadStatustRequestException extends RuntimeException{
    public BadStatustRequestException(String reference, RequestStatus status){
        super("La requète "+ reference+ " doit etre au status" + RequestStatus.COMPLETED + "ou " + RequestStatus.CLOSED + "\n cette requète est au status" + status);
    }
}
