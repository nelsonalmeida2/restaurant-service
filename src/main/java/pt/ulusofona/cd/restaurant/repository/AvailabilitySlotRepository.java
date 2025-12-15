package pt.ulusofona.cd.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.ulusofona.cd.restaurant.model.AvailabilitySlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, UUID> {

    // 1. Buscar horários de um restaurante para um dia específico
    // Ex: "Quais os horários do Restaurante X para hoje?"
    List<AvailabilitySlot> findByRestaurantIdAndDate(UUID restaurantId, LocalDate date);

    // 2. Buscar horários com mesas disponíveis (ignora slots cheios)
    // "SeatsAvailable > 0"
    List<AvailabilitySlot> findByRestaurantIdAndDateAndSeatsAvailableGreaterThan(
            UUID restaurantId,
            LocalDate date,
            Integer minSeats
    );

    // 3. (Opcional) Verificar disponibilidade específica
    // Útil para validar antes de criar uma reserva
    @Query("SELECT s FROM AvailabilitySlot s WHERE s.restaurant.id = :rId AND s.date = :date AND s.startTime = :time")
    Optional<AvailabilitySlot> findSpecificSlot(
            @Param("rId") UUID restaurantId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );
}