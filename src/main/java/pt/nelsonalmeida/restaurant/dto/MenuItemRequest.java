package pt.nelsonalmeida.restaurant.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.math.BigDecimal;

@Data // Gera Getters, Setters, toString, equals, hashcode
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemRequest {

    @NotBlank(message = "O nome do item é obrigatório")
    @Size(max = 100, message = "O nome não pode ter mais de 100 caracteres")
    private String name;

    @Size(max = 255, message = "A descrição não pode exceder 255 caracteres")
    private String description;

    @NotNull(message = "O preço é obrigatório")
    @Positive(message = "O preço deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O formato do preço é inválido (ex: 10.99)")
    private BigDecimal price;

    @Size(max = 3, message = "A moeda deve ter 3 caracteres (ex: USD, EUR)")
    private String currency = "USD"; // Default value

    private Boolean active = true; // Opcional, assume true se não enviado
}