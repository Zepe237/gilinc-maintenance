package com.feusap.gilinc.request.client;

import com.feusap.gilinc.request.exception.DependencyUnavailableException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FeignFallback extends RuntimeException{
    public FeignFallback(){}
    static RuntimeException translate(String service, Throwable cause){
        if (cause instanceof FeignException.FeignClientException clientError){
            return clientError;
        }
        log.error("{} is unavailable, cause: {}", service, cause.getMessage());
        return new DependencyUnavailableException(service, cause);
    }
}
