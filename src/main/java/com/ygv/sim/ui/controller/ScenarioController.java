package com.ygv.sim.ui.controller;


import com.ygv.sim.core.Scenario;
import com.ygv.sim.core.ScenarioDiscovery;
import com.ygv.sim.core.ScenarioDiscoveryListener;
import com.ygv.sim.ui.view.ScenarioView;
import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

@Component
public class ScenarioController implements ScenarioDiscoveryListener {
    private final ScenarioView view;
    private final ScenarioDiscovery scenarioDiscovery;
    private final DefaultComboBoxModel<String> scenarioComboBoxModel = new DefaultComboBoxModel<>();
    private final ScenarioTableModel scenarioTableModel = new ScenarioTableModel();

    public ScenarioController(ScenarioView view, ScenarioDiscovery scenarioDiscovery) {
        this.view = view;
        this.scenarioDiscovery = scenarioDiscovery;
    }

    @PostConstruct
    public void init() {

        scenarioDiscovery.getAllScenarioIdentifier().forEach(scenarioComboBoxModel::addElement);
        scenarioDiscovery.subscribe(this);

        view.getCmbScenarios().setModel(scenarioComboBoxModel);
        view.getTblScenarios().setModel(scenarioTableModel);

        view.getBtnAdd().addActionListener(this::onAddClicked);
        view.getBtnRemove().addActionListener(this::onRemoveClicked);
        view.getBtnPlay().addActionListener(this::onPlayClicked);
        view.getBtnPause().addActionListener(this::onPauseClicked);
        view.getBtnResume().addActionListener(this::onResumeClicked);
        view.getBtnStop().addActionListener(this::onStopClicked);
    }

    private void onAddClicked(ActionEvent e) {
        String identifier = (String) view.getCmbScenarios().getSelectedItem();
        if (identifier == null || scenarioTableModel.containsIdentifier(identifier)) {
            return;
        }
        scenarioComboBoxModel.removeElement(identifier);
        scenarioTableModel.addRow(new Row(false, identifier, Status.STOPPED));
    }

    private void onRemoveClicked(ActionEvent e) {
        List<Row> selectedRows = scenarioTableModel.getCheckedRows();
        stopScenarios(selectedRows);
        scenarioTableModel.removeRows(selectedRows);
        scenarioComboBoxModel.addAll(selectedRows.stream().map(Row::getIdentifier).toList());
    }

    private void onPlayClicked(ActionEvent e) {
        List<Row> selectedRows = scenarioTableModel.getCheckedRows();
        playScenarios(selectedRows);
    }


    private void onPauseClicked(ActionEvent event) {
        List<Row> selectedRows = scenarioTableModel.getCheckedRows();
        pauseScenarios(selectedRows);
    }

    private void onResumeClicked(ActionEvent e) {
        List<Row> selectedRows = scenarioTableModel.getCheckedRows();
        resumeScenarios(selectedRows);
    }

    private void onStopClicked(ActionEvent e) {
        List<Row> selectedRows = scenarioTableModel.getCheckedRows();
        stopScenarios(selectedRows);
    }

    private void playScenarios(List<Row> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Row> filteredRows = rows.stream().filter(r -> !Status.PLAYING.equals(r.status)).toList();
        if (filteredRows.isEmpty()) {
            return;
        }
        for (Row row : filteredRows) {
            Scenario scenario = scenarioDiscovery.getScenarioByIdentifier(row.getIdentifier());
            scenario.play();
            updateRowStatus(row, Status.PLAYING);
        }
    }

    private void pauseScenarios(List<Row> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Row> filteredRows = rows.stream().filter(r -> Status.PLAYING.equals(r.status)).toList();
        if (filteredRows.isEmpty()) {
            return;
        }
        for (Row row : filteredRows) {
            Scenario scenario = scenarioDiscovery.getScenarioByIdentifier(row.getIdentifier());
            scenario.pause();
            updateRowStatus(row, Status.PAUSED);
        }
    }

    private void resumeScenarios(List<Row> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Row> filteredRows = rows.stream().filter(r -> Status.PAUSED.equals(r.status)).toList();
        if (filteredRows.isEmpty()) {
            return;
        }
        for (Row row : filteredRows) {
            Scenario scenario = scenarioDiscovery.getScenarioByIdentifier(row.getIdentifier());
            scenario.resume();
            updateRowStatus(row, Status.PLAYING);
        }
    }

    private void stopScenarios(List<Row> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Row> filteredRows = rows.stream().filter(r -> !Status.STOPPED.equals(r.status)).toList();
        if (filteredRows.isEmpty()) {
            return;
        }
        for (Row row : rows) {
            Scenario scenario = scenarioDiscovery.getScenarioByIdentifier(row.getIdentifier());
            scenario.stop();
            updateRowStatus(row, Status.STOPPED);
        }
    }

    @Override
    public void onAdded(String identifier) {
        scenarioComboBoxModel.addElement(identifier);
    }

    @Override
    public void onRemoved(String identifier) {
        scenarioComboBoxModel.removeElement(identifier);
    }

    private enum Status {
        PLAYING, PAUSED, STOPPED,
    }

    @Data
    @AllArgsConstructor
    private static class Row {
        private Boolean selected;
        private String identifier;
        private Status status;
    }

    private void updateRowStatus(Row row, Status status) {
        if (row != null && !status.equals(row.status)) {
            row.setStatus(status);
            int index = scenarioTableModel.getRows().indexOf(row);
            scenarioTableModel.fireTableCellUpdated(index, 2);
        }
    }

    @Getter
    private static class ScenarioTableModel extends AbstractTableModel {

        private static final String[] columnNames = {"#", "Identifier", "Status"};
        private static final Class<?>[] columnClasses = {Boolean.class, String.class, String.class};

        private final List<Row> rows = new ArrayList<>();


        public void addRow(Row row) {
            addRows(List.of(row));
        }

        public void addRows(List<Row> rows) {
            if (rows == null || rows.isEmpty()) return;
            int index = this.rows.size();
            this.rows.addAll(rows);
            fireTableRowsInserted(index, index + rows.size());
        }

        public boolean containsIdentifier(String identifier) {
            return rows.stream().anyMatch(r -> r.getIdentifier().equals(identifier));
        }

        public List<Row> getCheckedRows() {
            List<Row> selectedRows = rows.stream().filter(Row::getSelected).toList();
            return new ArrayList<>(selectedRows);
        }

        public void removeRows(List<Row> rows) {
            if (rows == null || rows.isEmpty()) {
                return;
            }
            if (this.rows.removeIf(rows::contains)) {
                fireTableDataChanged();
            }
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columnNames.length;
        }

        @Override
        public String getColumnName(int column) {
            return columnNames[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return columnClasses[columnIndex];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Row row = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> row.getSelected();
                case 1 -> row.getIdentifier();
                case 2 -> row.getStatus();
                default -> null;
            };
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return columnIndex == 0;
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            if (columnIndex == 0) {
                rows.get(rowIndex).setSelected((Boolean) aValue);
                fireTableCellUpdated(rowIndex, columnIndex);
            }
        }
    }

}

