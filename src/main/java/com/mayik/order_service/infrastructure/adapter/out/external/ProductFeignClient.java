package com.mayik.order_service.infrastructure.adapter.out.external;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", url = "${external.services.product-url:http://localhost:8082}")
public interface ProductFeignClient {

    @GetMapping("/api/v1/products/check-stock")
    boolean checkStock(
            @RequestParam("productId") Long productId,
            @RequestParam("quantity") Integer quantity
    );
}
