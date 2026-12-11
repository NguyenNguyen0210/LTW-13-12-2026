package vn.iotstar.vd2;

import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class HeaderAdvice {
    private final UserRepository users;
    private final UserMapper mapper;

    public HeaderAdvice(UserRepository users, UserMapper mapper) {
        this.users = users;
        this.mapper = mapper;
    }

    @ModelAttribute
    void addHeader(Authentication authentication, Model model) {
        if (authentication != null) {
            users.findByUsernameIgnoreCase(authentication.getName())
                    .map(mapper::toDto).ifPresent(user -> model.addAttribute("currentUser", user));
        }
    }
}
