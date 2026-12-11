package vn.iotstar.vd2;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("demo")
public class DemoData {
    @Bean
    CommandLineRunner seed(RoleRepository roles, UserRepository users, PasswordEncoder encoder) {
        return args -> {
            Role admin = roles.save(new Role("ADMIN"));
            Role member = roles.save(new Role("USER"));
            users.save(new User("admin01", "admin@example.test", encoder.encode("DemoAdmin123!"),
                    "Quản trị viên", null, true, admin));
            users.save(new User("user01", "user01@example.test", encoder.encode("DemoUser123!"),
                    "Nguyễn Hữu Trung", "/images/user.png", true, member));
        };
    }
}
