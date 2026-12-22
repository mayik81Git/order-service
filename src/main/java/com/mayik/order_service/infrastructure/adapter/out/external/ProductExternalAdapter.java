package com.mayik.order_service.infrastructure.adapter.out.external;

import com.mayik.order_service.application.port.out.ProductValidatorPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductExternalAdapter implements ProductValidatorPort {

    private final ProductFeignClient productFeignClient;

    @Override
    public boolean isStockAvailable(Long productId, Integer quantity) {
        try {
            log.info("Validando stock síncronamente vía Feign para el producto: {}", productId);
            return productFeignClient.checkStock(productId, quantity);
        } catch (Exception e) {
            log.error("Error al conectar con el servicio de productos: {}", e.getMessage());
            // En una tienda profesional, si el servicio falla, denegamos por seguridad
            return false;
        }
    }
}