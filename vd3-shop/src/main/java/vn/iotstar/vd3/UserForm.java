package vn.iotstar.vd3;

import jakarta.validation.constraints.*;
import java.util.Locale;

public record UserForm(
        @NotBlank @Pattern(regexp = "[a-zA-Z0-9][a-zA-Z0-9_.-]{2,49}") String username,
        @NotBlank @Email @Size(max = 150) String email,
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Pattern(regexp = "USER|ADMIN") String roleName,
        boolean enabled) {
    String normalizedUsername() { return username.strip().toLowerCase(Locale.ROOT); }
    String normalizedEmail() { return AccountService.normalizeEmail(email); }

    static UserForm from(UserDTO user) {
        return new UserForm(user.username(), user.email(), user.fullName(), user.roleName(), user.enabled());
    }
}
