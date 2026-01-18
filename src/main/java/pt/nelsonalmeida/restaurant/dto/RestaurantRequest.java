package pt.nelsonalmeida.restaurant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRequest {

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    private String name;

    @NotBlank(message = "A morada é obrigatória")
    @Size(min = 5, max = 200, message = "A morada deve ter entre 5 e 200 caracteres")
    private String address;

    @NotBlank(message = "A cidade é obrigatória")
    @Size(max = 50, message = "A cidade não pode exceder 50 caracteres")
    private String city;

    @NotBlank(message = "O país é obrigatório")
    @Size(max = 50, message = "O país não pode exceder 50 caracteres")
    private String country;

    // O telefone é opcional na BD, mas se vier preenchido, deve ser válido
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "O número de telefone deve ser válido (formato E.164 recomendado)")
    private String phone;

    @NotBlank(message = "O email é obrigatório")
    @Email(message = "O formato do email é inválido")
    @Size(max = 100, message = "O email não pode exceder 100 caracteres")
    private String email;
}