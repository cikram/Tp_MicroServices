package ma.livreat.catalogue.controller;

import jakarta.validation.Valid;
import ma.livreat.catalogue.dto.DishRequest;
import ma.livreat.catalogue.dto.DishResponse;
import ma.livreat.catalogue.service.DishService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping                                                   // 200 ou 404
    public List<DishResponse> findAll(@PathVariable Long restaurantId) {
        return dishService.findAll(restaurantId);
    }

    @GetMapping("/{dishId}")                                      // 200 ou 404
    public DishResponse findById(@PathVariable Long restaurantId,
                                 @PathVariable Long dishId) {
        return dishService.findById(restaurantId, dishId);
    }

    @PostMapping                                                  // 201 + Location, 400 ou 404
    public ResponseEntity<DishResponse> create(@PathVariable Long restaurantId,
                                               @Valid @RequestBody DishRequest request) {
        DishResponse created = dishService.create(restaurantId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{dishId}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{dishId}")
    public DishResponse update(@PathVariable Long restaurantId,
                               @PathVariable Long dishId,
                               @Valid @RequestBody DishRequest request) {
        return dishService.update(restaurantId, dishId, request);
    }

    @DeleteMapping("/{dishId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long restaurantId,
                       @PathVariable Long dishId) {
        dishService.delete(restaurantId, dishId);
    }
}