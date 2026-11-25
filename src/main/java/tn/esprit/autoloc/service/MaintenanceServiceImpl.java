package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.autoloc.dto.VehiculeDTO;
import tn.esprit.autoloc.entity.Maintenance;
import tn.esprit.autoloc.entity.Vehicule;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;
import java.util.Optional;

@Service
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final VehiculeMapper vehiculeMapper;

    public MaintenanceServiceImpl(
            IMaintenanceRepository maintenanceRepository,
            IVehiculeRepository vehiculeRepository,
            VehiculeMapper vehiculeMapper) {

        this.maintenanceRepository = maintenanceRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.vehiculeMapper = vehiculeMapper;
    }

    @Override
    public Maintenance enregistrerMaintenance(Maintenance maintenance) {
        return maintenanceRepository.save(maintenance);
    }

    @Override
    public List<Maintenance> afficherMaintenances() {
        return maintenanceRepository.findAll();
    }

    @Override
    public Optional<Maintenance> chercherMaintenance(Long id) {
        return maintenanceRepository.findById(id);
    }

    @Override
    public void supprimerMaintenance(Long id) {
        maintenanceRepository.deleteById(id);
    }

    // Atelier 7 - Affectation Maintenance à Véhicule
    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(
            String description,
            String immatriculation) {

        List<Maintenance> maintenances =
                maintenanceRepository.findByDescription(description);

        if (maintenances.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Maintenance introuvable"
            );
        }

        if (maintenances.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Plusieurs maintenances correspondent à cette description"
            );
        }

        List<Vehicule> vehicules =
                vehiculeRepository.findByImmatriculation(immatriculation);

        if (vehicules.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Vehicule introuvable"
            );
        }

        if (vehicules.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Plusieurs vehicules correspondent à cette immatriculation"
            );
        }

        Maintenance maintenance = maintenances.get(0);
        Vehicule vehicule = vehicules.get(0);

        maintenance.setVehicule(vehicule);

        maintenanceRepository.save(maintenance);

        return vehiculeMapper.toDTO(vehicule);
    }
}