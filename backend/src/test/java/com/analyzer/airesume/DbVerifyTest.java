package com.analyzer.airesume;

import com.analyzer.airesume.entity.User;
import com.analyzer.airesume.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DbVerifyTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void verifyDatabaseAndTables() throws Exception {
        assertNotNull(dataSource);
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("==================================================");
            System.out.println("DATABASE CONNECTION TEST SUCCESSFUL!");
            System.out.println("Database Product Name: " + connection.getMetaData().getDatabaseProductName());
            System.out.println("Database Product Version: " + connection.getMetaData().getDatabaseProductVersion());
            System.out.println("Database URL: " + connection.getMetaData().getURL());
            System.out.println("==================================================");

            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getTables(connection.getCatalog(), null, "%", new String[]{"TABLE"})) {
                System.out.println("Tables created automatically in database:");
                List<String> tables = new ArrayList<>();
                while (rs.next()) {
                    String tableName = rs.getString("TABLE_NAME");
                    tables.add(tableName);
                    System.out.println("- " + tableName);
                }
                System.out.println("Total Tables: " + tables.size());
                System.out.println("==================================================");
            }
        }
    }

    @Test
    public void verifyUserStorageAndBCrypt() {
        Optional<User> userOpt = userRepository.findByEmail("test@test.com");
        assertTrue(userOpt.isPresent(), "User test@test.com should exist in the database after registration");

        User user = userOpt.get();
        System.out.println("==================================================");
        System.out.println("VERIFYING USER STORAGE IN DATABASE:");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Name: " + user.getName());
        System.out.println("User Email: " + user.getEmail());
        System.out.println("User Role: " + user.getRole());
        System.out.println("Hashed Password: " + user.getPassword());
        System.out.println("==================================================");

        assertNotNull(user.getPassword());
        assertTrue(user.getPassword().startsWith("$2a$") || user.getPassword().startsWith("$2b$") || user.getPassword().startsWith("$2y$"),
                "Password must be hashed with BCrypt (usually starts with $2a$, $2y$ or $2b$)");
    }
}
