package PizzaPazza.services;

import PizzaPazza.DTO.PrenotazioneDTO;
import PizzaPazza.PizzaPazzaSecurity.model.entities.Utente;
import PizzaPazza.PizzaPazzaSecurity.repository.UtenteRepository;
import PizzaPazza.entities.Prenotazione;
import PizzaPazza.repositories.PrenotazioneRepository;
import PizzaPazza.repositories.StatoLocaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
public class PrenotazioneService {

    @Autowired
    private PrenotazioneRepository prenotazioneRepository;

    @Autowired
    private UtenteRepository utenteRepository;

    @Autowired
    private StatoLocaleRepository statoLocaleRepository;

    @Autowired
    private EmailService emailService;

    private static final int MAX_POSTI = 45;

    //RESTITUISCE LISTA PRENOTAZIONI
    public List<Prenotazione> getPrenotazioneList() {
        return prenotazioneRepository.findAll();
    }


    //RESTITUISCE LISTA PRENOTAZIONI TRAMITE USERNAME
    public List<Prenotazione> getPrenotazioniByUsername(String username) {
        Optional<Utente> utenteOptional = utenteRepository.findByUsername(username);

        if (utenteOptional.isEmpty()) {
            return List.of();
        }

        Utente utente = utenteOptional.get();
        return prenotazioneRepository.findByUtente(utente);
    }

    public boolean aggiungiPrenotazione(PrenotazioneDTO prenotazioneDTO) {
        // Locale chiuso manualmente dal proprietario: niente prenotazioni
        if (statoLocaleRepository.findById(1L).map(s -> s.isChiusoManualmente()).orElse(false)) {
            return false;
        }
        String username = prenotazioneDTO.getUsername();
        Utente utente = null;
        if (username != null && !username.isBlank()) {
            utente = utenteRepository.findByUsername(username).orElse(null);
        }
        // Prenotazione ospite senza login: servono nome e telefono
        if (utente == null) {
            if (prenotazioneDTO.getNome() == null || prenotazioneDTO.getNome().isBlank()
                    || prenotazioneDTO.getTelefono() == null || prenotazioneDTO.getTelefono().isBlank()) {
                return false;
            }
        }
        LocalDate data = prenotazioneDTO.getData();
        LocalTime orario = prenotazioneDTO.getOrario();
        int numeroPersone = prenotazioneDTO.getNumeroPersone();

        // Combina data e orario in un solo LocalDateTime
        LocalDateTime dataOra = LocalDateTime.of(data, orario);

        // Controllo della validità dell'orario e disponibilità dei posti
        if (!orarioValido(dataOra)) {
            return false;
        }

        if (!disponibilitaPosti(data, orario, numeroPersone)) {
            return false;
        }

        //CREAZIONE PRENOTAZIONE
        Prenotazione prenotazione = new Prenotazione();
        prenotazione.setUtente(utente);
        prenotazione.setData(data);
        prenotazione.setOrario(orario);
        prenotazione.setNumeroPersone(numeroPersone);
        prenotazione.setAltrePreferenze(prenotazioneDTO.getAltrePreferenze());
        prenotazione.setCognome(utente != null ? utente.getCognome() : null);
        prenotazione.setNome(prenotazioneDTO.getNome());
        prenotazione.setTelefono(prenotazioneDTO.getTelefono());
        prenotazioneRepository.save(prenotazione);
        emailService.avvisaNuovaPrenotazione(prenotazione);
        return true;
    }


    // VERIFICA ORARIO
    private boolean orarioValido(LocalDateTime dataOra) {
        return dataOra.getDayOfWeek() != DayOfWeek.TUESDAY
                && !dataOra.toLocalTime().isBefore(LocalTime.of(16, 0))
                && !dataOra.toLocalTime().isAfter(LocalTime.of(23, 59));
    }

    // Verifica la disponibilità dei posti per la data e l'orario
    private boolean disponibilitaPosti(LocalDate data,LocalTime orario, int numeroPersone) {
        List<Prenotazione> prenotazioni = prenotazioneRepository.findByDataAndOrario(data,orario);
        int postiOccupati = prenotazioni.stream().mapToInt(Prenotazione::getNumeroPersone).sum();
        return (postiOccupati + numeroPersone) <= MAX_POSTI;
    }

    // Restituisce il numero di posti disponibili per una data e ora
    public int postiDisponibiliPerData(LocalDate data,LocalTime orario) {
        List<Prenotazione> prenotazioni = prenotazioneRepository.findByDataAndOrario(data,orario);
        int postiOccupati = prenotazioni.stream().mapToInt(Prenotazione::getNumeroPersone).sum();
        return MAX_POSTI - postiOccupati;
    }

    //PRENOTAZIONI DA NOTIFICARE DOPO UN CERTO ID, IN ORDINE DI ID
    public List<Prenotazione> getPrenotazioniDaNotificare(Long dopoId) {
        return prenotazioneRepository.findByIdPrenotazioneGreaterThanOrderByIdPrenotazioneAsc(dopoId);
    }

    public boolean eliminaPrenotazione(Long id) {
        if (!prenotazioneRepository.existsById(id)) {
            return false;
        }
        prenotazioneRepository.deleteById(id);
        return true;
    }
}
