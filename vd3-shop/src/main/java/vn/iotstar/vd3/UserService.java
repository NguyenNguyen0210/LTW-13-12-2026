package vn.iotstar.vd3;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class UserService {
    record UserRow(UserDTO user, long productCount) {}

    private final UserRepository users;
    private final RoleRepository roles;
    private final ProductRepository products;
    private final ProductService productService;
    private final OtpTokenRepository tokens;
    private final UserMapper mapper;
    private final PasswordEncoder encoder;
    private final SessionExpiry sessions;

    UserService(UserRepository users, RoleRepository roles, ProductRepository products, ProductService productService,
                OtpTokenRepository tokens, UserMapper mapper, PasswordEncoder encoder, SessionExpiry sessions) {
        this.users = users;
        this.roles = roles;
        this.products = products;
        this.productService = productService;
        this.tokens = tokens;
        this.mapper = mapper;
        this.encoder = encoder;
        this.sessions = sessions;
    }

    @Transactional(readOnly = true)
    public Page<UserRow> list(String keyword, Pageable pageable) {
        return users.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                        keyword, keyword, keyword, pageable)
                .map(user -> new UserRow(mapper.toDto(user), products.countByUserId(user.getId())));
    }

    @Transactional(readOnly = true)
    public UserDTO get(Long id) { return mapper.toDto(requireUser(id)); }

    @Transactional
    public void create(UserForm form, String password) {
        if (!AccountService.validPassword(password)) {
            throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte.");
        }
        users.save(mapper.toEntity(form, encoder.encode(password), role(form.roleName())));
    }

    @Transactional
    public void edit(UserDTO actor, Long id, UserForm form, String password) {
        User user = requireUser(id);
        boolean ownAccount = actor.id().equals(id);
        if (ownAccount && (!form.enabled() || !form.roleName().equals("ADMIN"))) {
            throw new IllegalArgumentException("Bạn cần giữ vai trò ADMIN và trạng thái hoạt động của tài khoản hiện tại.");
        }
        if (!password.isBlank() && !AccountService.validPassword(password)) {
            throw new IllegalArgumentException("Mật khẩu cần ít nhất 8 ký tự và tối đa 72 byte.");
        }
        sessions.afterCommit(user.getUsername());
        if (!user.getEmail().equals(form.normalizedEmail())) {
            tokens.deleteByUser(user);
        }
        user.updateProfile(form.normalizedUsername(), form.normalizedEmail(), form.fullName().strip(),
                form.enabled(), role(form.roleName()));
        if (!password.isBlank()) {
            user.changePassword(encoder.encode(password));
            tokens.deleteByUser(user);
        }
    }

    @Transactional
    public void delete(UserDTO actor, Long id) {
        if (actor.id().equals(id)) {
            throw new AccessDeniedException("Bạn không thể tự xóa tài khoản.");
        }
        User user = requireUser(id);
        products.findByUserId(id).forEach(productService::remove);
        tokens.deleteByUser(user);
        users.delete(user);
        sessions.afterCommit(user.getUsername());
    }

    private User requireUser(Long id) {
        return users.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));
    }

    private Role role(String name) { return roles.findByName(name).orElseThrow(); }
}
