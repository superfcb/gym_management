package com.gym;

import com.formdev.flatlaf.FlatLightLaf;
import com.gym.ui.Dialogs;
import com.gym.ui.LoginFrame;
import com.gym.ui.UiTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * 程序入口：健身房信息管理系统。
 */
public class Main {

    public static void main(String[] args) {
        installLookAndFeel();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            throwable.printStackTrace();
            SwingUtilities.invokeLater(() -> Dialogs.error(null,
                    "系统发生未处理的异常：" + throwable.getMessage()));
        });
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    private static void installLookAndFeel() {
        try {
            FlatLightLaf.setup();
            UiTheme.applyGlobalDefaults();
        } catch (Throwable error) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // 系统外观不可用时使用默认外观
            }
        }
    }
}
