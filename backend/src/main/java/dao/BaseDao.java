package dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

/**
 * 数据库基础操作类
 */
public class BaseDao {
    private static final Logger logger = LoggerFactory.getLogger(BaseDao.class);
    private static String DRIVER;
    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;

    static {
        try {
            // 优先从环境变量读取（Docker环境）
            String envUrl = System.getenv("DB_URL");
            String envUsername = System.getenv("DB_USERNAME");
            String envPassword = System.getenv("DB_PASSWORD");
            
            if (envUrl != null && !envUrl.isEmpty()) {
                // Docker环境：使用环境变量
                DRIVER = "com.mysql.cj.jdbc.Driver";
                URL = envUrl;
                USERNAME = envUsername;
                PASSWORD = envPassword;
            } else {
                // 本地环境：从配置文件读取
                Properties props = new Properties();
                InputStream is = BaseDao.class.getClassLoader().getResourceAsStream("db.properties");
                if (is != null) {
                    props.load(is);
                    DRIVER = props.getProperty("driver", "com.mysql.cj.jdbc.Driver");
                    URL = props.getProperty("url");
                    USERNAME = props.getProperty("username");
                    PASSWORD = props.getProperty("password");
                    is.close();
                } else {
                    // 默认配置
                    DRIVER = "com.mysql.cj.jdbc.Driver";
                    URL = "jdbc:mysql://localhost:3306/meeting_room_db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&characterEncoding=utf8";
                    USERNAME = "root";
                    PASSWORD = "root123";
                }
            }
            Class.forName(DRIVER);
        } catch (ClassNotFoundException | IOException e) {
            throw new RuntimeException("数据库初始化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取数据库连接
     */
    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * 释放数据库资源（按照 ResultSet -> Statement -> Connection 的顺序关闭）
     */
    protected void closeAll(Connection conn, Statement stmt, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                logger.warn("关闭ResultSet失败", e);
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                logger.warn("关闭Statement失败", e);
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                logger.warn("关闭Connection失败", e);
            }
        }
    }

    public static Connection getStaticConnection() throws SQLException {
        return new BaseDao().getConnection();
    }

    public static void closeStaticResources(Connection conn, Statement stmt, ResultSet rs) {
        new BaseDao().closeAll(conn, stmt, rs);
    }
}
