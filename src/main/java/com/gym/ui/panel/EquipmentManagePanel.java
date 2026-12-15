package com.gym.ui.panel;

import com.gym.entity.Equipment;
import com.gym.service.EquipmentService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.RoundedPanel;
import com.gym.ui.dialog.EquipmentDialog;
import com.gym.util.CsvUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员器材管理面板。
 */
public class EquipmentManagePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final EquipmentService equipmentService = new EquipmentService();
    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Equipment> equipments = new ArrayList<Equipment>();

    public EquipmentManagePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        RoundedPanel toolbar = UiTheme.card();
        toolbar.setLayout(new BorderLayout(10, 0));
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchField.setFont(UiTheme.TEXT_FONT);
        searchField.setPreferredSize(new java.awt.Dimension(260, 38));
        UiTheme.placeholder(searchField, "搜索器材名称、类型或状态");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.addActionListener(e -> loadEquipments(searchField.getText()));
        searchPanel.add(searchField);
        JButton searchButton = UiTheme.normalButton("搜索");
        searchButton.addActionListener(e -> loadEquipments(searchField.getText()));
        searchPanel.add(searchButton);
        toolbar.add(searchPanel, BorderLayout.WEST);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        JButton addButton = UiTheme.primaryButton("新增器材");
        addButton.addActionListener(e -> addEquipment());
        JButton editButton = UiTheme.normalButton("修改器材");
        editButton.addActionListener(e -> editEquipment());
        JButton deleteButton = UiTheme.normalButton("删除器材");
        deleteButton.addActionListener(e -> deleteEquipment());
        JButton exportButton = UiTheme.normalButton("导出 CSV");
        exportButton.addActionListener(e -> exportCsv());
        JButton refreshButton = UiTheme.normalButton("刷新");
        refreshButton.addActionListener(e -> refresh());
        buttonBar.add(addButton);
        buttonBar.add(editButton);
        buttonBar.add(deleteButton);
        buttonBar.add(exportButton);
        buttonBar.add(refreshButton);
        toolbar.add(buttonBar, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"器材ID", "器材名称", "类型", "购买日期", "状态"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiTheme.styleTable(table);
        UiTheme.columnWidths(table, 70, 190, 160, 150, 110);
        table.getColumnModel().getColumn(4).setCellRenderer(UiTheme.statusRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        RoundedPanel tableCard = UiTheme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(6, 6, 6, 6));
        tableCard.add(scrollPane, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        loadEquipments("");
    }

    public void refresh() {
        loadEquipments(searchField.getText());
    }

    private void exportCsv() {
        CsvUtil.exportTable(this, table, "equipment");
    }

    private void loadEquipments(String keyword) {
        try {
            equipments = equipmentService.list(keyword == null ? "" : keyword.trim());
            tableModel.setRowCount(0);
            for (Equipment equipment : equipments) {
                tableModel.addRow(new Object[]{
                        equipment.getId(),
                        equipment.getName(),
                        equipment.getType(),
                        equipment.getPurchaseDate(),
                        equipment.getStatus()
                });
            }
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private Equipment selectedEquipment() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Dialogs.info(this, "请先在表格中选择一件器材");
            return null;
        }
        return equipments.get(table.convertRowIndexToModel(viewRow));
    }

    private void addEquipment() {
        EquipmentDialog dialog = new EquipmentDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            equipmentService.create(dialog.getEquipment());
            Dialogs.info(this, "器材新增成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void editEquipment() {
        Equipment equipment = selectedEquipment();
        if (equipment == null) {
            return;
        }
        EquipmentDialog dialog = new EquipmentDialog(
                SwingUtilities.getWindowAncestor(this), equipment);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            equipmentService.update(dialog.getEquipment());
            Dialogs.info(this, "器材修改成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void deleteEquipment() {
        Equipment equipment = selectedEquipment();
        if (equipment == null) {
            return;
        }
        if (!Dialogs.confirm(this, "确定删除器材《" + equipment.getName() + "》吗？")) {
            return;
        }
        try {
            equipmentService.delete(equipment.getId());
            Dialogs.info(this, "器材已删除");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
