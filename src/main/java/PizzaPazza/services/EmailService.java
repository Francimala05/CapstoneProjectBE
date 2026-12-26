package PizzaPazza.services;

import PizzaPazza.entities.Prenotazione;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    @Value("${gestore.email:}")
    private String gestoreEmail;

    @Value("${brevo.api.key:}")
    private String brevoApiKey;

    @Value("${brevo.sender.email:}")
    private String brevoSender;

    @Async
    public void avvisaNuovaPrenotazione(Prenotazione p) { avvisa(p, "Nuova prenotazione"); }
    @Async
    public void avvisaModificaPrenotazione(Prenotazione p) { avvisa(p, "Prenotazione MODIFICATA"); }
    @Async
    public void avvisaEliminazionePrenotazione(Prenotazione p) { avvisa(p, "Prenotazione ELIMINATA"); }
    private void avvisa(Prenotazione p, String tipo) {
        if (p.getNome() != null && p.getNome().startsWith("Prova Muse")) { System.out.println("Prova Muse: email saltata."); return; }
        if (gestoreEmail == null || gestoreEmail.isBlank()
                || brevoApiKey == null || brevoApiKey.isBlank()
                || brevoSender == null || brevoSender.isBlank()) {
            System.out.println("Email gestore non configurata: avviso prenotazione saltato.");
            return;
        }
        try {
            String nome = p.getNome() != null && !p.getNome().isBlank()
                    ? p.getNome()
                    : (p.getUtente() != null ? p.getUtente().getUsername() : "Cliente");
            RestTemplate rt = new RestTemplate();
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            h.set("api-key", brevoApiKey);
            Map<String, Object> body = new HashMap<>();
            body.put("sender", Map.of("name", "Pizza Pazza", "email", brevoSender));
            body.put("to", List.of(Map.of("email", gestoreEmail)));
            body.put("subject", tipo + " Pizza Pazza - " + nome + " - " + p.getData() + " " + p.getOrario());
            body.put("textContent", tipo + " dal sito Pizza Pazza:\n\n"
                    + "Nome: " + nome + "\n"
                    + "Telefono: " + (p.getTelefono() != null ? p.getTelefono() : "-") + "\n"
                    + "Data: " + p.getData() + "\n"
                    + "Orario: " + p.getOrario() + "\n"
                    + "Persone: " + p.getNumeroPersone() + "\n"
                    + "Preferenze: " + (p.getAltrePreferenze() != null && !p.getAltrePreferenze().isBlank()
                        ? p.getAltrePreferenze() : "-") + "\n");
            rt.postForEntity("https://api.brevo.com/v3/smtp/email", new HttpEntity<>(body, h), String.class);
            System.out.println("Email gestore inviata via Brevo API.");
        } catch (Exception e) {
            System.out.println("Invio email gestore fallito: " + e.getMessage());
        }
    }
}
