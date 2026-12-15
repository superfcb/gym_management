package com.gym.ui.panel;

import com.gym.entity.Course;
import com.gym.entity.Member;
import com.gym.service.CourseService;
import com.gym.service.EnrollmentService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.CourseCard;
import com.gym.ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 会员课程中心：卡片展示可报名课程，可搜索、查看剩余名额并报名。
 */
public class CourseCenterPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Member member;
    private final CourseService courseService = new CourseService();
    private final EnrollmentService enrollmentService = new EnrollmentService();

    private final JTextField searchField = new JTextField(26);
    private final JLabel countLabel = UiTheme.mutedLabel("可报名 0 门");
    private final JPanel cardGrid = new JPanel();
    private JScrollPane scrollPane;
    private List<Course> availableCourses = new ArrayList<Course>();

    public CourseCenterPanel(Member member) {
        this.member = member;
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        RoundedPanel toolbar = UiTheme.card();
        toolbar.setLayout(new BorderLayout(10, 0));
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchField.setFont(UiTheme.TEXT_FONT);
        searchField.setPreferredSize(new Dimension(320, 38));
        UiTheme.placeholder(searchField, "搜索课程名称、描述或上课时间");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                rebuildCards();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                rebuildCards();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                rebuildCards();
            }
        });
        searchPanel.add(searchField);
        searchPanel.add(countLabel);
        toolbar.add(searchPanel, BorderLayout.WEST);

        JButton refreshButton = UiTheme.normalButton("刷新列表");
        refreshButton.addActionListener(e -> refresh());
        toolbar.add(refreshButton, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        cardGrid.setOpaque(false);
        cardGrid.setLayout(new GridLayout(0, 2, 16, 16));

        scrollPane = new JScrollPane(cardGrid);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        try {
            List<Course> allCourses = courseService.list("");
            List<Course> myCourses = enrollmentService.listMine(member.getId());
            Set<Long> enrolledIds = new HashSet<Long>();
            for (Course course : myCourses) {
                enrolledIds.add(course.getId());
            }
            availableCourses = new ArrayList<Course>();
            for (Course course : allCourses) {
                if (!enrolledIds.contains(course.getId())) {
                    availableCourses.add(course);
                }
            }
            rebuildCards();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void rebuildCards() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        List<Course> filtered = new ArrayList<Course>();
        for (Course course : availableCourses) {
            String name = course.getName() == null ? "" : course.getName().toLowerCase();
            String description = course.getDescription() == null ? "" : course.getDescription().toLowerCase();
            String schedule = course.getSchedule() == null ? "" : course.getSchedule().toLowerCase();
            if (keyword.isEmpty() || name.contains(keyword)
                    || description.contains(keyword) || schedule.contains(keyword)) {
                filtered.add(course);
            }
        }
        countLabel.setText("可报名 " + filtered.size() + " 门");

        cardGrid.removeAll();
        if (filtered.isEmpty()) {
            cardGrid.setLayout(new BorderLayout());
            JLabel empty = new JLabel("没有找到符合条件的课程，换个关键词试试吧", SwingConstants.CENTER);
            empty.setFont(UiTheme.SECTION_FONT);
            empty.setForeground(UiTheme.TEXT_MUTED);
            cardGrid.add(empty, BorderLayout.CENTER);
        } else {
            fillCardRows(filtered);
        }
        cardGrid.revalidate();
        cardGrid.repaint();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private void fillCardRows(List<Course> courses) {
        cardGrid.setLayout(new BoxLayout(cardGrid, BoxLayout.Y_AXIS));
        for (int i = 0; i < courses.size(); i += 2) {
            JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(0, 190));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
            row.add(new CourseCard(courses.get(i), false, this::enroll));
            if (i + 1 < courses.size()) {
                row.add(new CourseCard(courses.get(i + 1), false, this::enroll));
            } else {
                JPanel filler = new JPanel();
                filler.setOpaque(false);
                row.add(filler);
            }
            cardGrid.add(row);
            if (i + 2 < courses.size()) {
                cardGrid.add(Box.createVerticalStrut(16));
            }
        }
    }

    private void enroll(Course course) {
        if (course.isFull()) {
            Dialogs.info(this, "该课程报名人数已满");
            return;
        }
        if (!Dialogs.confirm(this, "确定报名课程《" + course.getName() + "》吗？")) {
            return;
        }
        try {
            enrollmentService.enroll(member.getId(), course.getId());
            Dialogs.info(this, "报名成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
