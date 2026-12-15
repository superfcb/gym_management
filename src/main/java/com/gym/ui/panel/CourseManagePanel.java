package com.gym.ui.panel;

import com.gym.entity.Course;
import com.gym.service.CourseService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.RoundedPanel;
import com.gym.ui.dialog.CourseDialog;
import com.gym.util.CsvUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员课程管理面板。
 */
public class CourseManagePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final CourseService courseService = new CourseService();
    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Course> courses = new ArrayList<Course>();

    public CourseManagePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        RoundedPanel toolbar = UiTheme.card();
        toolbar.setLayout(new BorderLayout(10, 0));
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchField.setFont(UiTheme.TEXT_FONT);
        searchField.setPreferredSize(new java.awt.Dimension(260, 38));
        UiTheme.placeholder(searchField, "搜索课程名称、描述或时间");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.addActionListener(e -> loadCourses(searchField.getText()));
        searchPanel.add(searchField);
        JButton searchButton = UiTheme.normalButton("搜索");
        searchButton.addActionListener(e -> loadCourses(searchField.getText()));
        searchPanel.add(searchButton);
        toolbar.add(searchPanel, BorderLayout.WEST);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        JButton addButton = UiTheme.primaryButton("新增课程");
        addButton.addActionListener(e -> addCourse());
        JButton editButton = UiTheme.normalButton("修改课程");
        editButton.addActionListener(e -> editCourse());
        JButton deleteButton = UiTheme.normalButton("删除课程");
        deleteButton.addActionListener(e -> deleteCourse());
        JButton exportButton = UiTheme.normalButton("导出 CSV");
        exportButton.addActionListener(e -> exportCsv());
        JButton refreshButton = UiTheme.normalButton("刷新");
        refreshButton.addActionListener(e -> refresh());
        buttonBar.add(addButton);
        buttonBar.add(editButton);
        buttonBar.add(deleteButton);
        buttonBar.add(exportButton);
        buttonBar.add(refreshButton);
        toolbar.add(buttonBar, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"课程ID", "课程名称", "描述", "时间", "已报名", "上限", "状态"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiTheme.styleTable(table);
        UiTheme.columnWidths(table, 85, 190, 250, 150, 75, 70, 95);
        table.getColumnModel().getColumn(6).setCellRenderer(UiTheme.statusRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        RoundedPanel tableCard = UiTheme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(6, 6, 6, 6));
        tableCard.add(scrollPane, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        loadCourses("");
    }

    public void refresh() {
        loadCourses(searchField.getText());
    }

    private void exportCsv() {
        CsvUtil.exportTable(this, table, "courses");
    }

    private void loadCourses(String keyword) {
        try {
            courses = courseService.list(keyword == null ? "" : keyword.trim());
            tableModel.setRowCount(0);
            for (Course course : courses) {
                tableModel.addRow(new Object[]{
                        course.getId(),
                        course.getName(),
                        course.getDescription(),
                        course.getSchedule(),
                        course.getEnrolledCount(),
                        course.getCapacity(),
                        courseStatus(course)
                });
            }
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private String courseStatus(Course course) {
        if (course.getCapacity() <= 0) {
            return "未设置";
        }
        if (course.isFull()) {
            return "已满";
        }
        if (course.getRemaining() <= 3) {
            return "名额紧张";
        }
        return "可报名";
    }

    private Course selectedCourse() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Dialogs.info(this, "请先在表格中选择一门课程");
            return null;
        }
        return courses.get(table.convertRowIndexToModel(viewRow));
    }

    private void addCourse() {
        CourseDialog dialog = new CourseDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            courseService.create(dialog.getCourse());
            Dialogs.info(this, "课程新增成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void editCourse() {
        Course course = selectedCourse();
        if (course == null) {
            return;
        }
        CourseDialog dialog = new CourseDialog(SwingUtilities.getWindowAncestor(this), course);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            courseService.update(dialog.getCourse());
            Dialogs.info(this, "课程修改成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void deleteCourse() {
        Course course = selectedCourse();
        if (course == null) {
            return;
        }
        if (!Dialogs.confirm(this, "确定删除课程《" + course.getName() + "》吗？")) {
            return;
        }
        try {
            courseService.delete(course.getId());
            Dialogs.info(this, "课程已删除");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
