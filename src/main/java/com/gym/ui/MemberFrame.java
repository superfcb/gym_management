package com.gym.ui;

import com.gym.entity.Member;
import com.gym.service.Session;
import com.gym.ui.components.AvatarLabel;
import com.gym.ui.components.SidebarButton;
import com.gym.ui.panel.CourseCenterPanel;
import com.gym.ui.panel.MyCoursesPanel;
import com.gym.ui.panel.ProfilePanel;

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
 * 会员主界面：侧边导航 + 课程中心/我的课程/个人信息。
 */
public class MemberFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel("课程中心");
    private final JLabel pageSubtitle = new JLabel();
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<String, SidebarButton>();

    private final Member member;
    private final JLabel sidebarNameLabel = new JLabel();
    private final AvatarLabel sidebarAvatar;

    private final CourseCenterPanel courseCenterPanel;
    private final MyCoursesPanel myCoursesPanel;
    private final ProfilePanel profilePanel;

    public MemberFrame(Member member) {
        this.member = member;
        this.sidebarAvatar = new AvatarLabel(initial(member), UiTheme.PRIMARY, 40);

        setTitle("健身房管理系统 · 会员");
        UiTheme.applyWindowIcon(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        UiTheme.fitWindow(this, 1180, 730);
        setMinimumSize(new Dimension(1000, 640));

        courseCenterPanel = new CourseCenterPanel(member);
        myCoursesPanel = new MyCoursesPanel(member);
        profilePanel = new ProfilePanel(member, updated -> {
            Session.setCurrentMember(updated);
            setTitle("健身房管理系统 · 会员");
            sidebarNameLabel.setText(updated.getDisplayName());
            sidebarAvatar.setText(initial(updated));
            sidebarAvatar.repaint();
        });

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);
        root.add(buildSidebar(member), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        setContentPane(root);
        showPage("courses");
    }

    private String initial(Member member) {
        String name = member.getDisplayName();
        return name == null || name.isEmpty() ? "会" : name.substring(0, 1);
    }

    private JPanel buildSidebar(Member member) {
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
        addNav(sidebar, group, "courses", "课程中心");
        addNav(sidebar, group, "mine", "我的课程");
        addNav(sidebar, group, "profile", "个人信息");
        sidebar.add(Box.createVerticalGlue());

        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setOpaque(false);
        userPanel.setBorder(new EmptyBorder(10, 10, 14, 10));
        userPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        userPanel.add(sidebarAvatar, BorderLayout.WEST);

        JPanel userText = new JPanel();
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
        userText.setOpaque(false);
        sidebarNameLabel.setText(member.getDisplayName());
        sidebarNameLabel.setFont(UiTheme.BOLD_FONT);
        sidebarNameLabel.setForeground(Color.WHITE);
        JLabel userRole = new JLabel("普通会员");
        userRole.setFont(UiTheme.SMALL_FONT);
        userRole.setForeground(new Color(0x94A3B8));
        userText.add(sidebarNameLabel);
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
        cards.add(courseCenterPanel, "courses");
        cards.add(myCoursesPanel, "mine");
        cards.add(profilePanel, "profile");
        main.add(cards, BorderLayout.CENTER);
        return main;
    }

    private void showPage(String key) {
        SidebarButton button = navButtons.get(key);
        if (button != null) {
            button.setSelected(true);
        }
        switch (key) {
            case "courses":
                pageTitle.setText("课程中心");
                pageSubtitle.setText("浏览可报名课程，查看时间、名额与报名进度");
                courseCenterPanel.refresh();
                break;
            case "mine":
                pageTitle.setText("我的课程");
                pageSubtitle.setText("查看已报名课程，可随时退选");
                myCoursesPanel.refresh();
                break;
            case "profile":
                pageTitle.setText("个人信息");
                pageSubtitle.setText("维护联系方式与登录密码");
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
