package pt.nelsonalmeida.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pt.nelsonalmeida.restaurant.model.AvailabilitySlot;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, UUID> {
    List<AvailabilitySlot> findByRestaurantIdAndDate(UUID restaurantId, LocalDate date);
    List<AvailabilitySlot> findByRestaurantIdAndDateAndSeatsAvailableGreaterThan(
            UUID restaurantId,
            LocalDate date,
            Integer minSeats
    );
    @Query("SELECT s FROM AvailabilitySlot s WHERE s.restaurant.id = :rId AND s.date = :date AND s.startTime = :time")
    Optional<AvailabilitySlot> findSpecificSlot(
            @Param("rId") UUID restaurantId,
            @Param("date") LocalDate date,
            @Param("time") LocalTime time
    );
}