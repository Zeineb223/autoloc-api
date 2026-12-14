package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {

    // Atelier 7
    List<Reservation> findByDateDebutAndDateFin(
            LocalDate dateDebut, LocalDate dateFin);

    // Atelier 8
    List<Reservation> findByDateFinBefore(LocalDate date);

    // Atelier 9 - Keyword 2
    List<Reservation>
    findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient,
            Long idVehicule,
            LocalDate debut,
            LocalDate fin);
}