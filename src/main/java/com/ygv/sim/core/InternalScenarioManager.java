package com.ygv.sim.core;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Service
public class InternalScenarioManager implements ScenarioManager {
    private static final Scenario NULL_SCENARIO = new NullScenario();

    private final Map<String, Scenario> scenarios = new ConcurrentHashMap<>();
    private final Set<ScenarioDiscoveryListener> listeners = new CopyOnWriteArraySet<>();

    @Override
    public synchronized void add(Scenario scenario) {
        String identifier = scenario.getIdentifier();
        if (scenarios.putIfAbsent(identifier, scenario) != null) {
            throw new RuntimeException();
        }
        listeners.forEach(listener -> listener.onAdded(identifier));
    }

    @Override
    public synchronized void remove(Scenario scenario) {
        String identifier = scenario.getIdentifier();
        if (scenarios.remove(identifier, scenario)) {
            listeners.forEach(listener -> listener.onRemoved(identifier));
        }

    }

    @Override
    public List<String> getAllScenarioIdentifier() {
        List<String> identifiers = scenarios.keySet().stream().toList();
        return identifiers.stream().sorted(String::compareTo).toList();
    }

    @Override
    public Scenario getScenarioByIdentifier(String identifier) {
        return scenarios.getOrDefault(identifier, NULL_SCENARIO);
    }

    @Override
    public void subscribe(ScenarioDiscoveryListener listener) {
        listeners.add(listener);
    }

    @Override
    public void unsubscribe(ScenarioDiscoveryListener listener) {
        listeners.remove(listener);
    }


    private static class NullScenario implements Scenario {

        @Override
        public String getIdentifier() {
            return "NullScenario";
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
}

