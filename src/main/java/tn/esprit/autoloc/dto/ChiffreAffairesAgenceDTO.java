package tn.esprit.autoloc.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesAgenceDTO {

    private String nomAgence;

    private BigDecimal chiffreAffaires;
}