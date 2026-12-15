package com.gym.ui.dialog;

import com.gym.entity.Equipment;
import com.gym.service.EquipmentService;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.LocalDate;

/**
 * 新增 / 修改器材对话框。
 */
public class EquipmentDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Equipment equipment;
    private boolean confirmed;

    private final JTextField nameField = new JTextField(20);
    private final JComboBox<String> typeBox = new JComboBox<String>(
            new String[]{"有氧器械", "力量器械", "力量训练器械", "其他"});
    private final JTextField purchaseDateField = new JTextField(20);
    private final JComboBox<String> statusBox = new JComboBox<String>(
            EquipmentService.STATUS_OPTIONS.toArray(new String[0]));

    public EquipmentDialog(Window owner, Equipment equipment) {
        super(owner, equipment == null ? "新增器材" : "修改器材", Dialog.ModalityType.APPLICATION_MODAL);
        this.equipment = equipment == null ? new Equipment() : equipment;

        typeBox.setEditable(true);
        typeBox.setFont(UiTheme.TEXT_FONT);
        statusBox.setFont(UiTheme.TEXT_FONT);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(buildHeader(equipment == null ? "新增器材" : "修改器材",
                "记录器材名称、类型、购买日期与当前状态"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(22, 26, 8, 26));

        nameField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(nameField, "例如 跑步机 A");
        addField(form, 0, "器材名称", nameField);
        addField(form, 1, "器材类型", typeBox);

        purchaseDateField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(purchaseDateField, "yyyy-MM-dd");
        addField(form, 2, "购买日期", purchaseDateField);
        addField(form, 3, "使用状态", statusBox);

        if (equipment != null) {
            nameField.setText(equipment.getName());
            typeBox.setSelectedItem(equipment.getType());
            purchaseDateField.setText(equipment.getPurchaseDate());
            statusBox.setSelectedItem(equipment.getStatus());
        } else {
            purchaseDateField.setText(LocalDate.now().toString());
            statusBox.setSelectedItem("可用");
        }

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        buttonBar.setBackground(Color.WHITE);
        buttonBar.setBorder(new EmptyBorder(0, 26, 10, 26));
        JButton cancelButton = UiTheme.normalButton("取消");
        cancelButton.addActionListener(e -> dispose());
        JButton saveButton = UiTheme.primaryButton("保存");
        saveButton.addActionListener(e -> save());
        getRootPane().setDefaultButton(saveButton);
        buttonBar.add(cancelButton);
        buttonBar.add(saveButton);

        root.add(form, BorderLayout.CENTER);
        root.add(buttonBar, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(520, 440);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private JPanel buildHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                new EmptyBorder(20, 26, 14, 26)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        titleLabel.setForeground(UiTheme.TEXT);
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(titleLabel);
        text.add(Box.createVerticalStrut(3));
        text.add(UiTheme.mutedLabel(subtitle));
        header.add(text, BorderLayout.WEST);
        return header;
    }

    private void addField(JPanel form, int row, String labelText, java.awt.Component component) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.BOLD_FONT);
        label.setForeground(UiTheme.TEXT);
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        component.setPreferredSize(new Dimension(300, 38));
        form.add(component, gbc);
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.length() == 0) {
            Dialogs.error(this, "请输入器材名称");
            return;
        }
        String purchaseDate = purchaseDateField.getText().trim();
        if (purchaseDate.length() > 0 && !purchaseDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            Dialogs.error(this, "购买日期格式应为 yyyy-MM-dd，例如 2025-01-01");
            return;
        }

        equipment.setName(name);
        Object type = typeBox.getSelectedItem();
        equipment.setType(type == null ? null : type.toString());
        equipment.setPurchaseDate(purchaseDate);
        Object status = statusBox.getSelectedItem();
        equipment.setStatus(status == null ? "可用" : status.toString());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Equipment getEquipment() {
        return equipment;
    }
}
