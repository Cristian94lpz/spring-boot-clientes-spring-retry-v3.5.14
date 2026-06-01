package com.example.clientes.feign;

import feign.Logger;
import feign.RequestInterceptor;
import feign.ResponseInterceptor;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

@Slf4j
public class FeignCustomConfiguration {

    /*
        NONE: no se registra informacion, es la opcion predeterminada
        BASIC: registra solo el metodo de solicitud, la URL y el estado de la respuesta
        HEADERS: registran la informacion basica junto con las cabeceras de solicitud y respuesta
        FULL: registra el cuerpo, los encabezados y los metadatos tanto de la solicitud como de
        la respuesta
     */
    @Bean
    public Logger.Level feignLoggerLevel(){
        return Logger.Level.FULL;
    }

    /*
        Si ha creado varias clases que implementan RequestInterceptor puede registrarlos:
        @Bean
        public RequestInterceptor compositeInterceptor() {
            return new CompositeRequestInterceptor(
                new AuthTokenInterceptor(),
                new TrackingIdInterceptor(),
                new LibraryProvidedInterceptor()
            );

     */
    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            log.info("Request interceptor add x-api-key");
            requestTemplate.header("x-api-key","zpsyaNJj4eZJa0IOlimGKQ==m2FKzSnqcZqIJhoP" );
        };
    }

    @Bean
    public ResponseInterceptor responseInterceptor(){
        return new FeigResponseInterceptor();
    }


    @Bean
    public ErrorDecoder errorDecoder(){
        return new CustomErrorDecoder();
    }

    /*
        Para funciones mas avanzadas como disyuntores o reintentos sin bloqueo,
        utilizar Resilience4j en lugar de Retryer de Feign
     */
    @Bean
    public Retryer customRetryer(){
        /*
            period en milisegundos
            maxPeriod en milisegundos
            maxAttempts en int
         */
        return new CustomRetryer(500, TimeUnit.SECONDS.toMillis(2),5);
    }

}
