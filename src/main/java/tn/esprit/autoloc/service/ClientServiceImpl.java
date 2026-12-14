package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import tn.esprit.autoloc.entity.Client;
import tn.esprit.autoloc.dto.TopClientDTO;
import tn.esprit.autoloc.repository.IClientRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ClientServiceImpl implements IClientService {

    private final IClientRepository clientRepository;

    public ClientServiceImpl(IClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Client enregistrerClient(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public List<Client> afficherClients() {
        return clientRepository.findAll();
    }

    @Override
    public Optional<Client> chercherClient(Long id) {
        return clientRepository.findById(id);
    }

    @Override
    public Client modifierClient(Long id, Client client) {

        Client existant = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Client introuvable"));

        existant.setNom(client.getNom());
        existant.setPrenom(client.getPrenom());
        existant.setEmail(client.getEmail());
        existant.setTelephone(client.getTelephone());
        existant.setNumPermis(client.getNumPermis());
        existant.setDateInscription(client.getDateInscription());

        return clientRepository.save(existant);
    }

    @Override
    public void supprimerClient(Long id) {
        clientRepository.deleteById(id);
    }

    // Atelier 9 - JPQL 4

    @Override
    @Transactional(readOnly = true)
    public List<TopClientDTO> rechercherTop5Clients() {

        return clientRepository
                .rechercherTopClients(PageRequest.of(0, 5))
                .stream()
                .map(resultat -> new TopClientDTO(
                        (Long) resultat[0],
                        (String) resultat[1],
                        (String) resultat[2],
                        (Long) resultat[3]
                ))
                .toList();
    }
}