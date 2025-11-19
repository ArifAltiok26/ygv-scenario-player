package com.ygv.sim.core;

import java.util.List;

public interface ScenarioDiscovery extends ScenarioDiscoverySubject {
    List<String> getAllScenarioIdentifier();

    Scenario getScenarioByIdentifier(String identifier);

}


