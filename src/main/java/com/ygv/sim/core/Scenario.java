package com.ygv.sim.core;

public interface Scenario {

    String getIdentifier();

    void play();

    void pause();

    void resume();

    void stop();

}

