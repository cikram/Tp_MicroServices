package ma.livreat.catalogue.dto;

import ma.livreat.catalogue.model.Restaurant;

public record RestaurantResponse(Long id, String name, String city, String cuisine) {

    public static RestaurantResponse from(Restaurant restaurant) {
        return new RestaurantResponse(restaurant.getId(), restaurant.getName(),
                restaurant.getCity(), restaurant.getCuisine());
    }

}
