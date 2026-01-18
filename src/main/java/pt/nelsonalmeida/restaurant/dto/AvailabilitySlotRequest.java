package pt.nelsonalmeida.restaurant.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilitySlotRequest {

    @NotNull(message = "A data é obrigatória")
    @FutureOrPresent(message = "A data deve ser hoje ou no futuro")
    private LocalDate date;

    @NotNull(message = "A hora de início é obrigatória")
    private LocalTime startTime;

    @NotNull(message = "A hora de fim é obrigatória")
    private LocalTime endTime;

    @NotNull(message = "A capacidade total é obrigatória")
    @Min(value = 0, message = "A capacidade não pode ser negativa")
    private Integer capacity;

    // Opcional no Request. Se for nulo na criação, assumimos que é igual à capacity (slot vazio)
    @Min(value = 0, message = "Os lugares disponíveis não podem ser negativos")
    private Integer seatsAvailable;
}