package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IReservationRepository
        extends JpaRepository<Reservation, Long> {


    List<Reservation> findByDateDebutAndDateFin(
            LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByDateFinBefore(LocalDate date);
}