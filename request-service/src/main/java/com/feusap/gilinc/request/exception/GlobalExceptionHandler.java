package com.feusap.gilinc.request.exception;

import ch.qos.logback.core.net.SocketConnector;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleEmptyDescription(MethodArgumentNotValidException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(400),"The request must contain a description");
    }
    @ExceptionHandler(NotFoundRequestException.class)
    public ProblemDetail handleNotFoundRequest(NotFoundRequestException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(404),"The request must is not found");
    }
    @ExceptionHandler(BadStatustRequestException.class)
    public ProblemDetail handleBadRequestStatus(BadStatustRequestException ex){
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"The must be in good status");
    }
}
