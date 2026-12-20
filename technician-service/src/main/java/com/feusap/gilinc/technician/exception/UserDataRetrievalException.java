package com.feusap.gilinc.technician.exception;

public class UserDataRetrievalException extends RuntimeException{
    public UserDataRetrievalException(Exception e){
        super("Could not retrieve user data", e);
    }
}
