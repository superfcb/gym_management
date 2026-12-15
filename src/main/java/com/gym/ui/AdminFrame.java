package com.gym.ui;

import com.gym.entity.Admin;
import com.gym.service.Session;
import com.gym.ui.components.AvatarLabel;
import com.gym.ui.components.SidebarButton;
import com.gym.ui.panel.CourseManagePanel;
import com.gym.ui.panel.DashboardPanel;
import com.gym.ui.panel.EnrollmentManagePanel;
import com.gym.ui.panel.EquipmentManagePanel;
import com.gym.ui.panel.MemberManagePanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理员主界面：侧边导航 + 概览/课程/器材/会员/预约管理。
 */
public class AdminFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel("概览");
    private final JLabel pageSubtitle = new JLabel();
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<String, SidebarButton>();

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final CourseManagePanel courseManagePanel = new CourseManagePanel();
    private final EquipmentManagePanel equipmentManagePanel = new EquipmentManagePanel();
    private final MemberManagePanel memberManagePanel = new MemberManagePanel();
    private final EnrollmentManagePanel enrollmentManagePanel = new EnrollmentManagePanel();

    public AdminFrame(Admin admin) {
        setTitle("健身房管理系统 · 管理员");
        UiTheme.applyWindowIcon(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        UiTheme.fitWindow(this, 1180, 730);
        setMinimumSize(new Dimension(1000, 640));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(buildSidebar(admin), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        setContentPane(root);
        showPage("dashboard");
    }

    private JPanel buildSidebar(Admin admin) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiTheme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(new EmptyBorder(24, 10, 18, 10));

        JLabel brand = new JLabel("GYM PRO");
        brand.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setHorizontalAlignment(SwingConstants.LEFT);
        brand.setBorder(new EmptyBorder(0, 14, 0, 0));
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel brandSub = new JLabel("健身房信息管理系统");
        brandSub.setFont(UiTheme.SMALL_FONT);
        brandSub.setForeground(new Color(0x94A3B8));
        brandSub.setAlignmentX(LEFT_ALIGNMENT);
        brandSub.setHorizontalAlignment(SwingConstants.LEFT);
        brandSub.setBorder(new EmptyBorder(2, 14, 0, 0));
        brandSub.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setOpaque(false);
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        brandPanel.add(brand, BorderLayout.NORTH);
        brandPanel.add(brandSub, BorderLayout.CENTER);
        sidebar.add(brandPanel);
        sidebar.add(Box.createVerticalStrut(28));

        ButtonGroup group = new ButtonGroup();
        addNav(sidebar, group, "dashboard", "概览");
        addNav(sidebar, group, "course", "课程管理");
        addNav(sidebar, group, "equipment", "器材管理");
        addNav(sidebar, group, "member", "会员管理");
        addNav(sidebar, group, "enrollment", "预约管理");
        sidebar.add(Box.createVerticalGlue());

        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setOpaque(false);
        userPanel.setBorder(new EmptyBorder(10, 10, 14, 10));
        userPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        userPanel.add(new AvatarLabel("管", UiTheme.PRIMARY, 40), BorderLayout.WEST);

        JPanel userText = new JPanel();
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        userText.setOpaque(false);
        JLabel userName = new JLabel(admin.getUsername());
        userName.setFont(UiTheme.BOLD_FONT);
        userName.setForeground(Color.WHITE);
        JLabel userRole = new JLabel("系统管理员");
        userRole.setFont(UiTheme.SMALL_FONT);
        userRole.setForeground(new Color(0x94A3B8));
        userText.add(userName);
        userText.add(userRole);
        userPanel.add(userText, BorderLayout.CENTER);
        sidebar.add(userPanel);

        JButton logoutButton = UiTheme.dangerButton("退出登录");
        logoutButton.setAlignmentX(CENTER_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        logoutButton.addActionListener(e -> logout());
        sidebar.add(logoutButton);
        return sidebar;
    }

    private void addNav(JPanel sidebar, ButtonGroup group, String key, String text) {
        SidebarButton button = new SidebarButton(text);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setPreferredSize(new Dimension(200, 46));
        button.addActionListener(e -> showPage(key));
        group.add(button);
        navButtons.put(key, button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UiTheme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.BACKGROUND);
        header.setBorder(new EmptyBorder(22, 28, 10, 28));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        pageTitle.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        pageTitle.setForeground(UiTheme.TEXT);
        pageTitle.setAlignmentX(LEFT_ALIGNMENT);
        pageSubtitle.setFont(UiTheme.SMALL_FONT);
        pageSubtitle.setForeground(UiTheme.TEXT_MUTED);
        pageSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        titlePanel.add(pageTitle);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(pageSubtitle);
        header.add(titlePanel, BorderLayout.WEST);
        main.add(header, BorderLayout.NORTH);

        cards.setBackground(UiTheme.BACKGROUND);
        cards.add(dashboardPanel, "dashboard");
        cards.add(courseManagePanel, "course");
        cards.add(equipmentManagePanel, "equipment");
        cards.add(memberManagePanel, "member");
        cards.add(enrollmentManagePanel, "enrollment");
        main.add(cards, BorderLayout.CENTER);
        return main;
    }

    private void showPage(String key) {
        SidebarButton button = navButtons.get(key);
        if (button != null) {
            button.setSelected(true);
        }
        switch (key) {
            case "dashboard":
                pageTitle.setText("概览");
                pageSubtitle.setText("查看健身房会员、课程、器材与预约的整体运营情况");
                dashboardPanel.refresh();
                break;
            case "course":
                pageTitle.setText("课程管理");
                pageSubtitle.setText("维护课程信息、上课时间与报名人数上限");
                courseManagePanel.refresh();
                break;
            case "equipment":
                pageTitle.setText("器材管理");
                pageSubtitle.setText("记录器材购买日期，维护可用 / 维修中 / 报废状态");
                equipmentManagePanel.refresh();
                break;
            case "member":
                pageTitle.setText("会员管理");
                pageSubtitle.setText("管理健身房会员账号与联系方式");
                memberManagePanel.refresh();
                break;
            case "enrollment":
                pageTitle.setText("预约管理");
                pageSubtitle.setText("查看全部预约记录，删除异常或失效预约");
                enrollmentManagePanel.refresh();
                break;
            default:
                break;
        }
        cardLayout.show(cards, key);
    }

    private void logout() {
        Session.clear();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
