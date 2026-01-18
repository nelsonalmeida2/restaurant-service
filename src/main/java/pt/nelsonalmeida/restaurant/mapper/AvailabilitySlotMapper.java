package pt.nelsonalmeida.restaurant.mapper;

import pt.nelsonalmeida.restaurant.model.AvailabilitySlot;
import pt.nelsonalmeida.restaurant.dto.AvailabilitySlotRequest;
import pt.nelsonalmeida.restaurant.dto.AvailabilitySlotResponse;

public class AvailabilitySlotMapper {

    public static AvailabilitySlot toEntity(AvailabilitySlotRequest dto) {
        AvailabilitySlot slot = new AvailabilitySlot();

        slot.setDate(dto.getDate());
        slot.setStartTime(dto.getStartTime());
        slot.setEndTime(dto.getEndTime());
        slot.setCapacity(dto.getCapacity());

        if (dto.getSeatsAvailable() != null) {
            slot.setSeatsAvailable(dto.getSeatsAvailable());
        } else {
            slot.setSeatsAvailable(dto.getCapacity());
        }

        return slot;
    }

    public static AvailabilitySlotResponse toResponse(AvailabilitySlot entity) {
        AvailabilitySlotResponse r = new AvailabilitySlotResponse();

        r.setId(entity.getId());

        if (entity.getRestaurant() != null) {
            r.setRestaurantId(entity.getRestaurant().getId());
        }

        r.setDate(entity.getDate());
        r.setStartTime(entity.getStartTime());
        r.setEndTime(entity.getEndTime());
        r.setCapacity(entity.getCapacity());
        r.setSeatsAvailable(entity.getSeatsAvailable());

        return r;
    }
}