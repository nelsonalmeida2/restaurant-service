package pt.ulusofona.cd.restaurant.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pt.ulusofona.cd.restaurant.dto.ReservationCancelledEvent;
import pt.ulusofona.cd.restaurant.service.AvailabilitySlotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantCancelledReservationConsumer {

    private final AvailabilitySlotService availabilitySlotService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${reservation.events.reservation-cancelled-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void listenReservationCancelledEvent(String rawMessage) {
        try {
            log.info("Consumer [Cancellation] recebeu mensagem: {}", rawMessage);

            // 1. Converter JSON para DTO
            ReservationCancelledEvent event =
                    objectMapper.readValue(rawMessage, ReservationCancelledEvent.class);

            log.info("Processando cancelamento da reserva {}.", event.getReservationId());

            // 2. Chamar o serviço
            availabilitySlotService.freeUpSeats(
                    event.getSlotId(),
                    event.getNumberOfPeople(),
                    event.getReason()
            );

        } catch (Exception e) {
            log.error("Erro ao processar evento de cancelamento: {}", rawMessage, e);
        }
    }
}