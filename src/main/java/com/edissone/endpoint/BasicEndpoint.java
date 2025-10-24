package com.edissone.endpoint;

import com.edissone.channels.Channel;
import com.edissone.channels.ChannelContext;
import com.edissone.config.ObjectMapperSupplier;
import com.edissone.encoders.MessageEncoder;
import com.edissone.model.Message;
import com.edissone.model.Subscription;
import com.edissone.model.SubscriptionRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@ServerEndpoint(value = "/basic", encoders = {MessageEncoder.class})
public class BasicEndpoint implements WebsocketEndpoint, AutoCloseable {

    private static final ObjectMapper mapper = ObjectMapperSupplier.get();
    private static final ChannelContext channelContext = ChannelContext.get();
    private final Map<String, Channel> channels;

    public BasicEndpoint() {
        this.channels = channelContext.getChannels(this.getClass());
    }

    @Override
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        log.info("session with id={} opened", session.getId());
        try {
            session.getBasicRemote().sendObject(Message.ok());
        } catch (IOException | EncodeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @OnMessage
    @SuppressWarnings("unchecked")
    public void onMessage(String msg, Session session) {
        System.out.println("Received message: " + msg);
        log.debug("received message from session={}, message: {}", session.getId(), msg);

        final var message = mapMessage(msg, session);
        if (Objects.isNull(message)) {
            return;
        }

        switch (message.getType()) {
            case SUBSCRIBE -> subscribe(session, message);
            case UNSUBSCRIBE -> unsubscribe(session, message);
            default -> {
            }
        }

    }


    private void subscribe(Session session, Message<?> message) {
        final var request = mapper.convertValue(message.getParams(), SubscriptionRequest.class);
        Optional.ofNullable(channels.get(request.getChannel()))
                .ifPresentOrElse(
                        channel -> channel.subscribe(session, request),
                        () -> {
                            log.warn("channel with name={} not found for {}/{}", request.getChannel(), request.getId(), session.getId());
                            Subscription.push(session, Message.error(request.getId(), "channel not found: " + request.getChannel()));
                        }
                );
    }


    @SuppressWarnings("unchecked")
    private void unsubscribe(Session session, Message<?> message) {
        final var request = mapper.convertValue(message.getParams(), SubscriptionRequest.class);
        Optional.ofNullable(channels.get(request.getChannel()))
                .ifPresentOrElse(channel -> {
                    channel.unsubscribe(session, request.getId());
                }, () -> {
                    log.warn("channel with name={} not found for {}", request.getChannel(), session.getId());
                    Subscription.push(session, Message.error("channel not found: "));
                });
    }

    private static Message<?> mapMessage(String msg, Session session) {
        try {
            return mapper.readValue(msg, new TypeReference<Message<?>>() {
            });
        } catch (JsonProcessingException e) {
            log.warn("received invalid message from session={}, message: {}", session.getId(), msg);
            Subscription.push(session, Message.error("invalid message format"));
        }
        return null;
    }

    @Override
    @OnError
    public void onError(Session session, Throwable throwable) {
        log.warn("session with id={} encountered an error: {}", session.getId(), throwable.getLocalizedMessage());
    }

    @Override
    @OnClose
    public void onClose(Session session, CloseReason reason) {
        log.info("session with id={} closed, reason={}/{}", session.getId(), reason.getCloseCode(), reason.getReasonPhrase());
    }

    @Override
    public void close() throws Exception {
        channels.forEach((__, channel) -> {
            channel.unsubscribeAll();
        });
    }
}
