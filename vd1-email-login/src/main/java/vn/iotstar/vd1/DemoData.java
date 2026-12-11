package vn.iotstar.vd1;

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
            users.save(new User("admin@example.test", encoder.encode("DemoAdmin123!"),
                    "Quản trị viên", true, admin));
            users.save(new User("user01@example.test", encoder.encode("DemoUser123!"),
                    "Nguyễn Hữu Trung", true, member));
        };
    }
}
