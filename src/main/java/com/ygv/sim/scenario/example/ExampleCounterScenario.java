package com.ygv.sim.scenario.example;


import com.ygv.sim.core.ScenarioAdapter;
import com.ygv.sim.core.ScenarioRegistry;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Component
public class ExampleCounterScenario extends ScenarioAdapter {
    private long counter = 0L;
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> future = null;


    public ExampleCounterScenario(ScenarioRegistry registry) {
        super(registry);
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }

    @Override
    public synchronized void play() {
        future = executor.scheduleAtFixedRate(this::task, 0, 1, TimeUnit.SECONDS);
    }

    @Override
    public synchronized void pause() {
        future.cancel(false);
    }

    @Override
    public synchronized void resume() {
        future = executor.scheduleAtFixedRate(this::task, 0, 1, TimeUnit.SECONDS);
    }

    @Override
    public synchronized void stop() {
        future.cancel(false);
        counter = 0;
    }

    private void task() {
        System.out.println(++counter);
    }
}
