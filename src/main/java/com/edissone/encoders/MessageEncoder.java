package com.edissone.encoders;

import com.edissone.config.ObjectMapperSupplier;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;

public class MessageEncoder implements Encoder.Text<Object> {

    private final ObjectMapper mapper = ObjectMapperSupplier.get();

    @Override
    public String encode(Object object) throws EncodeException {
        try {
            return mapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new EncodeException(object, "Error encoding object to JSON", e);
        }
    }
}
