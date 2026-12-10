package ma.livreat.catalogue.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DishRequest(
        @NotBlank(message = "le nom est obligatoire") String name,
        @NotNull(message = "le prix est obligatoire")
        @Positive(message = "le prix doit être strictement positif") BigDecimal price,
        @NotNull(message = "la disponibilité est obligatoire") Boolean available) { }