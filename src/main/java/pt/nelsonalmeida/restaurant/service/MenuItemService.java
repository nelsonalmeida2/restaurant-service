package pt.nelsonalmeida.restaurant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.nelsonalmeida.restaurant.dto.MenuItemRequest;
import pt.nelsonalmeida.restaurant.dto.MenuItemResponse;
import pt.nelsonalmeida.restaurant.exception.RestaurantNotFoundException;
import pt.nelsonalmeida.restaurant.mapper.MenuItemMapper;
import pt.nelsonalmeida.restaurant.model.MenuItem;
import pt.nelsonalmeida.restaurant.model.Restaurant;
import pt.nelsonalmeida.restaurant.repository.MenuItemRepository;
import pt.nelsonalmeida.restaurant.repository.RestaurantRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public MenuItemResponse createMenuItem(UUID restaurantId, MenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + restaurantId));

        MenuItem menuItem = MenuItemMapper.toEntity(request);
        menuItem.setRestaurant(restaurant);

        MenuItem savedMenuItem = menuItemRepository.save(menuItem);

        return MenuItemMapper.toResponse(savedMenuItem);
    }

    public List<MenuItemResponse> getActiveMenuByRestaurantId(UUID restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + restaurantId);
        }

        return menuItemRepository.findByRestaurantIdAndActiveTrue(restaurantId).stream()
                .map(MenuItemMapper::toResponse)
                .collect(Collectors.toList());
    }

    public List<MenuItemResponse> getAllMenuByRestaurantId(UUID restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + restaurantId);
        }

        return menuItemRepository.findByRestaurantId(restaurantId).stream()
                .map(MenuItemMapper::toResponse)
                .collect(Collectors.toList());
    }
}