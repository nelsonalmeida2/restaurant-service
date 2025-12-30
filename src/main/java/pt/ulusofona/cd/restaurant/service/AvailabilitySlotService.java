package pt.ulusofona.cd.restaurant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ulusofona.cd.restaurant.dto.AvailabilitySlotRequest;
import pt.ulusofona.cd.restaurant.dto.AvailabilitySlotResponse;
import pt.ulusofona.cd.restaurant.exception.RestaurantNotFoundException;
import pt.ulusofona.cd.restaurant.mapper.AvailabilitySlotMapper;
import pt.ulusofona.cd.restaurant.model.AvailabilitySlot;
import pt.ulusofona.cd.restaurant.model.Restaurant;
import pt.ulusofona.cd.restaurant.repository.AvailabilitySlotRepository;
import pt.ulusofona.cd.restaurant.repository.RestaurantRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilitySlotService {

    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final RestaurantRepository restaurantRepository;

    @Transactional
    public AvailabilitySlotResponse createSlot(UUID restaurantId, AvailabilitySlotRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + restaurantId));

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("A hora de fim deve ser posterior à hora de início.");
        }

        // Validação de Sobreposição (Overlap)
        List<AvailabilitySlot> existingSlots = availabilitySlotRepository.findByRestaurantIdAndDate(restaurantId, request.getDate());

        boolean hasOverlap = existingSlots.stream().anyMatch(slot ->
                request.getStartTime().isBefore(slot.getEndTime()) &&
                        request.getEndTime().isAfter(slot.getStartTime())
        );

        if (hasOverlap) {
            throw new IllegalArgumentException("O horário entra em conflito com um slot existente.");
        }

        AvailabilitySlot slot = AvailabilitySlotMapper.toEntity(request);
        slot.setRestaurant(restaurant);

        AvailabilitySlot savedSlot = availabilitySlotRepository.save(slot);

        return AvailabilitySlotMapper.toResponse(savedSlot);
    }

    public List<AvailabilitySlotResponse> getSlots(UUID restaurantId, LocalDate date) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantNotFoundException("Restaurante não encontrado com o ID: " + restaurantId);
        }

        return availabilitySlotRepository.findByRestaurantIdAndDate(restaurantId, date).stream()
                .map(AvailabilitySlotMapper::toResponse)
                .collect(Collectors.toList());
    }
}