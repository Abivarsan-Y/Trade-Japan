package com.tradejapan.common.config;

import com.tradejapan.users.model.AuthProvider;
import com.tradejapan.users.model.Role;
import com.tradejapan.users.model.User;
import com.tradejapan.users.model.UserStatus;
import com.tradejapan.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs once at startup and creates the first Super Admin account if it does not exist yet.
 * (The page texts and FAQs are NOT created here: they are written in data.sql.)
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JdbcTemplate jdbcTemplate;

    // set in application.properties; put your own value in local.properties
    @Value("${app.superadmin.password:superadmin123}")
    private String superAdminPassword;

    @Override
    public void run(String... args) throws Exception {
        ensureUserSettingsColumns();
        if (userRepository.findByEmail("superadmin@example.com").isEmpty()) {
            User sa = new User();
            sa.setEmail("superadmin@example.com");
            sa.setPassword(passwordEncoder.encode(superAdminPassword));
            sa.setFirstName("Super");
            sa.setLastName("Admin");
            sa.setWhatsappNo("+81-80-9876-5432");
            sa.setRole(Role.ROLE_SUPER_ADMIN);
            sa.setStatus(UserStatus.ACTIVE);
            sa.setAuthProvider(AuthProvider.LOCAL);
            userRepository.save(sa);
        }
    }

    /** Backfills new user-settings columns onto pre-existing MySQL databases without dropping data. */
    private void ensureUserSettingsColumns() {
        addColumnIfMissing("preferred_country", "VARCHAR(100) NULL");
        addColumnIfMissing("preferred_currency", "VARCHAR(10) NOT NULL DEFAULT 'USD'");
        addColumnIfMissing("email_notifications", "BOOLEAN NOT NULL DEFAULT TRUE");
        addColumnIfMissing("whatsapp_notifications", "BOOLEAN NOT NULL DEFAULT TRUE");
    }

    private void addColumnIfMissing(String columnName, String definition) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = ?",
                Integer.class, columnName);
        if (count != null && count == 0) {
            jdbcTemplate.execute("ALTER TABLE users ADD COLUMN " + columnName + " " + definition);
        }
    }
}
