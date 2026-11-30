package com.example.fuyuan.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class DatabaseMigration implements ApplicationRunner {
    private static final String OPERATOR_PASSWORD_MD5 = "e10adc3949ba59abbe56e057f20f883e";

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseMigration(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) throws SQLException {
        createMissingTables();
        if (!hasAdminRoleColumn()) {
            jdbcTemplate.execute("ALTER TABLE admin_user ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'ADMIN'");
        }
        Integer operators = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admin_user WHERE username = 'operator'", Integer.class);
        if (operators == null || operators == 0) {
            jdbcTemplate.update("INSERT INTO admin_user(username, password_hash, role) VALUES (?, ?, ?)",
                    "operator", OPERATOR_PASSWORD_MD5, "OPERATOR");
        }
    }

    private void createMissingTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS health_record (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "pet_id BIGINT NOT NULL, " +
                "record_type VARCHAR(30) NOT NULL, " +
                "record_date DATE NOT NULL, " +
                "title VARCHAR(100) NOT NULL, " +
                "description TEXT, " +
                "cost DECIMAL(10, 2) DEFAULT 0, " +
                "hospital VARCHAR(100), " +
                "next_due_date DATE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS care_reminder (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "pet_id BIGINT NOT NULL, " +
                "reminder_type VARCHAR(30) NOT NULL, " +
                "title VARCHAR(100) NOT NULL, " +
                "due_date DATE NOT NULL, " +
                "status INT DEFAULT 0, " +
                "notes VARCHAR(500), " +
                "completed_at TIMESTAMP NULL DEFAULT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
    }


    private boolean hasAdminRoleColumn() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet columns = metadata.getColumns(null, null, null, null)) {
                while (columns.next()) {
                    String table = columns.getString("TABLE_NAME");
                    String column = columns.getString("COLUMN_NAME");
                    if ("admin_user".equalsIgnoreCase(table) && "role".equalsIgnoreCase(column)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
