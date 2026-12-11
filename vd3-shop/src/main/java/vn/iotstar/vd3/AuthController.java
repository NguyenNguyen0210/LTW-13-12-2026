package vn.iotstar.vd3;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Validated
class AuthController {
    private final AccountService accounts;

    AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/register")
    String register() { return "register"; }

    @PostMapping("/register")
    String register(@RequestParam @Email @NotBlank @Size(max = 150) String email,
                    RedirectAttributes redirect) {
        try {
            accounts.register(email);
        } catch (DataIntegrityViolationException ignored) {
            // A simultaneous request already registered the same address.
        } catch (MailException exception) {
            redirect.addFlashAttribute("error", "Tạm thời chưa gửi được email. Vui lòng thử lại.");
            return "redirect:/register";
        }
        redirect.addAttribute("email", AccountService.normalizeEmail(email));
        redirect.addFlashAttribute("notice", "Nếu địa chỉ có thể đăng ký, mã OTP đã được gửi.");
        return "redirect:/verify-otp";
    }

    @GetMapping("/verify-otp")
    String verify(@RequestParam(defaultValue = "") String email, Model model) {
        return otpPage(model, email, true);
    }

    @PostMapping("/verify-otp")
    String verify(@RequestParam @Email @NotBlank @Size(max = 150) String email,
                  @RequestParam String otp, @RequestParam String password,
                  @RequestParam String username, @RequestParam String fullName,
                  Model model, RedirectAttributes redirect) {
        model.addAttribute("username", username);
        model.addAttribute("fullName", fullName);
        if (!username.matches("[a-zA-Z0-9][a-zA-Z0-9_.-]{2,49}") || fullName.isBlank() || fullName.length() > 150) {
            model.addAttribute("error", "Ki?m tra username v? h? t?n.");
            return otpPage(model, email, true);
        }
        return confirm(email, otp, password, username, fullName, true, model, redirect);
    }

    @PostMapping("/resend-register-otp")
    String resend(@RequestParam @Email @NotBlank @Size(max = 150) String email, RedirectAttributes redirect) {
        try {
            accounts.resend(email);
            redirect.addFlashAttribute("notice", "Mã mới được gửi khi yêu cầu hợp lệ. Mỗi lần gửi cách nhau 60 giây.");
        } catch (MailException exception) {
            redirect.addFlashAttribute("error", "Tạm thời chưa gửi được email. Vui lòng thử lại.");
        }
        redirect.addAttribute("email", email);
        return "redirect:/verify-otp";
    }

    @GetMapping("/forgot-password")
    String forgot() { return "forgot"; }

    @PostMapping("/forgot-password")
    String forgot(@RequestParam @Email @NotBlank @Size(max = 150) String email, RedirectAttributes redirect) {
        try {
            accounts.forgot(email);
        } catch (MailException ignored) {
            // The public response is independent of whether the account exists.
        }
        redirect.addAttribute("email", email);
        redirect.addFlashAttribute("notice", "Nếu tài khoản đang hoạt động, mã OTP đã được gửi.");
        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    String reset(@RequestParam(defaultValue = "") String email, Model model) {
        return otpPage(model, email, false);
    }

    @PostMapping("/reset-password")
    String reset(@RequestParam @Email @NotBlank @Size(max = 150) String email,
                 @RequestParam String otp, @RequestParam String password, Model model,
                 RedirectAttributes redirect) {
        return confirm(email, otp, password, null, null, false, model, redirect);
    }

    private String confirm(String email, String code, String password, String username, String fullName, boolean registration,
                           Model model, RedirectAttributes redirect) {
        if (!AccountService.validPassword(password)) {
            model.addAttribute("error", "Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte.");
            return otpPage(model, email, registration);
        }
        OtpToken.Purpose purpose = registration ? OtpToken.Purpose.REGISTER : OtpToken.Purpose.RESET;
        boolean confirmed;
        try {
            confirmed = accounts.confirm(email, code, password, username, fullName, purpose);
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("error", "Username ?? ???c s? d?ng.");
            return otpPage(model, email, registration);
        }
        if (!confirmed) {
            model.addAttribute("error", "Mã OTP không hợp lệ, đã hết hạn hoặc hết lượt thử.");
            return otpPage(model, email, registration);
        }
        redirect.addFlashAttribute("notice", registration ? "Tài khoản đã được kích hoạt." : "Mật khẩu đã được đổi.");
        return "redirect:/login";
    }

    private String otpPage(Model model, String email, boolean registration) {
        model.addAttribute("email", email);
        model.addAttribute("registration", registration);
        model.addAttribute("action", registration ? "/verify-otp" : "/reset-password");
        return "otp";
    }
}
