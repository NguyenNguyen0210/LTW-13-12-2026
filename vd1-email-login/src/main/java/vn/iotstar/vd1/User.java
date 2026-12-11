package vn.iotstar.vd1;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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

    protected User() {}

    public User(String email, String password, String fullName, boolean enabled, Role role) {
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.enabled = enabled;
        this.role = role;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public boolean isEnabled() { return enabled; }
    public Role getRole() { return role; }

}
