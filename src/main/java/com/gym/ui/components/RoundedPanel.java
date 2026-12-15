package com.gym.ui.components;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * 圆角背景面板，用于卡片、图标容器等。
 */
public class RoundedPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final int arc;
    private Color fillColor;
    private Color borderColor;

    public RoundedPanel(int arc, Color fillColor, Color borderColor) {
        this(new BorderLayout(), arc, fillColor, borderColor);
    }

    public RoundedPanel(LayoutManager layout, int arc, Color fillColor, Color borderColor) {
        super(layout);
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setFillColor(Color color) {
        this.fillColor = color;
        repaint();
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth() - 1;
        int height = getHeight() - 1;
        if (fillColor != null) {
            g2.setColor(fillColor);
            g2.fillRoundRect(0, 0, width, height, arc, arc);
        }
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width, height, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
