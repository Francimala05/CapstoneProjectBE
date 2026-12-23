package PizzaPazza.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "stato_locale")
@Getter
@Setter
public class StatoLocale {

    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private boolean chiusoManualmente = false;
}
