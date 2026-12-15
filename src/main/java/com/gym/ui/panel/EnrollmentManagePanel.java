package com.gym.ui.panel;

import com.gym.entity.EnrollmentView;
import com.gym.service.EnrollmentService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.RoundedPanel;
import com.gym.util.CsvUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员预约管理面板：搜索、按状态筛选、删除异常预约。
 */
public class EnrollmentManagePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final EnrollmentService enrollmentService = new EnrollmentService();
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusBox = new JComboBox<String>(
            new String[]{"全部状态", "已报名", "已取消"});
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableContent = new JPanel(tableCards);
    private List<EnrollmentView> allEnrollments = new ArrayList<EnrollmentView>();
    private List<EnrollmentView> enrollments = new ArrayList<EnrollmentView>();

    public EnrollmentManagePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BACKGROUND);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        RoundedPanel toolbar = UiTheme.card();
        toolbar.setLayout(new BorderLayout(10, 0));
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        searchField.setFont(UiTheme.TEXT_FONT);
        searchField.setPreferredSize(new java.awt.Dimension(230, 38));
        UiTheme.placeholder(searchField, "搜索会员或课程名称");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        filters.add(searchField);
        statusBox.setFont(UiTheme.TEXT_FONT);
        statusBox.setPreferredSize(new java.awt.Dimension(120, 38));
        statusBox.addActionListener(e -> applyFilter());
        filters.add(statusBox);
        toolbar.add(filters, BorderLayout.WEST);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        JButton deleteButton = UiTheme.normalButton("删除预约");
        deleteButton.addActionListener(e -> deleteEnrollment());
        JButton exportButton = UiTheme.normalButton("导出 CSV");
        exportButton.addActionListener(e -> exportCsv());
        JButton refreshButton = UiTheme.normalButton("刷新");
        refreshButton.addActionListener(e -> refresh());
        buttonBar.add(deleteButton);
        buttonBar.add(exportButton);
        buttonBar.add(refreshButton);
        toolbar.add(buttonBar, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"预约ID", "会员", "课程", "预约时间", "状态"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiTheme.styleTable(table);
        UiTheme.columnWidths(table, 75, 150, 230, 170, 110);
        table.getColumnModel().getColumn(4).setCellRenderer(UiTheme.statusRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        RoundedPanel tableCard = UiTheme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(6, 6, 6, 6));
        tableContent.setOpaque(false);
        tableContent.add(scrollPane, "table");
        tableContent.add(buildEmptyState(), "empty");
        tableCard.add(tableContent, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        loadEnrollments();
    }

    private JPanel buildEmptyState() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(true);
        panel.setBackground(java.awt.Color.WHITE);
        JLabel label = new JLabel("暂无预约记录", javax.swing.SwingConstants.CENTER);
        label.setFont(UiTheme.SECTION_FONT);
        label.setForeground(UiTheme.TEXT_MUTED);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        loadEnrollments();
    }

    private void exportCsv() {
        CsvUtil.exportTable(this, table, "enrollments");
    }

    private void loadEnrollments() {
        try {
            allEnrollments = enrollmentService.listAll();
            applyFilter();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void applyFilter() {
        String keyword = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = (String) statusBox.getSelectedItem();
        enrollments = new ArrayList<EnrollmentView>();
        tableModel.setRowCount(0);
        for (EnrollmentView view : allEnrollments) {
            boolean keywordMatch = keyword.isEmpty()
                    || (view.getMemberName() != null && view.getMemberName().toLowerCase().contains(keyword))
                    || (view.getCourseName() != null && view.getCourseName().toLowerCase().contains(keyword));
            boolean statusMatch = status == null || "全部状态".equals(status)
                    || status.equals(view.getStatus());
            if (keywordMatch && statusMatch) {
                enrollments.add(view);
                tableModel.addRow(new Object[]{
                        view.getId(),
                        view.getMemberName(),
                        view.getCourseName(),
                        view.getEnrollDate() == null ? "" : view.getEnrollDate().format(DATE_TIME_FORMATTER),
                        view.getStatus()
                });
            }
        }
        tableCards.show(tableContent, tableModel.getRowCount() == 0 ? "empty" : "table");
    }

    private void deleteEnrollment() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Dialogs.info(this, "请先在表格中选择一条预约记录");
            return;
        }
        EnrollmentView view = enrollments.get(table.convertRowIndexToModel(viewRow));
        if (!Dialogs.confirm(this, "确定删除「" + view.getMemberName()
                + "」对课程《" + view.getCourseName() + "》的预约吗？")) {
            return;
        }
        try {
            enrollmentService.delete(view.getId());
            Dialogs.info(this, "预约已删除");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
