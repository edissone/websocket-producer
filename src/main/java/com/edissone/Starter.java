package com.edissone;

import com.edissone.channels.Channel;
import com.edissone.channels.ChannelContext;
import com.edissone.endpoint.BasicEndpoint;
import jakarta.websocket.DeploymentException;
import org.glassfish.tyrus.server.Server;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class Starter {
    public static void main(String[] args) throws DeploymentException, InterruptedException {
        final var server = new Server(
                "localhost",
                8081,
                "/ws",
                Map.of(),
                BasicEndpoint.class);

        final var channelContext = ChannelContext.get();
        final var kevinUpdateChannel = Channel.create("kevin_updates");
        channelContext.withChannel(BasicEndpoint.class, kevinUpdateChannel);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        while (true) {
            TimeUnit.MILLISECONDS.sleep(100);
            kevinUpdateChannel.broadcast("Hello, Kevin! Current time: " + LocalDateTime.now());
        }
    }
}
