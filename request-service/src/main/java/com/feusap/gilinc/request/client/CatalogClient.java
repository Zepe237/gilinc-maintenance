package com.feusap.gilinc.request.client;

import com.feusap.gilinc.request.client.dto.CatalogResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
        name = "catalog-service",
        url = "${app.clients.catalog-service.url}",
        fallbackFactory = CatalogClientFallbackFactory.class
)
public interface CatalogClient {
    @GetMapping("/api/catalogs/{id}")
    public CatalogResponse getCatalogById(Long catalogId);
}
