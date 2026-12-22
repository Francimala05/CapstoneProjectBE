package PizzaPazza.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "messaggi_admin")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MessaggioAdmin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String destinatario;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String email;

    private String telefono;

    private String oggetto;

    @Column(nullable = false, length = 2000)
    private String messaggio;

    @Column(nullable = false)
    private String stato;

    @Column(nullable = false)
    private LocalDateTime dataInvio;
}
