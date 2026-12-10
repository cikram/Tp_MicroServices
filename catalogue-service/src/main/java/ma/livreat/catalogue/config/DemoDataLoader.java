package ma.livreat.catalogue.config;

import ma.livreat.catalogue.model.Dish;
import ma.livreat.catalogue.model.Restaurant;
import ma.livreat.catalogue.repository.DishRepository;
import ma.livreat.catalogue.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DemoDataLoader implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;

    public DemoDataLoader(RestaurantRepository restaurantRepository,
                          DishRepository dishRepository) {
        this.restaurantRepository = restaurantRepository;
        this.dishRepository = dishRepository;
    }

    @Override
    public void run(String... args) {
        Restaurant darTajine = restaurantRepository.save(
                new Restaurant(null, "Dar Tajine", "Casablanca", "Marocaine"));
        Restaurant pizzaAtlas = restaurantRepository.save(
                new Restaurant(null, "Pizza Atlas", "Casablanca", "Italienne"));

        dishRepository.save(new Dish(null, darTajine.getId(),
                "Tajine poulet citron", new BigDecimal("75.00"), true));
        dishRepository.save(new Dish(null, darTajine.getId(),
                "Couscous royal", new BigDecimal("95.00"), true));
        dishRepository.save(new Dish(null, darTajine.getId(),
                "Pastilla au poulet", new BigDecimal("60.00"), false));
        dishRepository.save(new Dish(null, pizzaAtlas.getId(),
                "Pizza margherita", new BigDecimal("55.00"), true));
    }
}