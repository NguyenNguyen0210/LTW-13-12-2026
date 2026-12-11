package vn.iotstar.vd3;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class AccountService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final OtpTokenRepository tokens;
    private final OtpDelivery delivery;
    private final PasswordEncoder encoder;
    private final SessionExpiry sessions;
    private final SecureRandom random = new SecureRandom();

    AccountService(UserRepository users, RoleRepository roles, OtpTokenRepository tokens,
                   OtpDelivery delivery, PasswordEncoder encoder, SessionExpiry sessions) {
        this.users = users;
        this.roles = roles;
        this.tokens = tokens;
        this.delivery = delivery;
        this.encoder = encoder;
        this.sessions = sessions;
    }

    static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    static boolean validPassword(String password) {
        return password != null && !password.isBlank() && password.length() >= 8
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @Transactional
    public void register(String email) {
        String address = normalizeEmail(email);
        if (users.lockByEmail(address).isPresent()) {
            return;
        }
        // The pending account has no usable password until the mailbox owner verifies it.
        User user = users.saveAndFlush(new User("_" + randomPassword(), address, encoder.encode(randomPassword()), "Ch? x?c minh",
                false, roles.findByName("USER").orElseThrow()));
        issue(user, OtpToken.Purpose.REGISTER);
    }

    @Transactional
    public void resend(String email) {
        users.lockByEmail(normalizeEmail(email)).filter(user -> !user.isEnabled())
                .filter(user -> tokens.findByUserAndPurpose(user, OtpToken.Purpose.REGISTER).isPresent())
                .ifPresent(user -> issue(user, OtpToken.Purpose.REGISTER));
    }

    @Transactional
    public void forgot(String email) {
        users.lockByEmail(normalizeEmail(email)).filter(User::isEnabled)
                .ifPresent(user -> issue(user, OtpToken.Purpose.RESET));
    }

    @Transactional
    public boolean confirm(String email, String code, String password, String username, String fullName, OtpToken.Purpose purpose) {
        if (!validPassword(password) || !code.matches("[0-9]{6}")) {
            return false;
        }
        return users.lockByEmail(normalizeEmail(email))
                .filter(user -> user.isEnabled() == (purpose == OtpToken.Purpose.RESET))
                .filter(user -> tokens.findByUserAndPurpose(user, purpose)
                        .map(token -> token.consume(code, Instant.now(), encoder)).orElse(false))
                .map(user -> {
                    user.changePassword(encoder.encode(password));
                    if (purpose == OtpToken.Purpose.REGISTER) {
                        user.activate(username.strip().toLowerCase(Locale.ROOT), fullName.strip());
                    } else {
                        sessions.afterCommit(user.getUsername());
                    }
                    return true;
                }).orElse(false);
    }

    private void issue(User user, OtpToken.Purpose purpose) {
        Instant now = Instant.now();
        OtpToken token = tokens.findByUserAndPurpose(user, purpose).orElseGet(() -> new OtpToken(user, purpose));
        if (!token.canResend(now)) {
            return;
        }
        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        token.issue(encoder.encode(code), now);
        tokens.save(token);
        delivery.send(user.getEmail(), purpose, code);
    }

    private String randomPassword() {
        byte[] bytes = new byte[18];
        random.nextBytes(bytes);
        return java.util.HexFormat.of().formatHex(bytes);
    }
}
