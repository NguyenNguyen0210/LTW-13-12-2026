package vn.iotstar.vd2;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("sqlserver")
class SqlServerData {
    @Bean
    CommandLineRunner seedRoles(RoleRepository roles, UserRepository users, PasswordEncoder encoder,
                                @Value("${ADMIN_EMAIL:}") String email,
                                @Value("${ADMIN_PASSWORD:}") String password) {
        return args -> {
            Role admin = roles.findByName("ADMIN").orElseGet(() -> roles.save(new Role("ADMIN")));
            roles.findByName("USER").orElseGet(() -> roles.save(new Role("USER")));
            String address = email.strip().toLowerCase(Locale.ROOT);
            if (!address.isBlank() && users.findByUsernameIgnoreCase("admin01").isEmpty()) {
                if (password.isBlank() || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                    throw new IllegalArgumentException("ADMIN_PASSWORD cần ít nhất 8 ký tự và tối đa 72 byte.");
                }
                users.save(new User("admin01", address, encoder.encode(password),
                        "Quản trị viên", null, true, admin));
            }
        };
    }
}
