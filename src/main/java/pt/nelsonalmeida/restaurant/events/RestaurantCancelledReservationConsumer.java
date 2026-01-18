package pt.nelsonalmeida.restaurant.events;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import pt.nelsonalmeida.restaurant.dto.MessageEnvelope;
import pt.nelsonalmeida.restaurant.dto.ReservationCancelledEvent;
import pt.nelsonalmeida.restaurant.service.AvailabilitySlotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantCancelledReservationConsumer {

    private final AvailabilitySlotService availabilitySlotService;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 1000, multiplier = 2.0),
            dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "${restaurant.events.reservation-cancelled}", groupId = "restaurant-group")
    public void listenReservationCancelledEvent(String rawMessage) {
        try {
            log.info("Consumer [Cancellation] recebeu mensagem bruta: {}", rawMessage);

            MessageEnvelope<ReservationCancelledEvent> envelope = objectMapper.readValue(
                    rawMessage,
                    new TypeReference<>() {}
            );

            ReservationCancelledEvent event = envelope.getPayload();

            log.info("Processando cancelamento da reserva {}.", event.getReservationId());

            availabilitySlotService.freeUpSeats(
                    event.getRestaurantId(),
                    event.getScheduledAt(),
                    event.getNumberOfPeople(),
                    event.getReason()
            );

        } catch (Exception e) {
            log.error("Erro ao processar evento de cancelamento: {}", rawMessage, e);
            throw new RuntimeException(e);
        }
    }

    @DltHandler
    public void handleDlt(String rawMessage, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Message moved to DLT topic {}. Payload: {}", topic, rawMessage);
    }
}