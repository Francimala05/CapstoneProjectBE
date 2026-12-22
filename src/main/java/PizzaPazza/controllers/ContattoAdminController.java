package PizzaPazza.controllers;

import PizzaPazza.DTO.ContattoAdminDTO;
import PizzaPazza.entities.MessaggioAdmin;
import PizzaPazza.repositories.MessaggioAdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contatti")
public class ContattoAdminController {

    public static final String ADMIN_NOME = "Francesco Malafronte";

    @Autowired
    private MessaggioAdminRepository messaggioAdminRepository;

    // INFORMAZIONI SULL'ADMIN DELLA PIZZERIA
    @GetMapping("/admin")
    public Map<String, String> getAdmin() {
        return Map.of(
                "nome", ADMIN_NOME,
                "ruolo", "Admin della pizzeria",
                "endpointMessaggi", "/api/contatti/admin"
        );
    }

    // INVIA UN MESSAGGIO ALL'ADMIN (FRANCESCO MALAFRONTE)
    @PostMapping("/admin")
    public ResponseEntity<?> contattaAdmin(@RequestBody ContattoAdminDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()
                || dto.getEmail() == null || !dto.getEmail().contains("@")
                || dto.getMessaggio() == null || dto.getMessaggio().isBlank()) {
            return ResponseEntity.status(400)
                    .body("Dati errati: nome, email valida e messaggio sono obbligatori.");
        }

        MessaggioAdmin messaggio = new MessaggioAdmin();
        messaggio.setDestinatario(ADMIN_NOME);
        messaggio.setNome(dto.getNome().trim());
        messaggio.setEmail(dto.getEmail().trim());
        messaggio.setTelefono(dto.getTelefono());
        messaggio.setOggetto(dto.getOggetto());
        messaggio.setMessaggio(dto.getMessaggio().trim());
        messaggio.setStato("NUOVO");
        messaggio.setDataInvio(LocalDateTime.now());

        MessaggioAdmin salvato = messaggioAdminRepository.save(messaggio);
        return ResponseEntity.ok(Map.of(
                "messaggio", "Messaggio inviato all'admin " + ADMIN_NOME + "!",
                "id", salvato.getId(),
                "stato", salvato.getStato()
        ));
    }

    // LISTA DEI MESSAGGI RICEVUTI DALL'ADMIN, DAL PIU' RECENTE
    @GetMapping("/admin/messaggi")
    public List<MessaggioAdmin> getMessaggiAdmin() {
        return messaggioAdminRepository.findAllByOrderByDataInvioDesc();
    }
}
