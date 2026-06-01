package com.example.clientes.resttemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ClienteRestTemplateBuilder {

    /*
        Cuando creamos un RestTemplate inyectando RestTemplateBuilder y generandolo con build() el
        RestTemplate creado solo tiene ambito en la clase

     */

    private RestTemplate restTemplate;

    public ClienteRestTemplateBuilder(RestTemplateBuilder restTemplateBuilder, ObjectMapper objectMapper){
/*
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(objectMapper);
        this.restTemplate = restTemplateBuilder.additionalMessageConverters(converter)
                .build();*/
    }
}
