package vn.iotstar.vd3;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
class ProductService {
    private static final Logger LOG = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository products;
    private final UserRepository users;
    private final ProductMapper mapper;
    private final ProductImages images;

    ProductService(ProductRepository products, UserRepository users, ProductMapper mapper, ProductImages images) {
        this.products = products;
        this.users = users;
        this.mapper = mapper;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> list(UserDTO actor, String keyword, Pageable pageable) {
        return (actor.roleName().equals("ADMIN") ? products.findByNameContainingIgnoreCase(keyword, pageable)
                : products.findByUserIdAndNameContainingIgnoreCase(actor.id(), keyword, pageable)).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductDTO get(UserDTO actor, Long id) {
        return mapper.toDto(findOwned(actor, id));
    }

    @Transactional
    public void create(UserDTO actor, ProductForm form, MultipartFile image) {
        Product product = mapper.toEntity(form, users.getReferenceById(actor.id()));
        replaceImage(product, image);
        products.save(product);
    }

    @Transactional
    public void edit(UserDTO actor, Long id, ProductForm form, MultipartFile image) {
        Product product = findOwned(actor, id);
        product.update(form.name(), form.description(), form.price());
        replaceImage(product, image);
    }

    @Transactional
    public void delete(UserDTO actor, Long id) {
        remove(findOwned(actor, id));
    }

    void remove(Product product) {
        cleanupOnCompletion(product.getImageKey(), TransactionSynchronization.STATUS_COMMITTED);
        products.delete(product);
    }

    private Product findOwned(UserDTO actor, Long id) {
        Product product = products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        if (!actor.roleName().equals("ADMIN") && !product.getUser().getId().equals(actor.id())) {
            throw new AccessDeniedException("Bạn chỉ được quản lý sản phẩm của mình");
        }
        return product;
    }

    private void replaceImage(Product product, MultipartFile image) {
        if (image != null && !image.isEmpty()) {
            ProductImages.StoredImage replacement = images.upload(image);
            cleanupOnCompletion(replacement.key(), TransactionSynchronization.STATUS_ROLLED_BACK);
            cleanupOnCompletion(product.getImageKey(), TransactionSynchronization.STATUS_COMMITTED);
            product.setImage(replacement);
        }
    }

    private void cleanupOnCompletion(String key, int expectedStatus) {
        if (key == null) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == expectedStatus) {
                    try {
                        images.delete(key);
                    } catch (RuntimeException exception) {
                        LOG.warn("Không thể dọn ảnh {}", key, exception);
                    }
                }
            }
        });
    }
}
