package com.gym.ui.panel;

import com.gym.entity.Course;
import com.gym.entity.DashboardData;
import com.gym.entity.EnrollmentView;
import com.gym.entity.Equipment;
import com.gym.service.DashboardService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.RoundedPanel;
import com.gym.ui.components.StatCard;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 管理员概览页：关键指标、课程报名热度和最近预约。
 */
public class DashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final DashboardService dashboardService = new DashboardService();

    private final StatCard memberCard = new StatCard("会", "会员总数", "0", "全部注册会员", UiTheme.PRIMARY);
    private final StatCard courseCard = new StatCard("课", "课程总数", "0", "当前开设课程", UiTheme.INFO);
    private final StatCard equipmentCard = new StatCard("器", "器材总数", "0", "可用 0 件", UiTheme.ACCENT);
    private final StatCard enrollmentCard = new StatCard("约", "有效预约", "0", "当前有效报名", UiTheme.SUCCESS);

    private final JPanel occupancyList = new JPanel();
    private final DefaultTableModel recentModel;
    private final JLabel refreshedLabel = UiTheme.mutedLabel(" ");
    private final CardLayout recentCards = new CardLayout();
    private final JPanel recentContent = new JPanel(recentCards);

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = UiTheme.sectionTitle("关键指标");
        JLabel subtitle = UiTheme.mutedLabel("会员、课程、器材与预约的实时数据");
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);
        top.add(titlePanel, BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(refreshedLabel);
        JButton refreshButton = UiTheme.normalButton("刷新数据");
        refreshButton.addActionListener(e -> refresh());
        actions.add(refreshButton);
        top.add(actions, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setOpaque(false);
        stats.add(memberCard);
        stats.add(courseCard);
        stats.add(equipmentCard);
        stats.add(enrollmentCard);

        occupancyList.setLayout(new BoxLayout(occupancyList, BoxLayout.Y_AXIS));
        occupancyList.setOpaque(false);

        recentModel = new DefaultTableModel(new Object[]{"会员", "课程", "时间", "状态"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recentTable = new JTable(recentModel);
        UiTheme.styleTable(recentTable);
        UiTheme.columnWidths(recentTable, 120, 170, 140, 90);
        recentTable.getColumnModel().getColumn(3).setCellRenderer(UiTheme.statusRenderer());

        JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
        content.setOpaque(false);
        content.add(buildOccupancyCard());
        content.add(buildRecentCard(recentTable));

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(content, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    private RoundedPanel buildOccupancyCard() {
        RoundedPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 14));
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = UiTheme.sectionTitle("课程报名情况");
        JLabel subtitle = UiTheme.mutedLabel("已报名人数 / 课程容量");
        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(occupancyList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel buildRecentCard(JTable recentTable) {
        RoundedPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 14));
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        JLabel title = UiTheme.sectionTitle("最近预约");
        JLabel subtitle = UiTheme.mutedLabel("最新的课程报名记录");
        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(recentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        recentContent.setOpaque(false);
        recentContent.add(scrollPane, "table");
        recentContent.add(buildEmptyState(), "empty");
        card.add(recentContent, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEmptyState() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(70, 10, 10, 10));
        JLabel title = new JLabel("暂无预约记录");
        title.setFont(UiTheme.SECTION_FONT);
        title.setForeground(UiTheme.TEXT_MUTED);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel hint = UiTheme.mutedLabel("会员报名课程后会显示在这里");
        hint.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(hint);
        return panel;
    }

    public void refresh() {
        try {
            DashboardData data = dashboardService.load();
            List<Equipment> equipments = data.getEquipments();
            int available = 0;
            for (Equipment equipment : equipments) {
                if ("可用".equals(equipment.getStatus())) {
                    available++;
                }
            }
            memberCard.setValue(String.valueOf(data.getMemberCount()));
            courseCard.setValue(String.valueOf(data.getCourses().size()));
            equipmentCard.setValue(String.valueOf(equipments.size()));
            equipmentCard.setHint("可用 " + available + " 件 / 共 " + equipments.size() + " 件");
            enrollmentCard.setValue(String.valueOf(data.getActiveEnrollmentCount()));

            occupancyList.removeAll();
            if (data.getCourses().isEmpty()) {
                JLabel empty = UiTheme.mutedLabel("暂无课程数据");
                empty.setAlignmentX(LEFT_ALIGNMENT);
                occupancyList.add(empty);
            } else {
                for (Course course : data.getCourses()) {
                    occupancyList.add(buildCourseLoadRow(course));
                    occupancyList.add(Box.createVerticalStrut(12));
                }
            }
            occupancyList.revalidate();
            occupancyList.repaint();

            recentModel.setRowCount(0);
            for (EnrollmentView view : data.getRecentEnrollments()) {
                String time = view.getEnrollDate() == null ? ""
                        : view.getEnrollDate().format(DateTimeFormatter.ofPattern("MM-dd HH:mm"));
                recentModel.addRow(new Object[]{
                        view.getMemberName(),
                        view.getCourseName(),
                        time,
                        view.getStatus()
                });
            }
            recentCards.show(recentContent, recentModel.getRowCount() == 0 ? "empty" : "table");
            refreshedLabel.setText("更新于 " + LocalTime.now().format(TIME_FORMATTER));
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private JPanel buildCourseLoadRow(Course course) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);
        JLabel name = new JLabel(course.getName() == null ? "未命名课程" : course.getName());
        name.setFont(UiTheme.BOLD_FONT);
        name.setForeground(UiTheme.TEXT);
        JLabel count = UiTheme.mutedLabel(course.getEnrolledCount() + " / " + course.getCapacity());
        labels.add(name, BorderLayout.WEST);
        labels.add(count, BorderLayout.EAST);
        row.add(labels, BorderLayout.NORTH);

        int max = Math.max(1, course.getCapacity());
        JProgressBar bar = new JProgressBar(0, max);
        bar.setValue(Math.min(course.getEnrolledCount(), max));
        bar.setStringPainted(false);
        bar.setBorderPainted(false);
        bar.setBackground(new Color(0xE2E8F0));
        double ratio = (double) course.getEnrolledCount() / max;
        bar.setForeground(ratio >= 1.0 ? UiTheme.DANGER
                : (ratio >= 0.8 ? UiTheme.WARNING : UiTheme.PRIMARY));
        row.add(bar, BorderLayout.CENTER);
        return row;
    }
}
