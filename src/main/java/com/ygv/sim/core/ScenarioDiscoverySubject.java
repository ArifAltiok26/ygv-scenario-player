package com.ygv.sim.core;

public interface ScenarioDiscoverySubject {
    void subscribe(ScenarioDiscoveryListener listener);

    void unsubscribe(ScenarioDiscoveryListener listener);
}
