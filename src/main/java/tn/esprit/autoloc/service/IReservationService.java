package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.ReservationResponseDTO;
import tn.esprit.autoloc.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.entity.Reservation;

import java.util.List;
import java.util.Optional;

public interface IReservationService {

    Reservation enregistrerReservation(Reservation reservation);

    List<Reservation> afficherReservations();

    Optional<Reservation> chercherReservation(Long id);

    void supprimerReservation(Long id);

    // Atelier 7 - Affectation 1

    ReservationResponseDTO affecterReservationAClient(
            Long idReservation,
            String nom,
            String prenom
    );

    // Atelier 7 - Affectation 5

    ReservationResponseDTO creerReservationEtContratAssocie(
            ReservationWithContratRequestDTO requestDTO
    );
}