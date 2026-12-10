package ma.livreat.catalogue.repository;

import ma.livreat.catalogue.model.Restaurant;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class RestaurantRepository {


    private final Map<Long, Restaurant> restaurants = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Restaurant> findAll() {
        return new ArrayList<>(restaurants.values());
    }

    public Optional<Restaurant> findById(Long id) {
        return Optional.ofNullable(restaurants.get(id));
    }

    public boolean existsById(Long id) {
        return restaurants.containsKey(id);
    }

    public Restaurant save(Restaurant restaurant) {
        if (restaurant.getId() == null) {   // nouvel objet : on attribue un id
            restaurant.setId(sequence.incrementAndGet());
        }
        restaurants.put(restaurant.getId(), restaurant);
        return restaurant;
    }
}