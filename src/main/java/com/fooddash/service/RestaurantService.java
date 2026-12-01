package com.fooddash.service;

import com.fooddash.model.Restaurant;
import com.fooddash.repository.RestaurantRepository;
import com.fooddash.web.dto.RestaurantRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RestaurantService {
    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public List<Restaurant> findAll() {
        return restaurantRepository.findAll();
    }

    public List<Restaurant> findAll(String cuisine, boolean openNow) {
        return restaurantRepository.findAll(cuisine, openNow);
    }

    public Restaurant create(RestaurantRequest request) {
        if (restaurantRepository.existsByName(request.getName())) {
            throw new DuplicateRestaurantNameException(request.getName());
        }

        Restaurant restaurant = new Restaurant(
                null,
                request.getName(),
                request.getCuisine(),
                request.getAddress(),
                request.getPhone(),
                request.getMinimumOrder(),
                request.getDeliveryFee(),
                request.getAcceptingOrders() == null || request.getAcceptingOrders());
        try {
            return restaurantRepository.insert(restaurant);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateRestaurantNameException(request.getName());
        }
    }

    public Restaurant update(Long id, RestaurantRequest request) {
        Restaurant existing = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant was not found."));
        if (restaurantRepository.existsByNameExceptId(request.getName(), id)) {
            throw new DuplicateRestaurantNameException(request.getName());
        }
        Restaurant updated = new Restaurant(
                existing.getId(),
                request.getName(),
                request.getCuisine(),
                request.getAddress(),
                request.getPhone(),
                request.getMinimumOrder(),
                request.getDeliveryFee(),
                request.getAcceptingOrders() == null || request.getAcceptingOrders());
        if (!restaurantRepository.update(updated)) {
            throw new ResourceNotFoundException("Restaurant was not found.");
        }
        return updated;
    }

    public boolean deleteOrDeactivate(Long id) {
        if (restaurantRepository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Restaurant was not found.");
        }
        if (restaurantRepository.hasOrders(id)) {
            restaurantRepository.deactivate(id);
            return true;
        }
        restaurantRepository.deleteById(id);
        return false;
    }
}