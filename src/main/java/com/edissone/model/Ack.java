package com.edissone.model;


import com.edissone.model.enums.MessageType;
import com.fasterxml.jackson.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@NoArgsConstructor
@AllArgsConstructor(staticName = "create")
public final class Ack {
    private Long subscriberId;
    private MessageType type;
    private String channel;
    private boolean success;
}
