package com.gym.ui.dialog;

import com.gym.entity.Member;
import com.gym.service.AuthService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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

/**
 * 会员自助注册对话框。
 */
public class RegisterDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthService();
    private Member registeredMember;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);

    public RegisterDialog(Window owner) {
        super(owner, "会员注册", Dialog.ModalityType.APPLICATION_MODAL);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(buildHeader("注册会员", "填写账号与联系方式，注册后即可预约课程"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 26, 8, 26));

        usernameField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(usernameField, "用户名 3~20 位");
        addField(form, 0, "用 户 名", usernameField);

        passwordField.setFont(UiTheme.TEXT_FONT);
        passwordField.putClientProperty("JPasswordField.showRevealButton", true);
        UiTheme.placeholder(passwordField, "密码不少于 6 位");
        addField(form, 1, "密　　码", passwordField);

        confirmField.setFont(UiTheme.TEXT_FONT);
        confirmField.putClientProperty("JPasswordField.showRevealButton", true);
        UiTheme.placeholder(confirmField, "再次输入密码");
        addField(form, 2, "确认密码", confirmField);

        nameField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(nameField, "真实姓名（可选）");
        addField(form, 3, "姓　　名", nameField);

        phoneField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(phoneField, "例如 13800138000");
        addField(form, 4, "手机号码", phoneField);

        emailField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(emailField, "例如 name@example.com");
        addField(form, 5, "电子邮箱", emailField);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        buttonBar.setBackground(Color.WHITE);
        buttonBar.setBorder(new EmptyBorder(0, 26, 10, 26));
        JButton cancelButton = UiTheme.normalButton("取消");
        cancelButton.addActionListener(e -> dispose());
        JButton registerButton = UiTheme.primaryButton("注 册");
        registerButton.addActionListener(e -> register());
        getRootPane().setDefaultButton(registerButton);
        buttonBar.add(cancelButton);
        buttonBar.add(registerButton);

        root.add(form, BorderLayout.CENTER);
        root.add(buttonBar, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(540, 560);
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
        gbc.insets = new Insets(7, 6, 7, 6);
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

    private void register() {
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        if (!password.equals(confirm)) {
            Dialogs.error(this, "两次输入的密码不一致");
            return;
        }
        try {
            registeredMember = authService.register(
                    usernameField.getText(),
                    password,
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText());
            Dialogs.info(this, "注册成功，请使用新账号登录");
            dispose();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    public Member getRegisteredMember() {
        return registeredMember;
    }
}
