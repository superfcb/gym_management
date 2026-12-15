package com.gym.ui.components;

import com.gym.entity.Course;
import com.gym.ui.UiTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.function.Consumer;

/**
 * 会员端课程卡片：显示名称、时间、简介、报名进度与操作按钮。
 */
public class CourseCard extends RoundedPanel {

    private static final long serialVersionUID = 1L;

    public CourseCard(Course course, boolean enrolledMode, Consumer<Course> onAction) {
        super(new BorderLayout(0, 12), 18, Color.WHITE, UiTheme.BORDER);
        setBorder(new EmptyBorder(16, 18, 16, 18));
        setPreferredSize(new Dimension(380, 190));

        // 标题行
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JLabel nameLabel = new JLabel(course.getName() == null ? "未命名课程" : course.getName());
        nameLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        nameLabel.setForeground(UiTheme.TEXT);
        top.add(nameLabel, BorderLayout.CENTER);
        String schedule = course.getSchedule() == null || course.getSchedule().trim().isEmpty()
                ? "时间待定" : course.getSchedule();
        top.add(new BadgeLabel(schedule, UiTheme.INFO), BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // 简介、容量与进度
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JTextArea description = new JTextArea(
                course.getDescription() == null || course.getDescription().trim().isEmpty()
                        ? "暂无课程描述" : course.getDescription());
        description.setEditable(false);
        description.setFocusable(false);
        description.setOpaque(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setFont(UiTheme.SMALL_FONT);
        description.setForeground(UiTheme.TEXT_MUTED);
        description.setRows(2);
        description.setBorder(BorderFactory.createEmptyBorder());
        description.setAlignmentX(LEFT_ALIGNMENT);
        center.add(description);
        center.add(Box.createVerticalStrut(10));

        JLabel seats = new JLabel("已报名 " + course.getEnrolledCount() + " 人 / 容量 "
                + course.getCapacity() + " 人");
        seats.setFont(UiTheme.SMALL_FONT);
        seats.setForeground(UiTheme.TEXT_MUTED);
        seats.setAlignmentX(LEFT_ALIGNMENT);
        center.add(seats);
        center.add(Box.createVerticalStrut(6));

        JProgressBar progress = new JProgressBar(0, Math.max(1, course.getCapacity()));
        progress.setValue(Math.min(course.getEnrolledCount(), Math.max(1, course.getCapacity())));
        progress.setStringPainted(false);
        progress.setPreferredSize(new Dimension(0, 8));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        progress.setBorderPainted(false);
        progress.setBackground(new Color(0xE2E8F0));
        progress.setForeground(progressColor(course));
        progress.setAlignmentX(LEFT_ALIGNMENT);
        center.add(progress);
        add(center, BorderLayout.CENTER);

        // 底部：剩余名额 + 操作按钮
        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setOpaque(false);
        String remainingText;
        Color remainingColor;
        if (course.isFull()) {
            remainingText = "已满员";
            remainingColor = UiTheme.DANGER;
        } else {
            remainingText = "剩余 " + course.getRemaining() + " 个名额";
            remainingColor = course.getRemaining() <= 3 ? UiTheme.WARNING : UiTheme.SUCCESS;
        }
        JLabel remaining = new JLabel(remainingText);
        remaining.setFont(UiTheme.BOLD_FONT);
        remaining.setForeground(remainingColor);
        bottom.add(remaining, BorderLayout.WEST);

        JButton actionButton;
        if (enrolledMode) {
            actionButton = UiTheme.normalButton("退选课程");
        } else if (course.isFull()) {
            actionButton = UiTheme.normalButton("已满员");
            actionButton.setEnabled(false);
        } else {
            actionButton = UiTheme.primaryButton("立即报名");
        }
        actionButton.setPreferredSize(new Dimension(112, 36));
        actionButton.addActionListener(e -> onAction.accept(course));
        bottom.add(actionButton, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
    }

    private Color progressColor(Course course) {
        int capacity = Math.max(1, course.getCapacity());
        double ratio = (double) course.getEnrolledCount() / capacity;
        if (ratio >= 1.0) {
            return UiTheme.DANGER;
        }
        if (ratio >= 0.8) {
            return UiTheme.WARNING;
        }
        return UiTheme.SUCCESS;
    }
}
