package com.gym.ui.components;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 圆形头像/图标：显示一个汉字或字母。
 */
public class AvatarLabel extends JLabel {

    private static final long serialVersionUID = 1L;
    private final Color background;

    public AvatarLabel(String text, Color background, int size) {
        super(text);
        this.background = background;
        setFont(new Font("Microsoft YaHei", Font.BOLD, Math.max(12, size / 3)));
        setForeground(Color.WHITE);
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int diameter = Math.min(getWidth(), getHeight());
        int x = (getWidth() - diameter) / 2;
        int y = (getHeight() - diameter) / 2;
        g2.setColor(background);
        g2.fillOval(x, y, diameter, diameter);

        g2.setColor(getForeground());
        g2.setFont(getFont());
        FontMetrics metrics = g2.getFontMetrics();
        String text = getText() == null ? "" : getText();
        int textX = x + (diameter - metrics.stringWidth(text)) / 2;
        int textY = y + (diameter - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString(text, textX, textY);
        g2.dispose();
    }
}
