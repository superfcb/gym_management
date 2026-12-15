package com.gym.ui.components;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 胶囊形状态标签。
 */
public class BadgeLabel extends JLabel {

    private static final long serialVersionUID = 1L;
    private final Color badgeColor;

    public BadgeLabel(String text, Color color) {
        super(text, SwingConstants.CENTER);
        this.badgeColor = color;
        setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        setForeground(color.darker());
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(mix(badgeColor, Color.WHITE, 0.84f));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    public static Color mix(Color first, Color second, float secondWeight) {
        float firstWeight = 1.0f - secondWeight;
        return new Color(
                Math.round(first.getRed() * firstWeight + second.getRed() * secondWeight),
                Math.round(first.getGreen() * firstWeight + second.getGreen() * secondWeight),
                Math.round(first.getBlue() * firstWeight + second.getBlue() * secondWeight));
    }
}
