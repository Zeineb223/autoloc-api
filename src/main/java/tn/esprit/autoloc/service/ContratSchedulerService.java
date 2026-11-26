package tn.esprit.autoloc.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.entity.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    public ContratSchedulerService(
            IContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    @Scheduled(cron = "0 0 7 * * *")
    public void verifierContrats() {

        LocalDate aujourdHui = LocalDate.now();
        LocalDate limite = aujourdHui.plusDays(2);

        List<Contrat> contrats =
                contratRepository
                        .findByReservationDateFinBetween(
                                aujourdHui, limite);

        for (Contrat contrat : contrats) {
            System.out.println(
                    "Contrat bientôt expiré : "
                            + contrat.getIdContrat());
        }
    }
}