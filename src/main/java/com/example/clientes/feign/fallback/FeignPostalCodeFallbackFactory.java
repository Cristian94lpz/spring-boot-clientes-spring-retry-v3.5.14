package com.example.clientes.feign.fallback;

import com.example.clientes.feign.FeignClientPostalCode;
import com.example.clientes.pojo.PostalCode;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FeignPostalCodeFallbackFactory implements FallbackFactory<FeignClientPostalCode> {
    @Override
    public FeignClientPostalCode create(Throwable cause) {
        return new FeignClientPostalCode() {
            @Override
            public List<PostalCode> getPostalCodeJ0X2G0(String postalCode) {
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
        };
    }
}
