package tn.esprit.autoloc.service;

import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.entity.Vehicule;
import tn.esprit.autoloc.enums.CategorieVehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeService {

    Vehicule enregistrerVehicule(Vehicule vehicule);

    List<Vehicule> afficherVehicules();

    Optional<Vehicule> chercherVehicule(Long id);

    Vehicule modifierVehicule(Long id, Vehicule vehicule);

    void supprimerVehicule(Long id);

    // Atelier 7 - Affectation véhicule à équipement
    VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement
    );

    // Atelier 9 - JPQL 1
    List<VehiculeDTO> rechercherVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin
    );
}