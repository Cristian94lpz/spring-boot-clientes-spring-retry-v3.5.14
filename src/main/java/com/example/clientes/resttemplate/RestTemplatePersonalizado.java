package com.example.clientes.resttemplate;

import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.web.client.RestTemplate;

/*
    Esta clase sirve para compartir una configuracion comun a todas las instancias de RestTemplate
    de la aplicacion
 */

public class RestTemplatePersonalizado implements RestTemplateCustomizer {
    @Override
    public void customize(RestTemplate restTemplate) {

    }
}
