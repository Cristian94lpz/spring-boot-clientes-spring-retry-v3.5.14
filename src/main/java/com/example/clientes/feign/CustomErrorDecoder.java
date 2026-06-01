package com.example.clientes.feign;

import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Slf4j
public class CustomErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        FeignException exception = FeignException.errorStatus(methodKey,response);
        /*
            Al lanzarse una RetryableException o IOException Feign reintenta la solicitud
            solo si el bean Retryer no es Retryer.EMPTY (no reintenta solicitud)
         */
        if (response.status() >= 400) {
            log.info("return RetryableException");
            return new RetryableException(
                    response.status(),
                    response.reason(),
                    response.request().httpMethod(),
                    exception,
                    Date.from(Instant.now().plus(15, ChronoUnit.MILLIS)),
                    response.request());
        }
        return exception;
        /*
        switch (response.status()){
            case 400:
                return new RuntimeException("Bad request");
            case 404:
                return new RuntimeException("Not found");
            default:
                return new Exception("Error");
        }
         */
    }
}
