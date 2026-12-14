package tn.esprit.autoloc.service;

import tn.esprit.autoloc.entity.Agence;
import tn.esprit.autoloc.dto.AgenceDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IAgenceService {

    Agence enregistrerAgence(Agence agence);

    List<Agence> afficherAgences();

    Optional<Agence> chercherAgence(Long id);

    void supprimerAgence(Long id);

    // Atelier 9 - Keyword 3
    List<AgenceDTO> rechercherAgencesParMontant(
            BigDecimal montant);

    // Atelier 9 - JPQL 2
    List<ChiffreAffairesAgenceDTO>
    calculerChiffreAffairesParAgence();
}