package com.ygv.sim.core;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

public abstract class ScenarioAdapter implements Scenario {
    private final ScenarioRegistry registry;

    public ScenarioAdapter(ScenarioRegistry registry) {
        this.registry = registry;
    }

    @PostConstruct
    public final void init() {
        registry.add(this);
    }

    @PreDestroy
    public void destroy() {
        registry.remove(this);
    }

    @Override
    public String getIdentifier() {
        return getClass().getSimpleName();
    }

    @Override
    public void play() {

    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void stop() {

    }
}

