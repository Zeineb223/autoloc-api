package tn.esprit.autoloc.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.AssertTrue;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import tn.esprit.autoloc.enums.StatutReservation;

import java.time.LocalDate;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    // Informations de la réservation

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    @NotNull(message = "Le statut est obligatoire")
    private StatutReservation statut;

    @NotNull(message = "Le client est obligatoire")
    private Long idClient;

    @NotNull(message = "Le véhicule est obligatoire")
    private Long idVehicule;

    // Informations du contrat

    @NotNull(message = "La date de signature est obligatoire")
    private LocalDate dateSignature;

    @NotNull(message = "Le montant total est obligatoire")
    @DecimalMin(value = "0.0")
    private BigDecimal montantTotal;

    private boolean valide;

    @AssertTrue(message = "Les dates de réservation sont invalides")
    public boolean isDatesValides() {

        return dateDebut == null
                || dateFin == null
                || !dateFin.isBefore(dateDebut);
    }
}