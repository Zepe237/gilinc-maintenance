package com.feusap.gilinc.request.schedule;

import com.feusap.gilinc.request.service.RequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@RequiredArgsConstructor
@Slf4j
@Component
public class RequestAutoClosedScheduler {
    private final RequestService requestService ;

    @Value("${app.request.auto-close-delay}")
    private Duration timeToExpire;
    @Value("${app.request.auto-close-check-interval}")
    @Scheduled(fixedDelayString = "${app.request.auto-close-delay}")
    public void autoClosedCompletedRequest(){
        long count = requestService.autoCloseRequest(Instant.now().minus(timeToExpire)).stream().count();
        if(count>0){
            log.info("{} completed request closed", count);
        }

    }
}
