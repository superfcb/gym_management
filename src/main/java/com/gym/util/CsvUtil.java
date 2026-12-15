package com.gym.util;

import com.gym.ui.Dialogs;

import javax.swing.JFileChooser;
import javax.swing.JTable;
import java.awt.Component;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * 把 JTable 当前显示的内容导出为 CSV（UTF-8 BOM，Excel 可直接打开）。
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static void exportTable(Component parent, JTable table, String baseName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("导出为 CSV");
        chooser.setSelectedFile(new File(baseName + "_" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }
        try {
            writeTable(table, file);
            Dialogs.info(parent, "导出成功：\n" + file.getAbsolutePath());
        } catch (IOException e) {
            Dialogs.error(parent, "导出失败：" + e.getMessage());
        }
    }

    public static void writeTable(JTable table, File file) throws IOException {
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            for (int column = 0; column < table.getColumnCount(); column++) {
                if (column > 0) {
                    writer.write(',');
                }
                writer.write(escape(table.getColumnName(column)));
            }
            writer.write("\r\n");
            for (int row = 0; row < table.getRowCount(); row++) {
                for (int column = 0; column < table.getColumnCount(); column++) {
                    if (column > 0) {
                        writer.write(',');
                    }
                    Object value = table.getValueAt(row, column);
                    writer.write(escape(value == null ? "" : value.toString()));
                }
                writer.write("\r\n");
            }
        }
    }

    private static String escape(String value) {
        String text = value == null ? "" : value;
        if (text.indexOf(',') >= 0 || text.indexOf('"') >= 0
                || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
