package PizzaPazza.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
public class PrenotazioneNotificaDTO {
    private Long id;
    private String nome;
    private String telefono;
    private LocalDate giorno;
    private LocalTime orario;
    private int numeroPersone;
    private String altrePreferenze;
}
