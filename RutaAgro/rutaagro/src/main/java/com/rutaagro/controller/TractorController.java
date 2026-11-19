package com.rutaagro.controller;

import com.rutaagro.dto.CreateTractorRequest;
import com.rutaagro.dto.TractorResponse;
import com.rutaagro.dto.UpdateTractorRequest;
import com.rutaagro.service.TractorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController                 // diz ao Spring: esta classe responde HTTP e devolve JSON
@RequestMapping("/tractors")    // prefixo de todas as rotas daqui
public class TractorController {

    private final TractorService service;

    // injeção por construtor: o Spring entrega o service pronto
    public TractorController(TractorService service) {
        this.service = service;
    }

    // 201 Created + header Location apontando para o novo recurso
    @PostMapping
    public ResponseEntity<TractorResponse> create(@RequestBody @Valid CreateTractorRequest request,
                                                  UriComponentsBuilder uri) {
        TractorResponse res = service.create(request);
        URI location = uri.path("/tractors/{id}").buildAndExpand(res.id()).toUri();
        return ResponseEntity.created(location).body(res);
    }

    @GetMapping
    public List<TractorResponse> list() {
        return service.findAll();
    }

    // 404 (via GlobalExceptionHandler) se não existir ou estiver excluído
    @GetMapping("/{id}")
    public TractorResponse findById(@PathVariable UUID id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TractorResponse update(@PathVariable UUID id,
                                  @RequestBody @Valid UpdateTractorRequest request) {
        return service.update(id, request);
    }

    // soft delete: marca deleted = true; responde 204 sem corpo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
