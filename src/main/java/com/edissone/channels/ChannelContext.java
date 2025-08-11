package com.edissone.channels;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChannelContext {
    private static final ChannelContext INSTANCE = new ChannelContext();
    private final Map<Class<?>, Map<String, Channel>> channels = new ConcurrentHashMap<>();

    private ChannelContext() {
    }

    public ChannelContext withChannel(Class<?> type, Channel channel) {
        channels.computeIfAbsent(type, k -> new ConcurrentHashMap<>())
                .put(channel.getName(), channel);
        return this;
    }

    public Map<String, Channel> getChannels(Class<?> type) {
        return Map.copyOf(channels.getOrDefault(type, Map.of()));
    }

    public static ChannelContext get() {
        return INSTANCE;
    }
}
