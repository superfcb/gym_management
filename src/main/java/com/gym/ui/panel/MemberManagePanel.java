package com.gym.ui.panel;

import com.gym.entity.Member;
import com.gym.service.MemberService;
import com.gym.service.ServiceException;
import com.gym.ui.Dialogs;
import com.gym.ui.UiTheme;
import com.gym.ui.components.RoundedPanel;
import com.gym.ui.dialog.MemberDialog;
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
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * 管理员会员管理面板。
 */
public class MemberManagePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final MemberService memberService = new MemberService();
    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Member> members = new ArrayList<Member>();

    public MemberManagePanel() {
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
        UiTheme.placeholder(searchField, "搜索用户名、姓名或手机号");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.addActionListener(e -> loadMembers(searchField.getText()));
        searchPanel.add(searchField);
        JButton searchButton = UiTheme.normalButton("搜索");
        searchButton.addActionListener(e -> loadMembers(searchField.getText()));
        searchPanel.add(searchButton);
        toolbar.add(searchPanel, BorderLayout.WEST);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonBar.setOpaque(false);
        JButton addButton = UiTheme.primaryButton("新增会员");
        addButton.addActionListener(e -> addMember());
        JButton editButton = UiTheme.normalButton("修改会员");
        editButton.addActionListener(e -> editMember());
        JButton deleteButton = UiTheme.normalButton("删除会员");
        deleteButton.addActionListener(e -> deleteMember());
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
                new Object[]{"会员ID", "用户名", "姓名", "手机号", "邮箱"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiTheme.styleTable(table);
        UiTheme.columnWidths(table, 70, 140, 140, 160, 240);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        RoundedPanel tableCard = UiTheme.card();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(6, 6, 6, 6));
        tableCard.add(scrollPane, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        loadMembers("");
    }

    public void refresh() {
        loadMembers(searchField.getText());
    }

    private void exportCsv() {
        CsvUtil.exportTable(this, table, "members");
    }

    private void loadMembers(String keyword) {
        try {
            members = memberService.list(keyword == null ? "" : keyword.trim());
            tableModel.setRowCount(0);
            for (Member member : members) {
                tableModel.addRow(new Object[]{
                        member.getId(),
                        member.getUsername(),
                        member.getName(),
                        member.getPhone(),
                        member.getEmail()
                });
            }
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private Member selectedMember() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            Dialogs.info(this, "请先在表格中选择一位会员");
            return null;
        }
        return members.get(table.convertRowIndexToModel(viewRow));
    }

    private void addMember() {
        MemberDialog dialog = new MemberDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            memberService.create(dialog.getMember());
            Dialogs.info(this, "会员新增成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void editMember() {
        Member member = selectedMember();
        if (member == null) {
            return;
        }
        MemberDialog dialog = new MemberDialog(SwingUtilities.getWindowAncestor(this), member);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) {
            return;
        }
        try {
            memberService.update(dialog.getMember());
            Dialogs.info(this, "会员修改成功");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }

    private void deleteMember() {
        Member member = selectedMember();
        if (member == null) {
            return;
        }
        if (!Dialogs.confirm(this, "确定删除会员《" + member.getDisplayName() + "》吗？")) {
            return;
        }
        try {
            memberService.delete(member.getId());
            Dialogs.info(this, "会员已删除");
            refresh();
        } catch (ServiceException ex) {
            Dialogs.error(this, ex.getMessage());
        }
    }
}
