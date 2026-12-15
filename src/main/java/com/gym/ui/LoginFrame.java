package com.gym.ui;

import com.gym.entity.Admin;
import com.gym.entity.Member;
import com.gym.service.AuthService;
import com.gym.service.ServiceException;
import com.gym.service.Session;
import com.gym.ui.dialog.RegisterDialog;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/**
 * 系统登录界面：左侧品牌展示区 + 右侧登录表单。
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthService();

    private final JTextField adminUserField = new JTextField(18);
    private final JPasswordField adminPassField = new JPasswordField(18);
    private final JTextField memberUserField = new JTextField(18);
    private final JPasswordField memberPassField = new JPasswordField(18);

    private final JLabel statusLabel = new JLabel(" ", SwingConstants.LEFT);
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final RoleTab adminTab = new RoleTab("管理员登录");
    private final RoleTab memberTab = new RoleTab("会员登录");

    private JButton adminLoginButton;
    private JButton memberLoginButton;

    public LoginFrame() {
        setTitle("健身房管理系统");
        UiTheme.applyWindowIcon(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        UiTheme.fitWindow(this, 920, 600);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.add(new BrandPanel(), BorderLayout.WEST);
        root.add(buildRightPanel(), BorderLayout.CENTER);
        setContentPane(root);

        selectTab(true);
    }

    private JPanel buildRightPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Color.WHITE);

        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(Color.WHITE);
        formContainer.setPreferredSize(new Dimension(360, 470));

        JLabel greeting = new JLabel("欢迎回来");
        greeting.setFont(UiTheme.SMALL_BOLD_FONT);
        greeting.setForeground(UiTheme.PRIMARY);
        greeting.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heading = new JLabel("登录系统");
        heading.setFont(new Font("Microsoft YaHei", Font.BOLD, 28));
        heading.setForeground(UiTheme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("请选择身份并输入账号密码");
        subtitle.setFont(UiTheme.SMALL_FONT);
        subtitle.setForeground(UiTheme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        formContainer.add(greeting);
        formContainer.add(Box.createVerticalStrut(6));
        formContainer.add(heading);
        formContainer.add(Box.createVerticalStrut(4));
        formContainer.add(subtitle);
        formContainer.add(Box.createVerticalStrut(22));

        JPanel tabs = new JPanel(new GridLayout(1, 2, 4, 0));
        tabs.setBackground(new Color(0xF1F5F9));
        tabs.setBorder(new EmptyBorder(4, 4, 4, 4));
        ButtonGroup group = new ButtonGroup();
        group.add(adminTab);
        group.add(memberTab);
        adminTab.addActionListener(e -> selectTab(true));
        memberTab.addActionListener(e -> selectTab(false));
        tabs.add(adminTab);
        tabs.add(memberTab);
        tabs.setAlignmentX(LEFT_ALIGNMENT);
        tabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        formContainer.add(tabs);
        formContainer.add(Box.createVerticalStrut(22));

        cardPanel.setBackground(Color.WHITE);
        cardPanel.setAlignmentX(LEFT_ALIGNMENT);
        cardPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
        cardPanel.add(buildLoginCard("管理员", adminUserField, adminPassField, false), "admin");
        cardPanel.add(buildLoginCard("会员", memberUserField, memberPassField, true), "member");
        formContainer.add(cardPanel);

        formContainer.add(Box.createVerticalStrut(8));
        statusLabel.setFont(UiTheme.SMALL_FONT);
        statusLabel.setForeground(UiTheme.TEXT_MUTED);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        formContainer.add(statusLabel);

        wrapper.add(formContainer);
        return wrapper;
    }

    private void selectTab(boolean admin) {
        cardLayout.show(cardPanel, admin ? "admin" : "member");
        adminTab.setSelected(admin);
        memberTab.setSelected(!admin);
        statusLabel.setForeground(UiTheme.TEXT_MUTED);
        statusLabel.setText(admin ? "管理员登录入口" : "会员登录入口");
        if (getRootPane() != null) {
            getRootPane().setDefaultButton(admin ? adminLoginButton : memberLoginButton);
        }
        final JTextField focusField = admin ? adminUserField : memberUserField;
        SwingUtilities.invokeLater(() -> focusField.requestFocusInWindow());
    }

    private JPanel buildLoginCard(String role, JTextField userField,
                                  JPasswordField passField, boolean memberCard) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        JLabel userLabel = new JLabel("用户名");
        userLabel.setFont(UiTheme.SMALL_BOLD_FONT);
        userLabel.setForeground(UiTheme.TEXT);
        userLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(userLabel);
        card.add(Box.createVerticalStrut(6));

        userField.setFont(UiTheme.TEXT_FONT);
        userField.setPreferredSize(new Dimension(340, 40));
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        userField.setAlignmentX(LEFT_ALIGNMENT);
        UiTheme.placeholder(userField, "请输入用户名");
        userField.putClientProperty("JTextField.showClearButton", true);
        card.add(userField);
        card.add(Box.createVerticalStrut(16));

        JLabel passLabel = new JLabel("密码");
        passLabel.setFont(UiTheme.SMALL_BOLD_FONT);
        passLabel.setForeground(UiTheme.TEXT);
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));

        passField.setFont(UiTheme.TEXT_FONT);
        passField.setPreferredSize(new Dimension(340, 40));
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passField.setAlignmentX(LEFT_ALIGNMENT);
        UiTheme.placeholder(passField, "请输入密码");
        passField.putClientProperty("JPasswordField.showRevealButton", true);
        card.add(passField);
        card.add(Box.createVerticalStrut(22));

        JButton loginButton = UiTheme.primaryButton("登 录");
        loginButton.setPreferredSize(new Dimension(340, 42));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        card.add(loginButton);

        if (memberCard) {
            memberLoginButton = loginButton;
            JButton registerButton = UiTheme.ghostButton("还没有账号？注册新会员");
            registerButton.setAlignmentX(LEFT_ALIGNMENT);
            registerButton.addActionListener(e -> openRegisterDialog());
            card.add(Box.createVerticalStrut(8));
            card.add(registerButton);

            JLabel demo = UiTheme.mutedLabel("演示账号：chen / 123456");
            demo.setAlignmentX(LEFT_ALIGNMENT);
            card.add(Box.createVerticalStrut(4));
            card.add(demo);

            loginButton.addActionListener(e -> doMemberLogin());
            passField.addActionListener(e -> doMemberLogin());
        } else {
            adminLoginButton = loginButton;
            JLabel demo = UiTheme.mutedLabel("演示账号：admin1 / 123456");
            demo.setAlignmentX(LEFT_ALIGNMENT);
            card.add(Box.createVerticalStrut(12));
            card.add(demo);

            loginButton.addActionListener(e -> doAdminLogin());
            passField.addActionListener(e -> doAdminLogin());
            userField.addActionListener(e -> passField.requestFocusInWindow());
        }
        return card;
    }

    private void doAdminLogin() {
        try {
            Admin admin = authService.loginAdmin(adminUserField.getText(),
                    new String(adminPassField.getPassword()));
            Session.setCurrentAdmin(admin);
            dispose();
            new AdminFrame(admin).setVisible(true);
        } catch (ServiceException ex) {
            showLoginError(ex.getMessage());
        }
    }

    private void doMemberLogin() {
        try {
            Member member = authService.loginMember(memberUserField.getText(),
                    new String(memberPassField.getPassword()));
            Session.setCurrentMember(member);
            dispose();
            new MemberFrame(member).setVisible(true);
        } catch (ServiceException ex) {
            showLoginError(ex.getMessage());
        }
    }

    private void showLoginError(String message) {
        statusLabel.setForeground(UiTheme.DANGER);
        statusLabel.setText(message);
        Dialogs.error(this, message);
    }

    private void openRegisterDialog() {
        RegisterDialog dialog = new RegisterDialog(SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        if (dialog.getRegisteredMember() != null) {
            memberUserField.setText(dialog.getRegisteredMember().getUsername());
            memberPassField.requestFocusInWindow();
            statusLabel.setForeground(UiTheme.SUCCESS);
            statusLabel.setText("注册成功，请输入密码登录");
        }
    }

    /**
     * 左侧品牌展示区（渐变背景 + 装饰圆）。
     */
    private static class BrandPanel extends JPanel {
        private static final long serialVersionUID = 1L;

        BrandPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setPreferredSize(new Dimension(400, 600));
            setBorder(new EmptyBorder(46, 38, 32, 38));

            JLabel badge = new JLabel("GYM MANAGEMENT SYSTEM");
            badge.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
            badge.setForeground(new Color(0x93C5FD));
            badge.setAlignmentX(LEFT_ALIGNMENT);

            JLabel brand = new JLabel("GYM PRO");
            brand.setFont(new Font("Microsoft YaHei", Font.BOLD, 46));
            brand.setForeground(Color.WHITE);
            brand.setAlignmentX(LEFT_ALIGNMENT);

            JLabel name = new JLabel("健身房信息管理系统");
            name.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
            name.setForeground(Color.WHITE);
            name.setAlignmentX(LEFT_ALIGNMENT);

            JLabel slogan = new JLabel("科学训练 · 高效管理 · 快乐健身");
            slogan.setFont(UiTheme.TEXT_FONT);
            slogan.setForeground(new Color(0xBFDBFE));
            slogan.setAlignmentX(LEFT_ALIGNMENT);

            add(badge);
            add(Box.createVerticalStrut(18));
            add(brand);
            add(Box.createVerticalStrut(10));
            add(name);
            add(Box.createVerticalStrut(10));
            add(slogan);
            add(Box.createVerticalStrut(42));

            add(feature("会员档案、课程安排集中管理"));
            add(Box.createVerticalStrut(14));
            add(feature("在线预约课程，实时查看剩余名额"));
            add(Box.createVerticalStrut(14));
            add(feature("器材状态清晰可控，运营更省心"));
            add(Box.createVerticalGlue());

            JLabel footer = new JLabel("数据库系统原理课程设计 · 2025");
            footer.setFont(UiTheme.SMALL_FONT);
            footer.setForeground(new Color(0x93C5FD));
            footer.setAlignmentX(LEFT_ALIGNMENT);
            add(footer);
        }

        private JLabel feature(String text) {
            JLabel label = new JLabel("●  " + text);
            label.setFont(UiTheme.TEXT_FONT);
            label.setForeground(new Color(0xE2E8F0));
            label.setAlignmentX(LEFT_ALIGNMENT);
            return label;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(0x0F172A),
                    getWidth(), getHeight(), new Color(0x1D4ED8)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(255, 255, 255, 14));
            g2.fillOval(getWidth() - 180, getHeight() - 220, 280, 280);
            g2.fillOval(-90, -110, 230, 230);
            g2.setColor(new Color(56, 189, 248, 50));
            g2.fillOval(getWidth() - 90, 70, 90, 90);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * 登录身份切换按钮。
     */
    private static class RoleTab extends JToggleButton {
        private static final long serialVersionUID = 1L;

        RoleTab(String text) {
            super(text);
            setFont(UiTheme.BOLD_FONT);
            setForeground(UiTheme.TEXT_MUTED);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        public void setSelected(boolean selected) {
            super.setSelected(selected);
            setForeground(selected ? Color.WHITE : UiTheme.TEXT_MUTED);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(UiTheme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(0xE2E8F0));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
