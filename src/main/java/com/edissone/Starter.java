package com.edissone;

import com.edissone.channels.Channel;
import com.edissone.channels.ChannelContext;
import com.edissone.endpoint.BasicEndpoint;
import com.edissone.model.Message;
import com.edissone.model.enums.MessageType;
import jakarta.websocket.DeploymentException;
import org.glassfish.tyrus.server.Server;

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

        kevinUpdateChannel.getLastMessage().set(Message.of
                (MessageType.MESSAGE,System.currentTimeMillis(),"HELLO, it's Kevin", kevinUpdateChannel));

        while (true) {

        }

    }
}
