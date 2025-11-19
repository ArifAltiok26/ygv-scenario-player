package com.ygv.sim.core;

public interface ScenarioDiscoveryListener {
    void onAdded(String identifier);

    void onRemoved(String identifier);
}
