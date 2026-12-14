package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.autoloc.dto.ContratDTO;
import tn.esprit.autoloc.entity.Contrat;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.service.IContratService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/contrats")
@Tag(name = "Contrats", description = "Gestion des contrats de location")
public class ContratController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    public ContratController(
            IContratService contratService,
            ContratMapper contratMapper) {

        this.contratService = contratService;
        this.contratMapper = contratMapper;
    }

    @Operation(summary = "Créer un nouveau contrat")
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO ajouter(@Valid @RequestBody ContratDTO dto) {

        Contrat contrat = contratMapper.toEntity(dto);

        return contratMapper.toDTO(
                contratService.enregistrerContrat(contrat)
        );
    }

    @Operation(summary = "Afficher tous les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats")
    @GetMapping
    public List<ContratDTO> afficherTous() {

        return contratService.afficherContrats()
                .stream()
                .map(contratMapper::toDTO)
                .toList();
    }

    @Operation(summary = "Rechercher un contrat par identifiant")
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @GetMapping("/{id}")
    public ContratDTO chercher(@PathVariable Long id) {

        return contratService.chercherContrat(id)
                .map(contratMapper::toDTO)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Contrat introuvable avec ID : " + id
                ));
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @PutMapping("/{id}")
    public ContratDTO modifier(
            @PathVariable Long id,
            @Valid @RequestBody ContratDTO dto) {

        Contrat contratExistant = contratService.chercherContrat(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Contrat introuvable avec ID : " + id
                ));

        Contrat contrat = contratMapper.toEntity(dto);
        contrat.setIdContrat(id);

        contrat.setPaiements(contratExistant.getPaiements());

        return contratMapper.toDTO(
                contratService.enregistrerContrat(contrat)
        );
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(responseCode = "204", description = "Contrat supprimé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {

        contratService.supprimerContrat(id);
    }

    // Atelier 7 - Affectation Contrat à Réservation

    @Operation(summary = "Affecter un contrat à une réservation")
    @ApiResponse(responseCode = "200", description = "Affectation réussie")
    @ApiResponse(responseCode = "400", description = "Dates invalides")
    @ApiResponse(responseCode = "404", description = "Contrat ou réservation introuvable")
    @ApiResponse(responseCode = "409", description = "Conflit d'affectation")
    @PutMapping("/affecter-reservation")
    public ContratDTO affecterContratAReservation(

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateSignature,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        return contratService.affecterContratAReservation(
                dateSignature,
                dateDebut,
                dateFin
        );
    }

    // Atelier 9 - Keyword 1

    @Operation(summary = "Rechercher les contrats d'un client par nom et prénom")
    @ApiResponse(responseCode = "200", description = "Liste des contrats du client")
    @GetMapping("/par-client")
    public List<ContratDTO> rechercherContratsParClient(
            @RequestParam String nom,
            @RequestParam String prenom) {

        return contratService.rechercherContratsParClient(
                nom,
                prenom
        );
    }

    // Atelier 9 - JPQL 3

    @Operation(summary = "Rechercher les contrats arrivant à échéance sous N heures")
    @ApiResponse(responseCode = "200", description = "Liste des contrats à échéance")
    @ApiResponse(responseCode = "400", description = "Nombre d'heures invalide")
    @GetMapping("/echeance")
    public List<ContratDTO> rechercherContratsAEcheance(
            @RequestParam int heures) {

        return contratService.rechercherContratsAEcheance(
                heures
        );
    }
}