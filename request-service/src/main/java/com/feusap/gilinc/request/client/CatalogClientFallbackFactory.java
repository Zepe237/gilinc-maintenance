package com.feusap.gilinc.request.client;

import com.feusap.gilinc.request.client.dto.CatalogResponse;
import org.springframework.cloud.openfeign.FallbackFactory;

public class CatalogClientFallbackFactory implements FallbackFactory<CatalogClient> {
    private final String SERVICE = "catalog-service";

    @Override
    public CatalogClient create(Throwable cause) {
        return new CatalogClient() {
            @Override
            public CatalogResponse getCatalogById(Long catalogId) {
                throw FeignFallback.translate(SERVICE, cause);
            }

        };
    }
}