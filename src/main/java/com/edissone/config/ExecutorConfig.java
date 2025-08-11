package com.edissone.config;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Slf4j
public class ExecutorConfig {

    public static ScheduledExecutorService scheduler() {
        return Executors.newScheduledThreadPool(10,
                new ThreadFactoryBuilder()
                        .setNameFormat("task-%d")
                        .setPriority(Thread.NORM_PRIORITY)
                        .setUncaughtExceptionHandler((t, e) -> log.error("error while executing in: {}", t.getName(), e))
                        .build()
        );
    }


}
