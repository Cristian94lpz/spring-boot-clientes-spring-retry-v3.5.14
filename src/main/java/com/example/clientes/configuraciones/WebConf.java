package com.example.clientes.configuraciones;

import com.example.clientes.configuraciones.mapper.PostalCodeJSONDeserializer;
import com.example.clientes.configuraciones.mapper.PostalCodeJSONSerializer;
import com.example.clientes.pojo.PostalCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConf implements WebMvcConfigurer {

    @Bean
    public ObjectMapper objectMapper(){
        ObjectMapper mapper = new ObjectMapper();
        //SimpleModule module = new SimpleModule();
        //module.addDeserializer(PostalCode.class,new PostalCodeJSONDeserializer());
        //module.addSerializer(PostalCode.class,new PostalCodeJSONSerializer());
        //mapper.registerModule(module);
        return mapper;
    }
}
