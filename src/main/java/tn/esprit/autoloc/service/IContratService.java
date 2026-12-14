package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.entity.Contrat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IContratService {

    Contrat enregistrerContrat(Contrat contrat);

    List<Contrat> afficherContrats();

    Optional<Contrat> chercherContrat(Long id);

    void supprimerContrat(Long id);

    // Atelier 7
    ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin
    );

    // Atelier 9 - Keyword 1
    List<ContratDTO> rechercherContratsParClient(
            String nom, String prenom);

    // Atelier 9 - JPQL 3
    List<ContratDTO> rechercherContratsAEcheance(
            int heures);
}