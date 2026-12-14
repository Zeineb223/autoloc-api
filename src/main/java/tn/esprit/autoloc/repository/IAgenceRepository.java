package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.entity.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository
        extends JpaRepository<Agence, Long> {

    // Atelier 9 - Keyword 3
    List<Agence>
    findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(
            BigDecimal montant);

    // Atelier 9 - JPQL 2
    @Query("""
        SELECT a.nom, SUM(c.montantTotal)
        FROM Agence a
        JOIN a.vehicules v
        JOIN v.reservations r
        JOIN r.contrat c
        GROUP BY a.idAgence, a.nom
        """)
    List<Object[]> calculerChiffreAffairesParAgence();
}