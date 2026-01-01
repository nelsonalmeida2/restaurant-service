package pt.ulusofona.cd.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservationConfirmedEvent {
    private UUID reservationId;
    private UUID restaurantId;
    private UUID slotId;
    private LocalDate date;
    private Integer numberOfPeople;
}