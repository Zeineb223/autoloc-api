package tn.esprit.autoloc.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopClientDTO {

    private Long idClient;
    private String nom;
    private String prenom;
    private Long nombreReservations;
}