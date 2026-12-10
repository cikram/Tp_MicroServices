package ma.livreat.catalogue.service;

import ma.livreat.catalogue.dto.DishRequest;
import ma.livreat.catalogue.dto.DishResponse;
import ma.livreat.catalogue.exception.ResourceNotFoundException;
import ma.livreat.catalogue.model.Dish;
import ma.livreat.catalogue.repository.DishRepository;
import ma.livreat.catalogue.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishService {

    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;

    public DishService(RestaurantRepository restaurantRepository,
                       DishRepository dishRepository) {
        this.restaurantRepository = restaurantRepository;
        this.dishRepository = dishRepository;
    }

    public List<DishResponse> findAll(Long restaurantId) {
        checkRestaurantExists(restaurantId);
        return dishRepository.findByRestaurantId(restaurantId).stream()
                .map(DishResponse::from)
                .toList();
    }

    public DishResponse findById(Long restaurantId, Long dishId) {
        checkRestaurantExists(restaurantId);
        Dish dish = dishRepository.findById(dishId)
                .filter(d -> d.getRestaurantId().equals(restaurantId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Le plat " + dishId + " n'existe pas dans le restaurant " + restaurantId));
        return DishResponse.from(dish);
    }

    public DishResponse create(Long restaurantId, DishRequest request) {
        checkRestaurantExists(restaurantId);
        Dish dish = new Dish(null, restaurantId, request.name(),
                request.price(), request.available());
        return DishResponse.from(dishRepository.save(dish));
    }

    private void checkRestaurantExists(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new ResourceNotFoundException(
                    "Le restaurant " + restaurantId + " n'existe pas");
        }
    }

    private Dish getDishOrThrow(Long restaurantId, Long dishId) {
        checkRestaurantExists(restaurantId);
        return dishRepository.findById(dishId)
                .filter(d -> d.getRestaurantId().equals(restaurantId))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Le plat " + dishId + " n'existe pas dans le restaurant " + restaurantId));
    }

    public DishResponse update(Long restaurantId, Long dishId, DishRequest request) {
        getDishOrThrow(restaurantId, dishId);
        Dish replaced = new Dish(dishId, restaurantId, request.name(),
                request.price(), request.available());
        return DishResponse.from(dishRepository.save(replaced));
    }

    public void delete(Long restaurantId, Long dishId) {
        getDishOrThrow(restaurantId, dishId);
        dishRepository.deleteById(dishId);
    }


}