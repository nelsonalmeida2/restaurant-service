package pt.nelsonalmeida.restaurant.mapper;

import pt.nelsonalmeida.restaurant.model.Restaurant;
import pt.nelsonalmeida.restaurant.dto.RestaurantRequest;
import pt.nelsonalmeida.restaurant.dto.RestaurantResponse;

public class RestaurantMapper {

    public static Restaurant toEntity(RestaurantRequest dto) {
        Restaurant r = new Restaurant();

        if (dto.getName() != null) r.setName(dto.getName().trim());
        if (dto.getAddress() != null) r.setAddress(dto.getAddress().trim());
        if (dto.getCity() != null) r.setCity(dto.getCity().trim());
        if (dto.getCountry() != null) r.setCountry(dto.getCountry().trim());
        if (dto.getEmail() != null) r.setEmail(dto.getEmail().trim());
        if (dto.getPhone() != null) {
            r.setPhone(dto.getPhone().trim());
        }

        return r;
    }

    public static RestaurantResponse toResponse(Restaurant entity) {
        RestaurantResponse r = new RestaurantResponse();

        r.setId(entity.getId());
        r.setName(entity.getName());
        r.setAddress(entity.getAddress());
        r.setCity(entity.getCity());
        r.setCountry(entity.getCountry());
        r.setPhone(entity.getPhone());
        r.setEmail(entity.getEmail());

        return r;
    }
}