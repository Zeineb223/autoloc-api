package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.entity.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IContratRepository
        extends JpaRepository<Contrat, Long> {

    // Atelier 7
    List<Contrat> findByDateSignature(LocalDate dateSignature);

    // Atelier 8
    List<Contrat> findByReservationDateFinBetween(
            LocalDate debut, LocalDate fin);
}