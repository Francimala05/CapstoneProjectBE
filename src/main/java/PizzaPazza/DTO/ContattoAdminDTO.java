package PizzaPazza.DTO;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ContattoAdminDTO {
    private String nome;
    private String email;
    private String telefono;
    private String oggetto;
    private String messaggio;
}
