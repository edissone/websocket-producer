package com.edissone.endpoint;

import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.Session;

public interface WebsocketEndpoint {

    void onOpen(Session session, EndpointConfig config);

    void onMessage(String message, Session session);

    void onError(Session session, Throwable throwable);

    void onClose(Session session, CloseReason reason);

}
