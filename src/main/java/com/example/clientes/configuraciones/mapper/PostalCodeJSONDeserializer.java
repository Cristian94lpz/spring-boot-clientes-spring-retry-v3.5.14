package com.example.clientes.configuraciones.mapper;

import com.example.clientes.pojo.PostalCode;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;


import java.io.IOException;

public class PostalCodeJSONDeserializer extends JsonDeserializer<PostalCode> {


    @Override
    public PostalCode deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException {
        return null;
    }
}
