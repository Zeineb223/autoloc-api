package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.autoloc.entity.Vehicule;
import tn.esprit.autoloc.enums.CategorieVehicule;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeRepository
        extends JpaRepository<Vehicule, Long> {

    // Atelier 7
    List<Vehicule> findByImmatriculation(String immatriculation);

    // Atelier 9 - JPQL 1
    @Query("""
        SELECT v FROM Vehicule v
        WHERE v.agence.ville = :ville
        AND v.categorie = :categorie
        AND v.statut = tn.esprit.autoloc.enums.StatutVehicule.DISPONIBLE
        AND NOT EXISTS (
            SELECT r FROM Reservation r
            WHERE r.vehicule = v
            AND r.statut = tn.esprit.autoloc.enums.StatutReservation.CONFIRMEE
            AND r.dateDebut <= :dateFin
            AND r.dateFin >= :dateDebut
        )
        """)
    List<Vehicule> rechercherVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}