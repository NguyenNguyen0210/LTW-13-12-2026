package vn.iotstar.vd3;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
class DemoData {
    @Bean
    CommandLineRunner seed(RoleRepository roles, UserRepository users, ProductRepository products,
                           PasswordEncoder encoder, Environment env,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            Role adminRole = roles.findByName("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            Role memberRole = roles.findByName("USER").orElseGet(() -> roles.save(new Role("USER")));
            if (env.acceptsProfiles(Profiles.of("demo"))) {
                users.save(new User("admin01", "admin@example.test", encoder.encode("DemoAdmin123!"),
                        "Quản trị viên", true, adminRole));
                User member = users.save(new User("user01", "user01@example.test", encoder.encode("DemoUser123!"),
                        "Nguyễn Hữu Trung", true, memberRole));
                products.save(new Product("Bàn phím cơ", "Sản phẩm minh họa", new BigDecimal("750000"), member));
                products.save(new Product("Tai nghe", "Sản phẩm minh họa", new BigDecimal("420000"), member));
            } else if (!adminEmail.isBlank() && users.findByUsernameIgnoreCase("admin01").isEmpty()) {
                if (!AccountService.validPassword(adminPassword)) {
                    throw new IllegalArgumentException("ADMIN_PASSWORD cần ít nhất 8 ký tự và tối đa 72 byte.");
                }
                users.save(new User("admin01", AccountService.normalizeEmail(adminEmail), encoder.encode(adminPassword),
                        "Quản trị viên", true, adminRole));
            }
        };
    }
}
