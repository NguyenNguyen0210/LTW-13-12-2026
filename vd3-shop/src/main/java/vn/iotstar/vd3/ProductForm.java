package vn.iotstar.vd3;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record ProductForm(@NotBlank @Size(max = 150) String name, @Size(max = 1000) String description,
                          @NotNull @DecimalMin("0.00") @Digits(integer = 16, fraction = 2) BigDecimal price) {}
