package com.ygv.sim.ui.view;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Getter
@Component
public class ScenarioView extends JPanel {

    private final JComboBox<String> cmbScenarios = new JComboBox<>();
    private final JTable tblScenarios = new JTable();
    private final JButton btnAdd = new JButton("Add");
    private final JButton btnRemove = new JButton("Remove");
    private final JButton btnPlay = new JButton("Play");
    private final JButton btnPause = new JButton("Pause");
    private final JButton btnResume = new JButton("Resume");
    private final JButton btnStop = new JButton("Stop");


    @PostConstruct
    public void init() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        topPanel.add(cmbScenarios, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        topPanel.add(btnAdd, gbc);
        gbc.gridx = 2;
        gbc.insets.right = 0;
        topPanel.add(btnRemove, gbc);
        add(topPanel, BorderLayout.NORTH);

        add(new JScrollPane(tblScenarios), BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlButtons.add(btnPlay);
        pnlButtons.add(btnPause);
        pnlButtons.add(btnResume);
        pnlButtons.add(btnStop);
        add(pnlButtons, BorderLayout.SOUTH);
    }
}


