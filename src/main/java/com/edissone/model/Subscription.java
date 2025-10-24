package com.edissone.model;

import com.fasterxml.jackson.annotation.*;
import jakarta.websocket.Session;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Subscription(Long id, Session session, int tickInterval) {

    public static Subscription create(Long id, Session session, int tickInterval) {
        return new Subscription(id, session, tickInterval);
    }

    public Future<Void> push(Message<?> message) {
        return push(session, message);
    }

    public static Future<Void> push(Session session, Message<?> message) {
        return alive(session) ? session.getAsyncRemote().sendObject(message) :
                CompletableFuture.failedFuture(new IllegalStateException("session is not alive"));
    }

    public boolean alive() {
        return alive(session);
    }

    public static boolean alive(Session session) {
        return session.isOpen();
    }

}
