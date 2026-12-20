package com.feusap.gilinc.technician.exception;

public class TechnicianNotFoundException extends RuntimeException{
    public TechnicianNotFoundException(String email){
        super("Technician with this email:  "+ email + "not found" );
    }
}
