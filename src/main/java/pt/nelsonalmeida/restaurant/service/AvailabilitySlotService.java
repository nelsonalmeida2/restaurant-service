package pt.nelsonalmeida.restaurant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.nelsonalmeida.restaurant.dto.AvailabilitySlotRequest;
import pt.nelsonalmeida.restaurant.dto.AvailabilitySlotResponse;
import pt.nelsonalmeida.restaurant.exception.RestaurantNotFoundException;
import pt.nelsonalmeida.restaurant.mapper.AvailabilitySlotMapper;
import pt.nelsonalmeida.restaurant.model.AvailabilitySlot;
import pt.nelsonalmeida.restaurant.model.Restaurant;
import pt.nelsonalmeida.restaurant.repository.AvailabilitySlotRepository;
import pt.nelsonalmeida.restaurant.repository.RestaurantRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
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

    /**
     * Verifica se existe disponibilidade (Chamado pelo Controller/Feign)
     */
    public boolean hasAvailability(UUID restaurantId, LocalDateTime dateTime, int partySize) {
        // 1. Buscar slots do dia
        List<AvailabilitySlot> slots = availabilitySlotRepository.findByRestaurantIdAndDate(restaurantId, dateTime.toLocalDate());

        // 2. Verificar se algum slot cobre a hora E tem lugares
        return slots.stream()
                .anyMatch(slot -> isTimeWithinSlot(dateTime, slot) && slot.getSeatsAvailable() >= partySize);
    }

    // --- MÉTODOS PARA O KAFKA CONSUMER (Baseados em DATA, não em ID) ---

    @Transactional
    public void occupySeats(UUID restaurantId, LocalDateTime dateTime, int numberOfPeople) {
        AvailabilitySlot slot = findSlotByDateTime(restaurantId, dateTime);
        occupySeatsInternal(slot, numberOfPeople);
    }

    @Transactional
    public void freeUpSeats(UUID restaurantId, LocalDateTime dateTime, int numberOfPeople, String reason) {
        try {
            AvailabilitySlot slot = findSlotByDateTime(restaurantId, dateTime);
            freeUpSeatsInternal(slot, numberOfPeople, reason);
        } catch (Exception e) {
            log.error("Erro ao libertar lugares: Slot não encontrado para {} em {}.", restaurantId, dateTime);
        }
    }

    // --- MÉTODOS ORIGINAIS (Baseados em ID) ---

    @Transactional
    public void occupySeats(UUID slotId, int numberOfPeople) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot não encontrado para o ID: " + slotId));
        occupySeatsInternal(slot, numberOfPeople);
    }

    @Transactional
    public void freeUpSeats(UUID slotId, int numberOfPeople, String reason) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new RuntimeException("Slot não encontrado para o ID: " + slotId));
        freeUpSeatsInternal(slot, numberOfPeople, reason);
    }

    // --- MÉTODOS AUXILIARES PRIVADOS ---

    private void occupySeatsInternal(AvailabilitySlot slot, int numberOfPeople) {
        int currentSeats = slot.getSeatsAvailable();
        int newSeats = currentSeats - numberOfPeople;

        if (newSeats < 0) {
            log.error("OVERBOOKING detetado no slot {}. Lugares atuais: {}, Pedidos: {}", slot.getId(), currentSeats, numberOfPeople);
            // Mesmo com overbooking, atualizamos para negativo ou lançamos erro?
            // Num sistema real lançariamos um evento de compensação. Aqui lançamos erro.
            throw new IllegalStateException("ERRO CRÍTICO: Overbooking.");
        }

        slot.setSeatsAvailable(newSeats);
        availabilitySlotRepository.save(slot);
    }

    private void freeUpSeatsInternal(AvailabilitySlot slot, int numberOfPeople, String reason) {
        int currentSeats = slot.getSeatsAvailable();
        int maxCapacity = slot.getCapacity();
        int newSeats = currentSeats + numberOfPeople;

        if (newSeats > maxCapacity) {
            newSeats = maxCapacity;
        }

        slot.setSeatsAvailable(newSeats);
        availabilitySlotRepository.save(slot);
        log.info("Lugar libertado no Slot {}. Motivo: '{}'. Nova disponibilidade: {}", slot.getId(), reason, newSeats);
    }

    private AvailabilitySlot findSlotByDateTime(UUID restaurantId, LocalDateTime dateTime) {
        List<AvailabilitySlot> slots = availabilitySlotRepository.findByRestaurantIdAndDate(restaurantId, dateTime.toLocalDate());

        return slots.stream()
                .filter(slot -> isTimeWithinSlot(dateTime, slot))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Nenhum slot encontrado cobrindo o horário: " + dateTime));
    }

    private boolean isTimeWithinSlot(LocalDateTime target, AvailabilitySlot slot) {
        java.time.LocalTime timeToCheck = target.toLocalTime();
        boolean isAfterOrAtStart = timeToCheck.equals(slot.getStartTime()) || timeToCheck.isAfter(slot.getStartTime());

        return isAfterOrAtStart && timeToCheck.isBefore(slot.getEndTime());
    }
}