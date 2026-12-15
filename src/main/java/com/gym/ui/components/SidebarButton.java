package com.gym.ui.components;

import com.gym.ui.UiTheme;

import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 侧边栏导航按钮：选中时显示圆角底色和左侧亮色指示条。
 */
public class SidebarButton extends JToggleButton {

    private static final long serialVersionUID = 1L;
    private static final Color NORMAL_TEXT = new Color(0xCBD5E1);

    public SidebarButton(String text) {
        super(text);
        setFont(UiTheme.BOLD_FONT);
        setForeground(NORMAL_TEXT);
        setHorizontalAlignment(SwingConstants.LEFT);
        setBorder(new EmptyBorder(13, 24, 13, 16));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);
        setForeground(selected ? Color.WHITE : NORMAL_TEXT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isSelected()) {
            g2.setColor(UiTheme.SIDEBAR_HOVER);
            g2.fillRoundRect(10, 5, getWidth() - 20, getHeight() - 10, 14, 14);
            g2.setColor(new Color(0x38BDF8));
            g2.fillRoundRect(10, 12, 4, getHeight() - 24, 4, 4);
        } else if (getModel().isRollover()) {
            g2.setColor(new Color(30, 41, 59, 150));
            g2.fillRoundRect(10, 5, getWidth() - 20, getHeight() - 10, 14, 14);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
