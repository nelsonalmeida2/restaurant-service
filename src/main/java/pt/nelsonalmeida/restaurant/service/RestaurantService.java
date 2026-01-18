package pt.nelsonalmeida.restaurant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.nelsonalmeida.restaurant.dto.RestaurantRequest;
import pt.nelsonalmeida.restaurant.dto.RestaurantResponse;
import pt.nelsonalmeida.restaurant.exception.RestaurantNotFoundException;
import pt.nelsonalmeida.restaurant.mapper.RestaurantMapper;
import pt.nelsonalmeida.restaurant.model.Restaurant;
import pt.nelsonalmeida.restaurant.repository.RestaurantRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = RestaurantMapper.toEntity(request);
        Restaurant savedRestaurant = restaurantRepository.save(restaurant);
        return RestaurantMapper.toResponse(savedRestaurant);
    }

    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAll().stream()
                .map(RestaurantMapper::toResponse)
                .collect(Collectors.toList());
    }

    public RestaurantResponse getRestaurantById(UUID id) {
        return restaurantRepository.findById(id)
                .map(RestaurantMapper::toResponse)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + id));
    }

    @Transactional
    public RestaurantResponse updateRestaurant(UUID id, RestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + id));

        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setCity(request.getCity());
        restaurant.setCountry(request.getCountry());
        restaurant.setEmail(request.getEmail());

        if (request.getPhone() != null) {
            restaurant.setPhone(request.getPhone());
        }

        return RestaurantMapper.toResponse(restaurantRepository.save(restaurant));
    }
}