package pt.ulusofona.cd.restaurant.events;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pt.ulusofona.cd.restaurant.dto.MessageEnvelope;
import pt.ulusofona.cd.restaurant.dto.ReservationCancelledEvent;
import pt.ulusofona.cd.restaurant.service.AvailabilitySlotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantCancelledReservationConsumer {

    private final AvailabilitySlotService availabilitySlotService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${restaurant.events.reservation-cancelled}", groupId = "restaurant-group")
    public void listenReservationCancelledEvent(String rawMessage) {
        try {
            log.info("Consumer [Cancellation] recebeu mensagem bruta: {}", rawMessage);

            // 1. Converter JSON (Envelope) para Objeto Java
            MessageEnvelope<ReservationCancelledEvent> envelope = objectMapper.readValue(
                    rawMessage,
                    new TypeReference<MessageEnvelope<ReservationCancelledEvent>>() {}
            );

            ReservationCancelledEvent event = envelope.getPayload();

            log.info("Processando cancelamento da reserva {}.", event.getReservationId());

            // 2. Chamar o serviço
            // CORREÇÃO: Usamos restaurantId e scheduledAt (slotId não existe/não é confiável)
            availabilitySlotService.freeUpSeats(
                    event.getRestaurantId(),
                    event.getScheduledAt(),
                    event.getNumberOfPeople(),
                    event.getReason()
            );

        } catch (Exception e) {
            log.error("Erro ao processar evento de cancelamento: {}", rawMessage, e);
        }
    }
}