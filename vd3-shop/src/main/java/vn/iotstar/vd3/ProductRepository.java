package vn.iotstar.vd3;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "user")
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<Product> findByUserIdAndNameContainingIgnoreCase(Long userId, String keyword, Pageable pageable);

    long countByUserId(Long userId);
    List<Product> findByUserId(Long userId);
}
