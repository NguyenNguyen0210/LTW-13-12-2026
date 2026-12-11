package vn.iotstar.vd1;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/")
    String home(Model model) {
        model.addAttribute("heading", "Trang chủ");
        return "home";
    }

    @GetMapping("/dashboard")
    String admin(Model model) {
        model.addAttribute("heading", "Trang quản trị");
        return "home";
    }
}
