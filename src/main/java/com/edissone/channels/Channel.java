package com.edissone.channels;

import com.edissone.model.Message;
import com.edissone.model.Subscription;
import com.edissone.model.SubscriptionRequest;
import com.edissone.model.enums.MessageType;
import jakarta.websocket.Session;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

@Slf4j
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class Channel {
    @Getter
    private final String name;
    private final AtomicLong sequence = new AtomicLong(0);
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
    private final Map<String, Map<Long, Subscription>> subscribers = new ConcurrentHashMap<>();
    private final Map<String, Map<Long, ScheduledFuture<?>>> tasks = new ConcurrentHashMap<>();
    @Getter
    private final AtomicReference<Message<?>> lastMessage = new AtomicReference<>();

    public static Channel create(String name) {
        return new Channel(name);
    }

    public Long nextSequenceId() {
        return sequence.getAndIncrement();
    }

    public Subscription subscribe(Session session, SubscriptionRequest request) {
        final var interval =  Math.max(50, request.getTickInterval());
        final var subscriber = Subscription.create(request.getId(), session, request.getTickInterval());

        subscribers.computeIfAbsent(session.getId(), __ -> new ConcurrentHashMap<>()).put(subscriber.id(), subscriber);
            final var future = scheduler.scheduleAtFixedRate(() -> {
                try {
                    if (!subscriber.alive()) {
                        cancelTask(session, subscriber.id());
                        removeSubscription(session, subscriber.id());
                        return;
                    }
                    var msg = lastMessage.get();
                    if (msg != null) subscriber.push(msg);

                }catch (Exception e) {
                    log.warn("tick error for session={}",session.getId(),e);
                }

            }, 0, interval, TimeUnit.MILLISECONDS);


            tasks.computeIfAbsent(session.getId(), __ -> new ConcurrentHashMap<>())
                    .put(subscriber.id(), future);


        subscriber.push(Message.ack(subscriber.id(), MessageType.SUBSCRIBE, name));
        return subscriber;
    }

    public void unsubscribe(Session session, Long id) {
        cancelTask(session, id);

        final var sub = Optional.ofNullable(session.getId())
                .map(subscribers::get)
                .map(map -> {
                    log.info("unsubscribed: session={}, id={}; from channel={}", session.getId(), id, name);
                    return map.remove(id);
                });

        if (Subscription.alive(session)) {
            sub.ifPresentOrElse(subscriber ->
                            subscriber.push(Message.ack(subscriber.id(), MessageType.UNSUBSCRIBE, name)),
                    () -> {
                        log.warn("no subscription found for session={}, id={}", session.getId(), id);
                        Subscription.push(session, Message.error(id, "no subscription found with id" + id));
                    }
            );
        }
        removeSubscription(session, id);
    }

    @SneakyThrows
    public void unsubscribeAll() {
        log.info("unsubscribing all sessions from channel {}", name);
        tasks.values().forEach(m-> m.values().forEach(f->f.cancel(true)));
        tasks.clear();

        subscribers()
                .map(Subscription::session)
                .distinct()
                .forEach(s -> {
                    try {
                        s.close();
                    } catch (Exception e) {
                      log.warn("unsubscribed dead session {} from channel {}", s, name);
                    }
                });
        subscribers.clear();
    }

    public void broadcast() {
        final var msg = lastMessage.get();
        subscribers().forEach(sub -> sub.push(msg));
    }

//    private void utilizeDead() {
//        subscribers()
//                .filter(sub -> !sub.alive())
//                .map(sub -> sub.session().getId())
//                .distinct()
//                .forEach(subscribers::remove);
//    }
    private void cancelTask(Session session, Long subscriptionId) {
        Optional.ofNullable(tasks.get(session.getId()))
                .map(m->m.remove(subscriptionId))
                .ifPresent(f->f.cancel(true));
        if (MapUtils.isEmpty(tasks.get(session.getId()))) {
            tasks.remove(session.getId());
        }
    }
    private void removeSubscription(Session session, Long subscriptionId) {
        Optional.ofNullable(subscribers.get(session.getId()))
                .ifPresent(m->m.remove(subscriptionId));
        if (MapUtils.isEmpty(subscribers.get(session.getId()))){
            subscribers.remove(session.getId());
        }


    }
    private Stream<Subscription> subscribers() {
        return subscribers.values().stream()
                .flatMap(map -> map.values().stream());
    }

}
