package com.gym.ui.dialog;

import com.gym.entity.Member;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.util.TextUtil;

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
 * 管理员新增 / 修改会员对话框。
 */
public class MemberDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final Member member;
    private final boolean editing;
    private boolean confirmed;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);

    public MemberDialog(Window owner, Member member) {
        super(owner, member == null ? "新增会员" : "修改会员", Dialog.ModalityType.APPLICATION_MODAL);
        this.member = member == null ? new Member() : member;
        this.editing = member != null;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(buildHeader(editing ? "修改会员" : "新增会员",
                editing ? "修改会员资料；密码留空表示不修改" : "为健身房创建新的会员账号"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(22, 26, 8, 26));

        usernameField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(usernameField, "3~20 位登录账号");
        addField(form, 0, "用 户 名", usernameField);

        passwordField.setFont(UiTheme.TEXT_FONT);
        passwordField.putClientProperty("JPasswordField.showRevealButton", true);
        UiTheme.placeholder(passwordField, editing ? "留空表示不修改密码" : "至少 6 位密码");
        addField(form, 1, editing ? "新 密 码" : "密　　码", passwordField);

        nameField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(nameField, "会员真实姓名");
        addField(form, 2, "姓　　名", nameField);

        phoneField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(phoneField, "例如 13800138000");
        addField(form, 3, "手机号码", phoneField);

        emailField.setFont(UiTheme.TEXT_FONT);
        UiTheme.placeholder(emailField, "例如 name@example.com");
        addField(form, 4, "电子邮箱", emailField);

        JLabel tip = UiTheme.mutedLabel("用户名不可重复；手机号、邮箱可留空，填写时需格式正确");
        GridBagConstraints tipGbc = new GridBagConstraints();
        tipGbc.gridx = 1;
        tipGbc.gridy = 5;
        tipGbc.anchor = GridBagConstraints.WEST;
        tipGbc.insets = new Insets(0, 8, 4, 6);
        form.add(tip, tipGbc);

        if (editing) {
            usernameField.setText(member.getUsername());
            nameField.setText(member.getName());
            phoneField.setText(member.getPhone());
            emailField.setText(member.getEmail());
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
        setSize(540, 520);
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

    private void save() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        if (username.length() == 0) {
            Dialogs.error(this, "请输入用户名");
            return;
        }
        if (!editing && TextUtil.isBlank(password)) {
            Dialogs.error(this, "请输入密码");
            return;
        }
        if (!TextUtil.isBlank(password) && password.length() < 6) {
            Dialogs.error(this, "密码不能少于 6 位");
            return;
        }
        if (!TextUtil.isValidPhone(phone)) {
            Dialogs.error(this, "手机号格式不正确");
            return;
        }
        if (!TextUtil.isValidEmail(email)) {
            Dialogs.error(this, "邮箱格式不正确");
            return;
        }
        member.setUsername(username);
        if (!editing || !TextUtil.isBlank(password)) {
            member.setPassword(password);
        }
        member.setName(nameField.getText().trim());
        member.setPhone(phone);
        member.setEmail(email);
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Member getMember() {
        return member;
    }
}
