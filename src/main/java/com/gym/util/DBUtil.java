package com.gym.util;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC 连接工具类，读取 classpath 下的 db.properties。
 */
public final class DBUtil {

    private static String url;
    private static String username;
    private static String password;
    private static String driver = "com.mysql.cj.jdbc.Driver";
    private static String configError;
    private static boolean driverLoaded;

    static {
        try {
            InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties");
            if (in == null) {
                configError = "找不到数据库配置文件 db.properties";
            } else {
                Properties props = new Properties();
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                in.close();

                driver = props.getProperty("jdbc.driver", driver);
                url = props.getProperty("jdbc.url");
                username = props.getProperty("jdbc.username", "root");
                password = props.getProperty("jdbc.password", "");
                if (url == null || url.trim().length() == 0) {
                    configError = "db.properties 缺少 jdbc.url 配置";
                }
            }
        } catch (Exception e) {
            configError = "读取数据库配置失败：" + e.getMessage();
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        if (configError != null) {
            throw new SQLException(configError);
        }
        loadDriver();
        return DriverManager.getConnection(url, username, password);
    }

    private static synchronized void loadDriver() throws SQLException {
        if (driverLoaded) {
            return;
        }
        try {
            Class.forName(driver);
            driverLoaded = true;
        } catch (ClassNotFoundException e) {
            throw new SQLException("未找到 MySQL 驱动，请确认已引入 mysql-connector-j：" + driver, e);
        }
    }

    /**
     * 安静地关闭连接，避免 finally 中再次抛出异常。
     */
    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
                // 忽略关闭异常
            }
        }
    }
}
