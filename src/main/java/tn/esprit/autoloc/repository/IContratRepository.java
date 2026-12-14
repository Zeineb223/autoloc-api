package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.entity.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // Atelier 9 - Keyword 1
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(
            String nom, String prenom);

    // Atelier 9 - JPQL 3
    @Query("""
        SELECT c FROM Contrat c
        WHERE c.reservation.dateFin
        BETWEEN :debut AND :limite
        """)
    List<Contrat> rechercherContratsAEcheance(
            @Param("debut") LocalDate debut,
            @Param("limite") LocalDate limite);
}