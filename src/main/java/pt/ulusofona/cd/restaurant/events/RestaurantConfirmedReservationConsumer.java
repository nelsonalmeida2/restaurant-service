package pt.ulusofona.cd.restaurant.events;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pt.ulusofona.cd.restaurant.dto.MessageEnvelope;
import pt.ulusofona.cd.restaurant.dto.ReservationConfirmedEvent;
import pt.ulusofona.cd.restaurant.service.AvailabilitySlotService;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantConfirmedReservationConsumer {

    private final AvailabilitySlotService availabilitySlotService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${restaurant.events.reservation-confirmed}", groupId = "restaurant-group")
    public void consume(String rawMessage) {
        try {
            log.info("Consumer [Confirmation] recebeu mensagem bruta: {}", rawMessage);

            // 1. Converter JSON (Envelope) para Objeto Java
            // Usamos TypeReference porque MessageEnvelope é genérico <T>
            MessageEnvelope<ReservationConfirmedEvent> envelope = objectMapper.readValue(
                    rawMessage,
                    new TypeReference<MessageEnvelope<ReservationConfirmedEvent>>() {}
            );

            ReservationConfirmedEvent event = envelope.getPayload();

            log.info("Processando confirmação para Reserva ID: {}", event.getReservationId());

            // 2. Chamar o serviço usando DATA/HORA (não usamos slotId)
            availabilitySlotService.occupySeats(
                    event.getRestaurantId(),
                    event.getScheduledAt(),
                    event.getNumberOfPeople()
            );

        } catch (Exception e) {
            log.error("Erro ao processar confirmação: {}", rawMessage, e);
        }
    }
}