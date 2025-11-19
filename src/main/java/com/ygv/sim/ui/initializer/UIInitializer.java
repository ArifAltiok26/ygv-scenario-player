package com.ygv.sim.ui.initializer;

import com.ygv.sim.ui.view.ScenarioView;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.swing.*;

@Component
public class UIInitializer implements CommandLineRunner {
    private final ScenarioView view;

    public UIInitializer(ScenarioView view) {
        this.view = view;
    }

    @Override
    public void run(String... args) throws Exception {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            frame.setTitle("YGV Scenario Player");
            frame.setSize(800, 600);
            frame.add(view);
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
