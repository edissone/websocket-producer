package com.edissone.model;

import com.edissone.channels.*;
import com.edissone.model.enums.MessageType;
import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.*;

import java.util.Map;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@Builder(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor
public class Message<T> {
    private MessageType type;
    private String channel;
    private Long timestamp;
    private Long sequenceId;
    private Object result;
    private T data;
    private Object params;

    public static Message<?> error(Long id, String reason) {
        return Message.builder()
                .type(MessageType.ERROR)
                .timestamp(System.currentTimeMillis())
                .result(Error.create(id, reason))
                .build();
    }

    public static Message<?> error(String reason) {
        return Message.builder()
                .type(MessageType.ERROR)
                .timestamp(System.currentTimeMillis())
                .result(Error.create(null, reason))
                .build();
    }

    public static Message<?> ack(Long id, MessageType type, String channel) {
        return Message.builder()
                .type(type)
                .timestamp(System.currentTimeMillis())
                .result(Ack.create(id, type, channel, true))
                .build();
    }

    public static Message<?> ok() {
        return Message.builder()
                .type(MessageType.SYSTEM)
                .timestamp(System.currentTimeMillis())
                .result(Map.of("status", "ok"))
                .build();
    }

    public static <T> Message<T> of(MessageType type, Long timestamp, T data, Channel channel) {
        return Message.<T>builder()
                .type(type)
                .channel(channel.getName())
                .timestamp(timestamp)
                .sequenceId(channel.nextSequenceId())
                .data(data)
                .build();
    }

}
