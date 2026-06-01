package com.example.clientes.feign.fallback;

import com.example.clientes.feign.FeignClientPostalCode;
import com.example.clientes.pojo.PostalCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class FeignCustomPostalCodeFallback implements FeignClientPostalCode {

    @Override
    public List<PostalCode> getPostalCodeJ0X2G0(String postalCode) {
        log.info("CircuitBreaker usado");
        PostalCode defaultPostalCode = new PostalCode();
        defaultPostalCode.setTimezone(null);
        defaultPostalCode.setPostalCode(null);
        defaultPostalCode.setAreaCode(null);
        defaultPostalCode.setLon(null);
        defaultPostalCode.setLat(null);
        defaultPostalCode.setProvince(null);
        defaultPostalCode.setCity(null);
        return List.of(defaultPostalCode);
    }
}
