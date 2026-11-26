package tn.esprit.autoloc.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.entity.Reservation;
import tn.esprit.autoloc.entity.Vehicule;
import tn.esprit.autoloc.enums.StatutReservation;
import tn.esprit.autoloc.enums.StatutVehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    public VehiculeSchedulerService(
            IReservationRepository reservationRepository,
            IVehiculeRepository vehiculeRepository) {

        this.reservationRepository = reservationRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void terminerLocations() {

        List<Reservation> reservations =
                reservationRepository.findByDateFinBefore(
                        LocalDate.now());

        for (Reservation reservation : reservations) {

            if (reservation.getStatut()
                    == StatutReservation.CONFIRMEE) {

                Vehicule vehicule = reservation.getVehicule();

                vehicule.setStatut(StatutVehicule.DISPONIBLE);

                reservation.setStatut(
                        StatutReservation.TERMINEE);

                vehiculeRepository.save(vehicule);
                reservationRepository.save(reservation);

                System.out.println("Location terminée : "
                        + reservation.getIdReservation());
            }
        }
    }
}