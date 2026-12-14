package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.entity.Contrat;
import tn.esprit.autoloc.entity.Paiement;
import tn.esprit.autoloc.entity.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    public ContratServiceImpl(
            IContratRepository contratRepository,
            IReservationRepository reservationRepository,
            ContratMapper contratMapper) {

        this.contratRepository = contratRepository;
        this.reservationRepository = reservationRepository;
        this.contratMapper = contratMapper;
    }

    @Override
    @Transactional
    public Contrat enregistrerContrat(Contrat contrat) {

        if (contrat.getPaiements() != null) {
            for (Paiement paiement : contrat.getPaiements()) {
                paiement.setContrat(contrat);
            }
        }

        return contratRepository.save(contrat);
    }

    @Override
    public List<Contrat> afficherContrats() {
        return contratRepository.findAll();
    }

    @Override
    public Optional<Contrat> chercherContrat(Long id) {

        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Contrat introuvable avec l'identifiant : " + id
            );
        }

        return contratRepository.findById(id);
    }

    @Override
    public void supprimerContrat(Long id) {

        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Impossible de supprimer : contrat introuvable avec l'identifiant : " + id
            );
        }

        contratRepository.deleteById(id);
    }

    // Atelier 7 - Affectation Contrat à Réservation
    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateFin.isBefore(dateDebut)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de fin doit être supérieure ou égale à la date de début"
            );
        }

        List<Contrat> contrats =
                contratRepository.findByDateSignature(dateSignature);

        if (contrats.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Contrat introuvable"
            );
        }

        if (contrats.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Plusieurs contrats correspondent à cette date de signature"
            );
        }

        List<Reservation> reservations =
                reservationRepository.findByDateDebutAndDateFin(
                        dateDebut,
                        dateFin
                );

        if (reservations.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Reservation introuvable"
            );
        }

        if (reservations.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Plusieurs reservations correspondent à ces dates"
            );
        }

        Contrat contrat = contrats.get(0);
        Reservation reservation = reservations.get(0);

        if (reservation.getContrat() != null
                && !reservation.getContrat().getIdContrat()
                .equals(contrat.getIdContrat())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette reservation possède déjà un contrat"
            );
        }

        if (contrat.getReservation() != null
                && !contrat.getReservation().getIdReservation()
                .equals(reservation.getIdReservation())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce contrat est déjà associé à une autre reservation"
            );
        }

        contrat.setReservation(reservation);
        reservation.setContrat(contrat);

        Contrat contratEnregistre =
                contratRepository.save(contrat);

        return contratMapper.toDTO(contratEnregistre);
    }

    // Atelier 9 - Keyword 1
    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> rechercherContratsParClient(
            String nom, String prenom) {

        return contratRepository
                .findByReservationClientNomAndReservationClientPrenom(
                        nom, prenom)
                .stream()
                .map(contratMapper::toDTO)
                .toList();
    }

    // Atelier 9 - JPQL 3
    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> rechercherContratsAEcheance(
            int heures) {

        if (heures <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le nombre d'heures doit être positif"
            );
        }

        LocalDateTime maintenant = LocalDateTime.now();

        LocalDate debut = maintenant.toLocalDate();

        LocalDate limite = maintenant
                .plusHours(heures)
                .toLocalDate();

        return contratRepository
                .rechercherContratsAEcheance(debut, limite)
                .stream()
                .map(contratMapper::toDTO)
                .toList();
    }
}