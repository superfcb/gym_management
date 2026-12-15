package com.gym.ui.dialog;

import com.gym.entity.Course;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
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

/**
 * 新增 / 修改课程对话框。
 */
public class CourseDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Course course;
    private final boolean editing;
    private boolean confirmed;

    private final JTextField nameField = new JTextField(20);
    private final JTextArea descriptionArea = new JTextArea(3, 20);
    private final JTextField scheduleField = new JTextField(20);
    private final JSpinner capacitySpinner = new JSpinner(
            new SpinnerNumberModel(20, 0, 1000, 1));

    public CourseDialog(Window owner, Course course) {
        super(owner, course == null ? "新增课程" : "修改课程", Dialog.ModalityType.APPLICATION_MODAL);
        this.course = course == null ? new Course() : course;
        this.editing = course != null;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(buildHeader(editing ? "修改课程" : "新增课程",
                editing ? "调整课程信息、时间与报名人数上限" : "填写课程信息，发布到课程中心"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(22, 26, 8, 26));

        nameField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(nameField, "例如 瑜伽基础班");
        addField(form, 0, "课程名称", nameField);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(UiTheme.TEXT_FONT);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setPreferredSize(new Dimension(340, 90));
        addField(form, 1, "课程描述", descriptionScroll);

        scheduleField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(scheduleField, "例如 周一 18:00-19:00");
        addField(form, 2, "上课时间", scheduleField);

        capacitySpinner.setPreferredSize(new Dimension(340, 38));
        addField(form, 3, "最大人数", capacitySpinner);

        JLabel info = UiTheme.mutedLabel(editing
                ? "当前已报名 " + course.getEnrolledCount() + " 人 / 容量 " + course.getCapacity() + " 人"
                : "容量表示课程最多可报名的人数");
        GridBagConstraints infoGbc = new GridBagConstraints();
        infoGbc.gridx = 1;
        infoGbc.gridy = 4;
        infoGbc.anchor = GridBagConstraints.WEST;
        infoGbc.insets = new Insets(0, 8, 6, 6);
        form.add(info, infoGbc);

        if (editing) {
            nameField.setText(course.getName());
            descriptionArea.setText(course.getDescription());
            scheduleField.setText(course.getSchedule());
            capacitySpinner.setValue(course.getCapacity());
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
        setSize(540, 540);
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
        JLabel subtitleLabel = UiTheme.mutedLabel(subtitle);
        JPanel text = new JPanel();
        text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(titleLabel);
        text.add(javax.swing.Box.createVerticalStrut(3));
        text.add(subtitleLabel);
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
        if (!(component instanceof JScrollPane) && !(component instanceof JSpinner)) {
            component.setPreferredSize(new Dimension(340, 38));
        }
        form.add(component, gbc);
    }

    private void save() {
        String name = nameField.getText().trim();
        if (name.length() == 0) {
            Dialogs.error(this, "请输入课程名称");
            return;
        }
        course.setName(name);
        course.setDescription(descriptionArea.getText().trim());
        course.setSchedule(scheduleField.getText().trim());
        course.setCapacity(((Number) capacitySpinner.getValue()).intValue());
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Course getCourse() {
        return course;
    }
}
