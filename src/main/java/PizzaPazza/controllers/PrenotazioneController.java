package PizzaPazza.controllers;

import PizzaPazza.DTO.PrenotazioneDTO;
import PizzaPazza.DTO.PrenotazioneNotificaDTO;
import PizzaPazza.entities.Prenotazione;
import PizzaPazza.services.PrenotazioneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@RestController
@RequestMapping("/api/prenotazioni")
public class PrenotazioneController {

    @Autowired
    private PrenotazioneService prenotazioneService;

    @Value("${NOTIFICA_KEY:}")
    private String notificaKey;

    // RESTITUISCE LA LISTA DELLE PRENOTAZIONI
    @GetMapping
    public List<Prenotazione> getPrenotazioni() {

        return prenotazioneService.getPrenotazioneList();
    }


    // RESTITUISCE LE PRENOTAZIONI PER UN SINGOLO UTENTE
    @GetMapping("/utente/{username}")
    public ResponseEntity<List<Prenotazione>> getPrenotazioniByUsername(@PathVariable String username) {
        List<Prenotazione> prenotazioni = prenotazioneService.getPrenotazioniByUsername(username);
        if (prenotazioni.isEmpty()) {
            return ResponseEntity.status(404).body(null);  // Nessuna prenotazione trovata per l'utente
        }
        return ResponseEntity.ok(prenotazioni);
    }
    //AGGIUNGERE UNA NUOVA PRENOTAZIONE
    @PostMapping
    public ResponseEntity<String> aggiungiPrenotazione(@RequestBody PrenotazioneDTO prenotazioneDTO) {

        Prenotazione creata = prenotazioneService.aggiungiPrenotazione(prenotazioneDTO);

        if (creata != null) {
            return ResponseEntity.ok("{\"messaggio\":\"Prenotazione confermata!\",\"token\":\"" + creata.getTokenGestione() + "\"}");
        } else {
            return ResponseEntity.status(400).body("Prenotazione non disponibile o dati errati.");
        }
    }

    // AGGIUNGERE UNA PRENOTAZIONE PER CONTO DI UN CLIENTE (solo proprietario)
    @PostMapping("/proprietario")
    public ResponseEntity<String> aggiungiPrenotazioneProprietario(@RequestBody PrenotazioneDTO prenotazioneDTO) {
        Prenotazione creata = prenotazioneService.aggiungiPrenotazioneProprietario(prenotazioneDTO);
        if (creata != null) {
            return ResponseEntity.ok("{\"messaggio\":\"Prenotazione aggiunta!\"}");
        } else {
            return ResponseEntity.status(400).body("Prenotazione non disponibile o dati errati.");
        }
    }

    // PRENOTAZIONI DA NOTIFICARE (per Muse): chiave segreta nell'header X-Notifica-Key
    @GetMapping("/da-notificare")
    public ResponseEntity<List<PrenotazioneNotificaDTO>> getPrenotazioniDaNotificare(
            @RequestParam(defaultValue = "0") Long dopoId,
            @RequestHeader(value = "X-Notifica-Key", required = false) String chiave) {
        if (notificaKey == null || notificaKey.isBlank() || chiave == null
                || !MessageDigest.isEqual(
                        notificaKey.getBytes(StandardCharsets.UTF_8),
                        chiave.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }
        List<PrenotazioneNotificaDTO> daNotificare = prenotazioneService.getPrenotazioniDaNotificare(dopoId)
                .stream()
                .map(p -> new PrenotazioneNotificaDTO(
                        p.getIdPrenotazione(),
                        p.getNome(),
                        p.getTelefono(),
                        p.getData(),
                        p.getOrario(),
                        p.getNumeroPersone(),
                        p.getAltrePreferenze()))
                .toList();
        return ResponseEntity.ok(daNotificare);
    }

    @GetMapping("/gestione/{token}")
    public ResponseEntity<PrenotazioneNotificaDTO> getByToken(@PathVariable String token) {
        return prenotazioneService.getByToken(token)
                .map(p -> ResponseEntity.ok(new PrenotazioneNotificaDTO(p.getIdPrenotazione(), p.getNome(), p.getTelefono(), p.getData(), p.getOrario(), p.getNumeroPersone(), p.getAltrePreferenze())))
                .orElse(ResponseEntity.status(404).body(null));
    }

    @PutMapping("/gestione/{token}")
    public ResponseEntity<String> modificaByToken(@PathVariable String token, @RequestBody PrenotazioneDTO dto) {
        return prenotazioneService.modificaByToken(token, dto)
                ? ResponseEntity.ok("Prenotazione modificata!")
                : ResponseEntity.status(400).body("Modifica non disponibile o dati errati.");
    }

    @DeleteMapping("/gestione/{token}")
    public ResponseEntity<String> eliminaByToken(@PathVariable String token) {
        return prenotazioneService.eliminaByToken(token)
                ? ResponseEntity.ok("Prenotazione eliminata.")
                : ResponseEntity.status(404).body("Prenotazione non trovata.");
    }

    // MODIFICA NUMERO PERSONE (solo proprietario, nessuna email)
    @PutMapping("/{id}/persone")
    public ResponseEntity<String> modificaPersone(@PathVariable Long id, @RequestBody PrenotazioneDTO dto) {
        return prenotazioneService.modificaPersoneProprietario(id, dto.getNumeroPersone())
                ? ResponseEntity.ok("Numero persone aggiornato.")
                : ResponseEntity.status(400).body("Modifica non disponibile o dati errati.");
    }

    // ELIMINA UNA PRENOTAZIONE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminaPrenotazione(@PathVariable Long id) {
        if (prenotazioneService.eliminaPrenotazione(id)) {
            return ResponseEntity.ok("Prenotazione eliminata.");
        }
        return ResponseEntity.status(404).body("Prenotazione non trovata.");
    }
}
