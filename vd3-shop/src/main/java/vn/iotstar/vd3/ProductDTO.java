package vn.iotstar.vd3;

import java.math.BigDecimal;

public record ProductDTO(Long id, String name, String description, BigDecimal price, String imageUrl,
                         Long userId, String ownerName) {}
