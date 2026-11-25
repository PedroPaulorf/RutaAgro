package com.rutaagro.controller;

import com.rutaagro.dto.CreateClientRequest;
import com.rutaagro.dto.ClientResponse;
import com.rutaagro.dto.UpdateClientRequest;
import com.rutaagro.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController                 // diz ao Spring: esta classe responde HTTP e devolve JSON
@RequestMapping("/clients")    // prefixo de todas as rotas daqui
public class ClientController {

    private final ClientService service;

    // injeção por construtor: o Spring entrega o service pronto
    public ClientController(ClientService service) {
        this.service = service;
    }

    // 201 Created + header Location apontando para o novo recurso
    @PostMapping
    public ResponseEntity<ClientResponse> create(@RequestBody @Valid CreateClientRequest request,
                                                  UriComponentsBuilder uri) {
        ClientResponse res = service.create(request);
        URI location = uri.path("/clients/{id}").buildAndExpand(res.id()).toUri();
        return ResponseEntity.created(location).body(res);
    }

    @GetMapping
    public List<ClientResponse> list() {
        return service.findAll();
    }

    // 404 (via GlobalExceptionHandler) se não existir ou estiver excluído
    @GetMapping("/{id}")
    public ClientResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable UUID id,
                                  @RequestBody @Valid UpdateClientRequest request) {
        return service.update(id, request);
    }

    // soft delete: marca deleted = true; responde 204 sem corpo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
