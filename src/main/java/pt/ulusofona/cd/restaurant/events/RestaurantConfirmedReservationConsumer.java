package pt.ulusofona.cd.restaurant.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pt.ulusofona.cd.restaurant.dto.ReservationConfirmedEvent;
import pt.ulusofona.cd.restaurant.service.AvailabilitySlotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantConfirmedReservationConsumer {

    private final AvailabilitySlotService availabilitySlotService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${reservation.events.reservation-confirmed-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listenReservationConfirmedEvent(String rawMessage) {
        try {
            log.info("Consumer [Confirmation] recebeu mensagem: {}", rawMessage);

            ReservationConfirmedEvent event =
                    objectMapper.readValue(rawMessage, ReservationConfirmedEvent.class);

            log.info("Processando confirmação da reserva {}.", event.getReservationId());

            availabilitySlotService.occupySeats(event.getSlotId(), event.getNumberOfPeople());

        } catch (Exception e) {
            log.error("Erro ao processar evento de confirmação: {}", rawMessage, e);
        }
    }
}