package PizzaPazza.services;

import PizzaPazza.entities.Prenotazione;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${gestore.email:}")
    private String gestoreEmail;

    @Value("${spring.mail.username:}")
    private String mittente;

    // Invia al gestore l'avviso di una nuova prenotazione.
    // Se email/SMTP non sono configurati, salta senza bloccare la prenotazione.
    @Async
    public void avvisaNuovaPrenotazione(Prenotazione p) {
        if (mailSender == null || gestoreEmail == null || gestoreEmail.isBlank()
                || mittente == null || mittente.isBlank()) {
            System.out.println("Email gestore non configurata: avviso prenotazione saltato.");
            return;
        }
        try {
            String nome = p.getNome() != null && !p.getNome().isBlank()
                    ? p.getNome()
                    : (p.getUtente() != null ? p.getUtente().getUsername() : "Cliente");
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mittente);
            msg.setTo(gestoreEmail);
            msg.setSubject("Nuova prenotazione Pizza Pazza - " + nome + " - " + p.getData() + " " + p.getOrario());
            msg.setText("Nuova prenotazione dal sito Pizza Pazza:\n\n"
                    + "Nome: " + nome + "\n"
                    + "Telefono: " + (p.getTelefono() != null ? p.getTelefono() : "-") + "\n"
                    + "Data: " + p.getData() + "\n"
                    + "Orario: " + p.getOrario() + "\n"
                    + "Persone: " + p.getNumeroPersone() + "\n"
                    + "Preferenze: " + (p.getAltrePreferenze() != null && !p.getAltrePreferenze().isBlank()
                        ? p.getAltrePreferenze() : "-") + "\n");
            mailSender.send(msg);
        } catch (Exception e) {
            System.out.println("Invio email gestore fallito: " + e.getMessage());
        }
    }
}
