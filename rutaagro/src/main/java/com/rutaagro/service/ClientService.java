package com.rutaagro.service;

import com.rutaagro.dto.ClientResponse;
import com.rutaagro.dto.CreateClientRequest;
import com.rutaagro.dto.UpdateClientRequest;
import com.rutaagro.exception.DuplicateResourceException;
import com.rutaagro.exception.ResourceNotFoundException;
import com.rutaagro.model.Client;
import com.rutaagro.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ClientResponse create(CreateClientRequest request) {
        String cpf = normalizeCpf(request.cpf());
        if (repository.existsByCpf(cpf)) {
            throw new DuplicateResourceException("CPF already registered");
        }
        Client client = new Client(request.name().strip(), request.phone().strip(), cpf);
        return toResponse(repository.save(client));
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return repository.findAllByDeletedFalse()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(UUID id) {
        return toResponse(getActive(id));
    }

    @Transactional
    public ClientResponse update(UUID id, UpdateClientRequest request) {
        Client client = getActive(id);
        String cpf = normalizeCpf(request.cpf());
        if (repository.existsByCpfAndIdNot(cpf, id)) {
            throw new DuplicateResourceException("CPF already registered");
        }
        client.setName(request.name().strip());
        client.setPhone(request.phone().strip());
        client.setCpf(cpf);
        return toResponse(repository.saveAndFlush(client));
    }

    @Transactional
    public void delete(UUID id) {
        Client client = getActive(id);
        client.setDeleted(true);
    }

    // "123.456.789-09" -> "12345678909"
    static String normalizeCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

    private Client getActive(UUID id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found: " + id));
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getPhone(),
                client.getCpf());
    }
}
