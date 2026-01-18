package pt.nelsonalmeida.restaurant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.nelsonalmeida.restaurant.dto.MenuItemRequest;
import pt.nelsonalmeida.restaurant.dto.MenuItemResponse;
import pt.nelsonalmeida.restaurant.service.MenuItemService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    @PostMapping("/{restaurantId}/menu-items")
    public ResponseEntity<MenuItemResponse> create(
            @PathVariable UUID restaurantId,
            @Valid @RequestBody MenuItemRequest request) {
        MenuItemResponse createdItem = menuItemService.createMenuItem(restaurantId, request);
        return new ResponseEntity<>(createdItem, HttpStatus.CREATED);
    }

    @GetMapping("/{restaurantId}/menu-items")
    public ResponseEntity<List<MenuItemResponse>> getActiveMenu(@PathVariable UUID restaurantId) {
        return ResponseEntity.ok(menuItemService.getActiveMenuByRestaurantId(restaurantId));
    }

    @GetMapping("/{restaurantId}/menu-items/all")
    public ResponseEntity<List<MenuItemResponse>> getAllMenu(@PathVariable UUID restaurantId) {
        return ResponseEntity.ok(menuItemService.getAllMenuByRestaurantId(restaurantId));
    }
}