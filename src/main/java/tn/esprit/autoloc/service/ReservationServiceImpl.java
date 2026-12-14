package tn.esprit.autoloc.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;

import tn.esprit.autoloc.entity.Client;
import tn.esprit.autoloc.entity.Reservation;
import tn.esprit.autoloc.entity.Vehicule;
import tn.esprit.autoloc.entity.Contrat;

import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;

    public ReservationServiceImpl(
            IReservationRepository reservationRepository,
            IClientRepository clientRepository,
            IVehiculeRepository vehiculeRepository,
            IContratRepository contratRepository) {

        this.reservationRepository = reservationRepository;
        this.clientRepository = clientRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.contratRepository = contratRepository;
    }

    @Override
    public Reservation enregistrerReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> afficherReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Optional<Reservation> chercherReservation(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    public void supprimerReservation(Long id) {
        reservationRepository.deleteById(id);
    }

    // Atelier 7 - Affectation 1

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(
            Long idReservation,
            String nom,
            String prenom) {

        Reservation reservation = reservationRepository
                .findById(idReservation)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Réservation introuvable"
                ));

        Client client = clientRepository
                .findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client introuvable"
                ));

        reservation.setClient(client);

        Reservation reservationEnregistree =
                reservationRepository.save(reservation);

        return convertirEnResponseDTO(reservationEnregistree);
    }

    // Atelier 7 - Affectation 5

    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO) {

        // 1. Rechercher le client

        Client client = clientRepository
                .findById(requestDTO.getIdClient())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Client introuvable"
                ));

        // 2. Rechercher le véhicule

        Vehicule vehicule = vehiculeRepository
                .findById(requestDTO.getIdVehicule())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Véhicule introuvable"
                ));

        // 3. Vérifier les dates

        if (requestDTO.getDateFin()
                .isBefore(requestDTO.getDateDebut())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Les dates de réservation sont invalides"
            );
        }

        // 4. Créer la réservation

        Reservation reservation = new Reservation();

        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut());
        reservation.setClient(client);
        reservation.setVehicule(vehicule);

        Reservation reservationEnregistree =
                reservationRepository.save(reservation);

        // 5. Créer le contrat

        Contrat contrat = new Contrat();

        contrat.setDateSignature(requestDTO.getDateSignature());
        contrat.setMontantTotal(requestDTO.getMontantTotal());
        contrat.setValide(requestDTO.isValide());

        // 6. Associer le contrat à la réservation

        contrat.setReservation(reservationEnregistree);

        Contrat contratEnregistre =
                contratRepository.save(contrat);

        reservationEnregistree.setContrat(contratEnregistre);

        // 7. Retourner le DTO

        return convertirEnResponseDTO(reservationEnregistree);
    }

    // Atelier 9 - Keyword 2

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> rechercherReservations(
            Long idClient,
            Long idVehicule,
            LocalDate debut,
            LocalDate fin) {

        if (fin.isBefore(debut)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Les dates de recherche sont invalides"
            );
        }

        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient,
                        idVehicule,
                        debut,
                        fin
                )
                .stream()
                .map(this::convertirEnResponseDTO)
                .toList();
    }

    // Méthode commune de conversion vers le DTO

    private ReservationResponseDTO convertirEnResponseDTO(
            Reservation reservation) {

        ReservationResponseDTO dto =
                new ReservationResponseDTO();

        dto.setIdReservation(reservation.getIdReservation());
        dto.setDateDebut(reservation.getDateDebut());
        dto.setDateFin(reservation.getDateFin());
        dto.setStatut(reservation.getStatut());

        if (reservation.getClient() != null) {

            dto.setIdClient(
                    reservation.getClient().getIdClient()
            );

            dto.setNomClient(
                    reservation.getClient().getNom()
            );

            dto.setPrenomClient(
                    reservation.getClient().getPrenom()
            );
        }

        if (reservation.getVehicule() != null) {

            dto.setIdVehicule(
                    reservation.getVehicule().getIdVehicule()
            );
        }

        return dto;
    }
}