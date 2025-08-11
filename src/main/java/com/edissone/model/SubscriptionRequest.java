package com.edissone.model;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public class SubscriptionRequest {
    @Getter
    private Long id;
    @Getter
    private String channel;

    @JsonCreator
    public SubscriptionRequest(JsonNode jsonNode) {
        this.id = jsonNode.get("id").asLong();
        this.channel = jsonNode.get("channel").asText();
    }
}
