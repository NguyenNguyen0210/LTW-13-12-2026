package vn.iotstar.vd3;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false)
    private boolean enabled;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Role role;

    @Version
    private long version;

    @OneToMany(mappedBy = "user")
    private List<Product> products = new ArrayList<>();

    protected User() {}

    public User(String username, String email, String password, String fullName, boolean enabled, Role role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.enabled = enabled;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public boolean isEnabled() { return enabled; }
    public Role getRole() { return role; }

    public void updateProfile(String username, String email, String fullName, boolean enabled, Role role) {
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.enabled = enabled;
        this.role = role;
    }

    public void activate(String username, String fullName) {
        this.username = username;
        this.fullName = fullName;
        this.enabled = true;
    }
    public void changePassword(String encodedPassword) { this.password = encodedPassword; }

}
