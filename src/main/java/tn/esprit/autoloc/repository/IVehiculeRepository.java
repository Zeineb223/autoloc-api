package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.entity.Vehicule;

import java.util.List;

public interface IVehiculeRepository
        extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByImmatriculation(String immatriculation);
}