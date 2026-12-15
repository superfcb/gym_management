package com.gym.ui;

import com.gym.ui.components.BadgeLabel;
import com.gym.ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.Rectangle;

/**
 * 界面统一配色、字体与控件样式。
 */
public final class UiTheme {

    // ---------- 品牌色 ----------
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_DARK = new Color(0x1E3A8A);
    public static final Color PRIMARY_SOFT = new Color(0xDBEAFE);
    public static final Color ACCENT = new Color(0xF97316);
    public static final Color ORANGE = ACCENT;
    public static final Color BACKGROUND = new Color(0xF1F5F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SIDEBAR = new Color(0x0F172A);
    public static final Color SIDEBAR_HOVER = new Color(0x1E293B);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color TEXT_MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color ROW_ALT = new Color(0xF8FAFC);
    public static final Color SUCCESS = new Color(0x10B981);
    public static final Color WARNING = new Color(0xF59E0B);
    public static final Color DANGER = new Color(0xEF4444);
    public static final Color INFO = new Color(0x0EA5E9);

    // ---------- 字体 ----------
    public static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 30);
    public static final Font SUBTITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 22);
    public static final Font SECTION_FONT = new Font("Microsoft YaHei", Font.BOLD, 17);
    public static final Font TEXT_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Microsoft YaHei", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 12);
    public static final Font SMALL_BOLD_FONT = new Font("Microsoft YaHei", Font.BOLD, 12);
    public static final Font NUMBER_FONT = new Font("Microsoft YaHei", Font.BOLD, 28);

    private UiTheme() {
    }

    /**
     * 在 FlatLaf 启动后设置全局默认值；即使 FlatLaf 不可用也不会影响业务代码。
     */
    public static void applyGlobalDefaults() {
        put("defaultFont", TEXT_FONT);
        put("Button.arc", 12);
        put("Component.arc", 14);
        put("TextComponent.arc", 10);
        put("TabbedPane.tabArc", 12);
        put("TabbedPane.selectedBackground", SURFACE);
        put("Table.rowHeight", 38);
        put("Table.showHorizontalLines", true);
        put("Table.showVerticalLines", false);
        put("Table.intercellSpacing", new Dimension(0, 1));
        put("Table.selectionBackground", PRIMARY_SOFT);
        put("Table.selectionForeground", TEXT);
        put("TableHeader.background", new Color(0xF8FAFC));
        put("TableHeader.font", BOLD_FONT);
        put("TableHeader.height", 40);
        put("ScrollBar.width", 12);
        put("PasswordField.showRevealButton", true);
        put("Component.focusWidth", 1);
        put("Component.innerFocusWidth", 1);
        put("Component.focusColor", PRIMARY);
        put("OptionPane.messageFont", TEXT_FONT);
        put("OptionPane.buttonFont", TEXT_FONT);
    }

    private static void put(String key, Object value) {
        UIManager.put(key, value);
    }

    public static RoundedPanel card() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(), 18, SURFACE, BORDER);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        return panel;
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL_FONT);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    public static JButton primaryButton(String text) {
        return coloredButton(text, PRIMARY);
    }

    public static JButton dangerButton(String text) {
        return coloredButton(text, DANGER);
    }

    public static JButton accentButton(String text) {
        return coloredButton(text, ACCENT);
    }

    private static JButton coloredButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 18, 9, 18));
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    public static JButton normalButton(String text) {
        JButton button = new JButton(text);
        button.setFont(TEXT_FONT);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    public static JButton ghostButton(String text) {
        JButton button = new JButton(text);
        button.setFont(TEXT_FONT);
        button.setForeground(PRIMARY);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(4, 8, 4, 8));
        return button;
    }

    public static void styleTable(JTable table) {
        table.setFont(TEXT_FONT);
        table.setRowHeight(38);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xF1F5F9));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(Object.class, new StripeRenderer());

        JTableHeader header = table.getTableHeader();
        header.setFont(BOLD_FONT);
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setFont(BOLD_FONT);
                label.setForeground(TEXT_MUTED);
                label.setBackground(new Color(0xF8FAFC));
                label.setOpaque(true);
                label.setBorder(new EmptyBorder(0, 12, 0, 12));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });
    }

    /**
     * 状态列渲染器：把文字显示成彩色胶囊标签。
     */
    public static TableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                String text = value == null ? "" : value.toString();
                JPanel wrapper = new JPanel(new GridBagLayout());
                wrapper.setOpaque(true);
                wrapper.setBackground(isSelected ? table.getSelectionBackground()
                        : (row % 2 == 0 ? Color.WHITE : ROW_ALT));
                wrapper.add(new BadgeLabel(text, statusColor(text)));
                return wrapper;
            }
        };
    }

    public static Color statusColor(String status) {
        if (status == null) {
            return INFO;
        }
        if (status.contains("可用") || status.contains("已报名") || status.contains("可报名")
                || status.contains("正常") || status.contains("充足")) {
            return SUCCESS;
        }
        if (status.contains("维修") || status.contains("紧张")) {
            return WARNING;
        }
        if (status.contains("报废") || status.contains("已满") || status.contains("取消")
                || status.contains("删除") || status.contains("失效")) {
            return DANGER;
        }
        return INFO;
    }

    /**
     * 表格斑马纹 + 内边距。
     */
    public static class StripeRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            label.setFont(TEXT_FONT);
            label.setBorder(new EmptyBorder(0, 12, 0, 12));
            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setForeground(table.getSelectionForeground());
            } else {
                label.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                label.setForeground(TEXT);
            }
            return label;
        }
    }

    /**
     * 统一给输入框设置占位文字。
     */
    public static void placeholder(JComponent component, String text) {
        component.putClientProperty("JTextField.placeholderText", text);
    }

    /**
     * 给 JTable 模型设置常用列宽；越界会自动忽略。
     */
    public static void columnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static void styleField(javax.swing.JTextField field) {
        field.setFont(TEXT_FONT);
        field.setPreferredSize(new Dimension(220, 38));
    }

    /**
     * 按屏幕可用区域调整窗口大小并居中，避免小屏幕下窗口超出显示范围。
     */
    public static void fitWindow(javax.swing.JFrame frame, int preferredWidth, int preferredHeight) {
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(preferredWidth, Math.max(760, bounds.width - 20));
        int height = Math.min(preferredHeight, Math.max(520, bounds.height - 20));
        frame.setSize(width, height);
        frame.setLocation(bounds.x + (bounds.width - width) / 2,
                bounds.y + (bounds.height - height) / 2);
    }

    /**
     * 给 Swing 窗口设置健身图标；Windows 任务栏、Alt+Tab 和窗口标题栏都会使用它。
     */
    public static void applyWindowIcon(javax.swing.JFrame frame) {
        try (java.io.InputStream in = UiTheme.class.getResourceAsStream("/com/gym/ui/gym-fit.png")) {
            if (in == null) {
                return;
            }
            java.awt.image.BufferedImage base = javax.imageio.ImageIO.read(in);
            if (base == null) {
                return;
            }
            int[] sizes = {16, 20, 24, 32, 40, 48, 64, 128, 256};
            java.util.List<java.awt.Image> icons = new java.util.ArrayList<java.awt.Image>();
            for (int size : sizes) {
                java.awt.image.BufferedImage scaled = new java.awt.image.BufferedImage(
                        size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                java.awt.Graphics2D graphics = scaled.createGraphics();
                graphics.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                graphics.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING,
                        java.awt.RenderingHints.VALUE_RENDER_QUALITY);
                graphics.drawImage(base, 0, 0, size, size, null);
                graphics.dispose();
                icons.add(scaled);
            }
            frame.setIconImages(icons);
        } catch (Exception ignored) {
            // 图标加载失败不影响程序运行
        }
    }
}
