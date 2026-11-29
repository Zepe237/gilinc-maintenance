package com.feusap.gilinc.request.exception;

import java.util.UUID;

public class MethodArgumentNotValidException extends RuntimeException{
    public MethodArgumentNotValidException(UUID id){
        super("la request " + "n'est pas accepté car la description est absente");
    }
}
