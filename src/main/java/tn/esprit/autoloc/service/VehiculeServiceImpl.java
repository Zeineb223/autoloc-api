package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.entity.Vehicule;
import tn.esprit.autoloc.entity.Equipement;
import tn.esprit.autoloc.entity.Agence;
import tn.esprit.autoloc.enums.CategorieVehicule;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    public VehiculeServiceImpl(
            IVehiculeRepository vehiculeRepository,
            IEquipementRepository equipementRepository,
            IAgenceRepository agenceRepository,
            VehiculeMapper vehiculeMapper) {

        this.vehiculeRepository = vehiculeRepository;
        this.equipementRepository = equipementRepository;
        this.agenceRepository = agenceRepository;
        this.vehiculeMapper = vehiculeMapper;
    }

    @Override
    @Transactional
    public Vehicule enregistrerVehicule(Vehicule vehicule) {

        if (vehicule.getAgence() != null) {

            Agence agence = agenceRepository
                    .findById(vehicule.getAgence().getIdAgence())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Agence introuvable"
                    ));

            vehicule.setAgence(agence);
        }

        return vehiculeRepository.save(vehicule);
    }

    @Override
    public List<Vehicule> afficherVehicules() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Optional<Vehicule> chercherVehicule(Long id) {
        return vehiculeRepository.findById(id);
    }

    @Override
    @Transactional
    public Vehicule modifierVehicule(Long id, Vehicule vehicule) {

        Vehicule existant = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicule introuvable"
                ));

        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());

        if (vehicule.getAgence() != null) {

            Agence agence = agenceRepository
                    .findById(vehicule.getAgence().getIdAgence())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Agence introuvable"
                    ));

            existant.setAgence(agence);
        }

        return vehiculeRepository.save(existant);
    }

    @Override
    public void supprimerVehicule(Long id) {
        vehiculeRepository.deleteById(id);
    }

    // Atelier 7 - Affectation véhicule à équipement

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement) {

        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicule introuvable"
                ));

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipement introuvable"
                ));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }

        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
        }

        Vehicule vehiculeEnregistre =
                vehiculeRepository.save(vehicule);

        return vehiculeMapper.toDTO(vehiculeEnregistre);
    }

    // Atelier 9 - JPQL 1

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateFin.isBefore(dateDebut)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Les dates de recherche sont invalides"
            );
        }

        return vehiculeRepository
                .rechercherVehiculesDisponibles(
                        ville,
                        categorie,
                        dateDebut,
                        dateFin
                )
                .stream()
                .map(vehiculeMapper::toDTO)
                .toList();
    }
}