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
import pt.nelsonalmeida.restaurant.dto.ReservationConfirmedEvent;
import pt.nelsonalmeida.restaurant.service.AvailabilitySlotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantConfirmedReservationConsumer {

    private final AvailabilitySlotService availabilitySlotService;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 1000, multiplier = 2.0),
            dltTopicSuffix = "-dlt"
    )
    @KafkaListener(topics = "${restaurant.events.reservation-confirmed}", groupId = "restaurant-group")
    public void consume(String rawMessage) {
        try {
            log.info("Consumer [Confirmation] recebeu mensagem bruta: {}", rawMessage);

            MessageEnvelope<ReservationConfirmedEvent> envelope = objectMapper.readValue(
                    rawMessage,
                    new TypeReference<>() {}
            );

            ReservationConfirmedEvent event = envelope.getPayload();

            log.info("Processando confirmação para Reserva ID: {}", event.getReservationId());

            availabilitySlotService.occupySeats(
                    event.getRestaurantId(),
                    event.getScheduledAt(),
                    event.getNumberOfPeople()
            );

        } catch (Exception e) {
            log.error("Erro ao processar confirmação: {}", rawMessage, e);
            throw new RuntimeException(e);
        }
    }

    @DltHandler
    public void handleDlt(String rawMessage, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Message moved to DLT topic {}. Payload: {}", topic, rawMessage);
    }
}