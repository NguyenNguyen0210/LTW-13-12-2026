package vn.iotstar.vd3;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;
    @Column(length = 1000)
    private String imageUrl;
    @Column(length = 255)
    private String imageKey;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Version
    private long version;

    protected Product() {}

    public Product(String name, String description, BigDecimal price, User user) {
        update(name, description, price);
        this.user = user;
    }

    void update(String name, String description, BigDecimal price) {
        this.name = name.strip();
        this.description = description;
        this.price = price;
    }

    void setImage(ProductImages.StoredImage image) {
        this.imageUrl = image.url();
        this.imageKey = image.key();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getImageKey() { return imageKey; }
    public User getUser() { return user; }
}
