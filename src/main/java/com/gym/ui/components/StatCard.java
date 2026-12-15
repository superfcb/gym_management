package com.gym.ui.components;

import com.gym.ui.UiTheme;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

/**
 * 概览页数字卡片。
 */
public class StatCard extends RoundedPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel valueLabel = new JLabel("0");
    private final JLabel hintLabel = new JLabel(" ");

    public StatCard(String icon, String title, String value, String hint, Color accent) {
        super(new BorderLayout(14, 0), 18, Color.WHITE, UiTheme.BORDER);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        RoundedPanel iconPanel = new RoundedPanel(new BorderLayout(), 24, accent, null);
        iconPanel.setPreferredSize(new Dimension(48, 48));
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(UiTheme.SECTION_FONT);
        iconLabel.setForeground(Color.WHITE);
        iconPanel.add(iconLabel, BorderLayout.CENTER);
        add(iconPanel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiTheme.SMALL_FONT);
        titleLabel.setForeground(UiTheme.TEXT_MUTED);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        valueLabel.setFont(UiTheme.NUMBER_FONT);
        valueLabel.setForeground(UiTheme.TEXT);
        valueLabel.setText(value);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);

        hintLabel.setFont(UiTheme.SMALL_FONT);
        hintLabel.setForeground(UiTheme.TEXT_MUTED);
        hintLabel.setText(hint);
        hintLabel.setAlignmentX(LEFT_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(valueLabel);
        textPanel.add(hintLabel);
        add(textPanel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setHint(String hint) {
        hintLabel.setText(hint);
    }
}
