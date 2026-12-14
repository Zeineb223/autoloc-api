package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.entity.Agence;
import tn.esprit.autoloc.dto.AgenceDTO;
import tn.esprit.autoloc.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    public AgenceServiceImpl(
            IAgenceRepository agenceRepository,
            AgenceMapper agenceMapper) {

        this.agenceRepository = agenceRepository;
        this.agenceMapper = agenceMapper;
    }

    @Override
    public Agence enregistrerAgence(Agence agence) {
        return agenceRepository.save(agence);
    }

    @Override
    public List<Agence> afficherAgences() {
        return agenceRepository.findAll();
    }

    @Override
    public Optional<Agence> chercherAgence(Long id) {
        return agenceRepository.findById(id);
    }

    @Override
    public void supprimerAgence(Long id) {
        agenceRepository.deleteById(id);
    }

    // Atelier 9 - Keyword 3

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDTO> rechercherAgencesParMontant(
            BigDecimal montant) {

        return agenceRepository
                .findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(
                        montant)
                .stream()
                .map(agenceMapper::toDTO)
                .toList();
    }

    // Atelier 9 - JPQL 2

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesAgenceDTO>
    calculerChiffreAffairesParAgence() {

        return agenceRepository
                .calculerChiffreAffairesParAgence()
                .stream()
                .map(resultat -> new ChiffreAffairesAgenceDTO(
                        (String) resultat[0],
                        (BigDecimal) resultat[1]
                ))
                .toList();
    }
}