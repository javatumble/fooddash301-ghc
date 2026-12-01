package com.fooddash.web;

import com.fooddash.model.Restaurant;
import com.fooddash.service.RestaurantService;
import com.fooddash.web.dto.RestaurantRequest;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {
    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<Restaurant>> getRestaurants(
            @RequestParam(required = false) String cuisine,
            @RequestParam(defaultValue = "false") boolean openNow) {
        return ResponseEntity.ok(restaurantService.findAll(cuisine, openNow));
    }

    @PostMapping
    public ResponseEntity<Restaurant> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.create(request));
    }

    @PutMapping("/{restaurantId}")
    public ResponseEntity<Restaurant> updateRestaurant(
            @PathVariable Long restaurantId,
            @Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.ok(restaurantService.update(restaurantId, request));
    }

    @DeleteMapping("/{restaurantId}")
    public ResponseEntity<Map<String, Object>> deleteRestaurant(@PathVariable Long restaurantId) {
        boolean deactivated = restaurantService.deleteOrDeactivate(restaurantId);
        return ResponseEntity.ok(Map.of(
                "deactivated", deactivated,
                "message", deactivated
                        ? "This restaurant has past orders and was closed instead of deleted."
                        : "Restaurant deleted."));
    }
}