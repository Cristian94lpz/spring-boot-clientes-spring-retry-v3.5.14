package com.example.clientes.feign;

import com.example.clientes.feign.fallback.FeignCustomPostalCodeFallback;
import com.example.clientes.feign.fallback.FeignPostalCodeFallbackFactory;
import com.example.clientes.pojo.PostalCode;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
/*
    Usar Retryer con CircuitBreaker de Resilience4j puede generar conflictos
    es recomendable usar Resilience4j anotaciones en lugar de fallback de feign y
    Retryer o usar Spring Retry
 */
@FeignClient(value = "postal-code",
        url = "${feign.postalCode.url}",
        configuration = FeignCustomConfiguration.class
        //fallback = FeignCustomPostalCodeFallback.class
)
public interface FeignClientPostalCode {


    // postalcode?postal_code=J0X2G0
    @GetMapping("/v1/postalcode")
    public List<PostalCode> getPostalCodeJ0X2G0(@RequestParam(name = "postal_code",defaultValue = "J0X2G0") String postalCode);
}
