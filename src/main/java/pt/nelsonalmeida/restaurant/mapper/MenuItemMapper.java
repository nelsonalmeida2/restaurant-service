package pt.nelsonalmeida.restaurant.mapper;

import pt.nelsonalmeida.restaurant.model.MenuItem;
import pt.nelsonalmeida.restaurant.dto.MenuItemRequest;
import pt.nelsonalmeida.restaurant.dto.MenuItemResponse;

public class MenuItemMapper {

    public static MenuItem toEntity(MenuItemRequest dto) {
        MenuItem item = new MenuItem();

        if (dto.getName() != null) {
            item.setName(dto.getName().trim());
        }

        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());

        item.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : "EUR");

        item.setActive(dto.getActive() != null ? dto.getActive() : true);

        return item;
    }

    public static MenuItemResponse toResponse(MenuItem entity) {
        MenuItemResponse r = new MenuItemResponse();

        r.setId(entity.getId());

        if (entity.getRestaurant() != null) {
            r.setRestaurantId(entity.getRestaurant().getId());
        }

        r.setName(entity.getName());
        r.setDescription(entity.getDescription());
        r.setPrice(entity.getPrice());
        r.setCurrency(entity.getCurrency());
        r.setActive(entity.isActive());

        return r;
    }
}