package com.gym.ui.panel;

import com.gym.entity.Member;
import com.gym.service.MemberService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.AvatarLabel;
import com.gym.ui.components.RoundedPanel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

/**
 * 会员个人信息面板：顶部资料卡，下方编辑联系方式与密码。
 */
public class ProfilePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final MemberService memberService = new MemberService();
    private final Consumer<Member> onUpdated;

    private Member member;
    private final JTextField nameField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JPasswordField newPasswordField = new JPasswordField(22);
    private final JLabel displayNameLabel = new JLabel();
    private final JLabel usernameLabel = new JLabel();
    private final AvatarLabel avatar;

    public ProfilePanel(Member member, Consumer<Member> onUpdated) {
        this.member = member;
        this.onUpdated = onUpdated;
        this.avatar = new AvatarLabel(initial(member), UiTheme.PRIMARY, 64);

        setLayout(new GridBagLayout());
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        RoundedPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 22));
        card.setBorder(new EmptyBorder(26, 30, 26, 30));
        card.setPreferredSize(new Dimension(760, 450));

        // 顶部资料摘要
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(avatar, BorderLayout.WEST);
        JPanel headerText = new JPanel();
        headerText.setLayout(new BoxLayout(headerText, BoxLayout.Y_AXIS));
        headerText.setOpaque(false);
        displayNameLabel.setText(member.getDisplayName());
        displayNameLabel.setFont(UiTheme.SUBTITLE_FONT);
        displayNameLabel.setForeground(UiTheme.TEXT);
        usernameLabel.setText("登录账号：" + member.getUsername() + "    ·    会员编号 #" + member.getId());
        usernameLabel.setFont(UiTheme.SMALL_FONT);
        usernameLabel.setForeground(UiTheme.TEXT_MUTED);
        headerText.add(displayNameLabel);
        headerText.add(Box.createVerticalStrut(6));
        headerText.add(usernameLabel);
        header.add(headerText, BorderLayout.CENTER);
        card.add(header, BorderLayout.NORTH);

        // 表单
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.anchor = GridBagConstraints.EAST;

        nameField.setText(member.getName());
        UiTheme.placeholder(nameField, "请输入真实姓名");
        addField(form, gbc, 0, "姓　　名", nameField);

        phoneField.setText(member.getPhone());
        UiTheme.placeholder(phoneField, "例如 13800138000");
        addField(form, gbc, 1, "手机号", phoneField);

        emailField.setText(member.getEmail());
        UiTheme.placeholder(emailField, "例如 name@example.com");
        addField(form, gbc, 2, "邮　　箱", emailField);

        UiTheme.placeholder(newPasswordField, "留空表示不修改密码");
        newPasswordField.putClientProperty("JPasswordField.showRevealButton", true);
        addField(form, gbc, 3, "新密码", newPasswordField);

        JLabel tip = new JLabel("新密码留空表示不修改；填写时至少 6 位");
        tip.setFont(UiTheme.SMALL_FONT);
        tip.setForeground(UiTheme.TEXT_MUTED);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 8, 0, 8);
        form.add(tip, gbc);
        card.add(form, BorderLayout.CENTER);

        // 底部按钮
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton saveButton = UiTheme.primaryButton("保存修改");
        saveButton.addActionListener(e -> saveProfile());
        footer.add(saveButton);
        card.add(footer, BorderLayout.SOUTH);

        add(card);
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row,
                          String labelText, java.awt.Component field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UiTheme.BOLD_FONT);
        label.setForeground(UiTheme.TEXT);
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        form.add(label, gbc);

        if (field instanceof JTextField) {
            JTextField textField = (JTextField) field;
            textField.setFont(UiTheme.TEXT_FONT);
            textField.setPreferredSize(new Dimension(360, 38));
        }
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        form.add(field, gbc);
    }

    private String initial(Member member) {
        String name = member.getDisplayName();
        return name == null || name.isEmpty() ? "会" : name.substring(0, 1);
    }

    private void saveProfile() {
        try {
            member = memberService.updateProfile(member.getId(),
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText(),
                    new String(newPasswordField.getPassword()));
            newPasswordField.setText("");
            displayNameLabel.setText(member.getDisplayName());
            avatar.setText(initial(member));
            avatar.repaint();
            if (onUpdated != null) {
                onUpdated.accept(member);
            }
            Dialogs.info(this, "个人资料已保存");
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
