package com.example.clientes.configuraciones.mapper;

import com.example.clientes.pojo.PostalCode;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class PostalCodeJSONSerializer extends JsonSerializer<PostalCode> {

    @Override
    public void serialize(PostalCode value, JsonGenerator gen, SerializerProvider serializers) throws IOException {

    }
}
