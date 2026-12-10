package ma.livreat.commande.client;

import java.math.BigDecimal;

public record CatalogueDish(Long id, Long restaurantId, String name,
                            BigDecimal price, boolean available) {
}