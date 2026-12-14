package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

import tn.esprit.autoloc.entity.Client;

import java.util.List;
import java.util.Optional;

public interface IClientRepository
        extends JpaRepository<Client, Long> {

    // Atelier 7
    Optional<Client> findByNomAndPrenom(
            String nom, String prenom);

    // Atelier 9 - JPQL 4
    @Query("""
        SELECT r.client.idClient,
               r.client.nom,
               r.client.prenom,
               COUNT(r)
        FROM Reservation r
        GROUP BY r.client.idClient,
                 r.client.nom,
                 r.client.prenom
        ORDER BY COUNT(r) DESC
        """)
    List<Object[]> rechercherTopClients(Pageable pageable);
}