package PizzaPazza.controllers;

import PizzaPazza.entities.StatoLocale;
import PizzaPazza.repositories.StatoLocaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stato-locale")
public class StatoLocaleController {

    @Autowired
    private StatoLocaleRepository statoLocaleRepository;

    private StatoLocale stato() {
        return statoLocaleRepository.findById(1L).orElseGet(() -> {
            StatoLocale s = new StatoLocale();
            s.setId(1L);
            s.setChiusoManualmente(false);
            return statoLocaleRepository.save(s);
        });
    }

    @GetMapping
    public Map<String, Boolean> getStato() {
        return Map.of("chiusoManualmente", stato().isChiusoManualmente());
    }

    @PostMapping
    public Map<String, Boolean> setStato(@RequestBody Map<String, Boolean> body) {
        StatoLocale s = stato();
        s.setChiusoManualmente(Boolean.TRUE.equals(body.get("chiusoManualmente")));
        statoLocaleRepository.save(s);
        return Map.of("chiusoManualmente", s.isChiusoManualmente());
    }
}
